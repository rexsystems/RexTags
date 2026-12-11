package me.rexsystems.rexTags.tag;

import java.util.Locale;
import java.util.regex.Pattern;

/** Tag ids are lowercase letters, digits, {@code _} and {@code -}, so they are safe in permissions and saved data. */
public final class TagId {

    private static final Pattern VALID = Pattern.compile("[a-z0-9_-]{1,64}");

    private TagId() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean valid(String id) {
        return id != null && VALID.matcher(id).matches();
    }

    public static String defaultPermission(String id) {
        return "rextags.tag." + id;
    }
}
