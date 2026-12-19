package com.gold.dto;

import java.time.Instant;

public record DiceResult(
        int rolled,
        int guess,
        int range,
        boolean won,
        long pointsWon,
        int rollsLeft,
        Instant cooldownUntil,
        long totalPoints,
        String randomSource) { }
