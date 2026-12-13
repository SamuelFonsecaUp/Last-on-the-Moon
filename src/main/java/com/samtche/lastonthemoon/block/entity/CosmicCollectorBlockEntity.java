package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.config.ModServerConfig;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tier 1 Passive Energy Generator — Cosmic Radiation Collector:
 * Does NOT depend on solar daylight; only checks open sky access (canSeeSky)
 * to generate a continuous 15 FE/t from cosmic particles and radiation.
 */
public class CosmicCollectorBlockEntity extends AbstractMachineBlockEntity {
    private static final int FE_PER_TICK = 15;

    public CosmicCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COSMIC_COLLECTOR.get(), pos, state, 20_000, 0, 200, 0);
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.COSMIC_COLLECTOR;
    }

    @Override
    protected int getMachineSyncData(int index) {
        if (index == MachineMenu.DATA_STATUS && level != null) {
            return level.canSeeSky(worldPosition.above()) ? 1 : 0;
        }
        return 0;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CosmicCollectorBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        if (level.canSeeSky(pos.above())) {
            be.energyStorage.addInternal(ModServerConfig.cosmicCollectorFe());
            be.setChanged();
        }
        be.pushEnergyToNeighbors(level, 100);
    }
}
