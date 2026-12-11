package me.rexsystems.rexTags.tag;

import me.rexsystems.rexTags.RexTags;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/**
 * Saves the active tag and the bought tags in the player's own data file,
 * like RexGlows does, so nothing needs a database. Call from the player's own thread.
 */
public final class TagStore {

    private final NamespacedKey activeKey;
    private final NamespacedKey ownedKey;

    public TagStore(RexTags plugin) {
        this.activeKey = new NamespacedKey(plugin, "active");
        this.ownedKey = new NamespacedKey(plugin, "owned");
    }

    public PlayerTags load(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        String active = TagId.normalize(data.get(activeKey, PersistentDataType.STRING));
        String owned = data.get(ownedKey, PersistentDataType.STRING);
        return new PlayerTags(TagId.valid(active) ? active : null, OwnedCodec.decode(owned));
    }

    public void save(Player player, PlayerTags tags) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (tags.active() == null) {
            data.remove(activeKey);
        } else {
            data.set(activeKey, PersistentDataType.STRING, tags.active());
        }
        String owned = OwnedCodec.encode(tags.owned());
        if (owned.isEmpty()) {
            data.remove(ownedKey);
        } else {
            data.set(ownedKey, PersistentDataType.STRING, owned);
        }
    }
}
