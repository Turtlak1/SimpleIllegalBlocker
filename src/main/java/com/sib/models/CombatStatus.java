package com.sib.models;
import java.util.UUID;
public record CombatStatus(UUID playerId, long startTime, long lastDamageTime) {}
