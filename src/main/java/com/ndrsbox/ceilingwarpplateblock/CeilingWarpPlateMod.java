package com.ndrsbox.ceilingwarpplateblock;

import com.ndrsbox.ceilingwarpplateblock.data.CeilingPlateSavedData;
import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import com.ndrsbox.ceilingwarpplateblock.network.PlatePayloads;
import net.blay09.mods.waystones.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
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

    public static final DeferredBlock<WallWarpPlateBlock> WALL_WARP_PLATE = BLOCKS.registerBlock(
            "wall_warp_plate",
            props -> new WallWarpPlateBlock(
                    props.strength(5.0f, 2000.0f)
                            .sound(SoundType.STONE)
                            .noOcclusion()
            )
    );

    public static final DeferredItem<BlockItem> CEILING_WARP_PLATE_ITEM = ITEMS.registerSimpleBlockItem(
            "ceiling_warp_plate",
            CEILING_WARP_PLATE
    );

    public static final DeferredItem<BlockItem> WALL_WARP_PLATE_ITEM = ITEMS.registerSimpleBlockItem(
            "wall_warp_plate",
            WALL_WARP_PLATE
    );

    public CeilingWarpPlateMod(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);

        modEventBus.addListener(this::onAddBlockEntityBlocks);
        modEventBus.addListener(this::onBuildCreativeTabs);
        modEventBus.addListener(PlatePayloads::onRegisterPayloads);

        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, this::onRightClickBlock);
    }

    private void onAddBlockEntityBlocks(BlockEntityTypeAddBlocksEvent event) {
        if (ModBlockEntities.warpPlate != null) {
            event.modify(
                    ModBlockEntities.warpPlate.get(),
                    CEILING_WARP_PLATE.get(),
                    WALL_WARP_PLATE.get()
            );
        }
    }

    private void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        ResourceKey<CreativeModeTab> waystonesTab = ResourceKey.create(
                Registries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath("waystones", "waystones")
        );

        if (event.getTabKey().equals(waystonesTab) || event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(CEILING_WARP_PLATE_ITEM.get());
            event.accept(WALL_WARP_PLATE_ITEM.get());
        }
    }

    private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        var state = level.getBlockState(pos);

        if (event.getHand() == InteractionHand.MAIN_HAND
                && player.isShiftKeyDown()
                && player.getMainHandItem().isEmpty()
                && (state.is(CEILING_WARP_PLATE.get()) || state.is(WALL_WARP_PLATE.get()))) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
                PlateConfig fallback = state.is(WALL_WARP_PLATE.get())
                        ? WallWarpPlateBlock.getDefaultConfig(state.getValue(WallWarpPlateBlock.FACING))
                        : PlateConfig.DEFAULT;
                PlateConfig config = CeilingPlateSavedData.get(serverLevel).getConfigOrDefault(pos, fallback);
                PacketDistributor.sendToPlayer(serverPlayer, new PlatePayloads.OpenPlateScreenPayload(pos, config));
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
