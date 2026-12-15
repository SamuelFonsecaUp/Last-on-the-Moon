package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers the creative mode tab for Last on the Moon.
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LunaDesolate.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LOST_ON_THE_MOON_TAB =
            CREATIVE_MODE_TABS.register("lastonthemoon_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.lastonthemoon"))
                    .icon(() -> new ItemStack(ModBlocks.LUNAR_REGOLITH.get()))
                    .displayItems((parameters, output) -> {
                        // Terrain & Corrupted
                        output.accept(ModBlocks.LUNAR_REGOLITH.get());
                        output.accept(ModBlocks.LUNAR_BASALT.get());
                        output.accept(ModBlocks.LUNAR_ICE.get());
                        output.accept(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get());
                        output.accept(ModBlocks.CORRUPTED_LUNAR_BASALT.get());
                        output.accept(ModBlocks.CORRUPTED_LUNAR_ICE.get());
                        // Ores
                        output.accept(ModBlocks.LUNAR_QUARTZ_ORE.get());
                        output.accept(ModBlocks.LUNAR_CARBON_ORE.get());
                        output.accept(ModBlocks.LUNAR_ILMENITE_ORE.get());
                        output.accept(ModBlocks.LUNAR_IRON_ORE.get());
                        output.accept(ModBlocks.HELIUM3_ORE.get());
                        // Building & Industrial
                        output.accept(ModBlocks.LUNAR_COBBLESTONE.get());
                        output.accept(ModBlocks.POLISHED_LUNAR_BASALT.get());
                        output.accept(ModBlocks.LUNAR_BASALT_BRICKS.get());
                        output.accept(ModBlocks.CRACKED_LUNAR_BASALT_BRICKS.get());
                        output.accept(ModBlocks.SCRAP_BLOCK.get());
                        output.accept(ModBlocks.TITANIUM_BLOCK.get());
                        output.accept(ModBlocks.HULL_PLATING_WHITE.get());
                        output.accept(ModBlocks.HULL_PLATING_DARK.get());
                        output.accept(ModBlocks.REINFORCED_HULL_CLADDING.get());
                        output.accept(ModBlocks.HAZARD_STRIPE_BLOCK.get());
                        output.accept(ModBlocks.INDUSTRIAL_GRATING.get());
                        output.accept(ModBlocks.BULKHEAD_RIBBED_PILLAR.get());
                        output.accept(ModBlocks.LUNAR_LIGHT_PANEL.get());
                        output.accept(ModBlocks.FABRICATION_BENCH.get());
                        output.accept(ModBlocks.UPGRADE_BENCH.get());
                        output.accept(ModBlocks.LUNAR_GLASS.get());
                        output.accept(ModBlocks.SPACESHIP_AIRLOCK_DOOR.get());
                        output.accept(ModBlocks.EMERGENCY_LOCKER.get());
                        output.accept(ModBlocks.LUNAR_LOG.get());
                        output.accept(ModBlocks.LUNAR_LEAVES.get());
                        output.accept(ModBlocks.LUNAR_MOSS.get());
                        output.accept(ModBlocks.OXYGEN_FERN.get());
                        output.accept(ModBlocks.SPORE_LANTERN_MUSHROOM.get());
                        output.accept(ModBlocks.GLOWING_SELENITE_VINES.get());
                        output.accept(ModBlocks.THERMAL_BERRY_BUSH.get());
                        output.accept(ModItems.THERMAL_BERRY.get());
                        output.accept(ModBlocks.SELENITE_SOIL.get());
                        output.accept(ModBlocks.GEOTHERMAL_VENT.get());
                        // Machines & Generators
                        output.accept(ModBlocks.OXYGEN_SEALER.get());
                        output.accept(ModBlocks.ALLOY_SMELTER.get());
                        output.accept(ModBlocks.ELECTROLYZER.get());
                        output.accept(ModBlocks.ELECTROSTATIC_SEPARATOR.get());
                        output.accept(ModBlocks.HYDROPONIC_PLANTER.get());
                        output.accept(ModBlocks.COSMIC_COLLECTOR.get());
                        output.accept(ModBlocks.HYDROGEN_GENERATOR.get());
                        output.accept(ModBlocks.CRIMSON_RTG_GENERATOR.get());
                        output.accept(ModBlocks.LUNAR_PANEL.get());
                        output.accept(ModBlocks.GEOTHERMAL_SIPHON.get());
                        // Crimson Corruption Biome
                        output.accept(ModBlocks.CORRUPTED_REGOLITH.get());
                        output.accept(ModBlocks.CRIMSON_BIOMASS_BLOCK.get());
                        output.accept(ModBlocks.INFESTED_ANORTHOSITE.get());
                        output.accept(ModBlocks.SPORE_TENDRIL.get());
                        output.accept(ModBlocks.CRIMSON_SPORE_POD.get());
                        output.accept(ModBlocks.PULSING_SPORE_CAP.get());
                        output.accept(ModBlocks.CRIMSON_VEIN_MESH.get());
                        output.accept(ModBlocks.CRIMSON_CRYSTALLINE_SPIKES.get());
                        output.accept(ModBlocks.CORRUPTED_HIVE_PILLAR.get());
                        output.accept(ModBlocks.SPORE_GEYSER.get());
                        // Items
                        output.accept(ModItems.OXYGEN_TANK_BASIC.get());
                        output.accept(ModItems.OXYGEN_TANK_BASIC.get().createFullStack());
                        output.accept(ModItems.OXYGEN_TANK_TIER2.get().createFullStack());
                        output.accept(ModItems.OXYGEN_TANK_TIER3.get().createFullStack());
                        output.accept(ModItems.OXYGEN_TANK_TIER4.get().createFullStack());
                        output.accept(ModItems.OXYGEN_TANK_ETERNAL.get());
                        output.accept(ModItems.LUNAR_FILAMENT.get());
                        output.accept(ModItems.LUMINESCENT_SELENITE_DUST.get());
                        output.accept(ModItems.RAW_LUNAR_QUARTZ.get());
                        output.accept(ModItems.LUNAR_QUARTZ_CRYSTAL.get());
                        output.accept(ModItems.LUNAR_QUARTZ_DUST.get());
                        output.accept(ModItems.RAW_LUNAR_CARBON.get());
                        output.accept(ModItems.REFINED_CARBON_INGOT.get());
                        output.accept(ModItems.TITANIUM_IRON_ALLOY_INGOT.get());
                        output.accept(ModItems.SILICON_INGOT.get());
                        output.accept(ModItems.SLAG.get());
                        output.accept(ModItems.LUNAR_ICE_SHARD.get());
                        output.accept(ModItems.DISTILLED_WATER_CELL.get());
                        output.accept(ModItems.COSMIC_WAFER.get());
                        output.accept(ModItems.CIRCUIT_TIER_1.get());
                        output.accept(ModItems.CIRCUIT_TIER_2.get());
                        output.accept(ModItems.CIRCUIT_TIER_3.get());
                        output.accept(ModItems.CIRCUIT_TIER_4.get());
                        output.accept(ModItems.CIRCUIT_TIER_5.get());
                        output.accept(ModItems.HYDROGEN_CELL.get());
                        output.accept(ModItems.HELIUM_3_CELL.get());
                        output.accept(ModItems.BASIC_EVA_HELMET.get());
                        output.accept(ModItems.BASIC_EVA_CHESTPLATE.get());
                        output.accept(ModItems.BASIC_EVA_LEGGINGS.get());
                        output.accept(ModItems.BASIC_EVA_BOOTS.get());
                        output.accept(ModItems.REBREATHER_MODULE.get());
                        output.accept(ModItems.VISOR_LAMP_MODULE.get());
                        output.accept(ModItems.GRAV_DAMPER_MODULE.get());
                        output.accept(ModItems.SEISMIC_PING_MODULE.get());
                        output.accept(ModItems.SCANNER_MODULE.get());
                        output.accept(ModItems.RAW_SILICON.get());
                        output.accept(ModItems.LUNAR_DUST.get());
                        output.accept(ModItems.RAW_ILMENITE.get());
                        output.accept(ModItems.HELIUM3_CRYSTAL.get());
                        output.accept(ModItems.HELIUM3_DUST.get());
                        output.accept(ModItems.SCRAP_METAL.get());
                        output.accept(ModItems.CRIMSON_SHARD.get());
                        output.accept(ModItems.DAMAGED_THRUSTER.get());
                        output.accept(ModItems.DRONE_BATTERY.get());
                        output.accept(ModItems.EXTRACTION_CLAW_TIER1.get());
                        output.accept(ModItems.EXTRACTION_CLAW_TIER2.get());
                        output.accept(ModItems.EXTRACTION_CLAW_TIER3.get());
                        output.accept(ModItems.EXTRACTION_CLAW_TIER4.get());
                        output.accept(ModItems.EXTRACTION_CLAW_TIER5.get());
                        output.accept(ModItems.EXTRACTION_CLAW_TIER6.get());
                        output.accept(ModItems.PLASMA_PISTOL.get());
                        output.accept(ModItems.PLASMA_RIFLE.get());
                        output.accept(ModItems.LUNAR_CRAWLER_SPAWN_EGG.get());
                        output.accept(ModItems.RESONANCE_CYST_SPAWN_EGG.get());
                        output.accept(ModItems.CORRUPTED_DRILL_DRONE_SPAWN_EGG.get());
                        output.accept(ModItems.ANORTHOSITE_TORTOISE_SPAWN_EGG.get());
                        output.accept(ModItems.SELENE_MOTH_SPAWN_EGG.get());
                        output.accept(ModItems.SELENITE_WEAVER_SPAWN_EGG.get());
                        output.accept(ModItems.SPORE_LURE_SPAWN_EGG.get());
                        output.accept(ModItems.CORRUPTED_KEY.get());
                        output.accept(ModItems.CRIMSON_RESONANCE_CORE.get());
                        output.accept(ModItems.STABILIZED_CRIMSON_CRYSTAL.get());
                        output.accept(ModItems.VERMILION_CARAPACE_FRAGMENT.get());
                        output.accept(ModItems.CRYSTALLIZED_MANDIBLE.get());
                        output.accept(ModItems.VERMILION_SPAWN_EGG.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
