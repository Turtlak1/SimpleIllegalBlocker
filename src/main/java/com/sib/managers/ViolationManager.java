package com.sib.managers;
import com.sib.models.Violation;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ViolationManager {
    private final ConcurrentHashMap<UUID, List<Violation>> violationMap = new ConcurrentHashMap<>();

    public void addViolation(UUID playerId, String word, String punishment, int duration) {
        violationMap.computeIfAbsent(playerId, k -> new ArrayList<>())
            .add(new Violation(playerId, word, punishment, System.currentTimeMillis(), duration));
    }

    public List<Violation> getViolations(UUID playerId) {
        return violationMap.getOrDefault(playerId, new ArrayList<>());
    }

    public void clearViolations(UUID playerId) {
        violationMap.remove(playerId);
    }

    public int getViolationCount(UUID playerId) {
        return getViolations(playerId).size();
    }
}
