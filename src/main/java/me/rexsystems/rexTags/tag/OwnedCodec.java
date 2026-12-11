package me.rexsystems.rexTags.tag;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** Turns the set of bought tags into one string for the player's data, and back. */
public final class OwnedCodec {

    private OwnedCodec() {
    }

    public static String encode(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (String raw : ids) {
            String id = TagId.normalize(raw);
            if (!TagId.valid(id)) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append(',');
            }
            out.append(id);
        }
        return out.toString();
    }

    public static Set<String> decode(String raw) {
        Set<String> ids = new LinkedHashSet<>();
        if (raw == null || raw.isBlank()) {
            return ids;
        }
        for (String part : raw.split(",")) {
            String id = TagId.normalize(part);
            if (TagId.valid(id)) {
                ids.add(id);
            }
        }
        return ids;
    }
}
