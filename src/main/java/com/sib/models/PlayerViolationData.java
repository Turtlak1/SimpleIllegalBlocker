package com.sib.models;
import java.util.List;
import java.util.UUID;
public record PlayerViolationData(UUID playerId, List<Violation> violations) {}
