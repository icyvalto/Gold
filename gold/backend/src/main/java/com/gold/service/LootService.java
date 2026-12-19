package com.gold.service;

import com.gold.config.GameRules;
import com.gold.config.GameRules.Drop;
import com.gold.dto.CardView;
import com.gold.dto.LootResult;
import com.gold.model.GameLog;
import com.gold.model.GameType;
import com.gold.model.ItemType;
import com.gold.model.Rarity;
import com.gold.model.User;
import com.gold.repository.GameLogRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Case Opening and Pick 5 Cards. Both use a drop table (see GameRules):
 * a random number from 1 to 10,000 picks the rarity, a second one picks the points inside that
 * rarity's range, and a third decides which utility item an Uncommon drop gives.
 */
@Service
public class LootService {

    private final UserService userService;
    private final RandomService randomService;
    private final InventoryService inventoryService;
    private final GameLogRepository logs;

    public LootService(UserService userService, RandomService randomService,
                       InventoryService inventoryService, GameLogRepository logs) {
        this.userService = userService;
        this.randomService = randomService;
        this.inventoryService = inventoryService;
        this.logs = logs;
    }

    @Transactional
    public LootResult openCase(OAuth2User principal, boolean useFree) {
        User user = userService.current(principal);
        pay(user, useFree, ItemType.FREE_CASE, GameRules.CASE_COST);

        RandomService.RandomResult random = randomService.ints(3, 1, GameRules.TABLE_TOTAL);
        List<Integer> r = random.values();
        Drop drop = pickDrop(GameRules.CASE_TABLE, r.get(0));
        long points = pointsInRange(drop, r.get(1));
        ItemType item = uncommonItem(drop.rarity(), r.get(2), ItemType.FREE_CASE);

        return award(user, GameType.CASE, drop.rarity(), points, item, random.source(), null, null);
    }

    @Transactional
    public LootResult pickCard(OAuth2User principal, int cardIndex, boolean useFree) {
        if (cardIndex < 0 || cardIndex >= GameRules.CARD_COUNT) {
            throw new GameException("Pick a card from 1 to " + GameRules.CARD_COUNT);
        }
        User user = userService.current(principal);
        pay(user, useFree, ItemType.FREE_CARD, GameRules.CARD_COST);

        // 2 numbers per card (rarity + points) for all 5 cards, plus 1 for the uncommon item = 11.
        RandomService.RandomResult random = randomService.ints(GameRules.CARD_COUNT * 2 + 1, 1, GameRules.TABLE_TOTAL);
        List<Integer> r = random.values();

        List<CardView> cards = new ArrayList<>();
        for (int i = 0; i < GameRules.CARD_COUNT; i++) {
            Drop drop = pickDrop(GameRules.CARD_TABLE, r.get(i * 2));
            cards.add(new CardView(drop.rarity(), pointsInRange(drop, r.get(i * 2 + 1))));
        }
        CardView picked = cards.get(cardIndex);
        ItemType item = uncommonItem(picked.rarity(), r.get(GameRules.CARD_COUNT * 2), ItemType.FREE_CARD);

        return award(user, GameType.CARDS, picked.rarity(), picked.points(), item, random.source(), cards, cardIndex);
    }

    private void pay(User user, boolean useFree, ItemType freeItem, long cost) {
        if (useFree) {
            inventoryService.consume(user, freeItem);
        } else {
            if (user.getPoints() < cost) {
                throw new GameException("Not enough points. You need " + cost + ". Try the Dice Roll, it's free!");
            }
            user.setPoints(user.getPoints() - cost);
        }
    }

    private LootResult award(User user, GameType game, Rarity rarity, long points, ItemType item,
                             String source, List<CardView> cards, Integer pickedIndex) {
        user.setPoints(user.getPoints() + points);
        if (item != null) {
            inventoryService.add(user, item);
        }
        String detail = rarity + " for " + points + " pts" + (item != null ? " + " + item : "");
        logs.save(new GameLog(user, game, rarity, points, detail));
        return new LootResult(rarity, points, item, user.getPoints(), source, cards, pickedIndex);
    }

    /** roll is 1..10000. Walk the table adding up the weights until we pass the roll. */
    static Drop pickDrop(List<Drop> table, int roll) {
        int running = 0;
        for (Drop d : table) {
            running += d.weight();
            if (roll <= running) {
                return d;
            }
        }
        return table.get(0);
    }

    static long pointsInRange(Drop drop, int roll) {
        long span = drop.maxPoints() - drop.minPoints() + 1;
        return drop.minPoints() + (roll % span);
    }

    /** Uncommon drops give a utility item: 50% a free spin for this game, 50% a dice reset. */
    static ItemType uncommonItem(Rarity rarity, int roll, ItemType freeSpinForThisGame) {
        if (rarity != Rarity.UNCOMMON) {
            return null;
        }
        return roll % 2 == 0 ? freeSpinForThisGame : ItemType.DICE_RESET;
    }
}
