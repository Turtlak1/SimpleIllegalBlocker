package com.sib.managers;
import com.sib.SimpleIllegalBlocker;
import com.sib.config.ConfigManager;
import com.sib.models.ConfiguredWord;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PunishmentManager {
    private final SimpleIllegalBlocker plugin;
    private final ConfigManager configManager;
    private final ViolationManager violationManager;
    private final ExecutorService virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public PunishmentManager(SimpleIllegalBlocker plugin, ConfigManager configManager, ViolationManager violationManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.violationManager = violationManager;
    }

    public void executePunishment(Player player, ConfiguredWord word) {
        logPunishment(player.getUniqueId(), word.word(), word.punishmentCommand());
        executeCommand(word.punishmentCommand(), player.getName(), word.durationHours(), word.word());
    }

    public void executeLogoutPunishment(Player player) {
        String cmd = configManager.getLogoutPunishmentCommand();
        executeCommand(cmd, player.getName(), 24, "CombatLog");
    }

    public void executeCommand(String command, String player, int hours, String word) {
        virtualThreadExecutor.submit(() -> {
            String parsed = command.replace("{player}", player)
                .replace("{hours}", String.valueOf(hours))
                .replace("{word}", word);
            Bukkit.getScheduler().runTask(plugin, () -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
            });
        });
    }

    public void logPunishment(UUID playerId, String word, String punishment) {
        violationManager.addViolation(playerId, word, punishment, 0);
    }

    public void shutdown() {
        virtualThreadExecutor.shutdown();
    }
}
