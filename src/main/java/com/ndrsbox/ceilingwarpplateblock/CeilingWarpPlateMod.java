package com.ndrsbox.ceilingwarpplateblock;

import net.blay09.mods.waystones.block.entity.ModBlockEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(CeilingWarpPlateMod.MOD_ID)
public class CeilingWarpPlateMod {

    public static final String MOD_ID = "ceilingwarpplateblock";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredBlock<CeilingWarpPlateBlock> CEILING_WARP_PLATE = BLOCKS.registerBlock(
            "ceiling_warp_plate",
            props -> new CeilingWarpPlateBlock(
                    props.strength(5.0f, 2000.0f)
                            .sound(SoundType.STONE)
                            .noOcclusion()
            )
    );

    public static final DeferredItem<BlockItem> CEILING_WARP_PLATE_ITEM = ITEMS.registerSimpleBlockItem(
            "ceiling_warp_plate",
            CEILING_WARP_PLATE
    );

    public CeilingWarpPlateMod(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);

        modEventBus.addListener(this::onAddBlockEntityBlocks);
        modEventBus.addListener(this::onBuildCreativeTabs);
    }

    private void onAddBlockEntityBlocks(BlockEntityTypeAddBlocksEvent event) {
        if (ModBlockEntities.warpPlate != null) {
            event.modify(ModBlockEntities.warpPlate.get(), CEILING_WARP_PLATE.get());
        }
    }

    private void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        ResourceKey<CreativeModeTab> waystonesTab = ResourceKey.create(
                Registries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath("waystones", "waystones")
        );

        if (event.getTabKey().equals(waystonesTab) || event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(CEILING_WARP_PLATE_ITEM.get());
        }
    }
}
