package com.gold.dto;

public record LeaderboardEntry(int rank, Long userId, String name, String pictureUrl, long points) { }
