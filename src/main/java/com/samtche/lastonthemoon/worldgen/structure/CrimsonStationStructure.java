package com.samtche.lastonthemoon.worldgen.structure;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Natural surface Selene-07 Crimson Entrance Station (17x8x17) housing the Crimson Resonance Portal.
 */
public class CrimsonStationStructure extends Structure {
    public static final MapCodec<CrimsonStationStructure> CODEC = simpleCodec(CrimsonStationStructure::new);

    public CrimsonStationStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int y = context.chunkGenerator().getFirstOccupiedHeight(
                x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState()
        );
        int clampedY = Math.max(48, y);
        BlockPos origin = new BlockPos(x - 8, clampedY, z - 8);
        Rotation rotation = Rotation.getRandom(context.random());
        return Optional.of(new GenerationStub(origin, builder ->
                builder.addPiece(new CrimsonStationPiece(context.structureTemplateManager(), origin, rotation))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.CRIMSON_STATION_TYPE.get();
    }
}
