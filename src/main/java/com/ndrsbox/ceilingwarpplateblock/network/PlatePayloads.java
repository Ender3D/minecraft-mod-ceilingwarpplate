package com.ndrsbox.ceilingwarpplateblock.network;

import com.ndrsbox.ceilingwarpplateblock.CeilingWarpPlateMod;
import com.ndrsbox.ceilingwarpplateblock.WallWarpPlateBlock;
import com.ndrsbox.ceilingwarpplateblock.CeilingPlateConfigScreen;
import com.ndrsbox.ceilingwarpplateblock.data.CeilingPlateSavedData;
import com.ndrsbox.ceilingwarpplateblock.data.PlateConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class PlatePayloads {

    public record OpenPlateScreenPayload(BlockPos pos, PlateConfig config) implements CustomPacketPayload {
        public static final Type<OpenPlateScreenPayload> TYPE = new Type<>(
                Identifier.fromNamespaceAndPath(CeilingWarpPlateMod.MOD_ID, "open_plate_screen")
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
                Identifier.fromNamespaceAndPath(CeilingWarpPlateMod.MOD_ID, "save_plate_config")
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

    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(OpenPlateScreenPayload.TYPE, OpenPlateScreenPayload.CODEC, PlatePayloads::handleOpenScreen);
        registrar.playToServer(SavePlateConfigPayload.TYPE, SavePlateConfigPayload.CODEC, PlatePayloads::handleSaveConfig);
    }

    private static void handleOpenScreen(OpenPlateScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft.getInstance().setScreenAndShow(new CeilingPlateConfigScreen(payload.pos(), payload.config()));
        });
    }

    private static void handleSaveConfig(SavePlateConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ServerLevel level = player.level();
                BlockPos pos = payload.pos();
                var state = level.getBlockState(pos);
                if (pos.closerThan(player.blockPosition(), 10.0)
                        && (state.is(CeilingWarpPlateMod.CEILING_WARP_PLATE.get()) || state.is(CeilingWarpPlateMod.WALL_WARP_PLATE.get()))
                        && level.mayInteract(player, pos)) {
                    CeilingPlateSavedData.get(level).setConfig(pos, payload.config());
                }
            }
        });
    }
}
