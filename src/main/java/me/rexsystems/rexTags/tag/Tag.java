package me.rexsystems.rexTags.tag;

import org.bukkit.Material;

import java.math.BigDecimal;
import java.util.List;

/**
 * One tag from config.yml.
 *
 * @param id          lowercase id used in commands and in saved data
 * @param display     MiniMessage text shown in chat, TAB and the menu
 * @param description MiniMessage lines shown in the menu
 * @param permission  permission that unlocks the tag
 * @param price       Vault price, zero or less means it cannot be bought
 * @param free        unlocked for everyone
 * @param material    menu item, null for the menu's default item
 * @param hidden      hidden from the menu and /tags list while locked
 */
public record Tag(
        String id,
        String display,
        List<String> description,
        String permission,
        BigDecimal price,
        boolean free,
        Material material,
        boolean hidden
) {

    public boolean forSale() {
        return price != null && price.signum() > 0;
    }
}
