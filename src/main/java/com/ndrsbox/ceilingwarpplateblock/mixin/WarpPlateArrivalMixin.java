package com.ndrsbox.ceilingwarpplateblock.mixin;

import com.mojang.datafixers.util.Either;
import com.ndrsbox.ceilingwarpplateblock.CeilingWarpPlateMod;
import com.ndrsbox.ceilingwarpplateblock.WallWarpPlateBlock;
import com.ndrsbox.ceilingwarpplateblock.data.CeilingPlateSavedData;
import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import net.blay09.mods.waystones.api.TeleportDestination;
import net.blay09.mods.waystones.api.Waystone;
import net.blay09.mods.waystones.api.error.WaystoneTeleportError;
import net.blay09.mods.waystones.core.WaystoneTeleportManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WaystoneTeleportManager.class, remap = false)
public abstract class WarpPlateArrivalMixin {

    @Unique
    private static final ThreadLocal<Boolean> PRESERVE_MOMENTUM = ThreadLocal.withInitial(() -> false);

    @Inject(method = "resolveDestination", at = @At("RETURN"), cancellable = true)
    private static void adjustCeilingArrival(
            MinecraftServer server,
            Waystone waystone,
            CallbackInfoReturnable<Either<TeleportDestination, WaystoneTeleportError>> cir
    ) {
        ServerLevel level = server.getLevel(waystone.getDimension());
        BlockPos pos = waystone.getPos();
        if (level != null) {
            var state = level.getBlockState(pos);
            if (state.is(CeilingWarpPlateMod.CEILING_WARP_PLATE.get()) || state.is(CeilingWarpPlateMod.WALL_WARP_PLATE.get())) {
                PlateConfig fallback = state.is(CeilingWarpPlateMod.WALL_WARP_PLATE.get())
                        ? WallWarpPlateBlock.getDefaultConfig(state.getValue(WallWarpPlateBlock.FACING))
                        : PlateConfig.DEFAULT;
                PlateConfig cfg = CeilingPlateSavedData.get(level).getConfigOrDefault(pos, fallback);
                PRESERVE_MOMENTUM.set(cfg.preserveMomentum());
                cir.getReturnValue().ifLeft(dest -> {
                    Vec3 adjustedPos = new Vec3(
                            pos.getX() + 0.5 + cfg.offsetX(),
                            pos.getY() + 1.0 + cfg.offsetY(),
                            pos.getZ() + 0.5 + cfg.offsetZ()
                    );
                    cir.setReturnValue(Either.left(new TeleportDestination(level, adjustedPos, cfg.facing())));
                });
                return;
            }
        }
        PRESERVE_MOMENTUM.set(false);
    }

    @Redirect(
            method = "teleportEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"
            )
    )
    private static void preserveCeilingMomentum(Entity entity, Vec3 zeroedMovement) {
        if (PRESERVE_MOMENTUM.get()) {
            PRESERVE_MOMENTUM.set(false);
            return;
        }
        entity.setDeltaMovement(zeroedMovement);
    }
}
