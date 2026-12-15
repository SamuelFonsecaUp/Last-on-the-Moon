package com.samtche.lastonthemoon.worldgen.structure;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.CrimsonPortalBlockEntity;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModStructures;
import com.samtche.lastonthemoon.world.vermilion.CrimsonNestMarkers;
import com.samtche.lastonthemoon.world.vermilion.VermilionTemplateRemapper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Optional;

/**
 * Places selene07_entrance.nbt (17x8x17) with real Last on the Moon aerospace/crimson blocks,
 * terrain foundation, and bound Crimson Resonance Portal blocks.
 */
public class CrimsonStationPiece extends StructurePiece {
    private static final ResourceLocation TEMPLATE_ID = LunaDesolate.id("vermilion/selene07_entrance");

    private final BlockPos origin;
    private final Rotation rotation;

    public CrimsonStationPiece(StructureTemplateManager manager, BlockPos origin, Rotation rotation) {
        super(ModStructures.CRIMSON_STATION_PIECE.get(), 0, computeBoundingBox(origin, rotation));
        this.origin = origin;
        this.rotation = rotation;
    }

    public CrimsonStationPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.CRIMSON_STATION_PIECE.get(), tag);
        this.origin = BlockPos.of(tag.getLong("StationOrigin"));
        Rotation rot = Rotation.NONE;
        try {
            rot = Rotation.valueOf(tag.getString("StationRotation"));
        } catch (IllegalArgumentException ignored) {
        }
        this.rotation = rot;
    }

    private static BoundingBox computeBoundingBox(BlockPos origin, Rotation rotation) {
        BlockPos cornerA = CrimsonNestMarkers.transform(origin, rotation, BlockPos.ZERO);
        BlockPos cornerB = CrimsonNestMarkers.transform(origin, rotation,
                new BlockPos(CrimsonNestMarkers.ENTRY_SIZE_X - 1, CrimsonNestMarkers.ENTRY_SIZE_Y - 1, CrimsonNestMarkers.ENTRY_SIZE_Z - 1));
        return BoundingBox.fromCorners(cornerA, cornerB);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putLong("StationOrigin", origin.asLong());
        tag.putString("StationRotation", rotation.name());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
        Optional<StructureTemplate> opt = level.getLevel().getStructureManager().get(TEMPLATE_ID);
        if (opt.isEmpty()) {
            return;
        }
        StructureTemplate template = opt.get();
        BlockState foundation = ModBlocks.LUNAR_BASALT.get().defaultBlockState();
        ResourceLocation dimId = level.getLevel().dimension().location();

        // Ground support under the 17x17 station footprint
        for (int lx = 0; lx < CrimsonNestMarkers.ENTRY_SIZE_X; lx++) {
            for (int lz = 0; lz < CrimsonNestMarkers.ENTRY_SIZE_Z; lz++) {
                BlockPos floorPos = CrimsonNestMarkers.transform(origin, rotation, new BlockPos(lx, 0, lz));
                if (!box.isInside(floorPos)) {
                    continue;
                }
                BlockPos.MutableBlockPos cursor = floorPos.below().mutable();
                int depth = 0;
                while (cursor.getY() > level.getMinBuildHeight() && depth < 12 && !level.getBlockState(cursor).isSolid()) {
                    level.setBlock(cursor, foundation, Block.UPDATE_CLIENTS);
                    cursor.move(0, -1, 0);
                    depth++;
                }
            }
        }

        net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings settings =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings()
                        .setRotation(rotation)
                        .setBoundingBox(box)
                        .addProcessor(new VermilionTemplateRemapper(false, false));
        template.placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);

        // Bind portal block entities
        for (int lx = CrimsonNestMarkers.ENTRY_PORTAL_MIN.getX(); lx <= CrimsonNestMarkers.ENTRY_PORTAL_MAX.getX(); lx++) {
            for (int ly = CrimsonNestMarkers.ENTRY_PORTAL_MIN.getY(); ly <= CrimsonNestMarkers.ENTRY_PORTAL_MAX.getY(); ly++) {
                for (int lz = CrimsonNestMarkers.ENTRY_PORTAL_MIN.getZ(); lz <= CrimsonNestMarkers.ENTRY_PORTAL_MAX.getZ(); lz++) {
                    BlockPos worldPos = CrimsonNestMarkers.transform(origin, rotation, new BlockPos(lx, ly, lz));
                    if (box.isInside(worldPos) && level.getBlockEntity(worldPos) instanceof CrimsonPortalBlockEntity portalBe) {
                        portalBe.configureAsStationPortal(origin, rotation, dimId);
                    }
                }
            }
        }
    }
}
