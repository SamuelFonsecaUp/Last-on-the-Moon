package com.samtche.lastonthemoon.worldgen.feature;

import com.mojang.serialization.Codec;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Carves realistic parabolic lunar impact craters with raised rims
 * and occasional basalt/cobblestone/ice deposits in the center.
 */
public class LunarCraterFeature extends Feature<NoneFeatureConfiguration> {
    public LunarCraterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        if (origin.getY() < 50 || !level.getBlockState(origin.below()).isSolidRender(level, origin.below())) {
            return false;
        }

        int radius = 8 + random.nextInt(11); // 8..18 blocks radius (16..36 blocks wide)
        int depth = Math.max(4, 2 + radius / 4);
        BlockState regolith = ModBlocks.LUNAR_REGOLITH.get().defaultBlockState();
        BlockState basalt = ModBlocks.LUNAR_BASALT.get().defaultBlockState();
        BlockState cobble = ModBlocks.LUNAR_COBBLESTONE.get().defaultBlockState();

        for (int dx = -radius - 2; dx <= radius + 2; dx++) {
            for (int dz = -radius - 2; dz <= radius + 2; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > radius + 2.0) {
                    continue;
                }

                int surfaceY = findLocalSurface(level, origin.getX() + dx, origin.getZ() + dz, origin.getY());
                if (surfaceY < 45) {
                    continue;
                }

                if (dist <= radius) {
                    // Parabolic bowl carve
                    double norm = dist / radius;
                    int carveDepth = (int) Math.round(depth * (1.0 - norm * norm));
                    for (int y = surfaceY + 3; y >= surfaceY - carveDepth; y--) {
                        BlockPos pos = new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
                        if (y > surfaceY - carveDepth) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        } else {
                            BlockState floor = (dist < radius * 0.35 && random.nextFloat() < 0.35F) ? cobble
                                    : (carveDepth >= 3 ? basalt : regolith);
                            if (dist < radius * 0.65 && carveDepth >= 2 && random.nextFloat() < 0.045F) {
                                int pick = random.nextInt(4);
                                floor = switch (pick) {
                                    case 0 -> ModBlocks.LUNAR_QUARTZ_ORE.get().defaultBlockState();
                                    case 1 -> ModBlocks.LUNAR_IRON_ORE.get().defaultBlockState();
                                    case 2 -> ModBlocks.LUNAR_ILMENITE_ORE.get().defaultBlockState();
                                    default -> ModBlocks.LUNAR_CARBON_ORE.get().defaultBlockState();
                                };
                            }
                            level.setBlock(pos, floor, 2);
                        }
                    }
                } else {
                    // Raised crater rim
                    int rimHeight = (dist <= radius + 1.1) ? 1 + (random.nextFloat() < 0.45F ? 1 : 0) : 1;
                    for (int y = 0; y < rimHeight; y++) {
                        BlockPos rimPos = new BlockPos(origin.getX() + dx, surfaceY + y, origin.getZ() + dz);
                        if (level.isEmptyBlock(rimPos)) {
                            level.setBlock(rimPos, random.nextFloat() < 0.25F ? cobble : regolith, 2);
                        }
                    }
                }
            }
        }
        return true;
    }

    private int findLocalSurface(WorldGenLevel level, int x, int z, int hintY) {
        for (int y = hintY + 6; y >= hintY - 8; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (level.isEmptyBlock(pos) && !level.isEmptyBlock(pos.below())) {
                return y;
            }
        }
        return -1;
    }
}
