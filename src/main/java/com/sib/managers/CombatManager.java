package com.sib.managers;
import com.sib.SimpleIllegalBlocker;
import com.sib.config.ConfigManager;
import com.sib.models.CombatStatus;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import com.sib.utils.ColorUtils;

public class CombatManager {
    private final SimpleIllegalBlocker plugin;
    private final ConfigManager configManager;
    private final ConcurrentHashMap<UUID, CombatStatus> combatMap = new ConcurrentHashMap<>();
    private int taskId = -1;

    public CombatManager(SimpleIllegalBlocker plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        startTask();
    }

    private void startTask() {
        if (taskId != -1) return;
        taskId = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            long now = System.currentTimeMillis();
            long durationMillis = configManager.getCombatDuration() * 1000L;
            for (UUID id : combatMap.keySet()) {
                CombatStatus status = combatMap.get(id);
                if (now - status.lastDamageTime() > durationMillis) {
                    combatMap.remove(id);
                    Player p = Bukkit.getPlayer(id);
                    if (p != null && p.isOnline()) {
                        p.sendMessage(ColorUtils.format(plugin.getConfig().getString("combat.commands.end-message", "&a✓ &fCombat ended.")));
                    }
                }
            }
        }, 20L, 20L).getTaskId();
    }

    public void startCombat(Player player) { }
    public void endCombat(UUID playerId) { combatMap.remove(playerId); }
    public boolean isInCombat(UUID playerId) {
        if (!combatMap.containsKey(playerId)) return false;
        CombatStatus status = combatMap.get(playerId);
        long now = System.currentTimeMillis();
        long durationMillis = configManager.getCombatDuration() * 1000L;
        if (now - status.lastDamageTime() > durationMillis) {
            combatMap.remove(playerId);
            return false;
        }
        return true;
    }
    public Optional<CombatStatus> getCombatStatus(UUID playerId) {
        if (isInCombat(playerId)) {
            return Optional.of(combatMap.get(playerId));
        }
        return Optional.empty();
    }
    public void handleDamage(Player damager, Player damaged) {
        if (!configManager.isCombatDetectionEnabled()) return;
        long now = System.currentTimeMillis();

        handlePlayerCombatEvent(damager, now);
        handlePlayerCombatEvent(damaged, now);
    }

    private void handlePlayerCombatEvent(Player player, long now) {
        boolean wasInCombat = combatMap.containsKey(player.getUniqueId());
        // Check if combat actually expired in background before this event
        if (wasInCombat) {
            CombatStatus status = combatMap.get(player.getUniqueId());
            long durationMillis = configManager.getCombatDuration() * 1000L;
            if (now - status.lastDamageTime() > durationMillis) {
                wasInCombat = false;
            }
        }

        combatMap.put(player.getUniqueId(), new CombatStatus(player.getUniqueId(), now, now));

        if (!wasInCombat) {
            player.sendMessage(ColorUtils.format(plugin.getConfig().getString("combat.commands.tag-message", "&c⚔ &fCombat started!")));
        }
    }

    public void cleanupPlayer(UUID playerId) { combatMap.remove(playerId); }
    public void shutdown() {
        combatMap.clear();
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = -1;
        }
    }
}
