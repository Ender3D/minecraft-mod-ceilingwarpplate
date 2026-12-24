package com.ndrsbox.ceilingwarpplateblock;

import java.util.List;
import net.minecraft.client.color.block.BlockTintSources;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@Mod(value = CeilingWarpPlateMod.MOD_ID, dist = Dist.CLIENT)
public class CeilingWarpPlateClient {

    private static final int DEFAULT_RUNE_COLOR = -3909955;

    public CeilingWarpPlateClient(IEventBus modEventBus) {
        modEventBus.addListener(this::onRegisterBlockColors);
    }

    private void onRegisterBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(
                List.of(BlockTintSources.constant(DEFAULT_RUNE_COLOR)),
                CeilingWarpPlateMod.CEILING_WARP_PLATE.get(),
                CeilingWarpPlateMod.WALL_WARP_PLATE.get()
        );
    }
}
