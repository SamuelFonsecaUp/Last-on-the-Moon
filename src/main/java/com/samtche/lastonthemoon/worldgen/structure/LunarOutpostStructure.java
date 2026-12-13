package com.samtche.lastonthemoon.worldgen.structure;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Surface ruined Lunar Research Outpost structure.
 */
public class LunarOutpostStructure extends Structure {
    public static final MapCodec<LunarOutpostStructure> CODEC = simpleCodec(LunarOutpostStructure::new);

    public LunarOutpostStructure(StructureSettings settings) {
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
        BlockPos origin = new BlockPos(x - 4, clampedY, z - 4);
        return Optional.of(new GenerationStub(origin, builder -> builder.addPiece(new LunarOutpostPiece(origin))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.LUNAR_OUTPOST_TYPE.get();
    }
}
