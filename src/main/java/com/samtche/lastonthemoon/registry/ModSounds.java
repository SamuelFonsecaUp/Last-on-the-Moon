package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers sound events for Crimson Resonance Portal, Corrupted Arena Gate, and Vermilion boss.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, LunaDesolate.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> CRIMSON_PORTAL_HUM =
            register("block.crimson_portal.hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRIMSON_PORTAL_TRAVEL =
            register("block.crimson_portal.travel");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORRUPTED_GATE_UNLOCK =
            register("block.corrupted_gate.unlock");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORRUPTED_GATE_LOCKED =
            register("block.corrupted_gate.locked");

    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_ROAR =
            register("entity.vermilion.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_BITE =
            register("entity.vermilion.bite");
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_BURROW =
            register("entity.vermilion.burrow");
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_EMERGE =
            register("entity.vermilion.emerge");
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_RESONANCE =
            register("entity.vermilion.resonance");
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_HURT =
            register("entity.vermilion.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> VERMILION_DEATH =
            register("entity.vermilion.death");

    private ModSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(LunaDesolate.id(name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}
