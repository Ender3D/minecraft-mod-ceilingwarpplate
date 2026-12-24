package com.ndrsbox.ceilingwarpplateblock.client;

import com.ndrsbox.ceilingwarpplateblock.CeilingWarpPlateMod;
import com.ndrsbox.ceilingwarpplateblock.network.PlatePayloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

public class CeilingwarpplateblockClient implements ClientModInitializer {

	private static final int DEFAULT_RUNE_COLOR = -3909955;

	@Override
	public void onInitializeClient() {
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> CeilingWarpPlateMod.registerValidWarpPlateBlock());

		// Tint both Ceiling and Wall Warp Plate blocks
		ColorProviderRegistry.BLOCK.register(
				(state, level, pos, tintIndex) -> DEFAULT_RUNE_COLOR,
				CeilingWarpPlateMod.CEILING_WARP_PLATE,
				CeilingWarpPlateMod.WALL_WARP_PLATE
		);

		// Tint both Ceiling and Wall Warp Plate inventory/held items
		ColorProviderRegistry.ITEM.register(
				(stack, tintIndex) -> DEFAULT_RUNE_COLOR,
				CeilingWarpPlateMod.CEILING_WARP_PLATE_ITEM,
				CeilingWarpPlateMod.WALL_WARP_PLATE_ITEM
		);

		// Open Arrival Offset Settings GUI when server sends OpenPlateScreenPayload
		ClientPlayNetworking.registerGlobalReceiver(PlatePayloads.OpenPlateScreenPayload.TYPE, (payload, context) -> {
			context.client().execute(() -> {
				context.client().setScreen(new CeilingPlateConfigScreen(payload.pos(), payload.config()));
			});
		});
	}
}
