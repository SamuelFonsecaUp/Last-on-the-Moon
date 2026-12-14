package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import com.samtche.lastonthemoon.block.state.OxygenSealerState;
import com.samtche.lastonthemoon.client.OxygenSealerVisuals;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Directional Oxygen Sealer machine block with visual SEALER_STATE (unsealed / pressurizing / sealed).
 */
public class OxygenSealerBlock extends SimpleMachineBlock {
    public static final EnumProperty<OxygenSealerState> SEALER_STATE =
            EnumProperty.create("sealer_state", OxygenSealerState.class);

    public OxygenSealerBlock(Properties properties) {
        super(properties, OxygenSealerBlockEntity::new);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false)
                .setValue(SEALER_STATE, OxygenSealerState.UNSEALED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, SEALER_STATE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.isClientSide() && level instanceof ClientLevel clientLevel) {
            boolean running = state.getValue(POWERED)
                    && state.getValue(SEALER_STATE) != OxygenSealerState.UNSEALED;
            OxygenSealerVisuals.particles(clientLevel, pos, running);
        }
    }
}
