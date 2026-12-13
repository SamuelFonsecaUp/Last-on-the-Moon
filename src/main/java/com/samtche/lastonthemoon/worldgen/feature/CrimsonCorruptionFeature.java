package com.samtche.lastonthemoon.worldgen.feature;

import com.mojang.serialization.Codec;
import com.samtche.lastonthemoon.block.CrimsonVeinMeshBlock;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Populates the Crimson Corruption biome with irregular alien flora patches,
 * creeping vein meshes, crystalline crimson clusters, hive pillars, spore geysers,
 * and half-buried fossilized rib arches.
 */
public class CrimsonCorruptionFeature extends Feature<NoneFeatureConfiguration> {
    public CrimsonCorruptionFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource rand = context.random();
        BlockPos origin = context.origin();
        boolean placedAny = false;

        // 1. Irregular Flora & Spike Patches
        for (int i = 0; i < 22; i++) {
            int ox = origin.getX() + rand.nextInt(15) - 7;
            int oz = origin.getZ() + rand.nextInt(15) - 7;
            int oy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ox, oz);
            BlockPos pos = new BlockPos(ox, oy, oz);
            if (!level.isEmptyBlock(pos)) {
                continue;
            }
            BlockState below = level.getBlockState(pos.below());
            if (!isCorruptedSurface(below)) {
                continue;
            }

            float roll = rand.nextFloat();
            BlockState flora;
            if (roll < 0.42F) {
                flora = ModBlocks.SPORE_TENDRIL.get().defaultBlockState();
            } else if (roll < 0.68F) {
                flora = ModBlocks.PULSING_SPORE_CAP.get().defaultBlockState();
            } else if (roll < 0.86F) {
                flora = ModBlocks.CRIMSON_SPORE_POD.get().defaultBlockState();
            } else {
                flora = ModBlocks.CRIMSON_CRYSTALLINE_SPIKES.get().defaultBlockState();
            }
            level.setBlock(pos, flora, 2);
            placedAny = true;
        }

        // 2. Crimson Vein Mesh clinging to rocks & slopes
        for (int i = 0; i < 14; i++) {
            int ox = origin.getX() + rand.nextInt(15) - 7;
            int oz = origin.getZ() + rand.nextInt(15) - 7;
            int oy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ox, oz);
            BlockPos pos = new BlockPos(ox, oy, oz);
            if (level.isEmptyBlock(pos) && level.getBlockState(pos.below()).isCollisionShapeFullBlock(level, pos.below())) {
                BlockState mesh = ModBlocks.CRIMSON_VEIN_MESH.get().defaultBlockState()
                        .setValue(CrimsonVeinMeshBlock.getFaceProperty(Direction.DOWN), true);
                level.setBlock(pos, mesh, 2);
                placedAny = true;
            }
        }

        // 3. Rare Crystalline Crimson Cluster (crimson_shard ore)
        if (rand.nextFloat() < 0.45F) {
            int ox = origin.getX() + rand.nextInt(11) - 5;
            int oz = origin.getZ() + rand.nextInt(11) - 5;
            int oy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ox, oz);
            BlockPos pos = new BlockPos(ox, oy, oz);
            if (level.isEmptyBlock(pos) && isCorruptedSurface(level.getBlockState(pos.below()))) {
                level.setBlock(pos, ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get().defaultBlockState(), 2);
                placedAny = true;
            }
        }

        // 4. Corrupted Hive Pillar (3-6 blocks tall)
        if (rand.nextFloat() < 0.28F) {
            int ox = origin.getX() + rand.nextInt(9) - 4;
            int oz = origin.getZ() + rand.nextInt(9) - 4;
            int oy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ox, oz);
            BlockPos base = new BlockPos(ox, oy, oz);
            if (level.isEmptyBlock(base) && isCorruptedSurface(level.getBlockState(base.below()))) {
                int h = 3 + rand.nextInt(4);
                for (int y = 0; y < h; y++) {
                    level.setBlock(base.above(y), ModBlocks.CORRUPTED_HIVE_PILLAR.get().defaultBlockState(), 2);
                }
                if (rand.nextBoolean()) {
                    level.setBlock(base.above(h), ModBlocks.CRIMSON_SPORE_POD.get().defaultBlockState(), 2);
                }
                placedAny = true;
            }
        }

        // 5. Spore Geyser inserted into ground
        if (rand.nextFloat() < 0.22F) {
            int ox = origin.getX() + rand.nextInt(9) - 4;
            int oz = origin.getZ() + rand.nextInt(9) - 4;
            int oy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ox, oz);
            BlockPos ground = new BlockPos(ox, oy - 1, oz);
            if (isCorruptedSurface(level.getBlockState(ground))) {
                level.setBlock(ground, ModBlocks.SPORE_GEYSER.get().defaultBlockState(), 2);
                placedAny = true;
            }
        }

        // 6. Half-buried Fossilized Rib Arch
        if (rand.nextFloat() < 0.14F) {
            int ox = origin.getX() + rand.nextInt(7) - 3;
            int oz = origin.getZ() + rand.nextInt(7) - 3;
            int oy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ox, oz);
            BlockPos base = new BlockPos(ox, oy, oz);
            if (level.isEmptyBlock(base) && isCorruptedSurface(level.getBlockState(base.below()))) {
                BlockState ribY = ModBlocks.CORRUPTED_FOSSILIZED_RIB.get().defaultBlockState();
                BlockState ribX = ribY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
                level.setBlock(base, ribY, 2);
                level.setBlock(base.above(), ribY, 2);
                level.setBlock(base.above(2).east(), ribX, 2);
                level.setBlock(base.above(2).east(2), ribX, 2);
                level.setBlock(base.above().east(3), ribY, 2);
                level.setBlock(base.east(3), ribY, 2);
                placedAny = true;
            }
        }

        return placedAny;
    }

    private static boolean isCorruptedSurface(BlockState state) {
        return state.is(ModBlocks.CORRUPTED_REGOLITH.get())
                || state.is(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get())
                || state.is(ModBlocks.CRIMSON_BIOMASS_BLOCK.get())
                || state.is(ModBlocks.CORRUPTED_LUNAR_BASALT.get())
                || state.is(ModBlocks.INFESTED_ANORTHOSITE.get());
    }
}
