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

}
