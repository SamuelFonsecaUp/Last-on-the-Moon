package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.AbstractMachineBlockEntity;
import com.samtche.lastonthemoon.item.DroneBatteryItem;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModDataComponents;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;

import java.util.List;

/**
 * Registers NeoForge EnergyStorage and ItemHandler Capabilities for all machines and generators
 * so external logistics mods (Pipez, LaserIO, Mekanism, AE2, Hoppers) integrate natively.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class ModCapabilities {
    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        List<BlockEntityType<? extends AbstractMachineBlockEntity>> types = List.of(
                ModBlockEntities.OXYGEN_SEALER.get(),
                ModBlockEntities.ALLOY_SMELTER.get(),
                ModBlockEntities.ELECTROLYZER.get(),
                ModBlockEntities.ELECTROSTATIC_SEPARATOR.get(),
                ModBlockEntities.HYDROPONIC_PLANTER.get(),
                ModBlockEntities.COSMIC_COLLECTOR.get(),
                ModBlockEntities.HYDROGEN_GENERATOR.get(),
                ModBlockEntities.CRIMSON_RTG_GENERATOR.get()
        );
        for (BlockEntityType<? extends AbstractMachineBlockEntity> type : types) {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.getItemHandler());
        }
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.LUNAR_PANEL.get(),
                (be, side) -> be.getEnergyStorage()
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.GEOTHERMAL_SIPHON.get(),
                (be, side) -> be.getEnergyStorage()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.EMERGENCY_LOCKER.get(),
                (be, side) -> be.getItemHandler()
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.UPGRADE_BENCH.get(),
                (be, side) -> be.getEnergyStorage()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.UPGRADE_BENCH.get(),
                (be, side) -> be.getAutomationHandler()
        );
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> {
                    int max = stack.getItem() instanceof DroneBatteryItem bat ? bat.getMaxEnergy()
                            : stack.getItem() instanceof com.samtche.lastonthemoon.item.PlasmaPistolItem pistol ? pistol.getMaxEnergy()
                            : stack.getItem() instanceof com.samtche.lastonthemoon.item.PlasmaRifleItem rifle ? rifle.getMaxEnergy()
                            : 20_000;
                    return new ComponentEnergyStorage(stack, ModDataComponents.ENERGY_CHARGE.get(), max);
                },
                ModItems.DRONE_BATTERY.get(),
                ModItems.PLASMA_PISTOL.get(),
                ModItems.PLASMA_RIFLE.get()
        );
    }
}
