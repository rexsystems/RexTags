package me.rexsystems.rexTags.config;

import me.rexsystems.rexTags.tag.OutputStyle;
import me.rexsystems.rexTags.tag.Tag;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public record Settings(
        boolean recheckOnJoin,
        boolean selectOnBuy,
        boolean confirmPurchase,
        String placeholderFormat,
        OutputStyle placeholderStyle,
        boolean resetAfterTag,
        boolean chatEnabled,
        String chatFormat,
        TabSettings tab,
        GuiSpec gui,
        Map<String, Tag> tags,
        Map<String, String> messages,
        List<String> help,
        List<String> adminHelp
) {

    public Tag tag(String id) {
        return id == null ? null : tags.get(id);
    }

    public Collection<Tag> tagList() {
        return tags.values();
    }

    public String message(String key) {
        String raw = messages.getOrDefault(key, "");
        return raw.replace("<prefix>", messages.getOrDefault("prefix", ""));
    }
}
