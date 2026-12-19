<p align="center">
  <img src=".github/icon.png" alt="RexTags logo" width="128">
</p>

# RexTags

Chat tags for Paper, Purpur, and Folia. Players pick a tag in a menu or with `/tags`. Tags are unlocked with permissions or bought with Vault money, and they show in chat, TAB, and anything else that reads PlaceholderAPI.

<p>
  <img src="https://img.shields.io/badge/Minecraft-1.21%2B-62B47A?style=for-the-badge" alt="Minecraft 1.21+">
  <img src="https://img.shields.io/badge/Java-21-blue?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
</p>

## Features

- Tags written in MiniMessage, with gradients and hex colors. `&` codes work too
- Paged menu that shows selected, unlocked, buyable, and locked tags
- Unlock by permission (`rextags.tag.<id>`, or `rextags.tag.*` for all), mark a tag free, or sell it for Vault money
- Optional second click to confirm a purchase
- Hidden tags that only show once a player has them
- The active and bought tags are saved in the player's own data, so no database is needed
- PlaceholderAPI placeholders in four styles, so they fit any chat plugin
- TAB placeholders without PlaceholderAPI, and optional nametag and tab list suffixes through TAB's API
- Works next to RexGlows, so a player can have a glow and a tag at the same time
- Optional built-in chat tag for servers without a chat plugin
- Admin commands to give, take, and force tags

## Requirements

- Java 21
- Paper, Purpur, or Folia 1.21+
- Vault and an economy plugin, optional, for buying tags
- PlaceholderAPI, optional
- TAB 6, optional

## Install

1. Put the jar in `plugins/`
2. Restart
3. Edit the tags in `plugins/RexTags/config.yml`
4. Run `/tags reload`

## Showing the tag

### Chat

Put `%rextags_tag%` in your chat plugin's format, for example in EssentialsX Chat:

```yaml
format: '%rextags_tag%{DISPLAYNAME}&7: {MESSAGE}'
```

`placeholder.format` adds a space after the tag only when the player has one. Set `placeholder.style` to what your chat plugin reads: `legacy` (`&` codes, the default), `section` (`§` codes), `minimessage`, or `plain`.

No chat plugin? Set `chat.enabled: true` and RexTags puts the tag in front of chat messages itself. Leave it off when a chat plugin already shows the tag, or the tag shows twice.

### TAB

RexTags registers `%rextags_tag%`, `%rextags_display%`, and `%rextags_id%` straight in TAB, so they work in TAB's `groups.yml` without PlaceholderAPI:

```yaml
_DEFAULT_:
  tabprefix: '%rextags_tag%'
  tagprefix: '%rextags_tag%'
```

Or let RexTags place the tag after the name with TAB's API: turn on `tab.nametag-suffix` and `tab.tablist-suffix` in `config.yml`.

### With RexGlows

The glow color is the color of the player's scoreboard team, and TAB takes that color from the last color in the nametag prefix. RexGlows adds the glow color code at the very end of the prefix. RexTags never writes the prefix itself:

- With `%rextags_tag%` inside `tagprefix` in `groups.yml`, RexGlows keeps the configured prefix, tag included, and adds its color code after it. The glow keeps its color.
- With `tab.nametag-suffix` on, the tag goes in the suffix, which RexGlows never touches.

Both plugins put their part back when TAB reloads. Without RexGlows, a colored tag in `tagprefix` also colors the player's name; `placeholder.reset-after: true` ends the tag with a reset code so it does not.

## Commands

| Command | Permission |
|---|---|
| `/tags` | `rextags.use` |
| `/tags <tag>` or `/tags set <tag>` | `rextags.use` |
| `/tags off` | `rextags.use` |
| `/tags list` | `rextags.use` |
| `/tags buy <tag>` | `rextags.use` and `rextags.buy` |
| `/tags give <player> <tag>` | `rextags.admin` |
| `/tags take <player> <tag>` | `rextags.admin` |
| `/tags force <player> <tag\|off>` | `rextags.admin` |
| `/tags reload` | `rextags.reload` |

Aliases: `/tag`, `/rextags`

`give` unlocks a tag as if the player bought it, and `take` removes a given or bought tag. Tags from permissions are managed in your permission plugin. `force` sets the active tag even when the player has not unlocked it; with `settings.recheck-on-join: true` it is dropped on their next join if they still do not have it.

## Permissions

| Permission | Default |
|---|---|
| `rextags.use` | everyone |
| `rextags.buy` | everyone |
| `rextags.tag.<id>` | op |
| `rextags.tag.*` | op |
| `rextags.admin` | op |
| `rextags.reload` | op |
| `rextags.*` | op |

A tag can use its own permission with `permission:` in `config.yml`.

## Placeholders

| Placeholder | Value |
|---|---|
| `%rextags_tag%` | Active tag in `placeholder.format` and `placeholder.style`, empty when none |
| `%rextags_tag_legacy%` | Same, with `&` codes |
| `%rextags_tag_section%` | Same, with `§` codes |
| `%rextags_tag_minimessage%` | Same, in MiniMessage |
| `%rextags_tag_plain%` | Same, without colors |
| `%rextags_display%` | The tag alone, without `placeholder.format` |
| `%rextags_id%` | Id of the active tag |
| `%rextags_has_tag%` | `true` or `false` |
| `%rextags_unlocked%` | Number of tags the player has |
| `%rextags_total%` | Number of tags on the server |

`%rextags_tag%`, `%rextags_display%`, and `%rextags_id%` also work inside TAB without PlaceholderAPI.

## License

Licensed under the [GNU Affero General Public License v3.0](LICENSE).
