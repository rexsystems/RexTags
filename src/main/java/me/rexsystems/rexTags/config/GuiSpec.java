package me.rexsystems.rexTags.config;

import org.bukkit.Material;

import java.util.List;

public record GuiSpec(
        int size,
        String title,
        Material filler,
        List<Integer> tagSlots,
        Material defaultMaterial,
        Material lockedMaterial,
        String itemName,
        List<String> selectedLore,
        List<String> unlockedLore,
        List<String> buyableLore,
        List<String> confirmLore,
        List<String> lockedLore,
        Button previous,
        Button next,
        Button clear,
        Button close
) {

    /** A menu button. A slot of -1 hides it. */
    public record Button(int slot, Material material, String name, List<String> lore) {
    }
}
