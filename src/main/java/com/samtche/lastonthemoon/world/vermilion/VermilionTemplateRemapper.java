package com.samtche.lastonthemoon.world.vermilion;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.block.CrimsonResonancePortalBlock;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * StructureProcessor that remaps provisional vanilla placeholder blocks in selene07_entrance.nbt
 * and crimson_nest.nbt into Last on the Moon aerospace, lunar, portal, and gate blocks.
 */
public final class VermilionTemplateRemapper extends StructureProcessor {
    private final boolean isNest;
    private final boolean gateUnlocked;

    public VermilionTemplateRemapper(boolean isNest, boolean gateUnlocked) {
        this.isNest = isNest;
        this.gateUnlocked = gateUnlocked;
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(
            LevelReader level,
            BlockPos offset,
            BlockPos pos,
            StructureTemplate.StructureBlockInfo blockInfo,
            StructureTemplate.StructureBlockInfo relativeBlockInfo,
            StructurePlaceSettings settings) {
        BlockPos local = blockInfo.pos();
        BlockState remapped = isNest
                ? remapNestBlock(blockInfo, local, gateUnlocked)
                : remapStationBlock(blockInfo, local, settings.getRotation());
        return new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), remapped, null);
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.RULE;
    }

    public static BlockState remapStationBlock(StructureTemplate.StructureBlockInfo info, BlockPos localPos, Rotation rotation) {
        Block block = info.state().getBlock();
        if (block == Blocks.RED_STAINED_GLASS
                && CrimsonNestMarkers.isInsideLocalBox(localPos, CrimsonNestMarkers.ENTRY_PORTAL_MIN, CrimsonNestMarkers.ENTRY_PORTAL_MAX)) {
            Direction.Axis axis = (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90)
                    ? Direction.Axis.Z : Direction.Axis.X;
            return ModBlocks.CRIMSON_RESONANCE_PORTAL.get().defaultBlockState()
                    .setValue(CrimsonResonancePortalBlock.AXIS, axis);
        }
        return remapCommon(block);
    }

    public static BlockState remapNestBlock(StructureTemplate.StructureBlockInfo info, BlockPos localPos, boolean gateUnlocked) {
        Block block = info.state().getBlock();
        if (block == Blocks.RED_STAINED_GLASS
                && CrimsonNestMarkers.isInsideLocalBox(localPos, CrimsonNestMarkers.NEST_RETURN_PORTAL_MIN, CrimsonNestMarkers.NEST_RETURN_PORTAL_MAX)) {
            return ModBlocks.CRIMSON_RESONANCE_PORTAL.get().defaultBlockState()
                    .setValue(CrimsonResonancePortalBlock.AXIS, Direction.Axis.X);
        }
        if (CrimsonNestMarkers.isInsideLocalBox(localPos, CrimsonNestMarkers.NEST_GATE_MIN, CrimsonNestMarkers.NEST_GATE_MAX)) {
            return gateUnlocked ? Blocks.AIR.defaultBlockState() : ModBlocks.CORRUPTED_ARENA_GATE.get().defaultBlockState();
        }
        return remapCommon(block);
    }

    private static BlockState remapCommon(Block block) {
        if (block == Blocks.WHITE_CONCRETE) {
            return ModBlocks.HULL_PLATING_WHITE.get().defaultBlockState();
        }
        if (block == Blocks.GRAY_CONCRETE) {
            return ModBlocks.HULL_PLATING_DARK.get().defaultBlockState();
        }
        if (block == Blocks.LIGHT_GRAY_CONCRETE || block == Blocks.CYAN_TERRACOTTA) {
            return ModBlocks.REINFORCED_HULL_CLADDING.get().defaultBlockState();
        }
        if (block == Blocks.POLISHED_ANDESITE) {
            return ModBlocks.POLISHED_LUNAR_BASALT.get().defaultBlockState();
        }
        if (block == Blocks.POLISHED_DEEPSLATE) {
            return ModBlocks.LUNAR_BASALT_BRICKS.get().defaultBlockState();
        }
        if (block == Blocks.DEEPSLATE) {
            return ModBlocks.LUNAR_BASALT.get().defaultBlockState();
        }
        if (block == Blocks.COBBLED_DEEPSLATE) {
            return ModBlocks.LUNAR_COBBLESTONE.get().defaultBlockState();
        }
        if (block == Blocks.SMOOTH_BASALT) {
            return ModBlocks.CORRUPTED_LUNAR_BASALT.get().defaultBlockState();
        }
        if (block == Blocks.SEA_LANTERN) {
            return ModBlocks.LUNAR_LIGHT_PANEL.get().defaultBlockState();
        }
        if (block == Blocks.RED_TERRACOTTA || block == Blocks.REDSTONE_BLOCK) {
            return ModBlocks.CRIMSON_BIOMASS_BLOCK.get().defaultBlockState();
        }
        if (block == Blocks.RED_STAINED_GLASS) {
            return ModBlocks.CORRUPTED_LUNAR_ICE.get().defaultBlockState();
        }
        if (block == Blocks.CUT_COPPER) {
            return ModBlocks.TITANIUM_BLOCK.get().defaultBlockState();
        }
        return block.defaultBlockState();
    }
}
