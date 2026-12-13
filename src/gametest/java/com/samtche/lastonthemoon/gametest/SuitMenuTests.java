package com.samtche.lastonthemoon.gametest;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.item.DroneBatteryItem;
import com.samtche.lastonthemoon.item.OxygenTankItem;
import com.samtche.lastonthemoon.menu.EvaSuitMenu;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * B-03: the EVA backpack menu used to copy the chestplate contents when opened and write that copy back
 * when closed, undoing every bit of oxygen and energy the server drained in between (infinite oxygen).
 */
@GameTestHolder(LunaDesolate.MODID)
@PrefixGameTestTemplate(false)
public final class SuitMenuTests {
    private SuitMenuTests() {
    }

    /** Oxygen and energy drained while the backpack is open stay drained after it closes. */
    @GameTest(template = GameTestSupport.EMPTY, timeoutTicks = 100)
    public static void closingSuitMenuKeepsDrainedOxygenAndEnergy(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        ItemStack chest = equipSuit(player);
        EvaSuitMenu menu = openSuitMenu(player, chest);

        // Breathing from the tank and powering the modules, written to the chestplate the way
        // PlayerOxygenHandler does it every tick. (Ticking the mock player itself is not possible: its
        // connection cannot carry the attachment sync payload.)
        helper.onEachTick(() -> drainLikePlayerOxygenHandler(chest));
        helper.runAfterDelay(60, () -> {
            int energy = energy(chest);
            int oxygen = oxygen(chest);
            helper.assertTrue(energy < ModItems.DRONE_BATTERY.get().getMaxEnergy(), "Battery should be drained");
            helper.assertTrue(oxygen < ModItems.BASIC_TANK_MAX_OXYGEN, "Tank should be drained");
            Slot batterySlot = menu.getSlot(BasicEvaChestplateItem.SLOT_ENERGY);
            Slot tankSlot = menu.getSlot(BasicEvaChestplateItem.SLOT_OXYGEN);
            helper.assertValueEqual(energy(batterySlot.getItem()), energy, "energy shown by the open menu");
            helper.assertValueEqual(oxygen(tankSlot.getItem()), oxygen, "oxygen shown by the open menu");

            player.closeContainer();

            helper.assertValueEqual(energy(chest), energy, "battery energy after closing the menu");
            helper.assertValueEqual(oxygen(chest), oxygen, "tank oxygen after closing the menu");
            removePlayer(helper, player);
            helper.succeed();
        });
    }

    /** One tick of suit drain: 1 mB from the tank, 1 FE from the battery, written back to the chestplate. */
    private static void drainLikePlayerOxygenHandler(ItemStack chest) {
        ItemStack tank = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_OXYGEN);
        OxygenTankItem tankItem = (OxygenTankItem) tank.getItem();
        tankItem.setOxygen(tank, tankItem.getOxygen(tank) - 1);
        BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_OXYGEN, tank);

        ItemStack battery = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY);
        if (((DroneBatteryItem) battery.getItem()).consumeEnergy(battery, 1)) {
            BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY, battery);
        }
    }

    /** Moving items through the menu still writes them to the chestplate. */
    @GameTest(template = GameTestSupport.EMPTY)
    public static void suitMenuMovesItemsInAndOutOfTheChestplate(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        ItemStack chest = equipSuit(player);
        EvaSuitMenu menu = openSuitMenu(player, chest);

        menu.quickMoveStack(player, BasicEvaChestplateItem.SLOT_MODULE_1);
        helper.assertTrue(BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_MODULE_1).isEmpty(),
                "Module taken out through the menu must leave the chestplate");
        int moduleSlot = -1;
        for (int i = BasicEvaChestplateItem.TOTAL_SLOTS; i < menu.slots.size(); i++) {
            if (menu.getSlot(i).getItem().is(ModItems.VISOR_LAMP_MODULE.get())) {
                moduleSlot = i;
            }
        }
        helper.assertTrue(moduleSlot >= 0, "Module should be in the player inventory");

        menu.quickMoveStack(player, moduleSlot);
        helper.assertTrue(BasicEvaChestplateItem.hasModule(chest, ModItems.VISOR_LAMP_MODULE.get()),
                "Module put back through the menu must be saved in the chestplate");

        player.closeContainer();
        helper.assertTrue(BasicEvaChestplateItem.hasModule(chest, ModItems.VISOR_LAMP_MODULE.get()),
                "Module must still be there after closing");
        removePlayer(helper, player);
        helper.succeed();
    }

    @SuppressWarnings("removal") // Still the only mock ServerPlayer helper in 1.21.1.
    private static ServerPlayer mockPlayer(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.moveTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(4.5, 1.0, 4.5)));
        return player;
    }

    /**
     * Same menu the C key opens ({@link BasicEvaChestplateItem#openSuitMenu}), set directly because the mock
     * connection cannot carry NeoForge's open-screen payload.
     */
    private static EvaSuitMenu openSuitMenu(ServerPlayer player, ItemStack chest) {
        EvaSuitMenu menu = new EvaSuitMenu(1, player.getInventory(), chest, true, -1);
        player.containerMenu = menu;
        return menu;
    }

    private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    /** Equips a chestplate with a full basic tank, a full battery and a visor lamp module. */
    private static ItemStack equipSuit(ServerPlayer player) {
        ItemStack chest = new ItemStack(ModItems.BASIC_EVA_CHESTPLATE.get());
        BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_OXYGEN,
                ModItems.OXYGEN_TANK_BASIC.get().createFullStack());
        BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY,
                new ItemStack(ModItems.DRONE_BATTERY.get()));
        BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_MODULE_1,
                new ItemStack(ModItems.VISOR_LAMP_MODULE.get()));
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        return chest;
    }

    private static int energy(ItemStack chestOrBattery) {
        ItemStack battery = chestOrBattery.getItem() instanceof BasicEvaChestplateItem
                ? BasicEvaChestplateItem.getSlotStack(chestOrBattery, BasicEvaChestplateItem.SLOT_ENERGY)
                : chestOrBattery;
        return ((DroneBatteryItem) battery.getItem()).getEnergy(battery);
    }

    private static int oxygen(ItemStack chestOrTank) {
        ItemStack tank = chestOrTank.getItem() instanceof BasicEvaChestplateItem
                ? BasicEvaChestplateItem.getSlotStack(chestOrTank, BasicEvaChestplateItem.SLOT_OXYGEN)
                : chestOrTank;
        return ((OxygenTankItem) tank.getItem()).getOxygen(tank);
    }
}
