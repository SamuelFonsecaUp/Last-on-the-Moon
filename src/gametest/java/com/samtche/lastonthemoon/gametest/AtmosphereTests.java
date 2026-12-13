package com.samtche.lastonthemoon.gametest;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.HydroponicPlanterBlockEntity;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Sealed rooms seen from the blocks inside them (B-04) and the lifetime of the room registry (B-05).
 */
@GameTestHolder(LunaDesolate.MODID)
@PrefixGameTestTemplate(false)
public final class AtmosphereTests {
    private AtmosphereTests() {
    }

    /** A powered planter with seeds inside a sealed room runs and yields 2 wheat every 200 ticks (B-04). */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 300)
    public static void hydroponicPlanterRunsInsideSealedRoom(GameTestHelper helper) {
        BlockPos min = new BlockPos(2, 1, 2);
        GameTestSupport.hollowBox(helper, min, 5, ModBlocks.LUNAR_BASALT.get());
        BlockPos sealer = min.offset(2, 1, 2);
        BlockPos planter = min.offset(1, 1, 1);
        helper.setBlock(sealer, ModBlocks.OXYGEN_SEALER.get());
        helper.setBlock(planter, ModBlocks.HYDROPONIC_PLANTER.get());
        GameTestSupport.fillEnergy(helper, sealer, 20_000);
        GameTestSupport.fillEnergy(helper, planter, 20_000);
        GameTestSupport.insert(helper, planter, HydroponicPlanterBlockEntity.SLOT_SEED, new ItemStack(Items.WHEAT_SEEDS));

        helper.succeedWhen(() -> {
            HydroponicPlanterBlockEntity be = helper.getBlockEntity(planter);
            helper.assertTrue(be.isActive(), "Planter inside a sealed room should be active");
            ItemStack out = be.getItemHandler().getStackInSlot(HydroponicPlanterBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(out.is(Items.WHEAT) && out.getCount() == 2, "Expected 2 wheat, got " + out);
            helper.assertTrue(!be.getItemHandler().getStackInSlot(HydroponicPlanterBlockEntity.SLOT_SEED).isEmpty(),
                    "Seeds are not consumed");
        });
    }

    /** Without a sealed room the planter stays off. */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 60)
    public static void hydroponicPlanterStaysOffInVacuum(GameTestHelper helper) {
        BlockPos planter = new BlockPos(4, 1, 4);
        helper.setBlock(planter, ModBlocks.HYDROPONIC_PLANTER.get());
        GameTestSupport.fillEnergy(helper, planter, 20_000);
        GameTestSupport.insert(helper, planter, HydroponicPlanterBlockEntity.SLOT_SEED, new ItemStack(Items.WHEAT_SEEDS));

        helper.runAfterDelay(40, () -> {
            HydroponicPlanterBlockEntity be = helper.getBlockEntity(planter);
            helper.assertFalse(be.isActive(), "Planter outside a sealed room must stay off");
            helper.succeed();
        });
    }

    /**
     * A planter at the far end of a 12-block corridor, more than 8 blocks from the sealer, still counts as
     * inside the room and feeds it oxygen: the sealer gains about 5 mB/tick from it while spending 10 mB/s.
     */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 120)
    public static void planterFarFromSealerFeedsItsRoom(GameTestHelper helper) {
        BlockPos min = new BlockPos(1, 1, 4);
        GameTestSupport.hollowCuboid(helper, min, 14, 3, 3, ModBlocks.LUNAR_BASALT.get());
        BlockPos sealer = min.offset(1, 1, 1);
        BlockPos planter = min.offset(12, 1, 1);
        helper.setBlock(sealer, ModBlocks.OXYGEN_SEALER.get());
        helper.setBlock(planter, ModBlocks.HYDROPONIC_PLANTER.get());
        GameTestSupport.fillEnergy(helper, sealer, 20_000);
        GameTestSupport.fillEnergy(helper, planter, 20_000);
        GameTestSupport.insert(helper, planter, HydroponicPlanterBlockEntity.SLOT_SEED, new ItemStack(Items.WHEAT_SEEDS));

        helper.runAfterDelay(80, () -> {
            OxygenSealerBlockEntity be = helper.getBlockEntity(sealer);
            helper.assertTrue(be.isSealed(), "Corridor should be sealed");
            helper.assertTrue(be.getOxygenMb() > 2_000,
                    "Sealer should gain oxygen from the planter, has " + be.getOxygenMb() + " mB");
            helper.succeed();
        });
    }

    /** A sealer that leaves the level (as on chunk unload) takes its room with it (B-05). */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 80)
    public static void removedSealerForgetsItsRoom(GameTestHelper helper) {
        BlockPos min = new BlockPos(2, 1, 2);
        GameTestSupport.hollowBox(helper, min, 5, ModBlocks.LUNAR_BASALT.get());
        BlockPos sealer = min.offset(2, 1, 2);
        helper.setBlock(sealer, ModBlocks.OXYGEN_SEALER.get());
        GameTestSupport.fillEnergy(helper, sealer, 20_000);
        BlockPos inside = helper.absolutePos(min.offset(2, 3, 2));

        helper.runAfterDelay(30, () -> {
            helper.assertTrue(OxygenSealerBlockEntity.isPositionPressurized(helper.getLevel(), inside),
                    "Room should be pressurized first");
            // Same call the chunk makes for each block entity when it unloads.
            helper.getLevel().removeBlockEntity(helper.absolutePos(sealer));
            helper.assertFalse(OxygenSealerBlockEntity.isPositionPressurized(helper.getLevel(), inside),
                    "Room must not outlive its sealer");
            helper.succeed();
        });
    }
}
