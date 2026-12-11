package me.rexsystems.rexTags.menu;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PagerTest {

    @Test
    void countsPages() {
        assertEquals(1, Pager.pages(0, 28));
        assertEquals(1, Pager.pages(28, 28));
        assertEquals(2, Pager.pages(29, 28));
    }

    @Test
    void clampsAndSlices() {
        assertEquals(1, Pager.clamp(5, 29, 28));
        assertEquals(0, Pager.clamp(-1, 29, 28));
        assertEquals(28, Pager.from(1, 29, 28));
        assertEquals(29, Pager.to(1, 29, 28));
        assertEquals(0, Pager.from(0, 0, 28));
        assertEquals(0, Pager.to(0, 0, 28));
    }

    @Test
    void readsSlotRanges() {
        assertEquals(List.of(10, 11, 12, 20), SlotRanges.parse(List.of("10-12", 20, "x", "99"), 54));
        assertEquals(List.of(3, 4, 5), SlotRanges.parse(List.of("5-3", 4), 54));
    }
}
