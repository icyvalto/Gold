package com.gold.service;

import com.gold.config.GameRules;
import com.gold.dto.DiceRequest;
import com.gold.dto.DiceResult;
import com.gold.dto.DiceStatus;
import com.gold.model.GameLog;
import com.gold.model.GameType;
import com.gold.model.ItemType;
import com.gold.model.User;
import com.gold.repository.GameLogRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/**
 * Dice Roll: choose a range 1..N (N = 5 to 100), guess a number, and win N x 20 points if it lands.
 * 5 rolls per round, then a 5-minute cooldown. All checks happen here on the server,
 * so a player can't cheat by editing the React code.
 */
@Service
public class DiceService {

    private final UserService userService;
    private final RandomService randomService;
    private final InventoryService inventoryService;
    private final GameLogRepository logs;

    public DiceService(UserService userService, RandomService randomService,
                       InventoryService inventoryService, GameLogRepository logs) {
        this.userService = userService;
        this.randomService = randomService;
        this.inventoryService = inventoryService;
        this.logs = logs;
    }

    @Transactional
    public DiceResult roll(OAuth2User principal, DiceRequest req) {
        User user = userService.current(principal);

        if (req.guess() < 1 || req.guess() > req.range()) {
            throw new GameException("Your guess must be between 1 and " + req.range());
        }
        clearExpiredCooldown(user);
        if (user.getDiceCooldownUntil() != null) {
            throw new GameException("Dice is on cooldown. Try again later or use a Dice Reset item.");
        }

        RandomService.RandomResult random = randomService.ints(1, 1, req.range());
        int rolled = random.values().get(0);
        boolean won = rolled == req.guess();
        long reward = won ? (long) req.range() * GameRules.DICE_POINTS_PER_RANGE_NUMBER : 0;

        user.setPoints(user.getPoints() + reward);
        user.setDiceRollsUsed(user.getDiceRollsUsed() + 1);
        if (user.getDiceRollsUsed() >= GameRules.DICE_ROLLS_PER_ROUND) {
            user.setDiceCooldownUntil(Instant.now().plus(Duration.ofMinutes(GameRules.DICE_COOLDOWN_MINUTES)));
        }

        logs.save(new GameLog(user, GameType.DICE, null, reward,
                "Range 1-" + req.range() + ", guessed " + req.guess() + ", rolled " + rolled));

        return new DiceResult(rolled, req.guess(), req.range(), won, reward,
                rollsLeft(user), user.getDiceCooldownUntil(), user.getPoints(), random.source());
    }

    @Transactional
    public DiceStatus status(OAuth2User principal) {
        return status(userService.current(principal));
    }

    /** Used by MeController and after a reset. Also clears a cooldown that has already ended. */
    public DiceStatus status(User user) {
        clearExpiredCooldown(user);
        return new DiceStatus(rollsLeft(user), user.getDiceCooldownUntil());
    }

    /** Uses a DICE_RESET item: cooldown gone, all 5 rolls back. */
    @Transactional
    public DiceStatus useReset(OAuth2User principal) {
        User user = userService.current(principal);
        clearExpiredCooldown(user);
        if (user.getDiceRollsUsed() == 0) {
            throw new GameException("Your dice rolls are already full. Save the reset for later!");
        }
        inventoryService.consume(user, ItemType.DICE_RESET);
        user.setDiceRollsUsed(0);
        user.setDiceCooldownUntil(null);
        return status(user);
    }

    private void clearExpiredCooldown(User user) {
        Instant until = user.getDiceCooldownUntil();
        if (until != null && Instant.now().isAfter(until)) {
            user.setDiceCooldownUntil(null);
            user.setDiceRollsUsed(0);
        }
    }

    private int rollsLeft(User user) {
        return Math.max(0, GameRules.DICE_ROLLS_PER_ROUND - user.getDiceRollsUsed());
    }
}
