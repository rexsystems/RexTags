package me.rexsystems.rexTags.tag;

import me.rexsystems.rexTags.util.TextParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/** Turns a tag's MiniMessage display into the text other plugins read. */
public final class TagRenderer {

    private static final LegacyComponentSerializer AMPERSAND = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();
    private static final LegacyComponentSerializer SECTION = LegacyComponentSerializer.builder()
            .character('§')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private TagRenderer() {
    }

    public static Component component(String display) {
        return TextParser.parse(display);
    }

    /**
     * @param resetAfter add a reset code after the tag, so the tag's color does not run into the player's name
     */
    public static String render(String display, OutputStyle style, boolean resetAfter) {
        if (display == null || display.isEmpty()) {
            return "";
        }
        Component component = component(display);
        return switch (style) {
            case LEGACY -> AMPERSAND.serialize(component) + (resetAfter ? "&r" : "");
            case SECTION -> SECTION.serialize(component) + (resetAfter ? "§r" : "");
            case MINIMESSAGE -> MiniMessage.miniMessage().serialize(component) + (resetAfter ? "<reset>" : "");
            case PLAIN -> PlainTextComponentSerializer.plainText().serialize(component);
        };
    }
}
