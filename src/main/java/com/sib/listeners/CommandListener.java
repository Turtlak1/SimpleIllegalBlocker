package com.sib.listeners;
import com.sib.config.ConfigManager;
import com.sib.managers.CombatManager;
import com.sib.managers.LanguageManager;
import com.sib.managers.PunishmentManager;
import com.sib.models.ConfiguredWord;
import com.sib.utils.ColorUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class CommandListener implements Listener {
    private final LanguageManager languageManager;
    private final PunishmentManager punishmentManager;
    private final CombatManager combatManager;
    private final ConfigManager configManager;

    public CommandListener(LanguageManager languageManager, PunishmentManager punishmentManager, CombatManager combatManager, ConfigManager configManager) {
        this.languageManager = languageManager;
        this.punishmentManager = punishmentManager;
        this.combatManager = combatManager;
        this.configManager = configManager;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String command = event.getMessage();
        if (languageManager.checkCommand(command).orElse(null) instanceof ConfiguredWord word) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.format(word.warnMessage()));
            punishmentManager.executePunishment(player, word);
            return;
        }
        if (configManager.isCommandDisabledInCombat(command) && combatManager.isInCombat(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.format(configManager.getCombatWarningMessage()));
        }
    }
}
