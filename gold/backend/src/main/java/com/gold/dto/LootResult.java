package com.gold.dto;

import com.gold.model.ItemType;
import com.gold.model.Rarity;

import java.util.List;

/**
 * Result of Case Opening or Pick 5 Cards.
 * For cards, `cards` holds all five revealed cards and `pickedIndex` is the one the player chose.
 */
public record LootResult(
        Rarity rarity,
        long pointsWon,
        ItemType itemWon,
        long totalPoints,
        String randomSource,
        List<CardView> cards,
        Integer pickedIndex) { }
