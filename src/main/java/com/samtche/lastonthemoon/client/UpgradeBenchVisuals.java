package com.samtche.lastonthemoon.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * Client-side visual helpers for the HD GeckoLib Upgrade Bench:
 * active/off textures, glowmasks, and cyan/amber scanner particles while upgrading.
 */
public final class UpgradeBenchVisuals {
    private UpgradeBenchVisuals() {
    }

    public static final ResourceLocation ACTIVE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/upgrade_bench.png");
    public static final ResourceLocation OFF_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/upgrade_bench_off.png");
    public static final ResourceLocation ACTIVE_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/upgrade_bench_glowmask.png");
    public static final ResourceLocation OFF_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/upgrade_bench_off_glowmask.png");

    private static final DustParticleOptions CYAN = new DustParticleOptions(
            new Vector3f(37f / 255f, 196f / 255f, 217f / 255f), 0.25f);
    private static final DustParticleOptions AMBER = new DustParticleOptions(
            new Vector3f(245f / 255f, 154f / 255f, 59f / 255f), 0.25f);

    public static void particles(ClientLevel level, BlockPos pos, boolean active) {
        if (!active) {
            return;
        }
        RandomSource random = level.random;
        if (random.nextFloat() < 0.35f) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.36;
            double y = pos.getY() + 0.72 + random.nextDouble() * 0.14;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.36;
            DustParticleOptions color = random.nextBoolean() ? CYAN : AMBER;
            level.addParticle(color, x, y, z, 0.0, 0.015, 0.0);
        }
    }
}
