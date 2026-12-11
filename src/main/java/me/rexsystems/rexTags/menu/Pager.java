package me.rexsystems.rexTags.menu;

/** Page math for the tag menu. Pages count from 0. */
public final class Pager {

    private Pager() {
    }

    public static int pages(int items, int perPage) {
        if (perPage <= 0 || items <= 0) {
            return 1;
        }
        return (items + perPage - 1) / perPage;
    }

    public static int clamp(int page, int items, int perPage) {
        int last = pages(items, perPage) - 1;
        return Math.max(0, Math.min(page, last));
    }

    public static int from(int page, int items, int perPage) {
        if (perPage <= 0) {
            return 0;
        }
        return Math.min(items, clamp(page, items, perPage) * perPage);
    }

    public static int to(int page, int items, int perPage) {
        if (perPage <= 0) {
            return 0;
        }
        return Math.min(items, from(page, items, perPage) + perPage);
    }
}
