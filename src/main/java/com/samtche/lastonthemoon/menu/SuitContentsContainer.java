package com.samtche.lastonthemoon.menu;

import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;

/**
 * Live view of an EVA chestplate's backpack ({@link DataComponents#CONTAINER}).
 *
 * <p>The server drains the oxygen tank and the battery by writing that component directly
 * ({@code PlayerOxygenHandler}), also while the backpack menu is open. This container never keeps a
 * private copy that could later overwrite that drain: it reloads whenever the component was replaced by
 * someone else and writes back after every change made through the menu (B-03).
 */
final class SuitContentsContainer implements Container {
    private final ItemStack chestplate;
    private final NonNullList<ItemStack> items = NonNullList.withSize(BasicEvaChestplateItem.TOTAL_SLOTS, ItemStack.EMPTY);
    /** The component instance {@link #items} currently mirrors. */
    @Nullable
    private ItemContainerContents mirrored;

    SuitContentsContainer(ItemStack chestplate) {
        this.chestplate = chestplate;
        reload(chestplate.get(DataComponents.CONTAINER));
    }

    /** Picks up changes written to the chestplate by anyone else since the last read or write. */
    private void pull() {
        ItemContainerContents current = chestplate.get(DataComponents.CONTAINER);
        if (current != mirrored) {
            reload(current);
        }
    }

    private void reload(@Nullable ItemContainerContents contents) {
        for (int i = 0; i < items.size(); i++) {
            items.set(i, ItemStack.EMPTY);
        }
        if (contents != null) {
            contents.copyInto(items);
        }
        mirrored = contents;
    }

    private void push() {
        if (chestplate.isEmpty()) {
            return;
        }
        BasicEvaChestplateItem.saveContents(chestplate, items);
        mirrored = chestplate.get(DataComponents.CONTAINER);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        pull();
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        pull();
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        pull();
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) {
            push();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        pull();
        ItemStack removed = ContainerHelper.takeItem(items, slot);
        if (!removed.isEmpty()) {
            push();
        }
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        pull();
        items.set(slot, stack);
        stack.limitSize(getMaxStackSize(stack));
        push();
    }

    /** Called after a stack returned by {@link #getItem} was changed in place. */
    @Override
    public void setChanged() {
        push();
    }

    @Override
    public boolean stillValid(Player player) {
        // The menu checks that the chestplate is still where it was opened from.
        return true;
    }

    @Override
    public void clearContent() {
        reload(null);
        push();
    }
}
