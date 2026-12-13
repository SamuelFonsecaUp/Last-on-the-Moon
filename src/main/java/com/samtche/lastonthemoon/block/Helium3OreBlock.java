package com.samtche.lastonthemoon.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bioluminescent Helium-3 ore embedded in lunar basalt, emitting subtle green sparkles in dark caves.
 */
public class Helium3OreBlock extends DropExperienceBlock {
    public Helium3OreBlock(IntProvider xpRange, Properties properties) {
        super(xpRange, properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.15;
            double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 1.15;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.15;
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0.0, 0.01, 0.0);
        }
    }
}
