package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModItems;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

/**
 * Registers custom furnace/generator fuel burn times for mod items.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class ModFuelEvents {
    private ModFuelEvents() {
    }

    @SubscribeEvent
    public static void onFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
        if (event.getItemStack().is(ModItems.HELIUM3_CRYSTAL.get())) {
            event.setBurnTime(32000);
        }
    }
}
