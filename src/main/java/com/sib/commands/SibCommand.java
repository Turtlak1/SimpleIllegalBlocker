package com.sib.commands;
import com.sib.SimpleIllegalBlocker;
import com.sib.managers.CombatManager;
import com.sib.managers.ViolationManager;
import com.sib.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SibCommand implements CommandExecutor {
    private final SimpleIllegalBlocker plugin;

    public SibCommand(SimpleIllegalBlocker plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            String helpMessage = """
                    &a╔════════════════════════════════════════╗
                    &a║   Simple Illegal Blocker Help Menu    ║
                    &a╚════════════════════════════════════════╝
                    &b/sib help &f- Display this message
                    &b/sib status &f- Check your combat status
                    &b/sib admin reload &f- Reload configuration
                    """;
            sender.sendMessage(ColorUtils.format(helpMessage));
            return true;
        }
        
        if (args[0].equalsIgnoreCase("admin")) {
            if (!sender.hasPermission("sib.admin")) {
                sender.sendMessage(ColorUtils.format("&cNo permission."));
                return true;
            }
            if (args.length > 1 && args[1].equalsIgnoreCase("reload")) {
                plugin.getConfigManager().reload();
                sender.sendMessage(ColorUtils.format("&aPlugin reloaded."));
                return true;
            }
        }
        return true;
    }
}
