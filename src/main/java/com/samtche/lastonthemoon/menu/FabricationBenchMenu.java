package com.samtche.lastonthemoon.menu;

import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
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
    private final BlockPos benchPos;

    public FabricationBenchMenu(int containerId, Inventory playerInventory,
                                ContainerLevelAccess access, BlockPos benchPos) {
        super(ModMenuTypes.FABRICATION_BENCH_MENU.get(), containerId);
        this.access = access;
        this.benchPos = benchPos;
    }

    public static FabricationBenchMenu fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        return new FabricationBenchMenu(containerId, playerInventory, ContainerLevelAccess.NULL, pos);
    }

    public BlockPos getBenchPos() {
        return benchPos;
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
