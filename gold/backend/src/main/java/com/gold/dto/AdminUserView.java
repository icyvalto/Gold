package com.gold.dto;

import com.gold.model.Role;

import java.time.Instant;

/** One row of the user table on the Admin Dashboard. */
public record AdminUserView(
        Long id,
        String name,
        String email,
        String pictureUrl,
        Role role,
        long points,
        long gamesPlayed,
        Instant createdAt) { }
