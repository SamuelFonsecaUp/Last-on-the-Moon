package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Registers custom ParticleTypes for Last on the Moon.
 */
public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, LunaDesolate.MODID);

    public static final Supplier<SimpleParticleType> SPORE_SMOKE =
            PARTICLE_TYPES.register("spore_smoke", () -> new SimpleParticleType(false));

    public static final Supplier<SimpleParticleType> CORRUPTED_GEYSER_STEAM =
            PARTICLE_TYPES.register("corrupted_geyser_steam", () -> new SimpleParticleType(false));

    public static final Supplier<SimpleParticleType> SELENITE_SPORE =
            PARTICLE_TYPES.register("selenite_spore", () -> new SimpleParticleType(false));

    private ModParticles() {
    }

    public static void register(IEventBus modEventBus) {
        PARTICLE_TYPES.register(modEventBus);
    }
}
