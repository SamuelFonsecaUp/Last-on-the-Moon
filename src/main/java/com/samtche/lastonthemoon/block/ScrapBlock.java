package com.samtche.lastonthemoon.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compacted aerospace debris bale with subtle intermittent electrical sparks from exposed wiring.
 */
public class ScrapBlock extends Block {
    public ScrapBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(18) == 0) {
            double x = pos.getX() + 0.15 + random.nextDouble() * 0.7;
            double y = pos.getY() + 0.25 + random.nextDouble() * 0.65;
            double z = pos.getZ() + 0.15 + random.nextDouble() * 0.7;
            if (random.nextBoolean()) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0, 0.02, 0.0);
            } else {
                level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.025, 0.0);
            }
        }
    }
}
