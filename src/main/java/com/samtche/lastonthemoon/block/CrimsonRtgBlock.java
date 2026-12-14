package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.block.entity.CrimsonRtgGeneratorBlockEntity;
import com.samtche.lastonthemoon.registry.ModParticles;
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
 * Directional Crimson RTG Generator block with active LIT crimson core,
 * thermal radiator spore/spark particles, and subtle reactor hum.
 */
public class CrimsonRtgBlock extends SimpleMachineBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public CrimsonRtgBlock(Properties properties) {
        super(properties, CrimsonRtgGeneratorBlockEntity::new);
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
                    SoundSource.BLOCKS, 0.35F, 0.75F, false);
        }

        if (random.nextInt(4) == 0) {
            level.addParticle(ModParticles.SPORE_SMOKE.get(),
                    x + (random.nextDouble() - 0.5) * 0.35, y, z + (random.nextDouble() - 0.5) * 0.35,
                    0.0, 0.02, 0.0);
        }
        if (random.nextInt(5) == 0) {
            level.addParticle(ParticleTypes.LAVA,
                    x + (random.nextDouble() - 0.5) * 0.25, pos.getY() + 0.55, z + (random.nextDouble() - 0.5) * 0.25,
                    0.0, 0.01, 0.0);
        }
    }
}
