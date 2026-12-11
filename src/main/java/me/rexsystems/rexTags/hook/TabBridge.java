package me.rexsystems.rexTags.hook;

import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.TabPlayer;
import me.neznamy.tab.api.event.EventBus;
import me.neznamy.tab.api.event.EventHandler;
import me.neznamy.tab.api.event.player.PlayerLoadEvent;
import me.neznamy.tab.api.event.plugin.TabLoadEvent;
import me.neznamy.tab.api.nametag.NameTagManager;
import me.neznamy.tab.api.placeholder.PlaceholderManager;
import me.neznamy.tab.api.placeholder.PlayerPlaceholder;
import me.neznamy.tab.api.tablist.TabListFormatManager;
import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.config.Settings;
import me.rexsystems.rexTags.config.TabSettings;
import me.rexsystems.rexTags.tag.OutputStyle;
import me.rexsystems.rexTags.tag.Tag;
import me.rexsystems.rexTags.tag.TagFormat;
import me.rexsystems.rexTags.tag.TagRenderer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

/**
 * Tags in TAB.
 *
 * <p>The main way is TAB's own placeholders: {@code %rextags_tag%} works in TAB's
 * groups.yml and users.yml even without PlaceholderAPI.</p>
 *
 * <p>RexTags can also put the tag in the nametag and tab list <b>suffix</b> through TAB's API.
 * It never touches the prefix, because RexGlows owns the prefix: TAB takes the glow color
 * from the last color in the nametag prefix, and RexGlows adds that color code at the end of it.
 * With the tag in the suffix, or with {@code %rextags_tag%} placed inside tagprefix in groups.yml
 * (RexGlows keeps the configured prefix and only adds its code after it), a glow and a tag
 * show together.</p>
 *
 * <p>TAB forgets API changes when it reloads or a player reconnects, so the suffix is put
 * back on {@link PlayerLoadEvent} and {@link TabLoadEvent}.</p>
 */
public final class TabBridge {

    private static final String TAG = "%rextags_tag%";
    private static final String DISPLAY = "%rextags_display%";
    private static final String ID = "%rextags_id%";
    private static final List<String> PLACEHOLDERS = List.of(TAG, DISPLAY, ID);

    private final RexTags plugin;
    private final EventHandler<PlayerLoadEvent> playerLoad;
    private final EventHandler<TabLoadEvent> tabLoad;
    private boolean placeholdersRegistered;

    public TabBridge(RexTags plugin) {
        this.plugin = plugin;
        this.playerLoad = event -> refresh(event.getPlayer().getUniqueId());
        this.tabLoad = event -> {
            registerPlaceholders();
            for (Player player : Bukkit.getOnlinePlayers()) {
                refresh(player.getUniqueId());
            }
        };
        EventBus bus = TabAPI.getInstance().getEventBus();
        if (bus != null) {
            bus.register(PlayerLoadEvent.class, playerLoad);
            bus.register(TabLoadEvent.class, tabLoad);
        }
        registerPlaceholders();
        TabSettings tab = plugin.settings().tab();
        if (tab.nametagSuffix() && TabAPI.getInstance().getNameTagManager() == null) {
            plugin.getLogger().warning("tab.nametag-suffix is on, but TAB's nametag (scoreboard-teams) feature is off.");
        }
        if (tab.tablistSuffix() && TabAPI.getInstance().getTabListFormatManager() == null) {
            plugin.getLogger().warning("tab.tablist-suffix is on, but TAB's tablist-name-formatting feature is off.");
        }
    }

    /** Text TAB reads: {@code &} codes with {@code &#rrggbb} hex. */
    private String tabText(Tag tag, String format) {
        if (tag == null) {
            return "";
        }
        Settings settings = plugin.settings();
        String rendered = TagRenderer.render(tag.display(), OutputStyle.LEGACY, settings.resetAfterTag());
        return format == null ? rendered : TagFormat.wrap(format, rendered);
    }

