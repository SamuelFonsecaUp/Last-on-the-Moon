package com.samtche.lastonthemoon.gametest;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.ElectrostaticSeparatorBlockEntity;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Electrostatic separator: one item and 10,800 FE (90 FE/t × 120 t) per operation. Pins the baseline inputs
 * (regolith, ilmenite) and the B-02 sources (lunar dust, helium-3 crystal).
 */
@GameTestHolder(LunaDesolate.MODID)
@PrefixGameTestTemplate(false)
public final class SeparatorTests {
    private SeparatorTests() {
    }

    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 200)
    public static void separatorTurnsRegolithIntoQuartz(GameTestHelper helper) {
        separates(helper, ModBlocks.LUNAR_REGOLITH, ModItems.RAW_LUNAR_QUARTZ.get());
    }

    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 200)
    public static void separatorTurnsIlmeniteIntoAlloy(GameTestHelper helper) {
        separates(helper, ModItems.RAW_ILMENITE, ModItems.TITANIUM_IRON_ALLOY_INGOT.get());
    }

    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 200)
    public static void separatorTurnsLunarDustIntoRawSilicon(GameTestHelper helper) {
        separates(helper, ModItems.LUNAR_DUST, ModItems.RAW_SILICON.get());
    }

    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 200)
    public static void separatorTurnsHelium3CrystalIntoDust(GameTestHelper helper) {
        separates(helper, ModItems.HELIUM3_CRYSTAL, ModItems.HELIUM3_DUST.get());
    }

    private static void separates(GameTestHelper helper, ItemLike input, Item expected) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.ELECTROSTATIC_SEPARATOR.get());
        GameTestSupport.insert(helper, pos, ElectrostaticSeparatorBlockEntity.SLOT_INPUT, new ItemStack(input));
        GameTestSupport.fillEnergy(helper, pos, 10_800);

        helper.succeedWhen(() -> {
            ElectrostaticSeparatorBlockEntity be = helper.getBlockEntity(pos);
            ItemStack out = be.getItemHandler().getStackInSlot(ElectrostaticSeparatorBlockEntity.SLOT_OUT_MAIN);
            helper.assertTrue(out.is(expected) && out.getCount() == 1, "Expected 1 " + expected + ", got " + out);
            helper.assertTrue(be.getItemHandler().getStackInSlot(ElectrostaticSeparatorBlockEntity.SLOT_INPUT).isEmpty(),
                    "Input should be consumed");
        });
    }
}
