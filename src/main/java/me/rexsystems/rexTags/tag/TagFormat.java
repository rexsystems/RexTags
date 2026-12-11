package me.rexsystems.rexTags.tag;

/** Wraps a rendered tag in a format such as {@code "{tag} "}. No tag means an empty result, so no stray space. */
public final class TagFormat {

    private TagFormat() {
    }

    public static String wrap(String format, String tag) {
        if (tag == null || tag.isEmpty()) {
            return "";
        }
        if (format == null || format.isEmpty() || !format.contains("{tag}")) {
            return tag;
        }
        return format.replace("{tag}", tag);
    }

    /** Builds a TAB prefix or suffix from the player's original TAB value and the tag. */
    public static String compose(String format, String original, String tag) {
        String base = original == null ? "" : original;
        if (tag == null || tag.isEmpty()) {
            return base;
        }
        String pattern = format == null || format.isEmpty() ? "{original} {tag}" : format;
        return pattern.replace("{original}", base).replace("{tag}", tag);
    }
}
