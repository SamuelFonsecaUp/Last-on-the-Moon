package com.samtche.lastonthemoon.menu;

import com.samtche.lastonthemoon.block.entity.UpgradeBenchBlockEntity;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Container menu for the Upgrade Bench ("Bancada de Melhoria").
 * Layout (196x214):
 * - 4 machine slots: base (32, 26), circuit (56, 26), material (80, 26), output (146, 26)
 * - Telemetry/diagnostic panel below (y=52..118)
 * - Player inventory (y=130) & hotbar (y=188)
 */
public class UpgradeBenchMenu extends AbstractContainerMenu {
    private final UpgradeBenchBlockEntity blockEntity;
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public static UpgradeBenchMenu fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof UpgradeBenchBlockEntity be) {
            return new UpgradeBenchMenu(containerId, playerInventory, be, new SimpleContainerData(4));
        }
        throw new IllegalStateException("UpgradeBenchBlockEntity not found at " + pos);
    }

    public UpgradeBenchMenu(int containerId, Inventory playerInventory,
                            UpgradeBenchBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.UPGRADE_BENCH_MENU.get(), containerId);
        this.blockEntity = blockEntity;
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());
        this.data = data;

        // Machine slots
        addSlot(new SlotItemHandler(blockEntity.getInventory(), UpgradeBenchBlockEntity.SLOT_BASE, 32, 26));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), UpgradeBenchBlockEntity.SLOT_CIRCUIT, 56, 26));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), UpgradeBenchBlockEntity.SLOT_MATERIAL, 80, 26));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), UpgradeBenchBlockEntity.SLOT_OUTPUT, 146, 26) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });

        // Player inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 18 + col * 18, 130 + row * 18));
            }
        }
        // Hotbar (9)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 18 + col * 18, 188));
        }

        addDataSlots(data);
    }

    public UpgradeBenchBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return Math.max(1, data.get(1));
    }

    public int getEnergyStored() {
        return data.get(2);
    }

    public int getMaxEnergyStored() {
        return Math.max(1, data.get(3));
    }

    public ItemStack getBaseStack() {
        return slots.get(UpgradeBenchBlockEntity.SLOT_BASE).getItem();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.UPGRADE_BENCH.get());
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        result = source.copy();

        int machineSlots = UpgradeBenchBlockEntity.SLOT_COUNT;
        int playerEnd = machineSlots + 36;

        if (index < machineSlots) {
            if (!moveItemStackTo(source, machineSlots, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!moveItemStackTo(source, UpgradeBenchBlockEntity.SLOT_BASE, UpgradeBenchBlockEntity.SLOT_OUTPUT, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (source.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (source.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, source);
        return result;
    }
}
