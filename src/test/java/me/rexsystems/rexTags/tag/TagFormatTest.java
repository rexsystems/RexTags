package me.rexsystems.rexTags.tag;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TagFormatTest {

    @Test
    void wrapsOnlyWhenThereIsATag() {
        assertEquals("&6[VIP] ", TagFormat.wrap("{tag} ", "&6[VIP]"));
        assertEquals("", TagFormat.wrap("{tag} ", ""));
        assertEquals("", TagFormat.wrap("{tag} ", null));
        assertEquals("&6[VIP]", TagFormat.wrap("", "&6[VIP]"));
    }

    @Test
    void composesTabSuffix() {
        assertEquals("&7 &6[VIP]", TagFormat.compose("{original} {tag}", "&7", "&6[VIP]"));
        assertEquals(" &6[VIP]", TagFormat.compose("{original} {tag}", null, "&6[VIP]"));
        assertEquals("&7", TagFormat.compose("{original} {tag}", "&7", ""));
    }
}
