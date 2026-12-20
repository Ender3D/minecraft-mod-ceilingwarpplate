package com.ndrsbox.ceilingwarpplateblock;

import net.blay09.mods.waystones.block.WarpPlateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.jetbrains.annotations.Nullable;
import com.ndrsbox.ceilingwarpplateblock.data.CeilingPlateSavedData;
import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import com.ndrsbox.ceilingwarpplateblock.network.PlatePayloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;


public class CeilingWarpPlateBlock extends WarpPlateBlock {

    // Top 1 pixel of the block space (y = 15 to 16)
    private static final VoxelShape CEILING_SHAPE = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
    // Trigger box extending slightly below the ceiling plate so jumping/touching entities activate it
    private static final AABB CEILING_TRIGGER_AABB = new AABB(0.0625, 0.85, 0.0625, 0.9375, 1.0, 0.9375);

    public CeilingWarpPlateBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CEILING_SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        return level.getBlockState(abovePos).isFaceSturdy(level, abovePos, Direction.DOWN);
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (direction == Direction.UP && !this.canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier, boolean isPrecise) {
        if (!level.isClientSide() && entity.getBoundingBox().intersects(CEILING_TRIGGER_AABB.move(pos))) {
            super.entityInside(state, level, pos, entity, applier, isPrecise);
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        if (this.canSurvive(state, context.getLevel(), context.getClickedPos())) {
            return state;
        }
        return null;
    }


    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            CeilingPlateSavedData.get(serverLevel).removeConfig(pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (player.isShiftKeyDown() && stack.isEmpty() && hand == InteractionHand.MAIN_HAND) {
            // If a shard is currently inside (status != EMPTY), let Waystones pop it out first
            if (state.getValue(STATUS) != WarpPlateStatus.EMPTY) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
                PlateConfig config = CeilingPlateSavedData.get(serverLevel).getConfig(pos);
                ServerPlayNetworking.send(serverPlayer, new PlatePayloads.OpenPlateScreenPayload(pos, config));
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }




}
