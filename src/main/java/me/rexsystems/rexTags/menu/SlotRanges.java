package me.rexsystems.rexTags.menu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Reads slot lists such as {@code ["10-16", "19-25", 31]} from the config. */
public final class SlotRanges {

    private SlotRanges() {
    }

    public static List<Integer> parse(List<?> entries, int size) {
        Set<Integer> slots = new LinkedHashSet<>();
        if (entries != null) {
            for (Object entry : entries) {
                if (entry == null) {
                    continue;
                }
                String text = entry.toString().trim();
                int dash = text.indexOf('-', 1);
                try {
                    if (dash > 0) {
                        int start = Integer.parseInt(text.substring(0, dash).trim());
                        int end = Integer.parseInt(text.substring(dash + 1).trim());
                        if (start > end) {
                            int swap = start;
                            start = end;
                            end = swap;
                        }
                        for (int slot = start; slot <= end; slot++) {
                            add(slots, slot, size);
                        }
                    } else {
                        add(slots, Integer.parseInt(text), size);
                    }
                } catch (NumberFormatException ignored) {
                    // Skip entries that are not numbers.
                }
            }
        }
        return new ArrayList<>(slots);
    }

    private static void add(Set<Integer> slots, int slot, int size) {
        if (slot >= 0 && slot < size) {
            slots.add(slot);
        }
    }
}
