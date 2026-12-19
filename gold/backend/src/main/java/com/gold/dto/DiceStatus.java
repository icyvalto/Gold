package com.gold.dto;

import java.time.Instant;

public record DiceStatus(int rollsLeft, Instant cooldownUntil) { }
