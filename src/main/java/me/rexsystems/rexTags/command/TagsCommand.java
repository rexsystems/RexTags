package me.rexsystems.rexTags.command;

import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.config.Settings;
import me.rexsystems.rexTags.menu.TagMenu;
import me.rexsystems.rexTags.tag.Tag;
import me.rexsystems.rexTags.tag.TagAccess;
import me.rexsystems.rexTags.tag.TagId;
import me.rexsystems.rexTags.util.Messages;
import me.rexsystems.rexTags.util.SchedulerUtils;
import me.rexsystems.rexTags.util.TextParser;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class TagsCommand implements TabExecutor {

    private static final List<String> PLAYER_SUBCOMMANDS = List.of("help", "set", "off", "buy", "list");
    private static final List<String> ADMIN_SUBCOMMANDS = List.of("give", "take", "force");

    private final RexTags plugin;

    public TagsCommand(RexTags plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Settings settings = plugin.settings();
        if (args.length == 0) {
            Player player = self(sender);
            if (player != null) {
                SchedulerUtils.runForPlayer(plugin, player, () -> new TagMenu(plugin, player, 0).open());
            }
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help" -> help(sender);
            case "reload" -> {
                if (!sender.hasPermission("rextags.reload")) {
                    Messages.send(sender, settings, "no-permission");
                    return true;
                }
                plugin.reloadPlugin();
                Messages.send(sender, plugin.settings(), "reload",
                        Map.of("count", String.valueOf(plugin.settings().tags().size())), null);
            }
            case "list" -> list(sender);
            case "off", "clear", "none", "remove" -> {
                Player player = self(sender);
                if (player != null) {
                    plugin.actions().clear(player);
                }
            }
            case "set", "select", "use" -> {
                Player player = self(sender);
                if (player == null) {
                    return true;
                }
                if (args.length < 2) {
                    Messages.send(sender, settings, "set-usage");
                    return true;
                }
                Tag tag = tag(sender, args[1]);
                if (tag != null) {
                    plugin.actions().select(player, tag);
                }
            }
            case "buy" -> {
                Player player = self(sender);
                if (player == null) {
                    return true;
                }
                if (args.length < 2) {
                    Messages.send(sender, settings, "buy-usage");
                    return true;
                }
                Tag tag = tag(sender, args[1]);
                if (tag != null) {
                    plugin.actions().buy(player, tag);
                }
            }
            case "give" -> give(sender, args);
            case "take" -> take(sender, args);
            case "force" -> force(sender, args);
            default -> {
                // "/tags vip" is short for "/tags set vip".
                Player player = self(sender);
                if (player == null) {
                    return true;
                }
                Tag tag = tag(sender, args[0]);
                if (tag != null) {
                    plugin.actions().select(player, tag);
                }
            }
        }
        return true;
    }

    private Player self(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.send(sender, plugin.settings(), "players-only");
            return null;
        }
        if (!player.hasPermission("rextags.use")) {
            Messages.send(sender, plugin.settings(), "no-permission");
            return null;
        }
        return player;
    }

    private Tag tag(CommandSender sender, String input) {
        Tag tag = plugin.settings().tag(TagId.normalize(input));
        if (tag == null) {
            Messages.send(sender, plugin.settings(), "unknown-tag", null, Map.of("input", input));
        }
        return tag;
    }

    private Player admin(CommandSender sender, String[] args, String usageKey) {
        if (!sender.hasPermission("rextags.admin")) {
            Messages.send(sender, plugin.settings(), "no-permission");
            return null;
        }
        if (args.length < 3) {
            Messages.send(sender, plugin.settings(), usageKey);
            return null;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            Messages.send(sender, plugin.settings(), "player-not-found", null, Map.of("input", args[1]));
        }
        return target;
    }

    private void give(CommandSender sender, String[] args) {
        Player target = admin(sender, args, "give-usage");
        if (target == null) {
            return;
        }
        Tag tag = tag(sender, args[2]);
        if (tag == null) {
            return;
        }
        Settings settings = plugin.settings();
        Map<String, String> values = Map.of("tag", tag.display(), "player", TextParser.escapeValue(target.getName()));
        if (!plugin.tags().addOwned(target, tag)) {
            Messages.send(sender, settings, "give-already", values, null);
            return;
        }
        Messages.send(sender, settings, "give-done", values, null);
        if (target != sender) {
            Messages.send(target, settings, "give-received", values, null);
        }
    }

    private void take(CommandSender sender, String[] args) {
        Player target = admin(sender, args, "take-usage");
        if (target == null) {
            return;
        }
        Tag tag = tag(sender, args[2]);
        if (tag == null) {
            return;
        }
        Settings settings = plugin.settings();
        Map<String, String> values = Map.of("tag", tag.display(), "player", TextParser.escapeValue(target.getName()));
        if (!plugin.tags().removeOwned(target, tag)) {
            Messages.send(sender, settings, "take-missing", values, null);
            return;
        }
        Messages.send(sender, settings, "take-done", values, null);
    }

    private void force(CommandSender sender, String[] args) {
        Player target = admin(sender, args, "force-usage");
        if (target == null) {
            return;
        }
        Settings settings = plugin.settings();
        String player = TextParser.escapeValue(target.getName());
        String input = args[2].toLowerCase(Locale.ROOT);
        if (input.equals("off") || input.equals("none") || input.equals("clear")) {
            plugin.tags().setActive(target, null);
            Messages.send(sender, settings, "force-off", Map.of("player", player), null);
            if (target != sender) {
                Messages.send(target, settings, "forced-off");
            }
            return;
        }
        Tag tag = tag(sender, args[2]);
        if (tag == null) {
            return;
        }
        // An admin may give a tag the player has not unlocked; it stays until they change it or rejoin
        // without it (settings.recheck-on-join).
        plugin.tags().setActive(target, tag);
        Messages.send(sender, settings, "force-done", Map.of("tag", tag.display(), "player", player), null);
        if (target != sender) {
            Messages.send(target, settings, "forced", Map.of("tag", tag.display()), null);
        }
    }

    private void help(CommandSender sender) {
        Settings settings = plugin.settings();
        Messages.send(sender, settings, "help-header");
        for (String line : settings.help()) {
            sender.sendMessage(TextParser.parse(line.replace("<prefix>", settings.messages().getOrDefault("prefix", ""))));
        }
        if (sender.hasPermission("rextags.admin") || sender.hasPermission("rextags.reload")) {
            for (String line : settings.adminHelp()) {
                sender.sendMessage(TextParser.parse(line.replace("<prefix>", settings.messages().getOrDefault("prefix", ""))));
            }
        }
    }

    private void list(CommandSender sender) {
        Player player = self(sender);
        if (player == null) {
            return;
        }
        Settings settings = plugin.settings();
        List<String> names = new ArrayList<>();
        for (Tag tag : plugin.tags().unlockedTags(player)) {
            names.add(tag.display());
        }
        if (names.isEmpty()) {
            Messages.send(sender, settings, "list-none");
            return;
        }
        String separator = settings.messages().getOrDefault("list-separator", "<dark_gray>, ");
        Messages.send(sender, settings, "list", Map.of("tags", String.join(separator, names),
                "count", String.valueOf(names.size()), "total", String.valueOf(settings.tags().size())), null);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> options = new ArrayList<>();
        boolean admin = sender.hasPermission("rextags.admin");
        if (args.length == 1) {
            options.addAll(PLAYER_SUBCOMMANDS);
            if (admin) {
                options.addAll(ADMIN_SUBCOMMANDS);
            }
            if (sender.hasPermission("rextags.reload")) {
                options.add("reload");
            }
            if (sender instanceof Player player) {
                for (Tag tag : plugin.tags().unlockedTags(player)) {
                    options.add(tag.id());
                }
            }
        } else if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if ((sub.equals("set") || sub.equals("select") || sub.equals("use")) && sender instanceof Player player) {
                for (Tag tag : plugin.tags().unlockedTags(player)) {
                    options.add(tag.id());
                }
            } else if (sub.equals("buy") && sender instanceof Player player) {
                for (Tag tag : plugin.settings().tagList()) {
                    if (plugin.tags().state(player, tag) == TagAccess.State.BUYABLE) {
                        options.add(tag.id());
                    }
                }
            } else if (admin && ADMIN_SUBCOMMANDS.contains(sub)) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    options.add(online.getName());
                }
            }
        } else if (args.length == 3 && admin && ADMIN_SUBCOMMANDS.contains(args[0].toLowerCase(Locale.ROOT))) {
            for (Tag tag : plugin.settings().tagList()) {
                options.add(tag.id());
            }
            if (args[0].equalsIgnoreCase("force")) {
                options.add("off");
            }
        }
        String typed = args[args.length - 1].toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(typed) && !matches.contains(option)) {
                matches.add(option);
            }
        }
        return matches;
    }
}
