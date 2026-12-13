package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.IcicleBlock;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Monitors entities passing underneath the hanging Icicle and triggers its fall.
 */
public class IcicleBlockEntity extends BlockEntity {
    private int tickCounter = 0;

    public IcicleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ICICLE_BE.get(), pos, state);
    }

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getValue(IcicleBlock.TIP)) {
            return;
        }
        tickCounter++;
        if (tickCounter % 8 != 0) {
            return;
        }
        AABB scanBox = new AABB(pos).inflate(1.1, 0.0, 1.1).expandTowards(0.0, -10.0, 0.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, scanBox,
                e -> e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        if (!targets.isEmpty()) {
            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5,
                    6, 0.2, 0.1, 0.2, 0.02);
            IcicleBlock.triggerFall(level, pos);
        }
    }
}
