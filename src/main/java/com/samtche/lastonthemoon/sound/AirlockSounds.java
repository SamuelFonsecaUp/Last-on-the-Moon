package com.samtche.lastonthemoon.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Sound events for the Spaceship Airlock Door (open/close).
 */
public final class AirlockSounds {
    public static final String MOD_ID = "lastonthemoon";
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, MOD_ID);
    private static final ResourceLocation OPEN_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "block.airlock.open");
    private static final ResourceLocation CLOSE_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "block.airlock.close");

    static {
        SOUNDS.register("block.airlock.open", () -> SoundEvent.createVariableRangeEvent(OPEN_ID));
        SOUNDS.register("block.airlock.close", () -> SoundEvent.createVariableRangeEvent(CLOSE_ID));
    }

    private AirlockSounds() {
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }

    public static SoundEvent resolve(boolean open) {
        return BuiltInRegistries.SOUND_EVENT.getOptional(open ? OPEN_ID : CLOSE_ID)
                .orElse(open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE);
    }
}
