package com.gold.dto;

import com.gold.model.GameType;
import com.gold.model.Rarity;

import java.time.Instant;

public record HistoryEntry(GameType game, Rarity rarity, long pointsWon, String detail, Instant createdAt) { }
