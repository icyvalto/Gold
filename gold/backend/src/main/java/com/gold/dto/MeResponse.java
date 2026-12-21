package com.gold.dto;

import com.gold.model.ItemType;
import com.gold.model.Role;

import java.util.Map;

public record MeResponse(
        Long id,
        String name,
        String email,
        String pictureUrl,
        Role role,
        long points,
        Map<ItemType, Integer> inventory,
        DiceStatus dice) { }
