package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Porous corrupted geyser that vents vertical columns of animated crimson spore smoke
 * and elevates local corruption/radiation readings on the EVA HUD.
 */
public class SporeGeyserBlock extends Block {
    public SporeGeyserBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Pressurized red-orange steam jet from the concave geyser duct
        for (int i = 0; i < 2; i++) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.16;
            double y = pos.getY() + 0.85;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.16;

            double vx = (random.nextDouble() - 0.5) * 0.014;
            double vy = 0.065 + random.nextDouble() * 0.035;
            double vz = (random.nextDouble() - 0.5) * 0.014;

            level.addParticle(ModParticles.CORRUPTED_GEYSER_STEAM.get(), x, y, z, vx, vy, vz);
        }

        // Secondary crimson spore smoke plume
        if (random.nextInt(2) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.22;
            double y = pos.getY() + 0.88;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.22;
            level.addParticle(ModParticles.SPORE_SMOKE.get(), x, y, z,
                    (random.nextDouble() - 0.5) * 0.01,
                    0.035 + random.nextDouble() * 0.015,
                    (random.nextDouble() - 0.5) * 0.01);
        }
    }
}
