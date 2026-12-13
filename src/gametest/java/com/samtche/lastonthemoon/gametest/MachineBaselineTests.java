package com.samtche.lastonthemoon.gametest;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.ElectrolyzerBlockEntity;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

/**
 * Regression tests that pin the current (baseline) behavior described in
 * docs/conhecimento/SISTEMAS_E_NUMEROS.md §3. They must keep passing through the restructuring.
 */
@GameTestHolder(LunaDesolate.MODID)
@PrefixGameTestTemplate(false)
public final class MachineBaselineTests {
    private MachineBaselineTests() {
    }

    /** A closed 3×3×3 room with a powered sealer is pressurized after the next 20-tick scan. */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 60)
    public static void sealerPressurizesClosedRoom(GameTestHelper helper) {
        BlockPos min = new BlockPos(2, 1, 2);
        GameTestSupport.hollowBox(helper, min, 5, ModBlocks.LUNAR_BASALT.get());
        BlockPos sealer = min.offset(2, 1, 2);
        helper.setBlock(sealer, ModBlocks.OXYGEN_SEALER.get());
        GameTestSupport.fillEnergy(helper, sealer, 20_000);

        BlockPos inside = min.offset(2, 3, 2);
        helper.succeedWhen(() -> {
            helper.assertTrue(OxygenSealerBlockEntity.isPositionPressurized(helper.getLevel(), helper.absolutePos(inside)),
                    "Closed room should be pressurized");
            OxygenSealerBlockEntity be = helper.getBlockEntity(sealer);
            // 3×3×3 interior minus the sealer itself.
            helper.assertTrue(be.isSealed() && be.getSealedVolume() == 26,
                    "Expected sealed volume 26, got " + be.getSealedVolume());
        });
    }

    /** A hole in the wall makes the flood fill escape: the room never pressurizes. */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 80)
    public static void sealerDoesNotPressurizeLeakingRoom(GameTestHelper helper) {
        BlockPos min = new BlockPos(2, 1, 2);
        GameTestSupport.hollowBox(helper, min, 5, ModBlocks.LUNAR_BASALT.get());
        helper.setBlock(min.offset(2, 2, 0), Blocks.AIR);
        BlockPos sealer = min.offset(2, 1, 2);
        helper.setBlock(sealer, ModBlocks.OXYGEN_SEALER.get());
        GameTestSupport.fillEnergy(helper, sealer, 20_000);

        BlockPos inside = min.offset(2, 3, 2);
        helper.runAfterDelay(45, () -> {
            helper.assertFalse(OxygenSealerBlockEntity.isPositionPressurized(helper.getLevel(), helper.absolutePos(inside)),
                    "Leaking room must not be pressurized");
            OxygenSealerBlockEntity be = helper.getBlockEntity(sealer);
            helper.assertFalse(be.isSealed(), "Sealer must report a leak");
            helper.succeed();
        });
    }

    /** One lunar_ice + 6,000 FE (60 FE/t × 100 t) becomes one hydrogen_cell. */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 200)
    public static void electrolyzerTurnsIceIntoHydrogen(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.ELECTROLYZER.get());
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), null);
        helper.assertTrue(items != null, "Electrolyzer must expose an item handler");
        ItemStack rest = items.insertItem(ElectrolyzerBlockEntity.SLOT_INPUT, new ItemStack(ModBlocks.LUNAR_ICE.get()), false);
        helper.assertTrue(rest.isEmpty(), "Input slot should accept lunar_ice");
        GameTestSupport.fillEnergy(helper, pos, 6_000);

        helper.succeedWhen(() -> {
            ElectrolyzerBlockEntity be = helper.getBlockEntity(pos);
            ItemStack out = be.getItemHandler().getStackInSlot(ElectrolyzerBlockEntity.SLOT_HYDROGEN_OUT);
            helper.assertTrue(out.is(ModItems.HYDROGEN_CELL.get()) && out.getCount() == 1, "Expected 1 hydrogen_cell");
            helper.assertTrue(be.getItemHandler().getStackInSlot(ElectrolyzerBlockEntity.SLOT_INPUT).isEmpty(),
                    "Input should be consumed");
        });
    }

    /** Every single-block machine can be placed, powered and ticked on a dedicated server without errors. */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 100)
    public static void machinesTickWithoutErrors(GameTestHelper helper) {
        List<Block> machines = List.of(
                ModBlocks.OXYGEN_SEALER.get(), ModBlocks.ALLOY_SMELTER.get(), ModBlocks.ELECTROLYZER.get(),
                ModBlocks.ELECTROSTATIC_SEPARATOR.get(), ModBlocks.HYDROPONIC_PLANTER.get(),
                ModBlocks.COSMIC_COLLECTOR.get(), ModBlocks.HYDROGEN_GENERATOR.get(),
                ModBlocks.CRIMSON_RTG_GENERATOR.get(), ModBlocks.LUNAR_PANEL.get(), ModBlocks.GEOTHERMAL_SIPHON.get());
        for (int i = 0; i < machines.size(); i++) {
            // Two-block gap so generators do not feed each other.
            helper.setBlock(new BlockPos(1 + (i % 5) * 3, 1, 2 + (i / 5) * 4), machines.get(i));
        }
        helper.runAfterDelay(60, () -> {
            for (int i = 0; i < machines.size(); i++) {
                BlockPos pos = new BlockPos(1 + (i % 5) * 3, 1, 2 + (i / 5) * 4);
                helper.assertBlockPresent(machines.get(i), pos);
                helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) != null,
                        "Missing block entity for " + machines.get(i));
            }
            helper.succeed();
        });
    }
}
