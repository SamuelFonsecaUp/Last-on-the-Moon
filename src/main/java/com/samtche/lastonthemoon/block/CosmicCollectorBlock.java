package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.block.entity.CosmicCollectorBlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Animated GeckoLib Cosmic Collector block extending SimpleMachineBlock.
 */
public class CosmicCollectorBlock extends SimpleMachineBlock {
    public CosmicCollectorBlock(Properties properties) {
        super(properties, CosmicCollectorBlockEntity::new);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }
}
