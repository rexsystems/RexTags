package me.rexsystems.rexTags.tag;

/** Decides how a tag looks to one player. Kept free of Bukkit so it can be tested. */
public final class TagAccess {

    public enum State {
        /** The player's active tag. */
        SELECTED,
        /** The player may select it. */
        UNLOCKED,
        /** Locked, but the player can buy it. */
        BUYABLE,
        /** Locked, and there is no way to get it from the menu. */
        LOCKED
    }

    private TagAccess() {
    }

    public static boolean unlocked(Tag tag, boolean hasPermission, boolean owned) {
        return tag.free() || hasPermission || owned;
    }

    public static State state(Tag tag, boolean selected, boolean hasPermission, boolean owned, boolean economyReady) {
        if (selected) {
            return State.SELECTED;
        }
        if (unlocked(tag, hasPermission, owned)) {
            return State.UNLOCKED;
        }
        if (tag.forSale() && economyReady) {
            return State.BUYABLE;
        }
        return State.LOCKED;
    }

    /** Hidden tags only show once the player has them. */
    public static boolean visible(Tag tag, State state) {
        return !tag.hidden() || state == State.SELECTED || state == State.UNLOCKED;
    }
}
