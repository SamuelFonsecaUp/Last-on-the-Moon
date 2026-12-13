package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.config.ModCommonConfig;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Directional crimson-crusted lunar regolith that slowly spreads to exposed lunar_regolith
 * nearby (3x5x3) and decays back to lunar_regolith when covered by an opaque solid block.
 */
public class CorruptedRegolithBlock extends Block {
    public CorruptedRegolithBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 3)) {
            return;
        }

        // Decay back to lunar_regolith if covered by an opaque solid block
        BlockPos abovePos = pos.above();
        if (level.getBlockState(abovePos).isSolidRender(level, abovePos)) {
            level.setBlockAndUpdate(pos, ModBlocks.LUNAR_REGOLITH.get().defaultBlockState());
            return;
        }

        // Controlled slow spread to exposed lunar_regolith within 3x5x3
        if (!ModCommonConfig.enableCrimsonSpread() || random.nextInt(3) != 0) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 3,
                    random.nextInt(3) - 1
            );
            if (!level.isLoaded(target)) {
                continue;
            }
            if (level.getBlockState(target).is(ModBlocks.LUNAR_REGOLITH.get())) {
                BlockPos targetAbove = target.above();
                if (!level.getBlockState(targetAbove).isSolidRender(level, targetAbove)) {
                    level.setBlockAndUpdate(target, defaultBlockState());
                }
            }
        }
    }
}
