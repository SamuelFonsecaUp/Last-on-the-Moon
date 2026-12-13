package com.samtche.lastonthemoon.menu;

import com.samtche.lastonthemoon.block.entity.AbstractMachineBlockEntity;
import com.samtche.lastonthemoon.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * Unified ContainerMenu for all Last on the Moon machines and generators.
 * Syncs FE energy, Oxygen mB, recipe/burn progress, and machine status via ContainerData.
 */
public class MachineMenu extends AbstractContainerMenu {
    public static final int DATA_COUNT = 7;
    public static final int DATA_ENERGY = 0;
    public static final int DATA_MAX_ENERGY = 1;
    public static final int DATA_OXYGEN = 2;
    public static final int DATA_MAX_OXYGEN = 3;
    public static final int DATA_PROGRESS = 4;
    public static final int DATA_MAX_PROGRESS = 5;
    public static final int DATA_STATUS = 6;

    private final MachineKind kind;
    private final BlockPos blockPos;
    private final ContainerData data;

    public static MachineMenu fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        MachineKind kind = MachineKind.byOrdinal(buf.readVarInt());
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        IItemHandler handler = be instanceof AbstractMachineBlockEntity m
                ? m.getItemHandler()
                : new net.neoforged.neoforge.items.ItemStackHandler(kind.slotCount);
        return new MachineMenu(containerId, playerInventory, pos, kind, handler, new SimpleContainerData(DATA_COUNT));
    }

    public MachineMenu(int containerId, Inventory playerInventory, BlockPos blockPos,
                       MachineKind kind, IItemHandler itemHandler, ContainerData data) {
        super(ModMenuTypes.MACHINE_MENU.get(), containerId);
        this.kind = kind;
        this.blockPos = blockPos;
        this.data = data;
        checkContainerDataCount(data, DATA_COUNT);
        addDataSlots(data);

        addMachineSlots(itemHandler);

        // Player inventory (3 rows)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Hotbar
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    private void addMachineSlots(IItemHandler handler) {
        int count = Math.min(kind.slotCount, handler.getSlots());
        switch (kind) {
            case ELECTROLYZER -> {
                if (count >= 1) addSlot(new SlotItemHandler(handler, 0, 44, 34));  // Input ice/water
                if (count >= 2) addSlot(new SlotItemHandler(handler, 1, 80, 50));  // O2 tank recharge
                if (count >= 3) addSlot(new SlotItemHandler(handler, 2, 116, 34)); // H2 cell output
            }
            case ELECTROSTATIC_SEPARATOR -> {
                if (count >= 1) addSlot(new SlotItemHandler(handler, 0, 44, 34));  // Input regolith/ilmenite
                if (count >= 2) addSlot(new SlotItemHandler(handler, 1, 108, 26)); // Main output
                if (count >= 3) addSlot(new SlotItemHandler(handler, 2, 108, 48)); // Rare He-3 output
            }
            case ALLOY_SMELTER -> {
                if (count >= 1) addSlot(new SlotItemHandler(handler, 0, 36, 26));  // Input A
                if (count >= 2) addSlot(new SlotItemHandler(handler, 1, 36, 48));  // Input B
                if (count >= 3) addSlot(new SlotItemHandler(handler, 2, 112, 26)); // Main output
                if (count >= 4) addSlot(new SlotItemHandler(handler, 3, 112, 48)); // Slag byproduct
            }
            case HYDROPONIC_PLANTER -> {
                if (count >= 1) addSlot(new SlotItemHandler(handler, 0, 48, 34));  // Seed
                if (count >= 2) addSlot(new SlotItemHandler(handler, 1, 112, 34)); // Harvest output
            }
            case OXYGEN_SEALER, HYDROGEN_GENERATOR, CRIMSON_RTG_GENERATOR -> {
                if (count >= 1) addSlot(new SlotItemHandler(handler, 0, 80, 34));  // Center slot
            }
            case COSMIC_COLLECTOR -> {
                // Passive generator: no item slots
            }
        }
    }

    public MachineKind getKind() {
        return kind;
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public int getEnergy() {
        return data.get(DATA_ENERGY);
    }

    public int getMaxEnergy() {
        return Math.max(1, data.get(DATA_MAX_ENERGY));
    }

    public int getOxygen() {
        return data.get(DATA_OXYGEN);
    }

    public int getMaxOxygen() {
        return Math.max(1, data.get(DATA_MAX_OXYGEN));
    }

    public int getProgress() {
        return data.get(DATA_PROGRESS);
    }

    public int getMaxProgress() {
        return Math.max(1, data.get(DATA_MAX_PROGRESS));
    }

    public int getStatusFlag() {
        return data.get(DATA_STATUS);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        int machineSlots = kind.slotCount;
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (machineSlots == 0 || !moveItemStackTo(stack, 0, machineSlots, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5) <= 64.0;
    }
}
