package me.rexsystems.rexTags.tag;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TagAccessTest {

    private static Tag tag(String price, boolean free, boolean hidden) {
        return new Tag("vip", "<gold>[VIP]", List.of(), "rextags.tag.vip", new BigDecimal(price), free, null, hidden);
    }

    @Test
    void selectedWins() {
        assertEquals(TagAccess.State.SELECTED, TagAccess.state(tag("0", false, false), true, false, false, false));
    }

    @Test
    void permissionOwnershipOrFreeUnlock() {
        Tag paid = tag("100", false, false);
        assertEquals(TagAccess.State.UNLOCKED, TagAccess.state(paid, false, true, false, true));
        assertEquals(TagAccess.State.UNLOCKED, TagAccess.state(paid, false, false, true, true));
        assertEquals(TagAccess.State.UNLOCKED, TagAccess.state(tag("0", true, false), false, false, false, false));
    }

    @Test
    void lockedTagsAreBuyableOnlyWithPriceAndEconomy() {
        assertEquals(TagAccess.State.BUYABLE, TagAccess.state(tag("100", false, false), false, false, false, true));
        assertEquals(TagAccess.State.LOCKED, TagAccess.state(tag("100", false, false), false, false, false, false));
        assertEquals(TagAccess.State.LOCKED, TagAccess.state(tag("0", false, false), false, false, false, true));
    }

    @Test
    void hiddenTagsShowOnlyWhenUnlocked() {
        Tag hidden = tag("0", false, true);
        assertFalse(TagAccess.visible(hidden, TagAccess.State.LOCKED));
        assertFalse(TagAccess.visible(hidden, TagAccess.State.BUYABLE));
        assertTrue(TagAccess.visible(hidden, TagAccess.State.UNLOCKED));
        assertTrue(TagAccess.visible(tag("0", false, false), TagAccess.State.LOCKED));
    }
}
