package com.ndrsbox.ceilingwarpplateblock.data;

import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PlateConfig(
        int offsetX,
        int offsetY,
        int offsetZ,
        Direction facing,
        boolean preserveMomentum
) {
    // Default for a ceiling plate: 2 blocks below the plate (pos.getY() - 1.0), facing North, momentum reset
    public static final PlateConfig DEFAULT = new PlateConfig(0, -2, 0, Direction.NORTH, false);

    public static final StreamCodec<FriendlyByteBuf, PlateConfig> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PlateConfig::offsetX,
            ByteBufCodecs.VAR_INT, PlateConfig::offsetY,
            ByteBufCodecs.VAR_INT, PlateConfig::offsetZ,
            Direction.STREAM_CODEC, PlateConfig::facing,
            ByteBufCodecs.BOOL, PlateConfig::preserveMomentum,
            PlateConfig::new
    );

    public PlateConfig clamp() {
        return new PlateConfig(
                Math.clamp(offsetX, -8, 8),
                Math.clamp(offsetY, -8, 8),
                Math.clamp(offsetZ, -8, 8),
                facing.getAxis().isHorizontal() ? facing : Direction.NORTH,
                preserveMomentum
        );
    }
}