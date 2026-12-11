package me.rexsystems.rexTags.menu;

import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.config.GuiSpec;
import me.rexsystems.rexTags.config.Settings;
import me.rexsystems.rexTags.hook.VaultHook;
import me.rexsystems.rexTags.tag.Tag;
import me.rexsystems.rexTags.tag.TagAccess;
import me.rexsystems.rexTags.util.TextParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The paged tag menu. Each slot knows what it does. */
public final class TagMenu implements InventoryHolder {

    public enum Button { PREVIOUS, NEXT, CLEAR, CLOSE }

    private final RexTags plugin;
    private final Player viewer;
    private final Map<Integer, Tag> tagSlots = new HashMap<>();
    private final Map<Integer, Button> buttons = new HashMap<>();
    private Inventory inventory;
    private int page;
    /** Tag whose purchase waits for a second click, or null. */
    private String pendingPurchase;

    public TagMenu(RexTags plugin, Player viewer, int page) {
        this.plugin = plugin;
        this.viewer = viewer;
        this.page = page;
        build();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public Player viewer() {
        return viewer;
    }

    public int page() {
        return page;
    }

    public void open() {
        viewer.openInventory(inventory);
    }

    public Tag tagAt(int slot) {
        return tagSlots.get(slot);
    }

    public Button buttonAt(int slot) {
        return buttons.get(slot);
    }

    public String pendingPurchase() {
        return pendingPurchase;
    }

    public void pendingPurchase(String id) {
        this.pendingPurchase = id;
    }

    /** Opens a fresh inventory on another page, since the title shows the page number. */
    public void turn(int newPage) {
        this.page = newPage;
        this.pendingPurchase = null;
        build();
        open();
    }

    private void build() {
        GuiSpec gui = plugin.settings().gui();
        List<Tag> visible = plugin.tags().visible(viewer);
        int perPage = gui.tagSlots().size();
        this.page = Pager.clamp(page, visible.size(), perPage);
        String title = gui.title()
                .replace("{page}", String.valueOf(page + 1))
                .replace("{pages}", String.valueOf(Pager.pages(visible.size(), perPage)));
        this.inventory = Bukkit.createInventory(this, gui.size(), TextParser.parse(title));
        render();
    }

    public void render() {
        Settings settings = plugin.settings();
        GuiSpec gui = settings.gui();
        inventory.clear();
        tagSlots.clear();
        buttons.clear();
        if (gui.filler() != null && !gui.filler().isAir()) {
            ItemStack filler = item(gui.filler(), " ", List.of(), false);
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                inventory.setItem(slot, filler);
            }
        }
        for (int slot : gui.tagSlots()) {
            inventory.setItem(slot, null);
        }

        List<Tag> visible = plugin.tags().visible(viewer);
        int perPage = gui.tagSlots().size();
        int from = Pager.from(page, visible.size(), perPage);
        int to = Pager.to(page, visible.size(), perPage);
        for (int index = from; index < to; index++) {
            Tag tag = visible.get(index);
            int slot = gui.tagSlots().get(index - from);
            inventory.setItem(slot, tagItem(tag));
            tagSlots.put(slot, tag);
        }

        int pages = Pager.pages(visible.size(), perPage);
        if (page > 0) {
            button(gui.previous(), Button.PREVIOUS);
        }
        if (page < pages - 1) {
            button(gui.next(), Button.NEXT);
        }
        if (plugin.tags().activeTag(viewer.getUniqueId()) != null) {
            button(gui.clear(), Button.CLEAR);
        }
        button(gui.close(), Button.CLOSE);
    }

    private void button(GuiSpec.Button spec, Button action) {
        if (spec.slot() < 0) {
            return;
        }
        inventory.setItem(spec.slot(), item(spec.material(), spec.name(), spec.lore(), false));
        buttons.put(spec.slot(), action);
    }

    private ItemStack tagItem(Tag tag) {
        GuiSpec gui = plugin.settings().gui();
        TagAccess.State state = plugin.tags().state(viewer, tag);
        List<String> template = switch (state) {
            case SELECTED -> gui.selectedLore();
            case UNLOCKED -> gui.unlockedLore();
            case BUYABLE -> tag.id().equals(pendingPurchase) ? gui.confirmLore() : gui.buyableLore();
            case LOCKED -> gui.lockedLore();
        };
        String price = VaultHook.format(tag.price());
        List<String> lore = new ArrayList<>();
        for (String line : template) {
            if (line.trim().equals("{description}")) {
                lore.addAll(tag.description());
                continue;
            }
            lore.add(fill(line, tag, price));
        }
        Material material = tag.material() != null ? tag.material() : gui.defaultMaterial();
        if ((state == TagAccess.State.LOCKED || state == TagAccess.State.BUYABLE) && gui.lockedMaterial() != null) {
            material = gui.lockedMaterial();
        }
        return item(material, fill(gui.itemName(), tag, price), lore, state == TagAccess.State.SELECTED);
    }

    private static String fill(String line, Tag tag, String price) {
        return line.replace("{tag}", tag.display())
                .replace("{id}", tag.id())
                .replace("{price}", TextParser.escapeValue(price));
    }

    private static ItemStack item(Material material, String name, List<String> lore, boolean shine) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return stack;
        }
        meta.displayName(noItalic(TextParser.parse(name)));
        if (!lore.isEmpty()) {
            List<Component> lines = new ArrayList<>(lore.size());
            for (String line : lore) {
                lines.add(noItalic(TextParser.parse(line)));
            }
            meta.lore(lines);
        }
        if (shine) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        }
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        stack.setItemMeta(meta);
        return stack;
    }

    private static Component noItalic(Component component) {
        return component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
}
