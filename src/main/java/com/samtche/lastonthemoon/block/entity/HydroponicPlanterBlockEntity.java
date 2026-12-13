package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stage 3 O2 Production — UV Hydroponic Planter:
 * Requires being inside an active PRESSURIZED room AND 20 FE/t for its UV lamp.
 * Continuously grows seeds/moss and feeds +5 mB/t of O2 into the sealed room.
 */
public class HydroponicPlanterBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_SEED = 0;
    public static final int SLOT_OUTPUT = 1;
    private static final int FE_PER_TICK = 20;
    private static final int O2_PER_TICK = 5;
    private static final int GROW_TIME = 200;

    private int progress = 0;
    private boolean active = false;

    public HydroponicPlanterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HYDROPONIC_PLANTER.get(), pos, state, 20_000, 400, 0, 2);
    }

    public boolean isActive() {
        return active;
    }

    public int getProgress() {
        return progress;
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.HYDROPONIC_PLANTER;
    }

    @Override
    protected int getMachineSyncData(int index) {
        return switch (index) {
            case MachineMenu.DATA_PROGRESS -> progress;
            case MachineMenu.DATA_MAX_PROGRESS -> GROW_TIME;
            case MachineMenu.DATA_STATUS -> active ? 1 : 0;
            default -> 0;
        };
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HydroponicPlanterBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        ItemStack seed = be.itemHandler.getStackInSlot(SLOT_SEED);
        boolean hasCrop = isValidCrop(seed);
        // The planter is a solid block, so it is never part of the room's air itself: ask by its neighbors (B-04).
        boolean pressurized = OxygenSealerBlockEntity.isBlockInPressurizedRoom(level, pos);

        if (!hasCrop || !pressurized || be.energyStorage.getEnergyStored() < FE_PER_TICK) {
            be.active = false;
            return;
        }

        be.active = true;
        be.energyStorage.extractInternal(FE_PER_TICK);
        OxygenSealerBlockEntity.feedOxygenToRoom(level, pos, O2_PER_TICK);

        be.progress++;
        if (be.progress >= GROW_TIME) {
            be.progress = 0;
            ItemStack yield = getCropYield(seed);
            ItemStack out = be.itemHandler.getStackInSlot(SLOT_OUTPUT);
            if (out.isEmpty()) {
                be.itemHandler.setStackInSlot(SLOT_OUTPUT, yield);
            } else if (ItemStack.isSameItemSameComponents(out, yield) && out.getCount() + yield.getCount() <= out.getMaxStackSize()) {
                out.grow(yield.getCount());
            }
        }
        be.setChanged();
    }

    public static boolean isValidCrop(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.WHEAT_SEEDS) || stack.is(Items.CARROT)
                || stack.is(Items.POTATO) || stack.is(ModBlocks.LUNAR_MOSS.get().asItem()));
    }

    private static ItemStack getCropYield(ItemStack seed) {
        if (seed.is(Items.WHEAT_SEEDS)) {
            return new ItemStack(Items.WHEAT, 2);
        }
        if (seed.is(Items.CARROT)) {
            return new ItemStack(Items.CARROT, 2);
        }
        if (seed.is(Items.POTATO)) {
            return new ItemStack(Items.POTATO, 2);
        }
        return new ItemStack(ModBlocks.LUNAR_MOSS.get().asItem(), 1);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        tag.putBoolean("Active", active);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        active = tag.getBoolean("Active");
    }
}
