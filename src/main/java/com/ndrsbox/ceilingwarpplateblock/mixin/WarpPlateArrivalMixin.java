package com.ndrsbox.ceilingwarpplateblock.mixin;

import com.mojang.datafixers.util.Either;
import com.ndrsbox.ceilingwarpplateblock.CeilingWarpPlateMod;
import net.blay09.mods.waystones.api.TeleportDestination;
import net.blay09.mods.waystones.api.Waystone;
import net.blay09.mods.waystones.api.error.WaystoneTeleportError;
import net.blay09.mods.waystones.core.WaystoneTeleportManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WaystoneTeleportManager.class, remap = false)
public abstract class WarpPlateArrivalMixin {

    @Inject(method = "resolveDestination", at = @At("RETURN"), cancellable = true)
    private static void adjustCeilingArrival(
            MinecraftServer server,
            Waystone waystone,
            CallbackInfoReturnable<Either<TeleportDestination, WaystoneTeleportError>> cir
    ) {
        ServerLevel level = server.getLevel(waystone.getDimension());
        BlockPos pos = waystone.getPos();
        if (level != null && level.getBlockState(pos).is(CeilingWarpPlateMod.CEILING_WARP_PLATE.get())) {
            cir.getReturnValue().ifLeft(dest -> {
                Vec3 adjustedPos = new Vec3(pos.getX() + 0.5, pos.getY() - 1.0, pos.getZ() + 0.5);
                cir.setReturnValue(Either.left(new TeleportDestination(level, adjustedPos, dest.direction())));
            });
        }
    }
}
