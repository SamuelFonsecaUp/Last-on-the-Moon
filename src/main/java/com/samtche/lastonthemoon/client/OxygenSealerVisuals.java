package com.samtche.lastonthemoon.client;

import com.samtche.lastonthemoon.block.state.OxygenSealerState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * Client-side visual helpers for the HD GeckoLib Oxygen Sealer:
 * state-specific textures, glowmasks, and top turbine airflow particles.
 */
public final class OxygenSealerVisuals {
    private OxygenSealerVisuals() {
    }

    public static final ResourceLocation SEALED_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/oxygen_sealer.png");
    public static final ResourceLocation PRESSURIZING_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/oxygen_sealer_pressurizing.png");
    public static final ResourceLocation UNSEALED_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/oxygen_sealer_unsealed.png");

    public static final ResourceLocation SEALED_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/oxygen_sealer_glowmask.png");
    public static final ResourceLocation PRESSURIZING_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/oxygen_sealer_pressurizing_glowmask.png");
    public static final ResourceLocation UNSEALED_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/oxygen_sealer_unsealed_glowmask.png");

    // #D2FFFF, scale 0.06 (scaled up slightly for Minecraft DustParticleOptions visibility)
    private static final DustParticleOptions AIRFLOW = new DustParticleOptions(
            new Vector3f(210f / 255f, 1.0f, 1.0f), 0.18f);

    public static ResourceLocation textureFor(OxygenSealerState state) {
        return switch (state) {
            case SEALED -> SEALED_TEXTURE;
            case PRESSURIZING -> PRESSURIZING_TEXTURE;
            case UNSEALED -> UNSEALED_TEXTURE;
        };
    }

    public static ResourceLocation glowmaskFor(OxygenSealerState state) {
        return switch (state) {
            case SEALED -> SEALED_GLOWMASK;
            case PRESSURIZING -> PRESSURIZING_GLOWMASK;
            case UNSEALED -> UNSEALED_GLOWMASK;
        };
    }

    public static void particles(ClientLevel level, BlockPos pos, boolean running) {
        if (!running) {
            return;
        }
        RandomSource random = level.random;
        if (random.nextFloat() < 0.30f) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double r = random.nextDouble() * 0.16;
            double x = pos.getX() + 0.5 + Math.cos(angle) * r;
            double y = pos.getY() + 0.96;
            double z = pos.getZ() + 0.5 + Math.sin(angle) * r;
            level.addParticle(AIRFLOW, x, y, z, 0.0, 0.025, 0.0);
        }
    }
}
