package com.ndrsbox.ceilingwarpplateblock;

import com.ndrsbox.ceilingwarpplateblock.data.CeilingPlateSavedData;
import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import net.blay09.mods.waystones.block.WarpPlateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import org.jetbrains.annotations.Nullable;

public class WallWarpPlateBlock extends WarpPlateBlock {

    // Visual/collision hitboxes (1 pixel thick against the supporting wall)
    private static final VoxelShape NORTH_SHAPE = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SOUTH_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
    private static final VoxelShape WEST_SHAPE  = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape EAST_SHAPE  = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);

    // Trigger AABBs extend 0.15 blocks into the adjacent block space (great for adjacent bubble elevators!)
    private static final AABB NORTH_TRIGGER = new AABB(0.0625, 0.0625, -0.15, 0.9375, 0.9375, 1.0);
    private static final AABB SOUTH_TRIGGER = new AABB(0.0625, 0.0625, 0.0, 0.9375, 0.9375, 1.15);
    private static final AABB WEST_TRIGGER  = new AABB(-0.15, 0.0625, 0.0625, 1.0, 0.9375, 0.9375);
    private static final AABB EAST_TRIGGER  = new AABB(0.0, 0.0625, 0.0625, 1.15, 0.9375, 0.9375);

    public WallWarpPlateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> NORTH_SHAPE;
        };
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        if (clickedFace.getAxis().isHorizontal()) {
            BlockState state = this.defaultBlockState().setValue(FACING, clickedFace);
            if (this.canSurvive(state, context.getLevel(), context.getClickedPos())) {
                return state;
            }
        }
        return null;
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
        if (direction == state.getValue(FACING).getOpposite() && !this.canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier, boolean isPrecise) {
        if (!level.isClientSide()) {
            AABB trigger = switch (state.getValue(FACING)) {
                case SOUTH -> SOUTH_TRIGGER;
                case WEST -> WEST_TRIGGER;
                case EAST -> EAST_TRIGGER;
                default -> NORTH_TRIGGER;
            };
            if (entity.getBoundingBox().intersects(trigger.move(pos))) {
                super.entityInside(state, level, pos, entity, applier, isPrecise);
            }
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            CeilingPlateSavedData.get(serverLevel).removeConfig(pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /**
     * Default config for a wall plate: 1 block in front of the wall (y = -1 relative to Ceiling's +1.0 baseline -> plate Y),
     * facing out from the wall.
     */
    public static PlateConfig getDefaultConfig(Direction facing) {
        return new PlateConfig(facing.getStepX(), -1, facing.getStepZ(), facing, false);
    }
}
