package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.worldgen.structure.LunarOutpostPiece;
import com.samtche.lastonthemoon.worldgen.structure.LunarOutpostStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers custom structures and structure pieces for Last on the Moon.
 */
public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, LunaDesolate.MODID);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, LunaDesolate.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<LunarOutpostStructure>> LUNAR_OUTPOST_TYPE =
            STRUCTURE_TYPES.register("lunar_outpost", () -> () -> LunarOutpostStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> LUNAR_OUTPOST_PIECE =
            STRUCTURE_PIECE_TYPES.register("lunar_outpost_piece", () -> LunarOutpostPiece::new);

    public static final DeferredHolder<StructureType<?>, StructureType<com.samtche.lastonthemoon.worldgen.structure.CrimsonStationStructure>> CRIMSON_STATION_TYPE =
            STRUCTURE_TYPES.register("crimson_station", () -> () -> com.samtche.lastonthemoon.worldgen.structure.CrimsonStationStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> CRIMSON_STATION_PIECE =
            STRUCTURE_PIECE_TYPES.register("crimson_station_piece", () -> com.samtche.lastonthemoon.worldgen.structure.CrimsonStationPiece::new);

    private ModStructures() {
    }

    public static void register(IEventBus modEventBus) {
        STRUCTURE_TYPES.register(modEventBus);
        STRUCTURE_PIECE_TYPES.register(modEventBus);
    }
}
