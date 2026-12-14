package com.samtche.lastonthemoon.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * Client-side visual helpers for the HD GeckoLib Electrostatic Separator:
 * active/off textures, glowmasks, and discharge particles from efeitos_visuais.json.
 */
public final class ElectrostaticSeparatorVisuals {
    private ElectrostaticSeparatorVisuals() {
    }

    public static final ResourceLocation ACTIVE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/electrostatic_separator.png");
    public static final ResourceLocation OFF_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/electrostatic_separator_off.png");
    public static final ResourceLocation ACTIVE_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/electrostatic_separator_glowmask.png");
    public static final ResourceLocation OFF_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/electrostatic_separator_off_glowmask.png");

    private static final DustParticleOptions CHAMBER_CYAN = new DustParticleOptions(
            new Vector3f(112f / 255f, 232f / 255f, 239f / 255f), 0.22f);
    private static final DustParticleOptions COIL_CYAN = new DustParticleOptions(
            new Vector3f(37f / 255f, 196f / 255f, 217f / 255f), 0.20f);

    public static void particles(ClientLevel level, BlockPos pos, Direction facing, boolean active) {
        if (!active || facing.getAxis().isVertical()) {
            return;
        }
        RandomSource random = level.random;
        // separation_chamber: [-1.8, 6.2, -8]
        if (random.nextFloat() < 0.35f) {
            emitLocal(level, pos, facing, -1.8, 6.2, -8.0, CHAMBER_CYAN, random);
        }
        // coil_terminal: [-8, 6, 4.2]
        if (random.nextFloat() < 0.20f) {
            emitLocal(level, pos, facing, -8.0, 6.0, 4.2, COIL_CYAN, random);
        }
    }

    private static void emitLocal(ClientLevel level, BlockPos pos, Direction facing,
                                  double bbX, double bbY, double bbZ,
                                  DustParticleOptions color, RandomSource random) {
        double fx = bbX / 16.0;
        double fy = bbY / 16.0;
        double fz = bbZ / 16.0;

        double wx;
        double wz;
        switch (facing) {
            case SOUTH -> {
                wx = -fx;
                wz = -fz;
            }
            case EAST -> {
                wx = -fz;
                wz = fx;
            }
            case WEST -> {
                wx = fz;
                wz = -fx;
            }
            default -> {
                wx = fx;
                wz = fz;
            }
        }

        double x = pos.getX() + 0.5 + wx + (random.nextDouble() - 0.5) * 0.06;
        double y = pos.getY() + fy + (random.nextDouble() - 0.5) * 0.06;
        double z = pos.getZ() + 0.5 + wz + (random.nextDouble() - 0.5) * 0.06;
        double vx = (random.nextDouble() - 0.5) * 0.012;
        double vy = 0.008 + random.nextDouble() * 0.010;
        double vz = (random.nextDouble() - 0.5) * 0.012;
        level.addParticle(color, x, y, z, vx, vy, vz);
    }
}
