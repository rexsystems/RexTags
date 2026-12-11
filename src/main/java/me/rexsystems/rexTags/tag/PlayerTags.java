package me.rexsystems.rexTags.tag;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** One player's active tag and bought tags. Changes are copy-on-write, so other threads always see a full value. */
public final class PlayerTags {

    private volatile String active;
    private volatile Set<String> owned;

    public PlayerTags(String active, Set<String> owned) {
        this.active = active;
        this.owned = Collections.unmodifiableSet(new LinkedHashSet<>(owned));
    }

    public String active() {
        return active;
    }

    public void active(String id) {
        this.active = id;
    }

    public Set<String> owned() {
        return owned;
    }

    public boolean owns(String id) {
        return owned.contains(id);
    }

    public boolean addOwned(String id) {
        if (owned.contains(id)) {
            return false;
        }
        Set<String> copy = new LinkedHashSet<>(owned);
        copy.add(id);
        this.owned = Collections.unmodifiableSet(copy);
        return true;
    }

    public boolean removeOwned(String id) {
        if (!owned.contains(id)) {
            return false;
        }
        Set<String> copy = new LinkedHashSet<>(owned);
        copy.remove(id);
        this.owned = Collections.unmodifiableSet(copy);
        return true;
    }
}
