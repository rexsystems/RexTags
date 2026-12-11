package me.rexsystems.rexTags;

import me.rexsystems.rexTags.command.TagsCommand;
import me.rexsystems.rexTags.config.ConfigManager;
import me.rexsystems.rexTags.config.Settings;
import me.rexsystems.rexTags.hook.TabBridge;
import me.rexsystems.rexTags.hook.TagExpansion;
import me.rexsystems.rexTags.hook.VaultHook;
import me.rexsystems.rexTags.menu.MenuListener;
import me.rexsystems.rexTags.tag.ChatListener;
import me.rexsystems.rexTags.tag.TagActions;
import me.rexsystems.rexTags.tag.TagListener;
import me.rexsystems.rexTags.tag.TagManager;
import me.rexsystems.rexTags.tag.TagStore;
import me.rexsystems.rexTags.util.SchedulerUtils;
import org.bstats.bukkit.Metrics;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class RexTags extends JavaPlugin {

    private static final int BSTATS_PLUGIN_ID = 36010;

    private ConfigManager configManager;
    private TagManager tags;
    private TagActions actions;
    private TagExpansion expansion;
    private volatile TabBridge tab;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.load();
        new Metrics(this, BSTATS_PLUGIN_ID);
        this.tags = new TagManager(this, new TagStore(this));
        this.actions = new TagActions(this);
        this.tags.registerPermissions();

        getServer().getPluginManager().registerEvents(new TagListener(this), this);
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        TagsCommand command = new TagsCommand(this);
        PluginCommand pluginCommand = getCommand("tags");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            this.expansion = new TagExpansion(this);
            this.expansion.register();
        }
        this.tab = createTabBridge();
        if (!VaultHook.available()) {
            getLogger().info("No Vault economy found. Tags can still be unlocked with permissions, but not bought.");
        }

        // Players already online after a reload.
        getServer().getOnlinePlayers().forEach(player ->
                SchedulerUtils.runForPlayer(this, player, () -> tags.load(player)));
        getLogger().info("RexTags enabled with " + settings().tags().size() + " tags.");
    }

    @Override
    public void onDisable() {
        if (tab != null) {
            tab.shutdown();
            tab = null;
        }
        if (tags != null) {
            tags.saveAll();
            tags.unregisterPermissions();
        }
        if (expansion != null) {
            expansion.unregister();
        }
        getLogger().info("RexTags disabled.");
    }

    public void reloadPlugin() {
        if (tab != null) {
            // Uses the old settings, so a suffix that is now turned off is taken away.
            tab.shutdown();
            tab = null;
        }
        configManager.reload();
        tags.registerPermissions();
        this.tab = createTabBridge();
        tags.recheckAll();
    }

    private TabBridge createTabBridge() {
        if (!settings().tab().enabled() || !getServer().getPluginManager().isPluginEnabled("TAB")) {
            return null;
        }
        try {
            // TabBridge is only loaded here, so servers without TAB never touch TAB's classes.
            return new TabBridge(this);
        } catch (Throwable failure) {
            getLogger().warning("Could not hook into TAB (" + failure + ").");
            return null;
        }
    }

    /** Pushes a player's tag to TAB. Safe from any thread. */
    public void refreshDisplays(Player player) {
        TabBridge bridge = this.tab;
        if (bridge == null) {
            return;
        }
        try {
            bridge.refresh(player);
        } catch (Throwable failure) {
            getLogger().fine("Could not update TAB for " + player.getName() + ": " + failure.getMessage());
        }
    }

    public Settings settings() {
        return configManager.settings();
    }

    public TagManager tags() {
        return tags;
    }

    public TagActions actions() {
        return actions;
    }
}
