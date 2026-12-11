package me.rexsystems.rexTags.tag;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnedCodecTest {

    @Test
    void roundTrips() {
        String encoded = OwnedCodec.encode(List.of("vip", "PvP", "rich"));
        assertEquals("vip,pvp,rich", encoded);
        assertEquals(Set.of("vip", "pvp", "rich"), OwnedCodec.decode(encoded));
    }

    @Test
    void dropsBadIdsAndDuplicates() {
        assertEquals(Set.of("vip", "mvp"), OwnedCodec.decode(" vip, ,VIP,bad id!,mvp,"));
        assertEquals("", OwnedCodec.encode(List.of("bad id", "")));
        assertTrue(OwnedCodec.decode(null).isEmpty());
        assertTrue(OwnedCodec.decode("  ").isEmpty());
    }

    @Test
    void validatesIds() {
        assertTrue(TagId.valid("legend_2-x"));
        assertEquals("vip", TagId.normalize("  VIP "));
        assertEquals("rextags.tag.vip", TagId.defaultPermission("vip"));
        assertEquals(false, TagId.valid("v.i.p"));
        assertEquals(false, TagId.valid(""));
    }
}
