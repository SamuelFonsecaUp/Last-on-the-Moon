package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Geothermal mineral vent for deep lunar lava-tube caves:
 * emits cyan light (12), rising steam/glow particles, and clears hypothermia when stood upon.
 */
public class GeothermalVentBlock extends Block {
    public GeothermalVentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.22;
        double cy = pos.getY() + 1.02;
        double cz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.22;

        level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, cy, cz,
                (random.nextDouble() - 0.5) * 0.015, 0.05, (random.nextDouble() - 0.5) * 0.015);
        if (random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.GLOW, cx, cy + 0.06, cz,
                    (random.nextDouble() - 0.5) * 0.02, 0.055, (random.nextDouble() - 0.5) * 0.02);
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide() && entity instanceof Player player) {
            int hypo = player.getData(ModAttachments.HYPOTHERMIA_TICKS);
            if (hypo > 0) {
                player.setData(ModAttachments.HYPOTHERMIA_TICKS, Math.max(0, hypo - 10));
            }
        }
        super.stepOn(level, pos, state, entity);
    }
}
