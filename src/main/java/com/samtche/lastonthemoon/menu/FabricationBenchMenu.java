package com.samtche.lastonthemoon.menu;

import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

/**
 * Container menu for the Fabrication Bench Blueprint crafting interface.
 */
public class FabricationBenchMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;

    public FabricationBenchMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModMenuTypes.FABRICATION_BENCH_MENU.get(), containerId);
        this.access = access;
    }

    public static FabricationBenchMenu fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        return new FabricationBenchMenu(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.FABRICATION_BENCH.get());
    }
}
