package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Infested/Corrupted lunar anorthosite with glowing crimson crystal veins and subtle spore emission.
 */
public class CorruptedAnorthositeBlock extends Block {
    public CorruptedAnorthositeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(12) == 0 && level.isEmptyBlock(pos.above())) {
            level.addParticle(
                    ModParticles.SPORE_SMOKE.get(),
                    pos.getX() + 0.2 + random.nextDouble() * 0.6,
                    pos.getY() + 1.02,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6,
                    0.0, 0.015, 0.0
            );
        }
    }
}
