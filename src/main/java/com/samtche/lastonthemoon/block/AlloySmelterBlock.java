package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.block.entity.AlloySmelterBlockEntity;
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
 * Directional Arc Alloy Smelter block with active LIT plasma chamber, crackle sound,
 * and flame/smoke particles while smelting.
 */
public class AlloySmelterBlock extends SimpleMachineBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public AlloySmelterBlock(Properties properties) {
        super(properties, AlloySmelterBlockEntity::new);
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
        double y = pos.getY() + 0.45;
        double z = pos.getZ() + 0.5;

        if (random.nextDouble() < 0.12) {
            level.playLocalSound(x, y, z, SoundEvents.BLASTFURNACE_FIRE_CRACKLE,
                    SoundSource.BLOCKS, 0.8F, 0.9F, false);
        }

        Direction facing = state.getValue(FACING);
        Direction.Axis axis = facing.getAxis();
        double offset = random.nextDouble() * 0.4 - 0.2;
        double dx = axis == Direction.Axis.X ? facing.getStepX() * 0.52 : offset;
        double dz = axis == Direction.Axis.Z ? facing.getStepZ() * 0.52 : offset;

        level.addParticle(ParticleTypes.FLAME, x + dx, y, z + dz, 0.0, 0.005, 0.0);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 1.02, z, 0.0, 0.02, 0.0);
        }
    }
}
