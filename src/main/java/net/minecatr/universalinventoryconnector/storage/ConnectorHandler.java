package net.minecatr.universalinventoryconnector.storage;

import java.util.ArrayList;
import java.util.List;

import it.unimi.dsi.fastutil.objects.Object2LongMap;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The single {@link IItemHandler} a connector exposes on all its sides. Anything that can attach to a chest (Refined
 * Storage's External Storage, AE2's Storage Bus, Tom's, hoppers, pipes...) sees every connected inventory as one
 * compact inventory.
 * <p>
 * Slot layout: one virtual slot per stack-sized chunk of each item type (a type with 150 items and max stack 64 is
 * three slots: 64, 64, 22), followed by one always-empty slot. No slot ever holds more than the item's max stack
 * size, so consumers that assume the vanilla contract work correctly.
 * <p>
 * The layout (which slot belongs to which item type) is only rebuilt in {@link #getSlots()}. Between two getSlots()
 * calls slot indices stay bound to the same item, so a "read slot i, then extract from slot i" sequence can never hit
 * a different item just because an earlier extract in the same operation emptied a stack. Counts are always live.
 */
public final class ConnectorHandler implements IItemHandler {
    /** Safety valve for absurd storage sizes (a million cobblestone is ~15.6k slots). */
    private static final int MAX_VIRTUAL_SLOTS = 1 << 17;

    private record Slot(ItemKey key, int chunk) {
    }

    private final InventorySet inventories;
    private List<Slot> layout = List.of();
    private long layoutVersion = -1;

    public ConnectorHandler(InventorySet inventories) {
        this.inventories = inventories;
    }

    // ------------------------------------------------------------------ layout

    private void rebuildLayoutIfNeeded() {
        inventories.flush();
        if (layoutVersion == inventories.version()) {
            return;
        }
        layoutVersion = inventories.version();
        var next = new ArrayList<Slot>(Math.min(inventories.totals().size() + 1, 4096));
        outer:
        for (Object2LongMap.Entry<ItemKey> e : inventories.totals().entries()) {
            long count = e.getLongValue();
            int max = e.getKey().maxStackSize();
            long chunks = (count + max - 1) / max;
            for (int c = 0; c < chunks; c++) {
                if (next.size() >= MAX_VIRTUAL_SLOTS) {
                    break outer;
                }
                next.add(new Slot(e.getKey(), c));
            }
        }
        layout = next;
    }

    /** What the virtual slot holds right now (live counts, frozen layout). */
    private ItemStack contents(int slot) {
        if (slot < 0 || slot >= layout.size()) {
            return ItemStack.EMPTY;
        }
        var s = layout.get(slot);
        long total = inventories.totals().get(s.key());
        long max = s.key().maxStackSize();
        long inChunk = Math.min(max, total - (long) s.chunk() * max);
        return inChunk <= 0 ? ItemStack.EMPTY : s.key().toStack((int) inChunk);
    }

    // ------------------------------------------------------------- IItemHandler

    @Override
    public int getSlots() {
        rebuildLayoutIfNeeded();
        return layout.size() + 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        inventories.flush();
        return contents(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        // The slot is ignored on purpose: the items go wherever there is room in the connected inventories.
        inventories.flush();
        var key = ItemKey.of(stack);
        int want = stack.getCount();
        int inserted = 0;
        var list = inventories.list();
        // Top up existing stacks first, then fill empty slots, so items don't get scattered.
        for (var inv : list) {
            if (inserted >= want) {
                break;
            }
            inserted += inv.insert(key, want - inserted, simulate, false);
        }
        for (var inv : list) {
            if (inserted >= want) {
                break;
            }
            inserted += inv.insert(key, want - inserted, simulate, true);
        }
        if (!simulate) {
            inventories.markContentChecked();
        }
        return inserted >= want ? ItemStack.EMPTY : stack.copyWithCount(want - inserted);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        inventories.flush();
        var present = contents(slot);
        if (present.isEmpty()) {
            return ItemStack.EMPTY;
        }
        var key = layout.get(slot).key();
        int want = Math.min(amount, present.getCount());
        int extracted = 0;
        for (var inv : inventories.list()) {
            if (extracted >= want) {
                break;
            }
            extracted += inv.extract(key, want - extracted, simulate);
        }
        if (!simulate) {
            inventories.markContentChecked();
        }
        return extracted <= 0 ? ItemStack.EMPTY : key.toStack(Math.min(extracted, want));
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot >= 0 && slot < layout.size() ? layout.get(slot).key().maxStackSize() : 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return !stack.isEmpty();
    }
}
