package com.sib.listeners;
import com.sib.config.ConfigManager;
import com.sib.managers.CombatManager;
import com.sib.managers.PunishmentManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import java.util.UUID;

public class LogoutListener implements Listener {
    private final CombatManager combatManager;
    private final PunishmentManager punishmentManager;
    private final ConfigManager configManager;

    public LogoutListener(CombatManager combatManager, PunishmentManager punishmentManager, ConfigManager configManager) {
        this.combatManager = combatManager;
        this.punishmentManager = punishmentManager;
        this.configManager = configManager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogout(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        if (combatManager.isInCombat(playerId) && configManager.isLogoutPunishmentEnabled()) {
            punishmentManager.executeLogoutPunishment(player);
        }
        combatManager.cleanupPlayer(playerId);
    }
}
