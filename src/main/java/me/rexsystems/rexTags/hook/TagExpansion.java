package me.rexsystems.rexTags.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.config.Settings;
import me.rexsystems.rexTags.tag.OutputStyle;
import me.rexsystems.rexTags.tag.Tag;
import me.rexsystems.rexTags.tag.TagFormat;
import me.rexsystems.rexTags.tag.TagRenderer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * PlaceholderAPI placeholders:
 * <ul>
 *     <li>{@code %rextags_tag%} - the active tag in {@code placeholder.format}, in the style from {@code placeholder.style}</li>
 *     <li>{@code %rextags_tag_legacy%}, {@code _section}, {@code _minimessage}, {@code _plain} - the same in a fixed style</li>
 *     <li>{@code %rextags_display%} - the tag alone, without {@code placeholder.format}</li>
 *     <li>{@code %rextags_id%} - id of the active tag, empty when none</li>
 *     <li>{@code %rextags_has_tag%} - {@code true} or {@code false}</li>
 *     <li>{@code %rextags_unlocked%} / {@code %rextags_total%} - number of tags the player has / that exist</li>
 * </ul>
 */
public final class TagExpansion extends PlaceholderExpansion {

    private final RexTags plugin;

    public TagExpansion(RexTags plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "rextags";
    }

    @Override
    public String getAuthor() {
        return "RexSystems";
    }

    @Override
    @SuppressWarnings("deprecation")
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        Settings settings = plugin.settings();
        String key = params.toLowerCase(Locale.ROOT);
        if (key.equals("total")) {
            return String.valueOf(settings.tags().size());
        }
        if (player == null) {
            return "";
        }
        Tag tag = plugin.tags().activeTag(player.getUniqueId());
        return switch (key) {
            case "tag" -> wrapped(settings, tag, settings.placeholderStyle());
            case "tag_legacy" -> wrapped(settings, tag, OutputStyle.LEGACY);
            case "tag_section" -> wrapped(settings, tag, OutputStyle.SECTION);
            case "tag_minimessage" -> wrapped(settings, tag, OutputStyle.MINIMESSAGE);
            case "tag_plain" -> wrapped(settings, tag, OutputStyle.PLAIN);
            case "display" -> tag == null ? "" : TagRenderer.render(tag.display(), settings.placeholderStyle(), settings.resetAfterTag());
            case "id" -> tag == null ? "" : tag.id();
            case "has_tag" -> String.valueOf(tag != null);
            case "unlocked" -> player instanceof Player online
                    ? String.valueOf(plugin.tags().unlockedTags(online).size()) : "0";
            default -> null;
        };
    }

    private static String wrapped(Settings settings, Tag tag, OutputStyle style) {
        if (tag == null) {
            return "";
        }
        String rendered = TagRenderer.render(tag.display(), style, settings.resetAfterTag());
        return TagFormat.wrap(settings.placeholderFormat(), rendered);
    }
}
