package net.minecatr.universalinventoryconnector.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.minecatr.universalinventoryconnector.UniversalInventoryConnector;
import net.minecatr.universalinventoryconnector.storage.ConnectorHandler;
import net.minecatr.universalinventoryconnector.storage.InventorySet;

/**
 * Finds the inventories around it (the way Tom's Storage' inventory connector does) and exposes them as one item
 * handler capability. Storage mods attach to that like to any chest. It does not tick and needs no power.
 */
public class InventoryConnectorBlockEntity extends BlockEntity {
    private final InventorySet inventories = new InventorySet(this);
    private final ConnectorHandler handler = new ConnectorHandler(inventories);

    public InventoryConnectorBlockEntity(BlockPos pos, BlockState state) {
        super(UniversalInventoryConnector.INVENTORY_CONNECTOR_BE.get(), pos, state);
    }

    public InventorySet getInventories() {
        return inventories;
    }

    public ConnectorHandler getHandler() {
        return handler;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            inventories.markTopologyDirty();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        inventories.dispose();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        inventories.dispose();
    }
}
