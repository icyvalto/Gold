package com.gold.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** The player rolls a die numbered 1..range and guesses one number. */
public record DiceRequest(
        @Min(5) @Max(100) int range,
        @Min(1) @Max(100) int guess) { }
