package com.sib.models;
import java.util.UUID;
public record Violation(UUID playerId, String word, String punishment, long timestamp, int durationHours) {}
