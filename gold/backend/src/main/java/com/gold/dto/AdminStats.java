package com.gold.dto;

/** The summary numbers at the top of the Admin Dashboard. */
public record AdminStats(long totalUsers, long players, long admins, long gamesPlayed, long totalPoints) { }
