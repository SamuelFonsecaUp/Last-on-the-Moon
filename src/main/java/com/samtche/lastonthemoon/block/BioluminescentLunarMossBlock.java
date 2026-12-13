package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bioluminescent cyan-emerald lunar moss block (BonemealableBlock) for the hidden lunar forest.
 */
public class BioluminescentLunarMossBlock extends Block implements BonemealableBlock {
    public BioluminescentLunarMossBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (random.nextFloat() > 0.55F) {
                    continue;
                }
                BlockPos target = pos.offset(dx, random.nextInt(3) - 1, dz);
                BlockState targetState = level.getBlockState(target);
                if ((targetState.is(ModBlocks.LUNAR_BASALT.get()) || targetState.is(ModBlocks.LUNAR_REGOLITH.get()))
                        && level.getBlockState(target.above()).isAir()) {
                    level.setBlockAndUpdate(target, defaultBlockState());
                }
            }
        }
    }
}
