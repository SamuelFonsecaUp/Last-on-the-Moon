package com.samtche.lastonthemoon.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * Shared energy distribution helper for generators and machines (B-28).
 */
public final class EnergyHelper {
    private EnergyHelper() {
    }

    public static void pushEnergyToNeighbors(
            BlockEntity owner,
            Level level,
            AbstractMachineBlockEntity.ModEnergyStorage storage,
            int maxPushPerFace,
            @Nullable Direction excludedFace) {
        if (storage.getEnergyStored() <= 0) {
            return;
        }
        BlockPos pos = owner.getBlockPos();
        for (Direction dir : Direction.values()) {
            if (dir == excludedFace) {
                continue;
            }
            BlockPos neighborPos = pos.relative(dir);
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighborPos, dir.getOpposite());
            if (target != null && target.canReceive()) {
                int toSend = Math.min(maxPushPerFace, storage.getEnergyStored());
                int accepted = target.receiveEnergy(toSend, false);
                if (accepted > 0) {
                    storage.extractInternal(accepted);
                    owner.setChanged();
                }
            }
        }
    }
}
