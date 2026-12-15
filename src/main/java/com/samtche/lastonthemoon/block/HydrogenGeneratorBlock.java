package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.block.entity.HydrogenGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Directional Hydrogen Generator block with active LIT cyan visor,
 * subtle turbine/conduit sound, and top relief-valve vapor/spark particles.
 */
public class HydrogenGeneratorBlock extends SimpleMachineBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public HydrogenGeneratorBlock(Properties properties) {
        super(properties, HydrogenGeneratorBlockEntity::new);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false)
                .setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, LIT);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.02;
        double z = pos.getZ() + 0.5;

        if (random.nextDouble() < 0.08) {
            level.playLocalSound(x, pos.getY() + 0.5, z, SoundEvents.BEACON_AMBIENT,
                    SoundSource.BLOCKS, 0.35F, 1.5F, false);
        }

        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.CLOUD,
                    x + (random.nextDouble() - 0.5) * 0.25, y, z + (random.nextDouble() - 0.5) * 0.25,
                    0.0, 0.025, 0.0);
        }
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    x + (random.nextDouble() - 0.5) * 0.3, pos.getY() + 0.55, z + (random.nextDouble() - 0.5) * 0.3,
                    0.0, 0.01, 0.0);
        }
    }
}
