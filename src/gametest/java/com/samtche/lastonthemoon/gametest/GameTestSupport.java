package com.samtche.lastonthemoon.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Helpers shared by the mod's GameTests. Positions are relative to the test structure.
 */
final class GameTestSupport {
    /** Empty (air) template, see src/gametest/resources/data/lastonthemoon/structure. */
    static final String EMPTY = "empty_16x8x16";

    private GameTestSupport() {
    }

    /** Builds a closed cube of {@code wall} from {@code min} with the given outer size. */
    static void hollowBox(GameTestHelper helper, BlockPos min, int size, Block wall) {
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                for (int z = 0; z < size; z++) {
                    boolean boundary = x == 0 || y == 0 || z == 0 || x == size - 1 || y == size - 1 || z == size - 1;
                    if (boundary) {
                        helper.setBlock(min.offset(x, y, z), wall);
                    }
                }
            }
        }
    }

    /** Builds a closed cuboid of {@code wall} from {@code min} with the given outer size. */
    static void hollowCuboid(GameTestHelper helper, BlockPos min, int sizeX, int sizeY, int sizeZ, Block wall) {
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    boolean boundary = x == 0 || y == 0 || z == 0 || x == sizeX - 1 || y == sizeY - 1 || z == sizeZ - 1;
                    if (boundary) {
                        helper.setBlock(min.offset(x, y, z), wall);
                    }
                }
            }
        }
    }

    /** Inserts a stack through the block's public item capability, like a hopper or pipe would. */
    static void insert(GameTestHelper helper, BlockPos pos, int slot, ItemStack stack) {
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), null);
        if (items == null) {
            throw new IllegalStateException("No item capability at " + pos);
        }
        ItemStack rest = items.insertItem(slot, stack, false);
        if (!rest.isEmpty()) {
            throw new IllegalStateException("Slot " + slot + " at " + pos + " refused " + stack);
        }
    }

    /** Pushes energy through the block's public capability, like a cable from another mod would. */
    static int fillEnergy(GameTestHelper helper, BlockPos pos, int amount) {
        IEnergyStorage energy = helper.getLevel().getCapability(
                Capabilities.EnergyStorage.BLOCK, helper.absolutePos(pos), null);
        if (energy == null) {
            throw new IllegalStateException("No energy capability at " + pos);
        }
        int inserted = 0;
        // Machines cap the amount received per call, so keep pushing until full or done.
        for (int i = 0; i < 1000 && inserted < amount; i++) {
            int accepted = energy.receiveEnergy(amount - inserted, false);
            if (accepted <= 0) {
                break;
            }
            inserted += accepted;
        }
        return inserted;
    }
}
