package com.ndrsbox.ceilingwarpplateblock.client;

import com.ndrsbox.ceilingwarpplateblock.CeilingWarpPlateMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

public class CeilingwarpplateblockClient implements ClientModInitializer {

	private static final int DEFAULT_RUNE_COLOR = -3909955;

	@Override
	public void onInitializeClient() {
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> CeilingWarpPlateMod.registerValidWarpPlateBlock());

		ColorProviderRegistry.BLOCK.register(
				(state, level, pos, tintIndex) -> DEFAULT_RUNE_COLOR,
				CeilingWarpPlateMod.CEILING_WARP_PLATE
		);

		ColorProviderRegistry.ITEM.register(
				(stack, tintIndex) -> DEFAULT_RUNE_COLOR,
				CeilingWarpPlateMod.CEILING_WARP_PLATE_ITEM
		);
	}
}