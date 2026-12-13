package com.samtche.lastonthemoon.worldgen.structure;

import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/**
 * Procedural Lunar Research Outpost ruin made of basalt bricks, hull plating,
 * connected lunar glass, titanium blocks, and ancient scrap.
 */
public class LunarOutpostPiece extends StructurePiece {
    private static final int WIDTH = 9;
    private static final int HEIGHT = 7;
    private static final int DEPTH = 9;

    public LunarOutpostPiece(BlockPos origin) {
        super(ModStructures.LUNAR_OUTPOST_PIECE.get(), 0, new BoundingBox(
                origin.getX(), origin.getY(), origin.getZ(),
                origin.getX() + WIDTH - 1, origin.getY() + HEIGHT - 1, origin.getZ() + DEPTH - 1
        ));
    }

    public LunarOutpostPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.LUNAR_OUTPOST_PIECE.get(), tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
        BlockState basalt = ModBlocks.LUNAR_BASALT.get().defaultBlockState();
        BlockState polished = ModBlocks.POLISHED_LUNAR_BASALT.get().defaultBlockState();
        BlockState bricks = ModBlocks.LUNAR_BASALT_BRICKS.get().defaultBlockState();
        BlockState cracked = ModBlocks.CRACKED_LUNAR_BASALT_BRICKS.get().defaultBlockState();
        BlockState hull = ModBlocks.REINFORCED_HULL_CLADDING.get().defaultBlockState();
        BlockState titanium = ModBlocks.TITANIUM_BLOCK.get().defaultBlockState();
        BlockState scrap = ModBlocks.ANCIENT_SCRAP_BLOCK.get().defaultBlockState();
        BlockState glass = ModBlocks.LUNAR_GLASS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // Foundation support downward into uneven terrain
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                fillColumnDown(level, basalt, x, -1, z, box);
                placeBlock(level, polished, x, 0, z, box);
            }
        }

        // Clear interior & build walls (partially ruined)
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    boolean isWall = x == 0 || x == WIDTH - 1 || z == 0 || z == DEPTH - 1;
                    if (!isWall) {
                        placeBlock(level, air, x, y, z, box);
                        continue;
                    }
                    // Entryway on south side
                    if (z == DEPTH - 1 && x >= 3 && x <= 5 && y <= 2) {
                        placeBlock(level, air, x, y, z, box);
                        continue;
                    }
                    // Connected glass windows on sides
                    if (y == 2 && ((x == 0 || x == WIDTH - 1) && z >= 3 && z <= 5
                            || (z == 0) && x >= 3 && x <= 5)) {
                        placeBlock(level, glass, x, y, z, box);
                        continue;
                    }
                    // Corner pillars in reinforced hull plating
                    if ((x == 0 || x == WIDTH - 1) && (z == 0 || z == DEPTH - 1)) {
                        placeBlock(level, hull, x, y, z, box);
                        continue;
                    }
                    // Ruined upper edge
                    if (y == 4 && random.nextFloat() < 0.35F) {
                        placeBlock(level, air, x, y, z, box);
                    } else {
                        placeBlock(level, random.nextFloat() < 0.3F ? cracked : bricks, x, y, z, box);
                    }
                }
            }
        }

        // Partial roof + antenna mast
        for (int x = 1; x < WIDTH - 1; x++) {
            for (int z = 1; z < DEPTH - 1; z++) {
                if (random.nextFloat() < 0.65F) {
                    placeBlock(level, hull, x, 5, z, box);
                }
            }
        }
        placeBlock(level, titanium, 2, 5, 2, box);
        placeBlock(level, titanium, 2, 6, 2, box);

        // Interior salvage & supply chest
        placeBlock(level, scrap, 1, 1, 1, box);
        placeBlock(level, scrap, 2, 1, 1, box);
        placeBlock(level, titanium, 7, 1, 1, box);
        createChest(level, box, random, 6, 1, 1, BuiltInLootTables.SIMPLE_DUNGEON);
    }
}
