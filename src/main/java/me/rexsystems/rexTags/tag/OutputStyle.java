package me.rexsystems.rexTags.tag;

import java.util.Locale;

/** How a tag is written out for other plugins. */
public enum OutputStyle {
    /** {@code &} codes, hex as {@code &#rrggbb}. Read by TAB, EssentialsX Chat and most chat plugins. */
    LEGACY,
    /** {@code §} codes, hex as {@code §x§r§r§g§g§b§b}. Plain Bukkit text. */
    SECTION,
    /** MiniMessage, for chat plugins that read MiniMessage. */
    MINIMESSAGE,
    /** The text without colors. */
    PLAIN;

    public static OutputStyle parse(String raw, OutputStyle fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
