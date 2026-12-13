package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Generates item model JSONs for Last on the Moon items.
 */
public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, LunaDesolate.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.OXYGEN_TANK_BASIC.get());
        basicItem(ModItems.OXYGEN_TANK_TIER2.get());
        basicItem(ModItems.OXYGEN_TANK_TIER3.get());
        basicItem(ModItems.OXYGEN_TANK_TIER4.get());
        basicItem(ModItems.OXYGEN_TANK_ETERNAL.get());
        basicItem(ModItems.LUNAR_FILAMENT.get());
        basicItem(ModItems.LUMINESCENT_SELENITE_DUST.get());
        basicItem(ModItems.RAW_LUNAR_QUARTZ.get());
        basicItem(ModItems.LUNAR_QUARTZ_CRYSTAL.get());
        basicItem(ModItems.LUNAR_QUARTZ_DUST.get());
        basicItem(ModItems.RAW_LUNAR_CARBON.get());
        basicItem(ModItems.REFINED_CARBON_INGOT.get());
        basicItem(ModItems.TITANIUM_IRON_ALLOY_INGOT.get());
        basicItem(ModItems.SILICON_INGOT.get());
        basicItem(ModItems.SLAG.get());
        basicItem(ModItems.LUNAR_ICE_SHARD.get());
        basicItem(ModItems.DISTILLED_WATER_CELL.get());
        basicItem(ModItems.COSMIC_WAFER.get());
        basicItem(ModItems.CIRCUIT_BOARD_T1.get());
        basicItem(ModItems.CIRCUIT_TIER_1.get());
        basicItem(ModItems.CIRCUIT_TIER_2.get());
        basicItem(ModItems.CIRCUIT_TIER_3.get());
        basicItem(ModItems.CIRCUIT_TIER_4.get());
        basicItem(ModItems.CIRCUIT_TIER_5.get());
        basicItem(ModItems.HYDROGEN_CELL.get());
        basicItem(ModItems.HELIUM_3_CELL.get());
        basicItem(ModItems.RAW_SILICON.get());
        basicItem(ModItems.LUNAR_DUST.get());
        basicItem(ModItems.RAW_ILMENITE.get());
        basicItem(ModItems.TITANIUM_INGOT.get());
        basicItem(ModItems.HELIUM3_CRYSTAL.get());
        basicItem(ModItems.HELIUM3_DUST.get());
        basicItem(ModItems.SCRAP_METAL.get());
        basicItem(ModItems.CRIMSON_SHARD.get());
        basicItem(ModItems.DAMAGED_THRUSTER.get());
        basicItem(ModItems.DRONE_BATTERY.get());
        basicItem(ModItems.BASIC_EVA_HELMET.get());
        basicItem(ModItems.BASIC_EVA_CHESTPLATE.get());
        basicItem(ModItems.BASIC_EVA_LEGGINGS.get());
        basicItem(ModItems.BASIC_EVA_BOOTS.get());
        basicItem(ModItems.REBREATHER_MODULE.get());
        basicItem(ModItems.VISOR_LAMP_MODULE.get());
        basicItem(ModItems.GRAV_DAMPER_MODULE.get());
        basicItem(ModItems.SEISMIC_PING_MODULE.get());
        basicItem(ModItems.SCANNER_MODULE.get());
        withExistingParent(ModItems.LUNAR_CRAWLER_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.RESONANCE_CYST_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.CORRUPTED_DRILL_DRONE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.ANORTHOSITE_TORTOISE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.SELENE_MOTH_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.SELENITE_WEAVER_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.SPORE_LURE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
    }
}
