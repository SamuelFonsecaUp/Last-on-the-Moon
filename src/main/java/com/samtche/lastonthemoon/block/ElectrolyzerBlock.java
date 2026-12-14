package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.block.entity.ElectrolyzerBlockEntity;
import com.samtche.lastonthemoon.client.ElectrolyzerVisuals;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Animated GeckoLib Electrolyzer block extending SimpleMachineBlock.
 * Uses ENTITYBLOCK_ANIMATED rendering and emits side chemical particles when active.
 */
public class ElectrolyzerBlock extends SimpleMachineBlock {
    public ElectrolyzerBlock(Properties properties) {
        super(properties, ElectrolyzerBlockEntity::new);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.isClientSide() && level instanceof ClientLevel clientLevel) {
            ElectrolyzerVisuals.particles(clientLevel, pos,
                    state.getValue(FACING), state.getValue(POWERED));
        }
    }
}
