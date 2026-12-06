package net.minecatr.universalinventoryconnector;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    /** Blocks the scan passes through without being inventories themselves. */
    public static final TagKey<Block> TRIMS = BlockTags.create(UniversalInventoryConnector.id("trims"));
    /** Blocks never treated as inventories (proxies, other connectors, storage network devices...). */
    public static final TagKey<Block> CONNECTOR_SKIP = BlockTags.create(UniversalInventoryConnector.id("connector_skip"));

    private ModTags() {
    }
}
