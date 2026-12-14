package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Generates crafting, smelting, blasting, and stonecutting recipes for Last on the Moon.
 */
public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // --- Smelting & Blasting ---
        oreSmelting(output, List.of(ModBlocks.LUNAR_QUARTZ_ORE.get(), ModItems.RAW_LUNAR_QUARTZ.get()),
                RecipeCategory.MISC, ModItems.LUNAR_QUARTZ_CRYSTAL.get(), 0.7F, 200, "lunar_quartz_crystal");
        oreBlasting(output, List.of(ModBlocks.LUNAR_QUARTZ_ORE.get(), ModItems.RAW_LUNAR_QUARTZ.get()),
                RecipeCategory.MISC, ModItems.LUNAR_QUARTZ_CRYSTAL.get(), 0.7F, 100, "lunar_quartz_crystal");

        oreSmelting(output, List.of(ModBlocks.LUNAR_CARBON_ORE.get(), ModItems.RAW_LUNAR_CARBON.get()),
                RecipeCategory.MISC, ModItems.REFINED_CARBON_INGOT.get(), 0.7F, 200, "refined_carbon_ingot");
        oreBlasting(output, List.of(ModBlocks.LUNAR_CARBON_ORE.get(), ModItems.RAW_LUNAR_CARBON.get()),
                RecipeCategory.MISC, ModItems.REFINED_CARBON_INGOT.get(), 0.7F, 100, "refined_carbon_ingot");

        oreSmelting(output, List.of(ModItems.RAW_ILMENITE.get(), ModBlocks.LUNAR_ILMENITE_ORE.get()),
                RecipeCategory.MISC, ModItems.TITANIUM_IRON_ALLOY_INGOT.get(), 0.8F, 200, "titanium_iron_alloy_ingot");
        oreBlasting(output, List.of(ModItems.RAW_ILMENITE.get(), ModBlocks.LUNAR_ILMENITE_ORE.get()),
                RecipeCategory.MISC, ModItems.TITANIUM_IRON_ALLOY_INGOT.get(), 0.8F, 100, "titanium_iron_alloy_ingot");

        oreSmelting(output, List.of(ModItems.LUNAR_ICE_SHARD.get(), ModBlocks.LUNAR_ICE.get()),
                RecipeCategory.MISC, ModItems.DISTILLED_WATER_CELL.get(), 0.3F, 160, "distilled_water_cell");

        oreSmelting(output, List.of(ModBlocks.LUNAR_IRON_ORE.get()),
                RecipeCategory.MISC, Items.IRON_INGOT, 0.7F, 200, "iron_ingot");
        oreBlasting(output, List.of(ModBlocks.LUNAR_IRON_ORE.get()),
                RecipeCategory.MISC, Items.IRON_INGOT, 0.7F, 100, "iron_ingot");

        oreSmelting(output, List.of(ModBlocks.HELIUM3_ORE.get()),
                RecipeCategory.MISC, ModItems.HELIUM3_CRYSTAL.get(), 1.0F, 200, "helium3_crystal");
        oreBlasting(output, List.of(ModBlocks.HELIUM3_ORE.get()),
                RecipeCategory.MISC, ModItems.HELIUM3_CRYSTAL.get(), 1.0F, 100, "helium3_crystal");

        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModItems.HELIUM3_DUST.get()),
                        RecipeCategory.MISC,
                        ModItems.HELIUM3_CRYSTAL.get(),
                        1.0F,
                        200
                )
                .unlockedBy("has_helium3_dust", has(ModItems.HELIUM3_DUST.get()))
                .save(output, LunaDesolate.MODID + ":helium3_crystal_from_dust_smelting");

        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(ModItems.HELIUM3_DUST.get()),
                        RecipeCategory.MISC,
                        ModItems.HELIUM3_CRYSTAL.get(),
                        1.0F,
                        100
                )
                .unlockedBy("has_helium3_dust", has(ModItems.HELIUM3_DUST.get()))
                .save(output, LunaDesolate.MODID + ":helium3_crystal_from_dust_blasting");

        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LUNAR_COBBLESTONE.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.LUNAR_BASALT.get(),
                        0.1F,
                        200
                )
                .unlockedBy("has_lunar_cobblestone", has(ModBlocks.LUNAR_COBBLESTONE.get()))
                .save(output, LunaDesolate.MODID + ":lunar_basalt_from_smelting");

        // Fase 9 (D8): Give practical crafting/recycling uses to slag, luminescent selenite dust, and damaged thrusters
        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(ModItems.SLAG.get()),
                        RecipeCategory.MISC,
                        Items.IRON_NUGGET,
                        0.2F,
                        100
                )
                .unlockedBy("has_slag", has(ModItems.SLAG.get()))
                .save(output, LunaDesolate.MODID + ":iron_nugget_from_slag_blasting");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SCRAP_METAL.get(), 6)
                .requires(ModItems.DAMAGED_THRUSTER.get())
                .unlockedBy("has_damaged_thruster", has(ModItems.DAMAGED_THRUSTER.get()))
                .save(output, LunaDesolate.MODID + ":scrap_metal_from_thruster");

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EXTRACTION_CLAW_TIER1.get())
                .pattern(" S ")
                .pattern("CQC")
                .pattern("SKS")
                .define('S', ModItems.SCRAP_METAL.get())
                .define('C', ModBlocks.LUNAR_COBBLESTONE.get())
                .define('Q', ModItems.RAW_LUNAR_QUARTZ.get())
                .define('K', Items.STICK)
                .unlockedBy("has_scrap_metal", has(ModItems.SCRAP_METAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EXTRACTION_CLAW_TIER2.get())
                .pattern(" T ")
                .pattern("ICI")
                .pattern(" T ")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('I', ModItems.SILICON_INGOT.get())
                .define('C', ModItems.EXTRACTION_CLAW_TIER1.get())
                .unlockedBy("has_extraction_claw_tier1", has(ModItems.EXTRACTION_CLAW_TIER1.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EXTRACTION_CLAW_TIER3.get())
                .pattern(" B ")
                .pattern("TCB")
                .pattern(" T ")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('B', ModItems.CIRCUIT_TIER_2.get())
                .define('C', ModItems.EXTRACTION_CLAW_TIER2.get())
                .unlockedBy("has_extraction_claw_tier2", has(ModItems.EXTRACTION_CLAW_TIER2.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EXTRACTION_CLAW_TIER4.get())
                .pattern(" D ")
                .pattern("BCB")
                .pattern(" D ")
                .define('D', ModItems.LUMINESCENT_SELENITE_DUST.get())
                .define('B', ModItems.CIRCUIT_TIER_3.get())
                .define('C', ModItems.EXTRACTION_CLAW_TIER3.get())
                .unlockedBy("has_extraction_claw_tier3", has(ModItems.EXTRACTION_CLAW_TIER3.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EXTRACTION_CLAW_TIER5.get())
                .pattern(" H ")
                .pattern("BCB")
                .pattern(" H ")
                .define('H', ModItems.HELIUM3_CRYSTAL.get())
                .define('B', ModItems.CIRCUIT_TIER_4.get())
                .define('C', ModItems.EXTRACTION_CLAW_TIER4.get())
                .unlockedBy("has_extraction_claw_tier4", has(ModItems.EXTRACTION_CLAW_TIER4.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EXTRACTION_CLAW_TIER6.get())
                .pattern(" R ")
                .pattern("BCB")
                .pattern(" H ")
                .define('R', ModItems.CRIMSON_SHARD.get())
                .define('H', ModItems.HELIUM3_CRYSTAL.get())
                .define('B', ModItems.CIRCUIT_TIER_5.get())
                .define('C', ModItems.EXTRACTION_CLAW_TIER5.get())
                .unlockedBy("has_extraction_claw_tier5", has(ModItems.EXTRACTION_CLAW_TIER5.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.PLASMA_PISTOL.get())
                .pattern("TQT")
                .pattern("SCS")
                .pattern(" T ")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('Q', ModItems.LUNAR_QUARTZ_CRYSTAL.get())
                .define('S', ModItems.SILICON_INGOT.get())
                .define('C', ModItems.CIRCUIT_TIER_2.get())
                .unlockedBy("has_circuit_tier_2", has(ModItems.CIRCUIT_TIER_2.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.PLASMA_RIFLE.get())
                .pattern("THH")
                .pattern("PCB")
                .pattern("T R")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('H', ModItems.HELIUM3_CRYSTAL.get())
                .define('P', ModItems.PLASMA_PISTOL.get())
                .define('C', ModItems.CIRCUIT_TIER_3.get())
                .define('B', ModItems.REFINED_CARBON_INGOT.get())
                .define('R', ModItems.SILICON_INGOT.get())
                .unlockedBy("has_plasma_pistol", has(ModItems.PLASMA_PISTOL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LUNAR_LIGHT_PANEL.get(), 4)
                .pattern("SGS")
                .pattern("D D")
                .pattern("SGS")
                .define('S', ModItems.SCRAP_METAL.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('D', ModItems.LUMINESCENT_SELENITE_DUST.get())
                .unlockedBy("has_selenite_dust", has(ModItems.LUMINESCENT_SELENITE_DUST.get()))
                .save(output, LunaDesolate.MODID + ":lunar_light_panel_from_selenite");

        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LUNAR_BASALT_BRICKS.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.CRACKED_LUNAR_BASALT_BRICKS.get(),
                        0.1F,
                        200
                )
                .unlockedBy("has_lunar_basalt_bricks", has(ModBlocks.LUNAR_BASALT_BRICKS.get()))
                .save(output, LunaDesolate.MODID + ":cracked_lunar_basalt_bricks_from_smelting");

        // --- Storage & Material Crafting ---
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TITANIUM_BLOCK.get())
                .pattern("TTT")
                .pattern("TTT")
                .pattern("TTT")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TITANIUM_IRON_ALLOY_INGOT.get(), 9)
                .requires(ModBlocks.TITANIUM_BLOCK.get())
                .unlockedBy("has_titanium_block", has(ModBlocks.TITANIUM_BLOCK.get()))
                .save(output, LunaDesolate.MODID + ":titanium_iron_alloy_ingot_from_block");

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LUNAR_REGOLITH.get())
                .pattern("DD")
                .pattern("DD")
                .define('D', ModItems.LUNAR_DUST.get())
                .unlockedBy("has_lunar_dust", has(ModItems.LUNAR_DUST.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LUNAR_DUST.get(), 4)
                .requires(ModBlocks.LUNAR_REGOLITH.get())
                .unlockedBy("has_lunar_regolith", has(ModBlocks.LUNAR_REGOLITH.get()))
                .save(output, LunaDesolate.MODID + ":lunar_dust_from_regolith");

        // --- Lunar start (B-58, decision D21): the Moon has no vanilla wood, so lunar logs stand in ---
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, Items.CRAFTING_TABLE)
                .pattern("LL")
                .pattern("LL")
                .define('L', ModBlocks.LUNAR_LOG.get())
                .unlockedBy("has_lunar_log", has(ModBlocks.LUNAR_LOG.get()))
                .save(output, LunaDesolate.MODID + ":crafting_table_from_lunar_logs");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.STICK, 4)
                .requires(ModBlocks.LUNAR_LOG.get())
                .unlockedBy("has_lunar_log", has(ModBlocks.LUNAR_LOG.get()))
                .save(output, LunaDesolate.MODID + ":stick_from_lunar_log");

        // --- Building & Industrial Blocks ---
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.POLISHED_LUNAR_BASALT.get(), 4)
                .pattern("BB")
                .pattern("BB")
                .define('B', ModBlocks.LUNAR_BASALT.get())
                .unlockedBy("has_lunar_basalt", has(ModBlocks.LUNAR_BASALT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LUNAR_BASALT_BRICKS.get(), 4)
                .pattern("PP")
                .pattern("PP")
                .define('P', ModBlocks.POLISHED_LUNAR_BASALT.get())
                .unlockedBy("has_polished_lunar_basalt", has(ModBlocks.POLISHED_LUNAR_BASALT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_HULL_CLADDING.get(), 4)
                .pattern("ITI")
                .pattern("TPT")
                .pattern("ITI")
                .define('I', Items.IRON_INGOT)
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('P', ModBlocks.POLISHED_LUNAR_BASALT.get())
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.LUNAR_PANEL.get())
                .pattern("GGG")
                .pattern("SCS")
                .pattern("AHA")
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('S', ModItems.SILICON_INGOT.get())
                .define('C', ModItems.LUNAR_QUARTZ_CRYSTAL.get())
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('H', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .unlockedBy("has_silicon_ingot", has(ModItems.SILICON_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.GEOTHERMAL_SIPHON.get())
                .pattern("ATA")
                .pattern("CGC")
                .pattern("HSH")
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', ModItems.LUNAR_QUARTZ_CRYSTAL.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('H', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .define('S', ModBlocks.INDUSTRIAL_GRATING.get())
                .unlockedBy("has_titanium_alloy", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.SPACESHIP_AIRLOCK_DOOR.get())
                .pattern("HG")
                .pattern("HS")
                .pattern("HA")
                .define('H', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('S', ModItems.SILICON_INGOT.get())
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .unlockedBy("has_reinforced_hull", has(ModBlocks.REINFORCED_HULL_CLADDING.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.EMERGENCY_LOCKER.get())
                .pattern("HHH")
                .pattern("ACA")
                .pattern("HHH")
                .define('H', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', Items.CHEST)
                .unlockedBy("has_reinforced_hull", has(ModBlocks.REINFORCED_HULL_CLADDING.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SCRAP_BLOCK.get())
                .pattern("SSS")
                .pattern("SSS")
                .pattern("SSS")
                .define('S', ModItems.SCRAP_METAL.get())
                .unlockedBy("has_scrap_metal", has(ModItems.SCRAP_METAL.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SCRAP_METAL.get(), 9)
                .requires(ModBlocks.SCRAP_BLOCK.get())
                .unlockedBy("has_scrap_block", has(ModBlocks.SCRAP_BLOCK.get()))
                .save(output, "lastonthemoon:scrap_metal_from_scrap_block");

        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.SCRAP_BLOCK.get()),
                        RecipeCategory.MISC,
                        ModItems.TITANIUM_IRON_ALLOY_INGOT.get(),
                        0.7F,
                        200)
                .unlockedBy("has_scrap_block", has(ModBlocks.SCRAP_BLOCK.get()))
                .save(output, "lastonthemoon:alloy_from_scrap_block_smelting");

        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(ModBlocks.SCRAP_BLOCK.get()),
                        RecipeCategory.MISC,
                        ModItems.TITANIUM_IRON_ALLOY_INGOT.get(),
                        0.7F,
                        100)
                .unlockedBy("has_scrap_block", has(ModBlocks.SCRAP_BLOCK.get()))
                .save(output, "lastonthemoon:alloy_from_scrap_block_blasting");

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LUNAR_GLASS.get(), 4)
                .pattern("SDS")
                .pattern("DTD")
                .pattern("SDS")
                .define('S', ModItems.RAW_SILICON.get())
                .define('D', ModItems.LUNAR_DUST.get())
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .unlockedBy("has_raw_silicon", has(ModItems.RAW_SILICON.get()))
                .save(output);

        // --- Equipment ---
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OXYGEN_TANK_BASIC.get())
                .pattern("ITI")
                .pattern("TGS")
                .pattern("ITI")
                .define('I', Items.IRON_INGOT)
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('S', ModItems.RAW_SILICON.get())
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        // --- Tier 1 EVA Suit ---
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.BASIC_EVA_HELMET.get())
                .pattern("TTT")
                .pattern("TGS")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('S', ModItems.RAW_SILICON.get())
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.BASIC_EVA_CHESTPLATE.get())
                .pattern("T T")
                .pattern("ISI")
                .pattern("TIT")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('I', Items.IRON_INGOT)
                .define('S', ModItems.SCRAP_METAL.get())
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.BASIC_EVA_LEGGINGS.get())
                .pattern("TTT")
                .pattern("I I")
                .pattern("T T")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.BASIC_EVA_BOOTS.get())
                .pattern("T T")
                .pattern("I I")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        // --- Hard Sci-Fi Components, Machines & Generators ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COSMIC_WAFER.get())
                .pattern("SQS")
                .pattern(" M ")
                .define('S', ModItems.SILICON_INGOT.get())
                .define('Q', ModItems.LUNAR_QUARTZ_CRYSTAL.get())
                .define('M', ModItems.SCRAP_METAL.get())
                .unlockedBy("has_silicon_ingot", has(ModItems.SILICON_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_TIER_1.get())
                .pattern("MSM")
                .pattern("RIR")
                .define('S', ModItems.SILICON_INGOT.get())
                .define('M', ModItems.SCRAP_METAL.get())
                .define('R', Items.REDSTONE)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_silicon_ingot", has(ModItems.SILICON_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_TIER_2.get())
                .pattern("GWG")
                .pattern("ICI")
                .pattern("GWG")
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .define('G', Items.GOLD_NUGGET)
                .define('W', ModItems.COSMIC_WAFER.get())
                .define('I', ModItems.LUNAR_QUARTZ_CRYSTAL.get())
                .unlockedBy("has_circuit_tier_1", has(ModItems.CIRCUIT_TIER_1.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_TIER_3.get())
                .pattern("ATA")
                .pattern("GCG")
                .pattern("ATA")
                .define('C', ModItems.CIRCUIT_TIER_2.get())
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('G', Items.GOLD_INGOT)
                .unlockedBy("has_circuit_tier_2", has(ModItems.CIRCUIT_TIER_2.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_TIER_4.get())
                .pattern("QHQ")
                .pattern("ACA")
                .pattern("QHQ")
                .define('C', ModItems.CIRCUIT_TIER_3.get())
                .define('Q', ModItems.LUNAR_QUARTZ_DUST.get())
                .define('H', ModItems.HELIUM3_CRYSTAL.get())
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .unlockedBy("has_circuit_tier_3", has(ModItems.CIRCUIT_TIER_3.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_TIER_5.get())
                .pattern("EHE")
                .pattern("RCR")
                .pattern("EHE")
                .define('C', ModItems.CIRCUIT_TIER_4.get())
                .define('E', ModItems.HELIUM3_DUST.get())
                .define('H', ModItems.CRIMSON_SHARD.get())
                .define('R', ModItems.REFINED_CARBON_INGOT.get())
                .unlockedBy("has_circuit_tier_4", has(ModItems.CIRCUIT_TIER_4.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.ALLOY_SMELTER.get())
                .pattern("ITI")
                .pattern("BFB")
                .pattern("ICI")
                .define('I', Items.IRON_INGOT)
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('B', ModBlocks.LUNAR_BASALT_BRICKS.get())
                .define('F', Items.BLAST_FURNACE)
                .define('C', ModItems.SCRAP_METAL.get())
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.OXYGEN_SEALER.get())
                .pattern("TCT")
                .pattern("IGI")
                .pattern("TBT")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .define('I', ModItems.OXYGEN_TANK_BASIC.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('B', Items.IRON_BLOCK)
                .unlockedBy("has_circuit_tier_1", has(ModItems.CIRCUIT_TIER_1.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.ELECTROLYZER.get())
                .pattern("TCT")
                .pattern("W W")
                .pattern("TBT")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .define('W', Items.COPPER_INGOT)
                .define('B', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .unlockedBy("has_circuit_tier_1", has(ModItems.CIRCUIT_TIER_1.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.ELECTROSTATIC_SEPARATOR.get())
                .pattern("ACA")
                .pattern("RHR")
                .pattern("ABA")
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .define('R', Items.REDSTONE_BLOCK)
                .define('H', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .define('B', Items.COPPER_BLOCK)
                .unlockedBy("has_alloy", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.HYDROPONIC_PLANTER.get())
                .pattern("GGG")
                .pattern("ADA")
                .pattern("ACA")
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('D', Items.DIRT)
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .unlockedBy("has_circuit_tier_1", has(ModItems.CIRCUIT_TIER_1.get()))
                .save(output);

        // B-02 (decision D8): there is no dirt on the Moon; lunar moss takes its place.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.HYDROPONIC_PLANTER.get())
                .pattern("GGG")
                .pattern("AMA")
                .pattern("ACA")
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('M', ModBlocks.LUNAR_MOSS.get())
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .unlockedBy("has_circuit_tier_1", has(ModItems.CIRCUIT_TIER_1.get()))
                .save(output, LunaDesolate.MODID + ":hydroponic_planter_from_lunar_moss");

        // B-02 (decision D8): corrupted lunar regolith never generates; crimson shards corrupt plain regolith.
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CORRUPTED_LUNAR_REGOLITH.get(), 8)
                .pattern("RRR")
                .pattern("RSR")
                .pattern("RRR")
                .define('R', ModBlocks.LUNAR_REGOLITH.get())
                .define('S', ModItems.CRIMSON_SHARD.get())
                .unlockedBy("has_crimson_shard", has(ModItems.CRIMSON_SHARD.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.COSMIC_COLLECTOR.get())
                .pattern("WWW")
                .pattern("ACA")
                .pattern(" T ")
                .define('W', ModItems.COSMIC_WAFER.get())
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .define('T', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .unlockedBy("has_cosmic_wafer", has(ModItems.COSMIC_WAFER.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.HYDROGEN_GENERATOR.get())
                .pattern("ACA")
                .pattern("BFB")
                .pattern("AHA")
                .define('A', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .define('B', Items.COPPER_INGOT)
                .define('F', Items.BLAST_FURNACE)
                .define('H', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .unlockedBy("has_circuit_tier_1", has(ModItems.CIRCUIT_TIER_1.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.CRIMSON_RTG_GENERATOR.get())
                .pattern("TCT")
                .pattern("RSR")
                .pattern("THT")
                .define('T', ModBlocks.TITANIUM_BLOCK.get())
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .define('R', ModItems.CRIMSON_SHARD.get())
                .define('S', ModItems.SILICON_INGOT.get())
                .define('H', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .unlockedBy("has_crimson_shard", has(ModItems.CRIMSON_SHARD.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.FABRICATION_BENCH.get())
                .pattern("SCS")
                .pattern("MTM")
                .pattern("BMB")
                .define('S', ModItems.SILICON_INGOT.get())
                .define('C', ModItems.CIRCUIT_TIER_1.get())
                .define('M', ModItems.SCRAP_METAL.get())
                .define('T', Items.CRAFTING_TABLE)
                .define('B', ModBlocks.LUNAR_BASALT.get())
                .unlockedBy("has_scrap_metal", has(ModItems.SCRAP_METAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.UPGRADE_BENCH.get())
                .pattern("QCQ")
                .pattern("TBT")
                .pattern("RHR")
                .define('Q', ModItems.LUNAR_QUARTZ_CRYSTAL.get())
                .define('C', ModItems.CIRCUIT_TIER_2.get())
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('B', ModBlocks.FABRICATION_BENCH.get())
                .define('R', ModBlocks.REINFORCED_HULL_CLADDING.get())
                .define('H', ModBlocks.HULL_PLATING_DARK.get())
                .unlockedBy("has_circuit_tier_2", has(ModItems.CIRCUIT_TIER_2.get()))
                .save(output);

        // --- Oxygen Tank Tiers 2-5 & Lunar Filament ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LUNAR_FILAMENT.get())
                .pattern("HCH")
                .pattern("CTC")
                .pattern("HCH")
                .define('H', ModItems.HELIUM3_CRYSTAL.get())
                .define('C', ModItems.CRIMSON_SHARD.get())
                .define('T', ModBlocks.TITANIUM_BLOCK.get())
                .unlockedBy("has_helium3_crystal", has(ModItems.HELIUM3_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OXYGEN_TANK_TIER2.get())
                .pattern("TGT")
                .pattern("TST")
                .pattern("TOT")
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('S', ModItems.RAW_SILICON.get())
                .define('O', ModItems.OXYGEN_TANK_BASIC.get())
                .unlockedBy("has_titanium_iron_alloy_ingot", has(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OXYGEN_TANK_TIER3.get())
                .pattern("BHB")
                .pattern("COC")
                .pattern("BHB")
                .define('B', ModBlocks.TITANIUM_BLOCK.get())
                .define('H', ModItems.HELIUM3_CRYSTAL.get())
                .define('C', Items.COPPER_INGOT)
                .define('O', ModItems.OXYGEN_TANK_TIER2.get())
                .unlockedBy("has_oxygen_tank_tier2", has(ModItems.OXYGEN_TANK_TIER2.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OXYGEN_TANK_TIER4.get())
                .pattern("IHI")
                .pattern("BOB")
                .pattern("ITI")
                .define('I', ModBlocks.LUNAR_ICE.get())
                .define('H', ModItems.HELIUM3_CRYSTAL.get())
                .define('B', ModBlocks.TITANIUM_BLOCK.get())
                .define('O', ModItems.OXYGEN_TANK_TIER3.get())
                .define('T', ModItems.DAMAGED_THRUSTER.get())
                .unlockedBy("has_oxygen_tank_tier3", has(ModItems.OXYGEN_TANK_TIER3.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.OXYGEN_TANK_ETERNAL.get())
                .pattern("BFT")
                .pattern("HOH")
                .pattern("TFB")
                .define('B', ModBlocks.TITANIUM_BLOCK.get())
                .define('F', ModItems.LUNAR_FILAMENT.get())
                .define('T', ModBlocks.TITANIUM_BLOCK.get())
                .define('H', ModItems.HELIUM3_CRYSTAL.get())
                .define('O', ModItems.OXYGEN_TANK_TIER4.get())
                .unlockedBy("has_lunar_filament", has(ModItems.LUNAR_FILAMENT.get()))
                .save(output);

        // --- Tier 1 Suit Modules ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REBREATHER_MODULE.get())
                .pattern("SIS")
                .pattern("TBT")
                .define('S', ModItems.RAW_SILICON.get())
                .define('I', Items.IRON_INGOT)
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('B', ModBlocks.LUNAR_ICE.get())
                .unlockedBy("has_raw_silicon", has(ModItems.RAW_SILICON.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.VISOR_LAMP_MODULE.get())
                .pattern("SGS")
                .pattern("TCT")
                .define('S', ModItems.RAW_SILICON.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', ModItems.HELIUM3_CRYSTAL.get())
                .unlockedBy("has_raw_silicon", has(ModItems.RAW_SILICON.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GRAV_DAMPER_MODULE.get())
                .pattern("STS")
                .pattern("IMI")
                .define('S', ModItems.RAW_SILICON.get())
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('I', Items.IRON_INGOT)
                .define('M', ModItems.SCRAP_METAL.get())
                .unlockedBy("has_scrap_metal", has(ModItems.SCRAP_METAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SEISMIC_PING_MODULE.get())
                .pattern("SRS")
                .pattern("TCT")
                .define('S', ModItems.RAW_SILICON.get())
                .define('R', ModItems.CRIMSON_SHARD.get())
                .define('T', ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .define('C', ModItems.SCRAP_METAL.get())
                .unlockedBy("has_crimson_shard", has(ModItems.CRIMSON_SHARD.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SCANNER_MODULE.get())
                .pattern("SGS")
                .pattern("TCT")
                .define('S', ModItems.SILICON_INGOT.get())
                .define('G', ModBlocks.LUNAR_GLASS.get())
                .define('T', ModItems.CIRCUIT_TIER_1.get())
                .define('C', ModItems.SCRAP_METAL.get())
                .unlockedBy("has_circuit_tier_1", has(ModItems.CIRCUIT_TIER_1.get()))
                .save(output);

        // --- Stonecutting ---
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS,
                ModBlocks.POLISHED_LUNAR_BASALT.get(), ModBlocks.LUNAR_BASALT.get());
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS,
                ModBlocks.LUNAR_BASALT_BRICKS.get(), ModBlocks.LUNAR_BASALT.get());
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS,
                ModBlocks.LUNAR_BASALT_BRICKS.get(), ModBlocks.POLISHED_LUNAR_BASALT.get());
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS,
                ModBlocks.LUNAR_COBBLESTONE.get(), ModBlocks.LUNAR_BASALT.get());
    }
}
