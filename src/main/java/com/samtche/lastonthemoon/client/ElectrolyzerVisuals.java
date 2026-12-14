package com.samtche.lastonthemoon.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;
import software.bernie.geckolib.model.GeoModel;

/**
 * Client-side visual helpers for the HD GeckoLib Electrolyzer:
 * interpolated liquid tank levels and side-port dust particles.
 */
public final class ElectrolyzerVisuals {
    private ElectrolyzerVisuals() {
    }

    public static final ResourceLocation ACTIVE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/electrolyzer.png");
    public static final ResourceLocation OFF_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/electrolyzer_off.png");
    public static final ResourceLocation ACTIVE_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/electrolyzer_glowmask.png");
    public static final ResourceLocation OFF_GLOWMASK = ResourceLocation.fromNamespaceAndPath(
            "lastonthemoon", "textures/block/electrolyzer_off_glowmask.png");

    private static final DustParticleOptions ORANGE = new DustParticleOptions(
            new Vector3f(245f / 255f, 154f / 255f, 59f / 255f), 0.40f);
    private static final DustParticleOptions BLUE = new DustParticleOptions(
            new Vector3f(37f / 255f, 196f / 255f, 217f / 255f), 0.40f);

    public static float fraction(long amount, long capacity) {
        return capacity <= 0 ? 0f : Mth.clamp((float) ((double) amount / capacity), 0f, 1f);
    }

    public static final class FillLevels {
        private float prevOrange, prevBlue, orange, blue;
        private boolean initialized;

        public void tick(float orangeTarget, float blueTarget) {
            orangeTarget = Mth.clamp(orangeTarget, 0f, 1f);
            blueTarget = Mth.clamp(blueTarget, 0f, 1f);
            if (!initialized) {
                prevOrange = orange = orangeTarget;
                prevBlue = blue = blueTarget;
                initialized = true;
                return;
            }
            prevOrange = orange;
            prevBlue = blue;
            orange = approach(orange, orangeTarget);
            blue = approach(blue, blueTarget);
        }

        private static float approach(float from, float to) {
            return Math.abs(to - from) < 0.002f ? to : Mth.lerp(0.22f, from, to);
        }

        public float orange(float partialTick) {
            return Mth.lerp(Mth.clamp(partialTick, 0f, 1f), prevOrange, orange);
        }

        public float blue(float partialTick) {
            return Mth.lerp(Mth.clamp(partialTick, 0f, 1f), prevBlue, blue);
        }
    }

    public static void applyFill(GeoModel<?> model, float orange, float blue) {
        apply(model, "liquid_orange", "surface_orange", orange);
        apply(model, "liquid_blue", "surface_blue", blue);
    }

    private static void apply(GeoModel<?> model, String body, String surface, float level) {
        float f = Mth.clamp(level, 0f, 1f);
        boolean empty = f <= 0.001f;
        var bone = model.getAnimationProcessor().getBone(body);
        var top = model.getAnimationProcessor().getBone(surface);
        if (bone != null) {
            bone.setScaleY(Math.max(f, 0.001f));
            bone.setHidden(empty);
        }
        if (top != null) {
            top.setHidden(empty);
        }
    }

    public static void particles(ClientLevel level, BlockPos pos, Direction facing, boolean active) {
        if (!active || facing.getAxis().isVertical()) {
            return;
        }
        RandomSource random = level.random;
        if (random.nextFloat() < 0.25f) {
            emit(level, pos, facing.getCounterClockWise(), ORANGE, random);
        }
        if (random.nextFloat() < 0.25f) {
            emit(level, pos, facing.getClockWise(), BLUE, random);
        }
    }

    private static void emit(ClientLevel level, BlockPos pos, Direction side,
                             DustParticleOptions color, RandomSource random) {
        double tangent = (random.nextDouble() - 0.5) * 0.10;
        double outward = 0.51 + random.nextDouble() * 0.018;
        double x = pos.getX() + 0.5 + side.getStepX() * outward - side.getStepZ() * tangent;
        double z = pos.getZ() + 0.5 + side.getStepZ() * outward + side.getStepX() * tangent;
        double y = pos.getY() + (2.55 + (random.nextDouble() - 0.5) * 0.65) / 16.0;
        double speed = 0.009 + random.nextDouble() * 0.008;
        level.addParticle(color, x, y, z, side.getStepX() * speed,
                0.018 + random.nextDouble() * 0.014, side.getStepZ() * speed);
    }
}
