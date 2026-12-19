package com.gold.web;

import com.gold.dto.*;
import com.gold.service.DiceService;
import com.gold.service.LootService;
import com.gold.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * All the REST endpoints the React app calls. Everything under /api needs a login,
 * except the leaderboard (see SecurityConfig).
 */
@RestController
@RequestMapping("/api")
public class GameController {

    private final DiceService diceService;
    private final LootService lootService;
    private final PlayerService playerService;

    public GameController(DiceService diceService, LootService lootService, PlayerService playerService) {
        this.diceService = diceService;
        this.lootService = lootService;
        this.playerService = playerService;
    }

    // ----- Player -----
    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal OAuth2User user) {
        return playerService.me(user);
    }

    @GetMapping("/history")
    public List<HistoryEntry> history(@AuthenticationPrincipal OAuth2User user) {
        return playerService.history(user);
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> leaderboard() {
        return playerService.leaderboard();
    }

    // ----- Dice Roll -----
    @GetMapping("/dice/status")
    public DiceStatus diceStatus(@AuthenticationPrincipal OAuth2User user) {
        return diceService.status(user);
    }

    @PostMapping("/dice/roll")
    public DiceResult roll(@AuthenticationPrincipal OAuth2User user, @Valid @RequestBody DiceRequest req) {
        return diceService.roll(user, req);
    }

    @PostMapping("/dice/reset")
    public DiceStatus useDiceReset(@AuthenticationPrincipal OAuth2User user) {
        return diceService.useReset(user);
    }

    // ----- Case Opening -----
    @PostMapping("/case/open")
    public LootResult openCase(@AuthenticationPrincipal OAuth2User user, @RequestBody PlayRequest req) {
        return lootService.openCase(user, req.useFree());
    }

    // ----- Pick 5 Cards -----
    @PostMapping("/cards/pick")
    public LootResult pickCard(@AuthenticationPrincipal OAuth2User user, @RequestBody PlayRequest req) {
        int index = req.cardIndex() == null ? -1 : req.cardIndex();
        return lootService.pickCard(user, index, req.useFree());
    }
}
