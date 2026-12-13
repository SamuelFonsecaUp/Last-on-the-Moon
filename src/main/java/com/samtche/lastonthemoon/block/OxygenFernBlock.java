package com.samtche.lastonthemoon.block;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bioluminescent subterranean lunar fern that emits rising oxygen bubbles
 * and passively replenishes nearby players' oxygen reserves.
 */
public class OxygenFernBlock extends BushBlock {
    public static final MapCodec<OxygenFernBlock> CODEC = simpleCodec(OxygenFernBlock::new);
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);

    public OxygenFernBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(level, pos);
        return SHAPE.move(offset.x, offset.y, offset.z);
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
        if (random.nextInt(6) == 0) {
            Vec3 offset = state.getOffset(level, pos);
            double x = pos.getX() + 0.5 + offset.x + (random.nextDouble() - 0.5) * 0.4;
            double y = pos.getY() + 0.75;
            double z = pos.getZ() + 0.5 + offset.z + (random.nextDouble() - 0.5) * 0.4;
            level.addParticle(ParticleTypes.BUBBLE_POP, x, y, z, 0.0, 0.04, 0.0);
        }
    }
}
