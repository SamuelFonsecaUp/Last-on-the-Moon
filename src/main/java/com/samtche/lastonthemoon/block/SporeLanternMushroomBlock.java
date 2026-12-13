package com.samtche.lastonthemoon.block;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bioluminescent cyan stepped mushroom native to the Subterranean Lunar Forest.
 * Emits bright cyan light and drifting selenite spore particles around its cap.
 */
public class SporeLanternMushroomBlock extends BushBlock {
    public static final MapCodec<SporeLanternMushroomBlock> CODEC = simpleCodec(SporeLanternMushroomBlock::new);
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0),
            Block.box(2.0, 9.0, 2.0, 14.0, 16.0, 14.0)
    );

    public SporeLanternMushroomBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModBlocks.LUNAR_MOSS.get())
                || state.is(ModBlocks.SELENITE_SOIL.get())
                || state.is(ModBlocks.LUNAR_REGOLITH.get())
                || state.is(ModBlocks.LUNAR_BASALT.get())
                || state.is(BlockTags.DIRT);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.75;
            double y = pos.getY() + 0.72 + random.nextDouble() * 0.35;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.75;
            level.addParticle(ModParticles.SELENITE_SPORE.get(), x, y, z, 0.0, 0.015, 0.0);
        }
    }
}
