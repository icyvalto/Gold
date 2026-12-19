package com.gold.dto;

import com.gold.model.ItemType;

import java.util.Map;

public record MeResponse(
        Long id,
        String name,
        String email,
        String pictureUrl,
        long points,
        Map<ItemType, Integer> inventory,
        DiceStatus dice) { }
