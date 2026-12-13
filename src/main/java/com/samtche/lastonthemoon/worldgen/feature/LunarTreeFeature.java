package com.samtche.lastonthemoon.worldgen.feature;

import com.mojang.serialization.Codec;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates bioluminescent alien lunar trees strictly inside underground caverns
 * below Y=50, spreading a lush lunar moss floor patch around the trunk.
 */
public class LunarTreeFeature extends Feature<NoneFeatureConfiguration> {
    public LunarTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        if (origin.getY() >= 50) {
            return false;
        }

        // Scan vertically to find a valid cave floor near origin
        BlockPos floorPos = null;
        for (int dy = -6; dy <= 6; dy++) {
            BlockPos candidate = origin.above(dy);
            if (candidate.getY() >= 46) {
                continue;
            }
            BlockState below = level.getBlockState(candidate.below());
            if (level.isEmptyBlock(candidate)
                    && (below.is(ModBlocks.LUNAR_BASALT.get()) || below.is(ModBlocks.LUNAR_REGOLITH.get()) || below.is(ModBlocks.LUNAR_MOSS.get()))
                    && !level.canSeeSky(candidate)) {
                floorPos = candidate;
                break;
            }
        }
        if (floorPos == null) {
            return false;
        }

        int trunkHeight = 4 + random.nextInt(4);
        for (int y = 0; y < trunkHeight + 2; y++) {
            if (!level.isEmptyBlock(floorPos.above(y))) {
                return false;
            }
        }

        // Spread bioluminescent lunar moss patch, oxygen ferns, and spore lantern mushrooms on the cave floor around the tree
        BlockState moss = ModBlocks.LUNAR_MOSS.get().defaultBlockState();
        BlockState fern = ModBlocks.OXYGEN_FERN.get().defaultBlockState();
        BlockState lanternMushroom = ModBlocks.SPORE_LANTERN_MUSHROOM.get().defaultBlockState();
        BlockState berryBush = ModBlocks.THERMAL_BERRY_BUSH.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz <= 10 && random.nextFloat() < 0.78F) {
                    BlockPos ground = floorPos.offset(dx, -1, dz);
                    if (!level.isEmptyBlock(ground) && level.isEmptyBlock(ground.above())) {
                        level.setBlock(ground, moss, 2);
                        if (dx != 0 || dz != 0) {
                            float plantRoll = random.nextFloat();
                            if (plantRoll < 0.20F) {
                                level.setBlock(ground.above(), fern, 2);
                            } else if (plantRoll < 0.30F) {
                                level.setBlock(ground.above(), lanternMushroom, 2);
                            } else if (plantRoll < 0.40F) {
                                level.setBlock(ground.above(), berryBush, 2);
                            }
                        }
                    }
                }
            }
        }

        BlockState logY = ModBlocks.LUNAR_LOG.get().defaultBlockState();
        BlockState leaves = ModBlocks.LUNAR_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true);

        // Trunk
        for (int y = 0; y < trunkHeight; y++) {
            level.setBlock(floorPos.above(y), logY, 2);
        }

        // Lateral branch
        if (trunkHeight >= 5) {
            Direction branchDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos branchPos = floorPos.above(trunkHeight - 2).relative(branchDir);
            if (level.isEmptyBlock(branchPos)) {
                level.setBlock(branchPos, logY.setValue(RotatedPillarBlock.AXIS, branchDir.getAxis()), 2);
            }
        }

        // Layered glowing canopy
        BlockPos top = floorPos.above(trunkHeight - 1);
        for (int dy = 0; dy <= 2; dy++) {
            int radius = dy == 1 ? 2 : 1;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius && (dy == 2 || random.nextBoolean())) {
                        continue;
                    }
                    BlockPos leafPos = top.offset(dx, dy, dz);
                    if (level.isEmptyBlock(leafPos)) {
                        level.setBlock(leafPos, leaves, 2);
                        if (dy == 0 && (dx != 0 || dz != 0) && random.nextFloat() < 0.30F) {
                            int len = 1 + random.nextInt(3);
                            BlockPos cur = leafPos.below();
                            for (int v = 0; v < len && level.isEmptyBlock(cur); v++) {
                                boolean isTip = (v == len - 1) || !level.isEmptyBlock(cur.below());
                                level.setBlock(cur, isTip
                                        ? ModBlocks.GLOWING_SELENITE_VINES.get().defaultBlockState()
                                        : ModBlocks.GLOWING_SELENITE_VINES_PLANT.get().defaultBlockState(), 2);
                                cur = cur.below();
                            }
                        }
                    }
                }
            }
        }

        // Hang 1-2 block icicles from nearby cave ceilings above the subterranean forest
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (random.nextFloat() < 0.12F) {
                    for (int dy = 4; dy <= 14; dy++) {
                        BlockPos ceil = top.offset(dx, dy, dz);
                        if (net.minecraft.world.level.block.Block.canSupportCenter(level, ceil, Direction.DOWN)
                                && level.isEmptyBlock(ceil.below())
                                && level.isEmptyBlock(ceil.below(2))) {
                            boolean twoBlocks = random.nextFloat() < 0.45F && level.isEmptyBlock(ceil.below(3));
                            if (twoBlocks) {
                                level.setBlock(ceil.below(), ModBlocks.ICICLE.get().defaultBlockState()
                                        .setValue(com.samtche.lastonthemoon.block.IcicleBlock.TIP, false), 2);
                                level.setBlock(ceil.below(2), ModBlocks.ICICLE.get().defaultBlockState()
                                        .setValue(com.samtche.lastonthemoon.block.IcicleBlock.TIP, true), 2);
                            } else {
                                level.setBlock(ceil.below(), ModBlocks.ICICLE.get().defaultBlockState()
                                        .setValue(com.samtche.lastonthemoon.block.IcicleBlock.TIP, true), 2);
                            }
                            break;
                        }
                    }
                }
            }
        }

        return true;
    }
}
