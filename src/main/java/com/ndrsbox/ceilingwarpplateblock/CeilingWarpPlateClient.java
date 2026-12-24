package com.ndrsbox.ceilingwarpplateblock;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@Mod(value = CeilingWarpPlateMod.MOD_ID, dist = Dist.CLIENT)
public class CeilingWarpPlateClient {

    private static final int DEFAULT_RUNE_COLOR = -3909955;

    public CeilingWarpPlateClient(IEventBus modEventBus) {
        modEventBus.addListener(this::onRegisterBlockColors);
        modEventBus.addListener(this::onRegisterItemColors);
    }

    private void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (state, level, pos, tintIndex) -> DEFAULT_RUNE_COLOR,
                CeilingWarpPlateMod.CEILING_WARP_PLATE.get(),
                CeilingWarpPlateMod.WALL_WARP_PLATE.get()
        );
    }

    private void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, tintIndex) -> DEFAULT_RUNE_COLOR,
                CeilingWarpPlateMod.CEILING_WARP_PLATE_ITEM.get(),
                CeilingWarpPlateMod.WALL_WARP_PLATE_ITEM.get()
        );
    }

}
