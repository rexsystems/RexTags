package me.rexsystems.rexTags.tag;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TagRendererTest {

    @Test
    void rendersEveryStyle() {
        assertEquals("&6[VIP]&r", TagRenderer.render("<gold>[VIP]", OutputStyle.LEGACY, true));
        assertEquals("§6[VIP]", TagRenderer.render("<gold>[VIP]", OutputStyle.SECTION, false));
        assertEquals("[VIP]", TagRenderer.render("<gold>[VIP]", OutputStyle.PLAIN, true));
        assertEquals("&#ff0000A", TagRenderer.render("<#ff0000>A", OutputStyle.LEGACY, false));
        assertEquals("§x§f§f§0§0§0§0A", TagRenderer.render("<#ff0000>A", OutputStyle.SECTION, false));
    }

    @Test
    void acceptsLegacyInput() {
        assertEquals("&c[PvP]", TagRenderer.render("&c[PvP]", OutputStyle.LEGACY, false));
        assertEquals("", TagRenderer.render("", OutputStyle.LEGACY, true));
    }

    @Test
    void parsesStyleNames() {
        assertEquals(OutputStyle.MINIMESSAGE, OutputStyle.parse("MiniMessage", OutputStyle.LEGACY));
        assertEquals(OutputStyle.LEGACY, OutputStyle.parse("nonsense", OutputStyle.LEGACY));
        assertEquals(OutputStyle.SECTION, OutputStyle.parse(null, OutputStyle.SECTION));
    }
}
