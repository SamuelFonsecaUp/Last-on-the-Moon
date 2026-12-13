package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stage 2 O2 Production — Electrostatic Separator:
 * Consumes 90 FE/t to extract O2 from lunar_regolith or raw_ilmenite,
 * yielding titanium_iron_alloy_ingot (from Ilmenite) or raw_lunar_quartz + rare helium_3_cell (from Regolith).
 */
public class ElectrostaticSeparatorBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUT_MAIN = 1;
    public static final int SLOT_OUT_RARE = 2;
    private static final int FE_PER_TICK = 90;
    private static final int PROCESS_TIME = 120;

    private int progress = 0;

    public ElectrostaticSeparatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROSTATIC_SEPARATOR.get(), pos, state, 40_000, 800, 0, 3);
    }

    public int getProgress() {
        return progress;
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.ELECTROSTATIC_SEPARATOR;
    }

    @Override
    protected int getMachineSyncData(int index) {
        return switch (index) {
            case MachineMenu.DATA_PROGRESS -> progress;
            case MachineMenu.DATA_MAX_PROGRESS -> PROCESS_TIME;
            default -> 0;
        };
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ElectrostaticSeparatorBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        ItemStack input = be.itemHandler.getStackInSlot(SLOT_INPUT);
        boolean isIlmenite = input.is(ModItems.RAW_ILMENITE.get());
        boolean isRegolith = input.is(ModBlocks.LUNAR_REGOLITH.get().asItem());
        if (!isIlmenite && !isRegolith) {
            be.progress = 0;
            return;
        }

        ItemStack mainResult = isIlmenite
                ? new ItemStack(ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                : new ItemStack(ModItems.RAW_LUNAR_QUARTZ.get());

        ItemStack existingMain = be.itemHandler.getStackInSlot(SLOT_OUT_MAIN);
        if (!existingMain.isEmpty() && (!ItemStack.isSameItemSameComponents(existingMain, mainResult)
                || existingMain.getCount() >= existingMain.getMaxStackSize())) {
            return;
        }

        if (be.energyStorage.getEnergyStored() >= FE_PER_TICK) {
            be.energyStorage.extractInternal(FE_PER_TICK);
            be.progress++;
            if (be.progress >= PROCESS_TIME) {
                be.progress = 0;
                be.itemHandler.extractItem(SLOT_INPUT, 1, false);
                if (existingMain.isEmpty()) {
                    be.itemHandler.setStackInSlot(SLOT_OUT_MAIN, mainResult);
                } else {
                    existingMain.grow(1);
                }
                // Extract O2 directly from lunar rock into sealed room
                OxygenSealerBlockEntity.feedOxygenToRoom(level, pos, 500);

                // Rare Helium-3 extraction from Lunar Regolith (15% chance)
                if (isRegolith && level.random.nextFloat() < 0.15F) {
                    ItemStack rare = be.itemHandler.getStackInSlot(SLOT_OUT_RARE);
                    if (rare.isEmpty()) {
                        be.itemHandler.setStackInSlot(SLOT_OUT_RARE, new ItemStack(ModItems.HELIUM_3_CELL.get()));
                    } else if (rare.is(ModItems.HELIUM_3_CELL.get()) && rare.getCount() < rare.getMaxStackSize()) {
                        rare.grow(1);
                    }
                }
            }
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
    }
}
