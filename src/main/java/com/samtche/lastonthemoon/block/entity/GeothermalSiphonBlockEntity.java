package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.GeothermalSiphonBlock;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModBlocks;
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
 * BlockEntity for {@code geothermal_siphon}: generates 100 FE/t continuously when placed
 * above a {@code geothermal_vent}, stores up to 48,000 FE, and pushes up to 256 FE/t
 * to adjacent receivers/cables (all sides except DOWN).
 */
public class GeothermalSiphonBlockEntity extends BlockEntity {
    public static final int CAPACITY = 48_000;
    public static final int MAX_EXTRACT = 256;
    public static final int GENERATION_RATE = 100;

    private final AbstractMachineBlockEntity.ModEnergyStorage energyStorage =
            new AbstractMachineBlockEntity.ModEnergyStorage(CAPACITY, 0, MAX_EXTRACT);

    public GeothermalSiphonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GEOTHERMAL_SIPHON.get(), pos, state);
    }

    public AbstractMachineBlockEntity.ModEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GeothermalSiphonBlockEntity be) {
        boolean active = level.getBlockState(pos.below()).is(ModBlocks.GEOTHERMAL_VENT.get());
        if (state.getValue(GeothermalSiphonBlock.LIT) != active) {
            level.setBlock(pos, state.setValue(GeothermalSiphonBlock.LIT, active), 3);
        }
        if (active && be.energyStorage.getEnergyStored() < CAPACITY) {
            be.energyStorage.addInternal(GENERATION_RATE);
            be.setChanged();
        }
        be.pushEnergyToNeighbors(level);
    }

    private void pushEnergyToNeighbors(Level level) {
        if (energyStorage.getEnergyStored() <= 0) {
            return;
        }
        for (Direction dir : Direction.values()) {
            if (dir == Direction.DOWN) {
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
