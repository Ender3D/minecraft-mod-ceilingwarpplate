package com.ndrsbox.ceilingwarpplateblock.client;

import com.ndrsbox.ceilingwarpplateblock.CeilingWarpPlateMod;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.color.block.BlockTintSources;
import com.ndrsbox.ceilingwarpplateblock.network.PlatePayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;


public class CeilingwarpplateblockClient implements ClientModInitializer {

	private static final int DEFAULT_RUNE_COLOR = -3909955; // Same purple constant from Waystones' item JSON

	@Override
	public void onInitializeClient() {
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
			CeilingWarpPlateMod.registerValidWarpPlateBlock();

			// Tint layer 0 (the center rune/dust layer) with Waystones' purple constant
			client.getBlockColors().register(
					List.of(BlockTintSources.constant(DEFAULT_RUNE_COLOR)),
					CeilingWarpPlateMod.CEILING_WARP_PLATE,
					CeilingWarpPlateMod.WALL_WARP_PLATE
			);
		});

		ClientPlayNetworking.registerGlobalReceiver(PlatePayloads.OpenPlateScreenPayload.TYPE, (payload, context) -> {
			context.client().execute(() -> {
				//context.client().setScreen(new CeilingPlateConfigScreen(payload.pos(), payload.config()));
				context.client().setScreenAndShow(new CeilingPlateConfigScreen(payload.pos(), payload.config()));

			});
		});

	}
}
