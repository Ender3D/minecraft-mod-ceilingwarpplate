package com.ndrsbox.ceilingwarpplateblock;

import com.ndrsbox.ceilingwarpplateblock.data.CeilingPlateSavedData;
import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import com.ndrsbox.ceilingwarpplateblock.mixin.BlockEntityTypeAccessor;
import com.ndrsbox.ceilingwarpplateblock.network.PlatePayloads;
import java.util.HashSet;
import net.blay09.mods.waystones.block.entity.ModBlockEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class CeilingWarpPlateMod implements ModInitializer {

    public static final String MOD_ID = "ceilingwarpplateblock";
    public static final ResourceLocation CEILING_PLATE_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "ceiling_warp_plate");
    public static final ResourceLocation WALL_PLATE_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "wall_warp_plate");

    public static final Block CEILING_WARP_PLATE = new CeilingWarpPlateBlock(
            BlockBehaviour.Properties.of()
                    .strength(5.0f, 2000.0f)
                    .sound(SoundType.STONE)
                    .noOcclusion()
    );

    public static final Block WALL_WARP_PLATE = new WallWarpPlateBlock(
            BlockBehaviour.Properties.of()
                    .strength(5.0f, 2000.0f)
                    .sound(SoundType.STONE)
                    .noOcclusion()
    );

    public static final Item CEILING_WARP_PLATE_ITEM = new BlockItem(CEILING_WARP_PLATE, new Item.Properties());
    public static final Item WALL_WARP_PLATE_ITEM = new BlockItem(WALL_WARP_PLATE, new Item.Properties());

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.BLOCK, CEILING_PLATE_ID, CEILING_WARP_PLATE);
        Registry.register(BuiltInRegistries.ITEM, CEILING_PLATE_ID, CEILING_WARP_PLATE_ITEM);

        Registry.register(BuiltInRegistries.BLOCK, WALL_PLATE_ID, WALL_WARP_PLATE);
        Registry.register(BuiltInRegistries.ITEM, WALL_PLATE_ID, WALL_WARP_PLATE_ITEM);

        ServerLifecycleEvents.SERVER_STARTING.register(server -> registerValidWarpPlateBlock());

        // Networking payloads & server save handler
        PlatePayloads.registerPayloads();

        ServerPlayNetworking.registerGlobalReceiver(PlatePayloads.SavePlateConfigPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                ServerLevel level = player.serverLevel();
                BlockPos pos = payload.pos();
                var state = level.getBlockState(pos);
                if (pos.closerThan(player.blockPosition(), 10.0)
                        && (state.is(CEILING_WARP_PLATE) || state.is(WALL_WARP_PLATE))
                        && level.mayInteract(player, pos)) {
                    CeilingPlateSavedData.get(level).setConfig(pos, payload.config());
                }
            });
        });

        // Early-phase Sneak + Empty Hand right-click handler (runs before Balm/Waystones)
        ResourceLocation earlyPhase = ResourceLocation.fromNamespaceAndPath(MOD_ID, "early_interact");
        UseBlockCallback.EVENT.addPhaseOrdering(earlyPhase, Event.DEFAULT_PHASE);

        UseBlockCallback.EVENT.register(earlyPhase, (player, level, hand, hitResult) -> {
            BlockPos pos = hitResult.getBlockPos();
            var state = level.getBlockState(pos);
            if (hand == InteractionHand.MAIN_HAND
                    && player.isShiftKeyDown()
                    && player.getMainHandItem().isEmpty()
                    && (state.is(CEILING_WARP_PLATE) || state.is(WALL_WARP_PLATE))) {
                if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
                    PlateConfig fallback = state.is(WALL_WARP_PLATE)
                            ? WallWarpPlateBlock.getDefaultConfig(state.getValue(WallWarpPlateBlock.FACING))
                            : PlateConfig.DEFAULT;
                    PlateConfig config = CeilingPlateSavedData.get(serverLevel).getConfigOrDefault(pos, fallback);
                    ServerPlayNetworking.send(serverPlayer, new PlatePayloads.OpenPlateScreenPayload(pos, config));
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        // Creative Mode tabs
        ResourceKey<CreativeModeTab> waystonesTab = ResourceKey.create(
                Registries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath("waystones", "waystones")
        );

        ItemGroupEvents.modifyEntriesEvent(waystonesTab).register(entries -> {
            entries.accept(CEILING_WARP_PLATE_ITEM);
            entries.accept(WALL_WARP_PLATE_ITEM);
        });

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            entries.accept(CEILING_WARP_PLATE_ITEM);
            entries.accept(WALL_WARP_PLATE_ITEM);
        });
    }

    public static void registerValidWarpPlateBlock() {
        if (ModBlockEntities.warpPlate != null) {
            BlockEntityTypeAccessor accessor = (BlockEntityTypeAccessor) ModBlockEntities.warpPlate.get();
            var blocks = new HashSet<>(accessor.getValidBlocks());
            blocks.add(CEILING_WARP_PLATE);
            blocks.add(WALL_WARP_PLATE);
            accessor.setValidBlocks(blocks);
        }
    }
}
