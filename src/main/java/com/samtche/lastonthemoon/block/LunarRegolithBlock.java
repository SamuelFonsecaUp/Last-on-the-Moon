package com.samtche.lastonthemoon.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compacted lunar surface regolith with subtle dust puffs when entities sprint or land on it.
 */
public class LunarRegolithBlock extends Block {
    public LunarRegolithBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.isClientSide && entity.isSprinting() && level.random.nextInt(4) == 0) {
            level.addParticle(
                    new BlockParticleOption(ParticleTypes.BLOCK, state),
                    entity.getX() + (level.random.nextDouble() - 0.5) * 0.4,
                    pos.getY() + 1.02,
                    entity.getZ() + (level.random.nextDouble() - 0.5) * 0.4,
                    0.0, 0.03, 0.0
            );
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (level.isClientSide && fallDistance > 1.2F) {
            int count = Math.min(12, (int) (fallDistance * 3));
            for (int i = 0; i < count; i++) {
                level.addParticle(
                        new BlockParticleOption(ParticleTypes.BLOCK, state),
                        entity.getX() + (level.random.nextDouble() - 0.5) * 0.6,
                        pos.getY() + 1.04,
                        entity.getZ() + (level.random.nextDouble() - 0.5) * 0.6,
                        (level.random.nextDouble() - 0.5) * 0.08,
                        0.05 + level.random.nextDouble() * 0.04,
                        (level.random.nextDouble() - 0.5) * 0.08
                );
            }
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }
}
