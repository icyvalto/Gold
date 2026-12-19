package com.gold.dto;

/** Body for Case Opening and Pick 5 Cards. useFree = use a free-spin item instead of paying points. */
public record PlayRequest(boolean useFree, Integer cardIndex) { }
