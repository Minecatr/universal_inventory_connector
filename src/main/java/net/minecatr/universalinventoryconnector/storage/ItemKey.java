package net.minecatr.universalinventoryconnector.storage;

import net.minecraft.world.item.ItemStack;

/**
 * An item type: item + data components, without a count. Replaces AE2's {@code AEItemKey} so the connector has no
 * dependency on any storage mod.
 */
public final class ItemKey {
    private final ItemStack prototype;
    private final int hash;

    private ItemKey(ItemStack prototype) {
        this.prototype = prototype;
        this.hash = ItemStack.hashItemAndComponents(prototype);
    }

    public static ItemKey of(ItemStack stack) {
        return new ItemKey(stack.copyWithCount(1));
    }

    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && ItemStack.isSameItemSameComponents(prototype, stack);
    }

    public ItemStack toStack(int count) {
        return prototype.copyWithCount(count);
    }

    public int maxStackSize() {
        return Math.max(1, prototype.getMaxStackSize());
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof ItemKey other && hash == other.hash
                && ItemStack.isSameItemSameComponents(prototype, other.prototype));
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
