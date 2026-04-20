package com.sib;
import com.sib.commands.SibCommand;
import com.sib.config.ConfigManager;
import com.sib.listeners.ChatListener;
import com.sib.listeners.CommandListener;
import com.sib.listeners.DamageListener;
import com.sib.listeners.LogoutListener;
import com.sib.managers.CombatManager;
import com.sib.managers.LanguageManager;
import com.sib.managers.PunishmentManager;
import com.sib.managers.ViolationManager;
import org.bukkit.plugin.java.JavaPlugin;

public class SimpleIllegalBlocker extends JavaPlugin {
    private ConfigManager configManager;
    private LanguageManager languageManager;
    private CombatManager combatManager;
    private PunishmentManager punishmentManager;
    private ViolationManager violationManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        configManager = new ConfigManager(this);
        configManager.loadConfig();
        
        violationManager = new ViolationManager();
        languageManager = new LanguageManager(configManager);
        combatManager = new CombatManager(this, configManager);
        punishmentManager = new PunishmentManager(this, configManager, violationManager);

        getServer().getPluginManager().registerEvents(new ChatListener(languageManager, punishmentManager), this);
        getServer().getPluginManager().registerEvents(new CommandListener(languageManager, punishmentManager, combatManager, configManager), this);
        getServer().getPluginManager().registerEvents(new DamageListener(combatManager), this);
        getServer().getPluginManager().registerEvents(new LogoutListener(combatManager, punishmentManager, configManager), this);

        getCommand("sib").setExecutor(new SibCommand(this));

        getLogger().info("SimpleIllegalBlocker has been enabled! (Java 21)");
    }

    @Override
    public void onDisable() {
        if(combatManager != null) combatManager.shutdown();
        if(punishmentManager != null) punishmentManager.shutdown();
        getLogger().info("SimpleIllegalBlocker disabled.");
    }
    
    public ConfigManager getConfigManager() { return configManager; }
}
