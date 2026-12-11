package me.rexsystems.rexTags.config;

import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.menu.SlotRanges;
import me.rexsystems.rexTags.tag.OutputStyle;
import me.rexsystems.rexTags.tag.Tag;
import me.rexsystems.rexTags.tag.TagId;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ConfigManager {

    private final RexTags plugin;
    private volatile Settings settings;

    public ConfigManager(RexTags plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        new ConfigAutoUpdater(plugin).update();
        plugin.reloadConfig();
        this.settings = read(plugin.getConfig());
    }

    public void reload() {
        load();
    }

    public Settings settings() {
        return settings;
    }

    private Settings read(FileConfiguration config) {
        Map<String, String> messages = new HashMap<>();
        ConfigurationSection messageSection = config.getConfigurationSection("messages");
        if (messageSection != null) {
            for (String key : messageSection.getKeys(false)) {
                if (messageSection.isString(key)) {
                    messages.put(key, messageSection.getString(key, ""));
                }
            }
        }
        messages.putIfAbsent("prefix", "<gray>[<gold>Tags</gold>]</gray> ");

        TabSettings tab = new TabSettings(
                config.getBoolean("tab.enabled", true),
                config.getBoolean("tab.placeholders", true),
                config.getBoolean("tab.nametag-suffix.enabled", false),
                config.getString("tab.nametag-suffix.format", "{original} {tag}"),
                config.getBoolean("tab.tablist-suffix.enabled", false),
                config.getString("tab.tablist-suffix.format", "{original} {tag}")
        );

        return new Settings(
                config.getBoolean("settings.recheck-on-join", true),
                config.getBoolean("settings.select-on-buy", true),
                config.getBoolean("settings.confirm-purchase", true),
                config.getString("placeholder.format", "{tag} "),
                OutputStyle.parse(config.getString("placeholder.style"), OutputStyle.LEGACY),
                config.getBoolean("placeholder.reset-after", true),
                config.getBoolean("chat.enabled", false),
                config.getString("chat.format", "{tag} "),
                tab,
                readGui(config),
                readTags(config),
                Map.copyOf(messages),
                List.copyOf(config.getStringList("messages.help")),
                List.copyOf(config.getStringList("messages.admin-help"))
        );
    }

    private GuiSpec readGui(FileConfiguration config) {
        int rows = Math.max(2, Math.min(6, config.getInt("gui.rows", 6)));
        int size = rows * 9;
        List<Integer> tagSlots = SlotRanges.parse(config.getList("gui.tag-slots"), size);
        if (tagSlots.isEmpty()) {
            tagSlots = SlotRanges.parse(List.of("0-" + (size - 10)), size);
        }
        return new GuiSpec(
                size,
                config.getString("gui.title", "<dark_gray>Tags <gray>({page}/{pages})"),
                material(config.getString("gui.filler"), Material.BLACK_STAINED_GLASS_PANE, true),
                List.copyOf(tagSlots),
                material(config.getString("gui.default-material"), Material.NAME_TAG, false),
                optionalMaterial(config.getString("gui.locked-material")),
                config.getString("gui.item-name", "{tag}"),
                config.getStringList("gui.selected-lore"),
                config.getStringList("gui.unlocked-lore"),
                config.getStringList("gui.buyable-lore"),
                config.getStringList("gui.confirm-lore"),
                config.getStringList("gui.locked-lore"),
                button(config, "gui.previous", size, size - 9, Material.ARROW, "<gray>Previous page"),
                button(config, "gui.next", size, size - 1, Material.ARROW, "<gray>Next page"),
                button(config, "gui.clear", size, size - 5, Material.BARRIER, "<red>Remove tag"),
                button(config, "gui.close", size, -1, Material.OAK_DOOR, "<gray>Close")
        );
    }

    private GuiSpec.Button button(FileConfiguration config, String path, int size, int defaultSlot,
                                  Material defaultMaterial, String defaultName) {
        int slot = config.getInt(path + ".slot", defaultSlot);
        if (slot < 0 || slot >= size) {
            slot = -1;
        }
        return new GuiSpec.Button(
                slot,
                material(config.getString(path + ".material"), defaultMaterial, false),
                config.getString(path + ".name", defaultName),
                config.getStringList(path + ".lore")
        );
    }

    private Map<String, Tag> readTags(FileConfiguration config) {
        Map<String, Tag> tags = new LinkedHashMap<>();
        ConfigurationSection section = config.getConfigurationSection("tags");
        if (section == null) {
            return Collections.unmodifiableMap(tags);
        }
        for (String key : section.getKeys(false)) {
            String id = TagId.normalize(key);
            if (!TagId.valid(id)) {
                plugin.getLogger().warning("Skipping tag '" + key + "': ids may only use a-z, 0-9, _ and -.");
                continue;
            }
            if (tags.containsKey(id)) {
                plugin.getLogger().warning("Skipping tag '" + key + "': another tag already uses the id '" + id + "'.");
                continue;
            }
            ConfigurationSection entry = section.getConfigurationSection(key);
            if (entry == null) {
                continue;
            }
            String display = entry.getString("display", "");
            if (display == null || display.isBlank()) {
                plugin.getLogger().warning("Skipping tag '" + key + "': it has no display text.");
                continue;
            }
            if (!entry.getBoolean("enabled", true)) {
                continue;
            }
            String permission = entry.getString("permission", "");
            if (permission == null || permission.isBlank()) {
                permission = TagId.defaultPermission(id);
            }
            tags.put(id, new Tag(
                    id,
                    display,
                    List.copyOf(entry.getStringList("description")),
                    permission.trim(),
                    price(entry.get("price"), key),
                    entry.getBoolean("free", false),
                    optionalMaterial(entry.getString("material")),
                    entry.getBoolean("hidden", false)
            ));
        }
        return Collections.unmodifiableMap(tags);
    }

    private BigDecimal price(Object raw, String key) {
        if (raw == null) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal value = new BigDecimal(raw.toString().trim());
            return value.signum() < 0 ? BigDecimal.ZERO : value;
        } catch (NumberFormatException failure) {
            plugin.getLogger().warning("Tag '" + key + "' has a price that is not a number: " + raw);
            return BigDecimal.ZERO;
        }
    }

    private Material optionalMaterial(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        return material(name, null, false);
    }

    private Material material(String name, Material fallback, boolean allowAir) {
        if (name == null || name.isBlank()) {
            return fallback;
        }
        Material material = Material.matchMaterial(name.trim());
        if (material == null || (!allowAir && material.isAir()) || (!material.isAir() && !material.isItem())) {
            plugin.getLogger().warning("Unknown item material '" + name + "' in config.yml"
                    + (fallback == null ? "." : ", using " + fallback + "."));
            return fallback;
        }
        return material;
    }
}
