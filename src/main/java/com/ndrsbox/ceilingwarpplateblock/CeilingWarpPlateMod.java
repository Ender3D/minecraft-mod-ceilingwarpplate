package com.ndrsbox.ceilingwarpplateblock;

import net.blay09.mods.waystones.block.entity.ModBlockEntities;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;



public class CeilingWarpPlateMod implements ModInitializer {

    public static final String MOD_ID = "ceilingwarpplateblock";
    public static final Identifier PLATE_ID = Identifier.fromNamespaceAndPath(MOD_ID, "ceiling_warp_plate");

    public static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, PLATE_ID);
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, PLATE_ID);

    public static final Block CEILING_WARP_PLATE = new CeilingWarpPlateBlock(
            BlockBehaviour.Properties.of()
                    .setId(BLOCK_KEY)
                    .strength(5.0f, 2000.0f)
                    .sound(SoundType.STONE)
                    .noOcclusion()
    );

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.BLOCK, BLOCK_KEY, CEILING_WARP_PLATE);
        Registry.register(
                BuiltInRegistries.ITEM,
                ITEM_KEY,
                new BlockItem(CEILING_WARP_PLATE, new Item.Properties().setId(ITEM_KEY).useBlockDescriptionPrefix())
        );

        // Server-side registration
        ServerLifecycleEvents.SERVER_STARTING.register(server -> registerValidWarpPlateBlock());

        ResourceKey<CreativeModeTab> waystonesTab = ResourceKey.create(
                Registries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath("waystones", "waystones")
        );

        CreativeModeTabEvents.modifyOutputEvent(waystonesTab).register(output -> {
            output.accept(CEILING_WARP_PLATE);
        });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {
            output.accept(CEILING_WARP_PLATE);
        });


    }

    public static void registerValidWarpPlateBlock() {
        if (ModBlockEntities.warpPlate != null) {
            ModBlockEntities.warpPlate.value().addValidBlock(CEILING_WARP_PLATE);
        }
    }

}
