package com.gold.service;

/** A rule was broken (not enough points, cooldown active...). Sent to the frontend as HTTP 400. */
public class GameException extends RuntimeException {
    public GameException(String message) {
        super(message);
    }
}
