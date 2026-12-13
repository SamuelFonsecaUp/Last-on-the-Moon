package com.samtche.lastonthemoon.menu;

import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.item.DroneBatteryItem;
import com.samtche.lastonthemoon.item.SuitModuleItem;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModMenuTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Container menu for the EVA Suit Tier 1 chestplate backpack:
 * Slot 0 = Oxygen Tank, Slot 1 = Battery, Slots 2-3 = Suit Modules.
 */
public class EvaSuitMenu extends AbstractContainerMenu {
    private final ItemStack chestplateStack;
    private final boolean fromArmorSlot;
    private final int inventoryIndex;
    private final SimpleContainer suitContainer;

    public static EvaSuitMenu fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        boolean fromArmor = buf.readBoolean();
        int invIndex = buf.readVarInt();
        ItemStack stack = fromArmor
                ? playerInventory.player.getItemBySlot(EquipmentSlot.CHEST)
                : playerInventory.getItem(invIndex);
        return new EvaSuitMenu(containerId, playerInventory, stack, fromArmor, invIndex);
    }

    public EvaSuitMenu(int containerId, Inventory playerInventory, ItemStack chestplateStack,
                       boolean fromArmorSlot, int inventoryIndex) {
        super(ModMenuTypes.EVA_SUIT_MENU.get(), containerId);
        this.chestplateStack = chestplateStack;
        this.fromArmorSlot = fromArmorSlot;
        this.inventoryIndex = inventoryIndex;

        NonNullList<ItemStack> initial = BasicEvaChestplateItem.getContents(chestplateStack);
        this.suitContainer = new SimpleContainer(BasicEvaChestplateItem.TOTAL_SLOTS) {
            @Override
            public void setChanged() {
                super.setChanged();
                saveToChestplate();
            }
        };
        for (int i = 0; i < BasicEvaChestplateItem.TOTAL_SLOTS; i++) {
            this.suitContainer.setItem(i, initial.get(i));
        }

        // Suit backpack slots (4 slots centered in top panel; Tier 1 suit accepts Tier 1 Oxygen Tank only)
        addSlot(new FilteredSlot(suitContainer, BasicEvaChestplateItem.SLOT_OXYGEN, 44, 28,
                s -> s.is(ModItems.OXYGEN_TANK_BASIC.get())));
        addSlot(new FilteredSlot(suitContainer, BasicEvaChestplateItem.SLOT_ENERGY, 71, 28,
                s -> s.getItem() instanceof DroneBatteryItem));
        addSlot(new FilteredSlot(suitContainer, BasicEvaChestplateItem.SLOT_MODULE_1, 98, 28,
                s -> s.getItem() instanceof SuitModuleItem));
        addSlot(new FilteredSlot(suitContainer, BasicEvaChestplateItem.SLOT_MODULE_2, 116, 28,
                s -> s.getItem() instanceof SuitModuleItem));

        // Player inventory (3 rows)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 66 + row * 18));
            }
        }
        // Hotbar (lock the chestplate slot if opened from hand)
        for (int col = 0; col < 9; col++) {
            final int slotIdx = col;
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 124) {
                @Override
                public boolean mayPickup(Player player) {
                    return fromArmorSlot || slotIdx != inventoryIndex;
                }
            });
        }
    }

    private void saveToChestplate() {
        if (chestplateStack.isEmpty()) {
            return;
        }
        NonNullList<ItemStack> items = NonNullList.withSize(BasicEvaChestplateItem.TOTAL_SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < BasicEvaChestplateItem.TOTAL_SLOTS; i++) {
            items.set(i, suitContainer.getItem(i));
        }
        BasicEvaChestplateItem.saveContents(chestplateStack, items);
    }

    @Override
    public boolean stillValid(Player player) {
        if (fromArmorSlot) {
            return player.getItemBySlot(EquipmentSlot.CHEST) == chestplateStack;
        }
        return player.getInventory().getItem(inventoryIndex) == chestplateStack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        saveToChestplate();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < BasicEvaChestplateItem.TOTAL_SLOTS) {
                if (!moveItemStackTo(stack, BasicEvaChestplateItem.TOTAL_SLOTS, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!moveItemStackTo(stack, 0, BasicEvaChestplateItem.TOTAL_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    private static class FilteredSlot extends Slot {
        private final java.util.function.Predicate<ItemStack> filter;

        FilteredSlot(Container container, int slot, int x, int y, java.util.function.Predicate<ItemStack> filter) {
            super(container, slot, x, y);
            this.filter = filter;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return filter.test(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
