package com.samtche.lastonthemoon.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreader;

/**
 * Multi-face crimson vein mesh that clings organically to vertical and horizontal rock faces.
 */
public class CrimsonVeinMeshBlock extends MultifaceBlock {
    public static final MapCodec<CrimsonVeinMeshBlock> CODEC = simpleCodec(CrimsonVeinMeshBlock::new);
    private final MultifaceSpreader spreader = new MultifaceSpreader(this);

    public CrimsonVeinMeshBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MultifaceBlock> codec() {
        return CODEC;
    }

    @Override
    public MultifaceSpreader getSpreader() {
        return spreader;
    }
}
