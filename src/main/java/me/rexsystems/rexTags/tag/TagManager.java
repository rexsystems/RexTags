package me.rexsystems.rexTags.tag;

import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.config.Settings;
import me.rexsystems.rexTags.hook.VaultHook;
import me.rexsystems.rexTags.util.SchedulerUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps every online player's tags in memory, so placeholders can be read from
 * any thread, and writes changes to the player's data on the player's own thread.
 */
public final class TagManager {

    public static final String WILDCARD = "rextags.tag.*";

    private final RexTags plugin;
    private final TagStore store;
    private final Map<UUID, PlayerTags> online = new ConcurrentHashMap<>();
    private final List<String> registeredPermissions = new ArrayList<>();

    public TagManager(RexTags plugin, TagStore store) {
        this.plugin = plugin;
        this.store = store;
    }

    /** Call from the player's own thread. */
    public void load(Player player) {
        PlayerTags tags = store.load(player);
        online.put(player.getUniqueId(), tags);
        if (plugin.settings().recheckOnJoin()) {
            recheck(player);
        }
        plugin.refreshDisplays(player);
    }

    /** Call from the player's own thread. */
    public void unload(Player player) {
        PlayerTags tags = online.remove(player.getUniqueId());
        if (tags != null) {
            store.save(player, tags);
        }
    }

    public PlayerTags data(UUID uuid) {
        return online.get(uuid);
    }

    /** The tag a player shows right now, or null. Safe from any thread. */
    public Tag activeTag(UUID uuid) {
        PlayerTags tags = online.get(uuid);
        if (tags == null || tags.active() == null) {
            return null;
        }
        return plugin.settings().tag(tags.active());
    }

    public boolean owns(Player player, Tag tag) {
        PlayerTags tags = online.get(player.getUniqueId());
        return tags != null && tags.owns(tag.id());
    }

    public boolean unlocked(Player player, Tag tag) {
        return TagAccess.unlocked(tag, player.hasPermission(tag.permission()), owns(player, tag));
    }

    public TagAccess.State state(Player player, Tag tag) {
        Tag active = activeTag(player.getUniqueId());
        boolean selected = active != null && active.id().equals(tag.id());
        return TagAccess.state(tag, selected, player.hasPermission(tag.permission()), owns(player, tag),
                VaultHook.available() && player.hasPermission("rextags.buy"));
    }

    /** Tags the player can see in the menu and in /tags list, in config order. */
    public List<Tag> visible(Player player) {
        List<Tag> visible = new ArrayList<>();
        for (Tag tag : plugin.settings().tagList()) {
            if (TagAccess.visible(tag, state(player, tag))) {
                visible.add(tag);
            }
        }
        return visible;
    }

    public List<Tag> unlockedTags(Player player) {
        List<Tag> unlocked = new ArrayList<>();
        for (Tag tag : plugin.settings().tagList()) {
            if (unlocked(player, tag)) {
                unlocked.add(tag);
            }
        }
        return unlocked;
    }

    /** Sets or clears (null) the active tag. Safe from any thread. */
    public void setActive(Player player, Tag tag) {
        PlayerTags tags = online.computeIfAbsent(player.getUniqueId(), id -> new PlayerTags(null, Set.of()));
        tags.active(tag == null ? null : tag.id());
        save(player, tags);
        plugin.refreshDisplays(player);
    }

    /** Returns false when the player already had it. */
    public boolean addOwned(Player player, Tag tag) {
        PlayerTags tags = online.computeIfAbsent(player.getUniqueId(), id -> new PlayerTags(null, Set.of()));
        boolean added = tags.addOwned(tag.id());
        if (added) {
            save(player, tags);
        }
        return added;
    }

    /** Returns false when the player did not own it. Drops the tag if it was active and is now locked. */
    public boolean removeOwned(Player player, Tag tag) {
        PlayerTags tags = online.get(player.getUniqueId());
        if (tags == null || !tags.removeOwned(tag.id())) {
            return false;
        }
        if (tag.id().equals(tags.active()) && !unlocked(player, tag)) {
            tags.active(null);
            plugin.refreshDisplays(player);
        }
        save(player, tags);
        return true;
    }

    /** Drops an active tag that was removed from the config or that the player lost. Returns true when dropped. */
    public boolean recheck(Player player) {
        PlayerTags tags = online.get(player.getUniqueId());
        if (tags == null || tags.active() == null) {
            return false;
        }
        Tag tag = plugin.settings().tag(tags.active());
        if (tag != null && unlocked(player, tag)) {
            return false;
        }
        tags.active(null);
        save(player, tags);
        plugin.refreshDisplays(player);
        return true;
    }

    /** After a reload: check every online player again on their own thread. */
    public void recheckAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            SchedulerUtils.runForPlayer(plugin, player, () -> {
                if (!recheck(player)) {
                    plugin.refreshDisplays(player);
                }
            });
        }
    }

    public void saveAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerTags tags = online.get(player.getUniqueId());
            if (tags != null) {
                try {
                    store.save(player, tags);
                } catch (Throwable failure) {
                    plugin.getLogger().warning("Could not save tags of " + player.getName() + ": " + failure.getMessage());
                }
            }
        }
    }

    private void save(Player player, PlayerTags tags) {
        SchedulerUtils.runForPlayer(plugin, player, () -> store.save(player, tags));
    }

    /**
     * Registers one permission per tag and {@value #WILDCARD} with all of them as children,
     * so permission plugins can list them. Undefined defaults stay with ops.
     */
    public void registerPermissions() {
        PluginManager manager = plugin.getServer().getPluginManager();
        unregisterPermissions();
        Map<String, Boolean> children = new LinkedHashMap<>();
        for (Tag tag : plugin.settings().tagList()) {
            children.put(tag.permission(), true);
            if (manager.getPermission(tag.permission()) == null) {
                manager.addPermission(new Permission(tag.permission(), "Use the " + tag.id() + " tag", PermissionDefault.OP));
                registeredPermissions.add(tag.permission());
            }
        }
        if (manager.getPermission(WILDCARD) == null) {
            manager.addPermission(new Permission(WILDCARD, "Every tag", PermissionDefault.OP, children));
            registeredPermissions.add(WILDCARD);
        }
    }

    public void unregisterPermissions() {
        PluginManager manager = plugin.getServer().getPluginManager();
        List<String> names = new ArrayList<>(registeredPermissions);
        Collections.reverse(names);
        for (String name : names) {
            manager.removePermission(name);
        }
        registeredPermissions.clear();
    }

    public Settings settings() {
        return plugin.settings();
    }
}
