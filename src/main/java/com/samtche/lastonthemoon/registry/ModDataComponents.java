package com.samtche.lastonthemoon.registry;

import com.mojang.serialization.Codec;
import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers custom DataComponents for Last on the Moon.
 */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, LunaDesolate.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> OXYGEN_CHARGE =
            DATA_COMPONENTS.registerComponentType("oxygen_charge", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY_CHARGE =
            DATA_COMPONENTS.registerComponentType("energy_charge", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PLASMA_RIFLE_MODE =
            DATA_COMPONENTS.registerComponentType("plasma_rifle_mode", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    private ModDataComponents() {
    }

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
