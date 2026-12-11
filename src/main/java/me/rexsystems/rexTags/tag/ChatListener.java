package me.rexsystems.rexTags.tag;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.config.Settings;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Optional built-in chat support for servers without a chat plugin:
 * puts the tag in front of whatever the chat line already looks like.
 */
public final class ChatListener implements Listener {

    private final RexTags plugin;

    public ChatListener(RexTags plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Settings settings = plugin.settings();
        if (!settings.chatEnabled()) {
            return;
        }
        Tag tag = plugin.tags().activeTag(event.getPlayer().getUniqueId());
        if (tag == null) {
            return;
        }
        String format = settings.chatFormat() == null || settings.chatFormat().isEmpty() ? "{tag} " : settings.chatFormat();
        Component prefix = TagRenderer.component(TagFormat.wrap(format, tag.display()));
        ChatRenderer original = event.renderer();
        event.renderer((source, displayName, message, viewer) ->
                Component.empty().append(prefix).append(original.render(source, displayName, message, viewer)));
    }
}
