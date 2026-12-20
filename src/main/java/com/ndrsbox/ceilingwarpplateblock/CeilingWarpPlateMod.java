package com.ndrsbox.ceilingwarpplateblock;

import net.blay09.mods.waystones.block.entity.ModBlockEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.ndrsbox.ceilingwarpplateblock.mixin.BlockEntityTypeAccessor;
import java.util.HashSet;



public class CeilingWarpPlateMod implements ModInitializer {

    public static final String MOD_ID = "ceilingwarpplateblock";
    public static final ResourceLocation PLATE_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "ceiling_warp_plate");

    public static final Block CEILING_WARP_PLATE = new CeilingWarpPlateBlock(
            BlockBehaviour.Properties.of()
                    .strength(5.0f, 2000.0f)
                    .sound(SoundType.STONE)
                    .noOcclusion()
    );

    public static final Item CEILING_WARP_PLATE_ITEM = new BlockItem(CEILING_WARP_PLATE, new Item.Properties());

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.BLOCK, PLATE_ID, CEILING_WARP_PLATE);
        Registry.register(BuiltInRegistries.ITEM, PLATE_ID, CEILING_WARP_PLATE_ITEM);

        ServerLifecycleEvents.SERVER_STARTING.register(server -> registerValidWarpPlateBlock());

        ResourceKey<CreativeModeTab> waystonesTab = ResourceKey.create(
                Registries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath("waystones", "waystones")
        );

        ItemGroupEvents.modifyEntriesEvent(waystonesTab).register(entries -> entries.accept(CEILING_WARP_PLATE_ITEM));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> entries.accept(CEILING_WARP_PLATE_ITEM));
    }

    public static void registerValidWarpPlateBlock() {
        if (ModBlockEntities.warpPlate != null) {
            BlockEntityTypeAccessor accessor = (BlockEntityTypeAccessor) ModBlockEntities.warpPlate.get();
            var blocks = new HashSet<>(accessor.getValidBlocks());
            blocks.add(CEILING_WARP_PLATE);
            accessor.setValidBlocks(blocks);
        }
    }
}