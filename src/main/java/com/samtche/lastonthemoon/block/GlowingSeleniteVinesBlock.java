package com.samtche.lastonthemoon.block;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bioluminescent hanging tip of Glowing Selenite Vines that grows downward in lunar caves.
 */
public class GlowingSeleniteVinesBlock extends GrowingPlantHeadBlock {
    public static final MapCodec<GlowingSeleniteVinesBlock> CODEC = simpleCodec(GlowingSeleniteVinesBlock::new);
    private static final VoxelShape SHAPE = Block.box(2.0, 2.0, 2.0, 14.0, 16.0, 14.0);

    public GlowingSeleniteVinesBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.1);
    }

    @Override
    protected MapCodec<? extends GrowingPlantHeadBlock> codec() {
        return CODEC;
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return 1 + random.nextInt(2);
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return state.isAir();
    }

    @Override
    protected Block getBodyBlock() {
        return ModBlocks.GLOWING_SELENITE_VINES_PLANT.get();
    }
}
