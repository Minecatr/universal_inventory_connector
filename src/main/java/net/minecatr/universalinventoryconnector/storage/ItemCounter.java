package net.minecatr.universalinventoryconnector.storage;

import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;

/**
 * Item totals. Entries that reach zero are removed immediately, so iteration only ever sees items that exist.
 * Insertion ordered, which keeps the virtual slot layout of the handler reasonably stable.
 */
public final class ItemCounter {
    private final Object2LongLinkedOpenHashMap<ItemKey> map = new Object2LongLinkedOpenHashMap<>();

    public long get(ItemKey key) {
        return map.getLong(key);
    }

    /** Adds {@code amount} (negative values subtract). Entries that reach zero are removed. */
    public void add(ItemKey key, long amount) {
        if (amount == 0) {
            return;
        }
        long total = map.getLong(key) + amount;
        if (total > 0) {
            map.put(key, total);
        } else {
            map.removeLong(key);
        }
    }

    public void remove(ItemKey key, long amount) {
        long left = map.getLong(key) - amount;
        if (left > 0) {
            map.put(key, left);
        } else {
            map.removeLong(key);
        }
    }

    public int size() {
        return map.size();
    }

    public void clear() {
        map.clear();
    }

    public Iterable<Object2LongMap.Entry<ItemKey>> entries() {
        return map.object2LongEntrySet();
    }
}