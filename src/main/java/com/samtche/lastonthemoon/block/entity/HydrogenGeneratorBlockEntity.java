package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.HydrogenGeneratorBlock;
import com.samtche.lastonthemoon.config.ModServerConfig;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tier 1/2 Active Generator — Hydrogen Generator:
 * Burns hydrogen_cell produced by the Electrolyzer to generate 80 FE/t.
 */
public class HydrogenGeneratorBlockEntity extends AbstractMachineBlockEntity {
    private static final int FE_PER_TICK = 80;
    private static final int BURN_TIME_PER_CELL = 200;

    private int burnTicks = 0;

    public HydrogenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HYDROGEN_GENERATOR.get(), pos, state, 40_000, 0, 400, 1);
    }

    public int getBurnTicks() {
        return burnTicks;
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.HYDROGEN_GENERATOR;
    }

    @Override
    protected int getMachineSyncData(int index) {
        return switch (index) {
            case MachineMenu.DATA_PROGRESS -> burnTicks;
            case MachineMenu.DATA_MAX_PROGRESS -> BURN_TIME_PER_CELL;
            default -> 0;
        };
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HydrogenGeneratorBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        if (be.burnTicks <= 0 && be.energyStorage.getEnergyStored() < be.energyStorage.getMaxEnergyStored()) {
            ItemStack fuel = be.itemHandler.getStackInSlot(0);
            if (fuel.is(ModItems.HYDROGEN_CELL.get())) {
                be.itemHandler.extractItem(0, 1, false);
                be.burnTicks = BURN_TIME_PER_CELL;
                be.setChanged();
            }
        }
        if (be.burnTicks > 0) {
            be.burnTicks--;
            be.energyStorage.addInternal(ModServerConfig.hydrogenGeneratorFe());
            be.setChanged();
        }
        boolean isLit = be.burnTicks > 0;
        if (state.hasProperty(HydrogenGeneratorBlock.LIT)
                && state.getValue(HydrogenGeneratorBlock.LIT) != isLit) {
            level.setBlock(pos, state.setValue(com.samtche.lastonthemoon.block.HydrogenGeneratorBlock.LIT, isLit), 3);
        }
        be.pushEnergyToNeighbors(level, 250);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("BurnTicks", burnTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        burnTicks = tag.getInt("BurnTicks");
    }
}
