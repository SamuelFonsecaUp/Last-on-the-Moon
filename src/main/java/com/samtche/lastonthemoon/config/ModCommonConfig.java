package com.samtche.lastonthemoon.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common configuration shared across client and server (worldgen, compatibility, general toggles).
 */
public final class ModCommonConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue BLOCK_VANILLA_MOON_SPAWNS;
    public static final ModConfigSpec.BooleanValue ENABLE_CRIMSON_SPREAD;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("world");
        BLOCK_VANILLA_MOON_SPAWNS = builder
                .comment("Block natural vanilla Overworld mob spawns on the Moon.")
                .define("blockVanillaMoonSpawns", true);
        ENABLE_CRIMSON_SPREAD = builder
                .comment("Allow Crimson Corruption blocks to slowly spread on lunar terrain.")
                .define("enableCrimsonSpread", true);
        builder.pop();

        SPEC = builder.build();
    }

    public static boolean blockVanillaMoonSpawns() {
        return SPEC.isLoaded() ? BLOCK_VANILLA_MOON_SPAWNS.get() : true;
    }

    public static boolean enableCrimsonSpread() {
        return SPEC.isLoaded() ? ENABLE_CRIMSON_SPREAD.get() : true;
    }

    private ModCommonConfig() {
    }
}
