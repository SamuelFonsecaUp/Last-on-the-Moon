package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Shared base BlockEntity providing NeoForge FE EnergyStorage, ItemStackHandler inventory,
 * NBT persistence, and automatic energy distribution to adjacent receivers.
 */
public abstract class AbstractMachineBlockEntity extends BlockEntity implements MenuProvider {
    protected final ModEnergyStorage energyStorage;
    protected final ItemStackHandler itemHandler;
    protected final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case MachineMenu.DATA_ENERGY -> energyStorage.getEnergyStored();
                case MachineMenu.DATA_MAX_ENERGY -> energyStorage.getMaxEnergyStored();
                default -> getMachineSyncData(index);
            };
        }

        @Override
        public void set(int index, int value) {
            // Synced server -> client only
        }

        @Override
        public int getCount() {
            return MachineMenu.DATA_COUNT;
        }
    };

    protected AbstractMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                         int energyCapacity, int maxReceive, int maxExtract, int slots) {
        super(type, pos, state);
        this.energyStorage = new ModEnergyStorage(energyCapacity, maxReceive, maxExtract);
        this.itemHandler = new ItemStackHandler(slots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public abstract MachineKind getMachineKind();

    protected int getMachineSyncData(int index) {
        return 0;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal(getMachineKind().defaultTitle);
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MachineMenu(containerId, playerInventory, worldPosition, getMachineKind(), itemHandler, menuData);
    }

    public void drops() {
        if (level == null) {
            return;
        }
        SimpleContainer inv = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inv.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(level, worldPosition, inv);
    }

    protected void pushEnergyToNeighbors(Level level, int maxPushPerFace) {
        if (energyStorage.getEnergyStored() <= 0) {
            return;
        }
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = worldPosition.relative(dir);
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighborPos, dir.getOpposite());
            if (target != null && target.canReceive()) {
                int toSend = Math.min(maxPushPerFace, energyStorage.getEnergyStored());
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
        tag.put("Inventory", itemHandler.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergy(tag.getInt("Energy"));
        if (tag.contains("Inventory")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }

    public static class ModEnergyStorage extends EnergyStorage {
        public ModEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract);
        }

        public void setEnergy(int energy) {
            this.energy = Math.max(0, Math.min(capacity, energy));
        }

        public void addInternal(int amount) {
            setEnergy(this.energy + amount);
        }

        public void extractInternal(int amount) {
            setEnergy(this.energy - amount);
        }
    }
}
