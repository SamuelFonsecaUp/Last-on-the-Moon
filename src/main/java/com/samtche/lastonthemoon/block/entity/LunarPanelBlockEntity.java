package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.world.atmosphere.LunarEnvironmentHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * BlockEntity for {@code lunar_panel}: generates up to 64 FE/t under open daytime sky,
 * stores up to 32,000 FE, and pushes up to 256 FE/t to adjacent receivers/cables (excluding UP).
 */
public class LunarPanelBlockEntity extends BlockEntity {
    public static final int CAPACITY = 32_000;
    public static final int MAX_EXTRACT = 256;
    public static final int PEAK_GENERATION = 64;

    private final AbstractMachineBlockEntity.ModEnergyStorage energyStorage =
            new AbstractMachineBlockEntity.ModEnergyStorage(CAPACITY, 0, MAX_EXTRACT);
    private int lastGenerationRate = 0;

    public LunarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LUNAR_PANEL.get(), pos, state);
    }

    public AbstractMachineBlockEntity.ModEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public int getLastGenerationRate() {
        return lastGenerationRate;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LunarPanelBlockEntity be) {
        int generated = be.computeSolarGeneration(level, pos);
        be.lastGenerationRate = generated;
        if (generated > 0 && be.energyStorage.getEnergyStored() < CAPACITY) {
            be.energyStorage.addInternal(generated);
            be.setChanged();
        }
        be.pushEnergyToNeighbors(level);
    }

    private int computeSolarGeneration(Level level, BlockPos pos) {
        if (!level.canSeeSky(pos.above())) {
            return 0;
        }
        float sunAngle = level.getTimeOfDay(1.0F);
        double cos = Math.cos(sunAngle * Math.PI * 2.0);
        int baseRate;
        if (cos > 0.0) {
            baseRate = Math.max(24, (int) Math.round(PEAK_GENERATION * cos));
        } else {
            // Ambient lunar/cosmic generation at night under open sky
            baseRate = 16;
        }
        if (!LunarEnvironmentHelper.isMoon(level) && (level.isRaining() || level.isThundering())) {
            return Math.max(4, baseRate / 2);
        }
        return baseRate;
    }

    private void pushEnergyToNeighbors(Level level) {
        if (energyStorage.getEnergyStored() <= 0) {
            return;
        }
        for (Direction dir : Direction.values()) {
            if (dir == Direction.UP) {
                continue;
            }
            BlockPos neighborPos = worldPosition.relative(dir);
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighborPos, dir.getOpposite());
            if (target != null && target.canReceive()) {
                int toSend = Math.min(MAX_EXTRACT, energyStorage.getEnergyStored());
                int accepted = target.receiveEnergy(toSend, false);
                if (accepted > 0) {
                    energyStorage.extractInternal(accepted);
                    setChanged();
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergy(tag.getInt("Energy"));
    }
}
