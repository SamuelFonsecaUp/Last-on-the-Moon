package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.worldgen.feature.CrimsonCorruptionFeature;
import com.samtche.lastonthemoon.worldgen.feature.IceStalagmiteFeature;
import com.samtche.lastonthemoon.worldgen.feature.LunarCraterFeature;
import com.samtche.lastonthemoon.worldgen.feature.LunarTreeFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers custom worldgen features for Last on the Moon.
 */
public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, LunaDesolate.MODID);

    public static final DeferredHolder<Feature<?>, IceStalagmiteFeature> ICE_STALAGMITE =
            FEATURES.register("ice_stalagmite", () -> new IceStalagmiteFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, LunarTreeFeature> LUNAR_TREE =
            FEATURES.register("lunar_tree", () -> new LunarTreeFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, LunarCraterFeature> LUNAR_CRATER =
            FEATURES.register("lunar_crater", () -> new LunarCraterFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, CrimsonCorruptionFeature> CRIMSON_CORRUPTION =
            FEATURES.register("crimson_corruption", () -> new CrimsonCorruptionFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