    public void refresh(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            refresh(player);
        }
    }

    public void refresh(Player player) {
        TabPlayer tabPlayer = TabAPI.getInstance().getPlayer(player.getUniqueId());
        if (tabPlayer == null || !tabPlayer.isLoaded()) {
            // PlayerLoadEvent calls this again once TAB has loaded the player.
            return;
        }
        updatePlaceholders(tabPlayer);
        TabSettings tab = plugin.settings().tab();
        Tag tag = plugin.tags().activeTag(player.getUniqueId());
        String text = tabText(tag, null);

        NameTagManager nameTags = TabAPI.getInstance().getNameTagManager();
        if (nameTags != null && tab.nametagSuffix()) {
            if (tag != null) {
                nameTags.setSuffix(tabPlayer, TagFormat.compose(tab.nametagFormat(),
                        nameTags.getOriginalRawSuffix(tabPlayer), text));
            } else {
                nameTags.setSuffix(tabPlayer, null);
            }
        }
        TabListFormatManager tabList = TabAPI.getInstance().getTabListFormatManager();
        if (tabList != null && tab.tablistSuffix()) {
            if (tag != null) {
                tabList.setSuffix(tabPlayer, TagFormat.compose(tab.tablistFormat(),
                        tabList.getOriginalRawSuffix(tabPlayer), text));
            } else {
                tabList.setSuffix(tabPlayer, null);
            }
        }
    }

    /** Puts every online player's TAB suffix back to normal, if RexTags set it. */
    public void clearAll() {
        TabSettings tab = plugin.settings().tab();
        if (!tab.usesApi()) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            try {
                TabPlayer tabPlayer = TabAPI.getInstance().getPlayer(player.getUniqueId());
                if (tabPlayer == null) {
                    continue;
                }
                NameTagManager nameTags = TabAPI.getInstance().getNameTagManager();
                if (nameTags != null && tab.nametagSuffix()) {
                    nameTags.setSuffix(tabPlayer, null);
                }
                TabListFormatManager tabList = TabAPI.getInstance().getTabListFormatManager();
                if (tabList != null && tab.tablistSuffix()) {
                    tabList.setSuffix(tabPlayer, null);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public void shutdown() {
        clearAll();
        try {
            EventBus bus = TabAPI.getInstance().getEventBus();
            if (bus != null) {
                bus.unregister(playerLoad);
                bus.unregister(tabLoad);
            }
            if (placeholdersRegistered) {
                PlaceholderManager placeholders = TabAPI.getInstance().getPlaceholderManager();
                for (String identifier : PLACEHOLDERS) {
                    placeholders.unregisterPlaceholder(identifier);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void registerPlaceholders() {
        if (!plugin.settings().tab().placeholders()) {
            return;
        }
        try {
            PlaceholderManager placeholders = TabAPI.getInstance().getPlaceholderManager();
            // RexTags pushes updates itself; the interval is only a safety net.
            placeholders.registerPlayerPlaceholder(TAG, 1000, tabPlayer ->
                    tabText(plugin.tags().activeTag(tabPlayer.getUniqueId()), plugin.settings().placeholderFormat()));
            placeholders.registerPlayerPlaceholder(DISPLAY, 1000, tabPlayer ->
                    tabText(plugin.tags().activeTag(tabPlayer.getUniqueId()), null));
            placeholders.registerPlayerPlaceholder(ID, 1000, tabPlayer -> {
                Tag tag = plugin.tags().activeTag(tabPlayer.getUniqueId());
                return tag == null ? "" : tag.id();
            });
            placeholdersRegistered = true;
        } catch (Throwable failure) {
            plugin.getLogger().warning("Could not register TAB placeholders: " + failure.getMessage());
        }
    }

    private void updatePlaceholders(TabPlayer tabPlayer) {
        if (!placeholdersRegistered) {
            return;
        }
        try {
            PlaceholderManager placeholders = TabAPI.getInstance().getPlaceholderManager();
            for (String identifier : PLACEHOLDERS) {
                Object placeholder = placeholders.getPlaceholder(identifier);
                if (placeholder instanceof PlayerPlaceholder playerPlaceholder) {
                    playerPlaceholder.update(tabPlayer);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
