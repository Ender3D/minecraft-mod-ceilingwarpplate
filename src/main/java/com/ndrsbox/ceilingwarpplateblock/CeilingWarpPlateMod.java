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
import com.ndrsbox.ceilingwarpplateblock.data.CeilingPlateSavedData;
import com.ndrsbox.ceilingwarpplateblock.network.PlatePayloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;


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

    public static final ResourceKey<Block> WALL_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "wall_warp_plate")
    );
    public static final ResourceKey<Item> WALL_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "wall_warp_plate")
    );

    public static final Block WALL_WARP_PLATE = new WallWarpPlateBlock(
            BlockBehaviour.Properties.of()
                    .setId(WALL_BLOCK_KEY)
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

        PlatePayloads.registerPayloads();

        ServerPlayNetworking.registerGlobalReceiver(PlatePayloads.SavePlateConfigPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                ServerLevel level = player.level();
                BlockPos pos = payload.pos();
                var state = level.getBlockState(pos);
                if (pos.closerThan(player.blockPosition(), 10.0)
                        && (state.is(CEILING_WARP_PLATE) || state.is(WALL_WARP_PLATE))
                        && level.mayInteract(player, pos)) {
                    CeilingPlateSavedData.get(level).setConfig(pos, payload.config());
                }
            });
        });


        Identifier earlyPhase = Identifier.fromNamespaceAndPath(MOD_ID, "early_interact");
        UseBlockCallback.EVENT.addPhaseOrdering(earlyPhase, net.fabricmc.fabric.api.event.Event.DEFAULT_PHASE);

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

        Registry.register(BuiltInRegistries.BLOCK, WALL_BLOCK_KEY, WALL_WARP_PLATE);
        Registry.register(
                BuiltInRegistries.ITEM,
                WALL_ITEM_KEY,
                new BlockItem(WALL_WARP_PLATE, new Item.Properties().setId(WALL_ITEM_KEY).useBlockDescriptionPrefix())
        );

        CreativeModeTabEvents.modifyOutputEvent(waystonesTab).register(output -> {
            output.accept(CEILING_WARP_PLATE);
            output.accept(WALL_WARP_PLATE);
        });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {
            output.accept(CEILING_WARP_PLATE);
            output.accept(WALL_WARP_PLATE);
        });

    }

    public static void registerValidWarpPlateBlock() {
        if (ModBlockEntities.warpPlate != null) {
            ModBlockEntities.warpPlate.value().addValidBlock(CEILING_WARP_PLATE);
            ModBlockEntities.warpPlate.value().addValidBlock(WALL_WARP_PLATE);
        }
    }

}
