package com.gold.config;

import com.gold.model.Rarity;

import java.util.List;

/**
 * Every number that controls the games lives here, so you can tune the balance in one place.
 * Drop chances are "out of 10,000" (so 100 = 1%).
 */
public final class GameRules {
    private GameRules() { }

    public static final long STARTING_POINTS = 1_000;

    // ---------- Dice Roll ----------
    public static final int DICE_ROLLS_PER_ROUND = 5;
    public static final int DICE_COOLDOWN_MINUTES = 5;
    public static final int DICE_MIN_RANGE = 5;
    public static final int DICE_MAX_RANGE = 100;
    /**
     * A win pays (range size x this). Range 1-5 pays 100, range 1-100 pays 2,000.
     * Bigger range = harder to hit = bigger multiplier, so every range is equally fair on average.
     */
    public static final int DICE_POINTS_PER_RANGE_NUMBER = 20;

    // ---------- Case Opening ----------
    public static final long CASE_COST = 100;

    // ---------- Pick 5 Cards ----------
    public static final long CARD_COST = 100;
    public static final int CARD_COUNT = 5;

    /** One row of a drop table: rarity, chance out of 10,000, and the points range it pays. */
    public record Drop(Rarity rarity, int weight, long minPoints, long maxPoints) { }

    public static final List<Drop> CASE_TABLE = List.of(
            new Drop(Rarity.COMMON,    6500,   10,   40),
            new Drop(Rarity.UNCOMMON,  2200,  100,  150),
            new Drop(Rarity.RARE,       900,  200,  300),
            new Drop(Rarity.EPIC,       300,  500,  700),
            new Drop(Rarity.LEGENDARY,  100, 2000, 3000)
    );

    /** Uncommon 50, Rare = 5x Uncommon, Epic = 10-30x Rare, Legendary = 50x Rare. */
    public static final List<Drop> CARD_TABLE = List.of(
            new Drop(Rarity.COMMON,    6600,     0,    10),
            new Drop(Rarity.UNCOMMON,  2500,    50,    50),
            new Drop(Rarity.RARE,       800,   250,   250),
            new Drop(Rarity.EPIC,        80,  2500,  7500),
            new Drop(Rarity.LEGENDARY,   20, 12500, 12500)
    );

    public static final int TABLE_TOTAL = 10_000;
}
