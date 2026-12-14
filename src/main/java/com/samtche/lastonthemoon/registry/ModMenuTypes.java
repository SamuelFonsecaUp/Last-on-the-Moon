package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.menu.EvaSuitMenu;
import com.samtche.lastonthemoon.menu.FabricationBenchMenu;
import com.samtche.lastonthemoon.menu.MachineMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers container MenuTypes for Last on the Moon.
 */
public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, LunaDesolate.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<EvaSuitMenu>> EVA_SUIT_MENU =
            MENUS.register("eva_suit_menu", () -> IMenuTypeExtension.create(EvaSuitMenu::fromNetwork));

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> MACHINE_MENU =
            MENUS.register("machine_menu", () -> IMenuTypeExtension.create(MachineMenu::fromNetwork));

    public static final DeferredHolder<MenuType<?>, MenuType<FabricationBenchMenu>> FABRICATION_BENCH_MENU =
            MENUS.register("fabrication_bench_menu", () -> IMenuTypeExtension.create(FabricationBenchMenu::fromNetwork));

    public static final DeferredHolder<MenuType<?>, MenuType<com.samtche.lastonthemoon.menu.EmergencyLockerMenu>> EMERGENCY_LOCKER_MENU =
            MENUS.register("emergency_locker_menu", () -> IMenuTypeExtension.create(com.samtche.lastonthemoon.menu.EmergencyLockerMenu::fromNetwork));

    public static final DeferredHolder<MenuType<?>, MenuType<com.samtche.lastonthemoon.menu.UpgradeBenchMenu>> UPGRADE_BENCH_MENU =
            MENUS.register("upgrade_bench_menu", () -> IMenuTypeExtension.create(com.samtche.lastonthemoon.menu.UpgradeBenchMenu::fromNetwork));

    private ModMenuTypes() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
