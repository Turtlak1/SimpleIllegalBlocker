package com.sib.config;
import com.sib.SimpleIllegalBlocker;
import com.sib.models.ConfiguredWord;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {
    private final SimpleIllegalBlocker plugin;
    private final Map<String, ConfiguredWord> prohibitedWords = new HashMap<>();

    public ConfigManager(SimpleIllegalBlocker plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();
        prohibitedWords.clear();
        ConfigurationSection wordsSection = config.getConfigurationSection("language-detection.prohibited-words");
        if (wordsSection != null) {
            String defaultCmd = config.getString("language-detection.default-punishment-command", "mute {player} {hours}h");
            String defaultWarn = config.getString("language-detection.default-warn-message", "&c[BLOCKED] &fInappropriate language.");
            String defaultAlert = config.getString("language-detection.default-admin-alert", "&4[ALERT] &e{player} &cused forbidden language: &f{word}");

            for (String key : wordsSection.getKeys(false)) {
                if (wordsSection.isInt(key)) {
                    int dur = wordsSection.getInt(key, 0);
                    prohibitedWords.put(key, new ConfiguredWord(key, defaultCmd, dur, defaultWarn, defaultAlert));
                } else if (wordsSection.isConfigurationSection(key)) {
                    String cmd = wordsSection.getString(key + ".punishment-command", defaultCmd);
                    int dur = wordsSection.getInt(key + ".duration", 0);
                    String msg = wordsSection.getString(key + ".warn-message", defaultWarn);
                    String alert = wordsSection.getString(key + ".admin-alert", defaultAlert);
                    prohibitedWords.put(key, new ConfiguredWord(key, cmd, dur, msg, alert));
                }
            }
        }
    }

    public boolean isLanguageDetectionEnabled() { return plugin.getConfig().getBoolean("language-detection.enabled", true); }
    public boolean isPartialWordMatchingEnabled() { return plugin.getConfig().getBoolean("language-detection.partial-word-matching", true); }
    public boolean isCombatDetectionEnabled() { return plugin.getConfig().getBoolean("combat.enabled", true); }
    public int getCombatDuration() { return plugin.getConfig().getInt("combat.timer.duration", 20); }
    public Map<String, ConfiguredWord> getProhibitedWords() { return prohibitedWords; }
    public String getRestrictionType() { return plugin.getConfig().getString("combat.commands.restriction-type", "all"); }
    public List<String> getDisabledCommands() { return plugin.getConfig().getStringList("combat.commands.disabled-commands"); }
    public String getCombatWarningMessage() { return plugin.getConfig().getString("combat.commands.warning-message", "&c[COMBAT] &fYou are in combat."); }
    public boolean isLogoutPunishmentEnabled() { return plugin.getConfig().getBoolean("combat.logout-punishment.enabled", true); }
    public String getLogoutPunishmentCommand() { return plugin.getConfig().getString("combat.logout-punishment.punishment-command", "tempban {player} {hours}h"); }
    
    public boolean isCommandDisabledInCombat(String command) {
        if ("all".equalsIgnoreCase(getRestrictionType())) return true;
        for (String c : getDisabledCommands()) {
            if (command.startsWith(c)) return true;
        }
        return false;
    }

    public void reload() { loadConfig(); }
}
