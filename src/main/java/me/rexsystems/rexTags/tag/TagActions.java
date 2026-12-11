package me.rexsystems.rexTags.tag;

import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.config.Settings;
import me.rexsystems.rexTags.hook.VaultHook;
import me.rexsystems.rexTags.util.Messages;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.util.Map;

/** The player-facing steps shared by the menu and the commands, with their messages. */
public final class TagActions {

    private final RexTags plugin;

    public TagActions(RexTags plugin) {
        this.plugin = plugin;
    }

    private TagManager tags() {
        return plugin.tags();
    }

    /** Returns true when the active tag changed. */
    public boolean select(Player player, Tag tag) {
        Settings settings = plugin.settings();
        Map<String, String> values = Map.of("tag", tag.display());
        Tag active = tags().activeTag(player.getUniqueId());
        if (active != null && active.id().equals(tag.id())) {
            Messages.send(player, settings, "already-selected", values, null);
            return false;
        }
        if (!tags().unlocked(player, tag)) {
            if (tag.forSale() && VaultHook.available() && player.hasPermission("rextags.buy")) {
                Messages.send(player, settings, "tag-buyable", Map.of("tag", tag.display(),
                        "price", VaultHook.format(tag.price()), "id", tag.id()), null);
            } else {
                Messages.send(player, settings, "tag-locked", values, null);
            }
            return false;
        }
        tags().setActive(player, tag);
        Messages.send(player, settings, "selected", values, null);
        return true;
    }

    public boolean clear(Player player) {
        if (tags().activeTag(player.getUniqueId()) == null) {
            Messages.send(player, plugin.settings(), "already-none");
            return false;
        }
        tags().setActive(player, null);
        Messages.send(player, plugin.settings(), "cleared");
        return true;
    }

    /** Returns true when the tag was bought. */
    public boolean buy(Player player, Tag tag) {
        Settings settings = plugin.settings();
        Map<String, String> values = Map.of("tag", tag.display(), "price", VaultHook.format(tag.price()));
        if (!player.hasPermission("rextags.buy")) {
            Messages.send(player, settings, "no-permission");
            return false;
        }
        if (tags().unlocked(player, tag)) {
            Messages.send(player, settings, "buy-already-owned", values, null);
            return false;
        }
        if (!tag.forSale()) {
            Messages.send(player, settings, "buy-not-for-sale", values, null);
            return false;
        }
        if (!VaultHook.available()) {
            Messages.send(player, settings, "buy-no-economy");
            return false;
        }
        if (!VaultHook.has(player, tag.price())) {
            BigDecimal balance = VaultHook.balance(player);
            Messages.send(player, settings, "buy-not-enough", Map.of("tag", tag.display(),
                    "price", VaultHook.format(tag.price()), "balance", VaultHook.format(balance)), null);
            return false;
        }
        if (!VaultHook.withdraw(player, tag.price())) {
            Messages.send(player, settings, "buy-failed", values, null);
            return false;
        }
        tags().addOwned(player, tag);
        Messages.send(player, settings, "buy-success", values, null);
        plugin.getLogger().info(player.getName() + " bought the tag " + tag.id() + " for " + VaultHook.plain(tag.price()) + ".");
        if (settings.selectOnBuy()) {
            tags().setActive(player, tag);
            Messages.send(player, settings, "selected", Map.of("tag", tag.display()), null);
        }
        return true;
    }
}
