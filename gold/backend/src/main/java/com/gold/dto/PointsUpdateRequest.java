package com.gold.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PointsUpdateRequest(
        @NotNull(message = "Enter a number of points.")
        @Min(value = 0, message = "Points can't be negative.")
        @Max(value = 1_000_000_000L, message = "Points can't be more than 1,000,000,000.")
        Long points) { }
