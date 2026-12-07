package net.minecatr.universalinventoryconnector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecatr.universalinventoryconnector.block.InventoryConnectorBlock;
import net.minecatr.universalinventoryconnector.block.InventoryConnectorBlockEntity;
import net.minecatr.universalinventoryconnector.storage.ConnectorIndex;

@Mod(UniversalInventoryConnector.MOD_ID)
public class UniversalInventoryConnector {
    public static final String MOD_ID = "universal_inventory_connector";
    public static final Logger LOGGER = LoggerFactory.getLogger("Universal Inventory Connector");

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister
            .create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);

    public static final DeferredBlock<InventoryConnectorBlock> INVENTORY_CONNECTOR = BLOCKS.register(
            "inventory_connector",
            () -> new InventoryConnectorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .sound(SoundType.METAL)
                    .strength(2.2f, 11f)
                    .requiresCorrectToolForDrops()));

    public static final DeferredItem<BlockItem> INVENTORY_CONNECTOR_ITEM = 
            ITEMS.registerSimpleBlockItem(INVENTORY_CONNECTOR, new Item.Properties());
    
    public static final DeferredBlock<Block> INVENTORY_TRIM = BLOCKS.registerSimpleBlock(
        "inventory_trim",
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .sound(SoundType.METAL)
                .strength(1.5f, 6f)
                .requiresCorrectToolForDrops());

    public static final DeferredItem<BlockItem> INVENTORY_TRIM_ITEM =
            ITEMS.registerSimpleBlockItem(INVENTORY_TRIM, new Item.Properties());

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InventoryConnectorBlockEntity>> INVENTORY_CONNECTOR_BE = BLOCK_ENTITIES
            .register("inventory_connector", () -> BlockEntityType.Builder
                    .of(InventoryConnectorBlockEntity::new, INVENTORY_CONNECTOR.get())
                    .build(null));

    public UniversalInventoryConnector(IEventBus modBus, ModContainer container) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);

        modBus.addListener(UniversalInventoryConnector::registerCapabilities);
        modBus.addListener(UniversalInventoryConnector::onConfigChanged);
        modBus.addListener(UniversalInventoryConnector::addCreative);
        ConnectorIndex.registerEvents(NeoForge.EVENT_BUS);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /** Server config loaded, or the file was edited and saved (NeoForge watches it). */
    private static void onConfigChanged(ModConfigEvent event) {
        if (event.getConfig().getSpec() == Config.SPEC && !(event instanceof ModConfigEvent.Unloading)) {
            Config.reloadBlacklist();
            ConnectorIndex.rescanAll();
        }
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Same handler on every side (and for null-side queries): this is what storage mods attach to.
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INVENTORY_CONNECTOR_BE.get(),
                (be, side) -> be.getHandler());
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(INVENTORY_CONNECTOR_ITEM);
            event.accept(INVENTORY_TRIM_ITEM);
        }
    }
}
