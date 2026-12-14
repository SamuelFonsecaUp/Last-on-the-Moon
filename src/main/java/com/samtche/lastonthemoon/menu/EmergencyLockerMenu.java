package com.samtche.lastonthemoon.menu;

import com.samtche.lastonthemoon.block.entity.EmergencyLockerBlockEntity;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Container menu for {@code emergency_locker}: 108 storage slots (12x9) + 36 player slots.
 */
public class EmergencyLockerMenu extends AbstractContainerMenu {
    private static final int LOCKER_SLOTS = EmergencyLockerBlockEntity.CONTAINER_SIZE;

    @Nullable
    private final EmergencyLockerBlockEntity blockEntity;
    private final ContainerLevelAccess access;

    public static EmergencyLockerMenu fromNetwork(int containerId, Inventory playerInv, FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        if (playerInv.player.level().getBlockEntity(pos) instanceof EmergencyLockerBlockEntity locker) {
            return new EmergencyLockerMenu(containerId, playerInv, locker);
        }
        return new EmergencyLockerMenu(containerId, playerInv, null, new ItemStackHandler(LOCKER_SLOTS), ContainerLevelAccess.NULL);
    }

    public EmergencyLockerMenu(int containerId, Inventory playerInv, EmergencyLockerBlockEntity blockEntity) {
        this(
                containerId,
                playerInv,
                blockEntity,
                blockEntity.getItemHandler(),
                blockEntity.getLevel() != null
                        ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                        : ContainerLevelAccess.NULL
        );
    }

    private EmergencyLockerMenu(
            int containerId,
            Inventory playerInv,
            @Nullable EmergencyLockerBlockEntity blockEntity,
            IItemHandler handler,
            ContainerLevelAccess access) {
        super(ModMenuTypes.EMERGENCY_LOCKER_MENU.get(), containerId);
        this.blockEntity = blockEntity;
        this.access = access;

        if (blockEntity != null) {
            blockEntity.onOpen();
        }

        // 12x9 locker inventory (108 slots)
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 12; col++) {
                int index = row * 12 + col;
                addSlot(new SlotItemHandler(handler, index, 8 + col * 18, 20 + row * 18));
            }
        }

        // Player inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 35 + col * 18, 194 + row * 18));
            }
        }

        // Player hotbar (9)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 35 + col * 18, 250));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = slots.get(index);
        if (!sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();

        if (index < LOCKER_SLOTS) {
            if (!moveItemStackTo(sourceStack, LOCKER_SLOTS, LOCKER_SLOTS + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!moveItemStackTo(sourceStack, 0, LOCKER_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.EMERGENCY_LOCKER.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (blockEntity != null) {
            blockEntity.onClose();
        }
    }
}
