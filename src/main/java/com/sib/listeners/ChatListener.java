package com.sib.listeners;
import com.sib.managers.LanguageManager;
import com.sib.managers.PunishmentManager;
import com.sib.models.ConfiguredWord;
import com.sib.utils.ColorUtils;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class ChatListener implements Listener {
    private final LanguageManager languageManager;
    private final PunishmentManager punishmentManager;

    public ChatListener(LanguageManager languageManager, PunishmentManager punishmentManager) {
        this.languageManager = languageManager;
        this.punishmentManager = punishmentManager;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        String message = PlainTextComponentSerializer.plainText().serialize(event.message());
        if (languageManager.checkMessage(message).orElse(null) instanceof ConfiguredWord word) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.format(word.warnMessage()));
            punishmentManager.executePunishment(player, word);
        }
    }
}
