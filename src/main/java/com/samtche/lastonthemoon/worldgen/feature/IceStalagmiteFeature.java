package com.samtche.lastonthemoon.worldgen.feature;

import com.mojang.serialization.Codec;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates stylized crystalline lunar ice stalagmite clusters with stepped bases,
 * flanking crystal shards, and a surrounding frost collar.
 */
public class IceStalagmiteFeature extends Feature<NoneFeatureConfiguration> {
    public IceStalagmiteFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        BlockState below = level.getBlockState(origin.below());
        if (!below.is(ModBlocks.LUNAR_REGOLITH.get())
                && !below.is(ModBlocks.LUNAR_BASALT.get())
                && !below.is(ModBlocks.LUNAR_ICE.get())) {
            return false;
        }
        if (!level.isEmptyBlock(origin)) {
            return false;
        }

        BlockState ice = ModBlocks.LUNAR_ICE.get().defaultBlockState();
        int mainHeight = 5 + random.nextInt(5); // 5..9 blocks tall

        // Frost patch on ground around base
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz <= 5 && random.nextFloat() < 0.65F) {
                    BlockPos floorPos = origin.offset(dx, -1, dz);
                    if (!level.isEmptyBlock(floorPos) && level.isEmptyBlock(floorPos.above())) {
                        level.setBlock(floorPos, ice, 2);
                    }
                }
            }
        }

        // Cross-shaped stepped crystal base
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos sidePos = origin.relative(dir);
            if (level.isEmptyBlock(sidePos) && !level.isEmptyBlock(sidePos.below())) {
                int sideH = 2 + random.nextInt(3);
                for (int y = 0; y < sideH; y++) {
                    if (level.isEmptyBlock(sidePos.above(y))) {
                        level.setBlock(sidePos.above(y), ice, 2);
                    }
                }
            }
        }

        // Central tapering spire
        for (int y = 0; y < mainHeight; y++) {
            BlockPos pos = origin.above(y);
            if (!level.isEmptyBlock(pos)) {
                break;
            }
            level.setBlock(pos, ice, 2);
        }

        // Optional tilted side crystal shard
        Direction tiltDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos shardStart = origin.relative(tiltDir, 2);
        if (level.isEmptyBlock(shardStart) && !level.isEmptyBlock(shardStart.below())) {
            for (int y = 0; y < 3; y++) {
                BlockPos sPos = shardStart.above(y);
                if (level.isEmptyBlock(sPos)) {
                    level.setBlock(sPos, ice, 2);
                }
            }
        }

        return true;
    }
}
