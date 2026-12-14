package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.block.entity.ElectrostaticSeparatorBlockEntity;
import com.samtche.lastonthemoon.client.ElectrostaticSeparatorVisuals;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Animated GeckoLib Electrostatic Separator block extending SimpleMachineBlock.
 * Uses ENTITYBLOCK_ANIMATED rendering and emits cyan discharge particles when active.
 */
public class ElectrostaticSeparatorBlock extends SimpleMachineBlock {
    public ElectrostaticSeparatorBlock(Properties properties) {
        super(properties, ElectrostaticSeparatorBlockEntity::new);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.isClientSide() && level instanceof ClientLevel clientLevel) {
            ElectrostaticSeparatorVisuals.particles(clientLevel, pos,
                    state.getValue(FACING), state.getValue(POWERED));
        }
    }
}
