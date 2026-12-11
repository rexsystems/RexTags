package me.rexsystems.rexTags.config;

/**
 * TAB options.
 *
 * @param placeholders      register %rextags_...% straight into TAB
 * @param nametagSuffix     put the tag in the nametag suffix through TAB's API
 * @param nametagFormat     format for the nametag suffix, with {original} and {tag}
 * @param tablistSuffix     put the tag in the tab list suffix through TAB's API
 * @param tablistFormat     format for the tab list suffix, with {original} and {tag}
 */
public record TabSettings(
        boolean enabled,
        boolean placeholders,
        boolean nametagSuffix,
        String nametagFormat,
        boolean tablistSuffix,
        String tablistFormat
) {

    public boolean usesApi() {
        return nametagSuffix || tablistSuffix;
    }
}
