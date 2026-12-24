package com.ndrsbox.ceilingwarpplateblock.network;

import com.ndrsbox.ceilingwarpplateblock.CeilingWarpPlateMod;
import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public class PlatePayloads {

    public record OpenPlateScreenPayload(BlockPos pos, PlateConfig config) implements CustomPacketPayload {
        public static final Type<OpenPlateScreenPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(CeilingWarpPlateMod.MOD_ID, "open_plate_screen")
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenPlateScreenPayload> CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, OpenPlateScreenPayload::pos,
                PlateConfig.STREAM_CODEC, OpenPlateScreenPayload::config,
                OpenPlateScreenPayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SavePlateConfigPayload(BlockPos pos, PlateConfig config) implements CustomPacketPayload {
        public static final Type<SavePlateConfigPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(CeilingWarpPlateMod.MOD_ID, "save_plate_config")
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, SavePlateConfigPayload> CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, SavePlateConfigPayload::pos,
                PlateConfig.STREAM_CODEC, SavePlateConfigPayload::config,
                SavePlateConfigPayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playS2C().register(OpenPlateScreenPayload.TYPE, OpenPlateScreenPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SavePlateConfigPayload.TYPE, SavePlateConfigPayload.CODEC);
    }

}
