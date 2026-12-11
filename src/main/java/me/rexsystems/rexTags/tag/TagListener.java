package me.rexsystems.rexTags.tag;

import me.rexsystems.rexTags.RexTags;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class TagListener implements Listener {

    private final RexTags plugin;

    public TagListener(RexTags plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        // Early, so chat and join-message placeholders already see the tag.
        plugin.tags().load(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        plugin.tags().unload(event.getPlayer());
    }
}
