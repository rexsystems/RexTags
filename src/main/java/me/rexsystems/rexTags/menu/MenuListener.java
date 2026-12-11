package me.rexsystems.rexTags.menu;

import me.rexsystems.rexTags.RexTags;
import me.rexsystems.rexTags.tag.Tag;
import me.rexsystems.rexTags.tag.TagAccess;
import me.rexsystems.rexTags.util.Messages;
import me.rexsystems.rexTags.util.SchedulerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

import java.util.Map;

public final class MenuListener implements Listener {

    private final RexTags plugin;

    public MenuListener(RexTags plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof TagMenu menu)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player) || !player.equals(menu.viewer())) {
            return;
        }
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        int slot = event.getRawSlot();
        TagMenu.Button button = menu.buttonAt(slot);
        if (button != null) {
            switch (button) {
                case PREVIOUS -> later(player, () -> menu.turn(menu.page() - 1));
                case NEXT -> later(player, () -> menu.turn(menu.page() + 1));
                case CLEAR -> {
                    if (plugin.actions().clear(player)) {
                        menu.render();
                    }
                }
                case CLOSE -> later(player, player::closeInventory);
            }
            return;
        }
        Tag tag = menu.tagAt(slot);
        if (tag == null) {
            return;
        }
        TagAccess.State state = plugin.tags().state(player, tag);
        switch (state) {
            case SELECTED -> {
                // Clicking the active tag again does nothing.
            }
            case UNLOCKED -> {
                menu.pendingPurchase(null);
                if (plugin.actions().select(player, tag)) {
                    menu.render();
                }
            }
            case BUYABLE -> {
                if (plugin.settings().confirmPurchase() && !tag.id().equals(menu.pendingPurchase())) {
                    menu.pendingPurchase(tag.id());
                    menu.render();
                    return;
                }
                menu.pendingPurchase(null);
                plugin.actions().buy(player, tag);
                menu.render();
            }
            case LOCKED -> Messages.send(player, plugin.settings(), "tag-locked", Map.of("tag", tag.display()), null);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof TagMenu) {
            event.setCancelled(true);
        }
    }

    /** Opening or closing an inventory inside a click event is not safe, so wait one tick. */
    private void later(Player player, Runnable task) {
        SchedulerUtils.runForPlayer(plugin, player, task);
    }
}
