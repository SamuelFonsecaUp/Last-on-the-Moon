package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.LunarGlassBlock;
import com.samtche.lastonthemoon.block.OxygenSealerBlock;
import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.block.state.OxygenSealerState;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Generates blockstate and block/item model JSONs for Last on the Moon blocks.
 */
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, LunaDesolate.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        registerLunarRegolith();
        registerLunarBasalt();
        registerConnectedBlock(ModBlocks.LUNAR_ICE, "translucent", "translucent");

        registerCubeAllBlock(ModBlocks.CORRUPTED_LUNAR_REGOLITH);
        axisBlock((RotatedPillarBlock) ModBlocks.CORRUPTED_LUNAR_BASALT.get(),
                modLoc("block/corrupted_lunar_basalt_side"),
                modLoc("block/corrupted_lunar_basalt_top"));
        simpleBlockItem(ModBlocks.CORRUPTED_LUNAR_BASALT.get(),
                models().getExistingFile(modLoc("block/corrupted_lunar_basalt")));
        registerConnectedBlock(ModBlocks.CORRUPTED_LUNAR_ICE, "translucent", "translucent");

        simpleBlockWithItem(
                ModBlocks.LUNAR_QUARTZ_ORE.get(),
                models().cube(
                        "lunar_quartz_ore",
                        modLoc("block/lunar_quartz_ore_bottom"),
                        modLoc("block/lunar_quartz_ore_top"),
                        modLoc("block/lunar_quartz_ore_north"),
                        modLoc("block/lunar_quartz_ore_south"),
                        modLoc("block/lunar_quartz_ore_east"),
                        modLoc("block/lunar_quartz_ore_west")
                ).texture("particle", modLoc("block/lunar_quartz_ore_north"))
        );
        simpleBlockWithItem(
                ModBlocks.LUNAR_CARBON_ORE.get(),
                models().cube(
                        "lunar_carbon_ore",
                        modLoc("block/lunar_carbon_ore_bottom"),
                        modLoc("block/lunar_carbon_ore_top"),
                        modLoc("block/lunar_carbon_ore_north"),
                        modLoc("block/lunar_carbon_ore_south"),
                        modLoc("block/lunar_carbon_ore_east"),
                        modLoc("block/lunar_carbon_ore_west")
                ).texture("particle", modLoc("block/lunar_carbon_ore_north"))
        );
        simpleBlockWithItem(
                ModBlocks.LUNAR_ILMENITE_ORE.get(),
                models().cube(
                        "lunar_ilmenite_ore",
                        modLoc("block/lunar_ilmenite_ore_bottom"),
                        modLoc("block/lunar_ilmenite_ore_top"),
                        modLoc("block/lunar_ilmenite_ore_north"),
                        modLoc("block/lunar_ilmenite_ore_south"),
                        modLoc("block/lunar_ilmenite_ore_east"),
                        modLoc("block/lunar_ilmenite_ore_west")
                ).texture("particle", modLoc("block/lunar_ilmenite_ore_north"))
        );
        ModelFile ironOreModel = models().cube(
                "lunar_iron_ore",
                modLoc("block/lunar_iron_ore_bottom"),
                modLoc("block/lunar_iron_ore_top"),
                modLoc("block/lunar_iron_ore_north"),
                modLoc("block/lunar_iron_ore_south"),
                modLoc("block/lunar_iron_ore_east"),
                modLoc("block/lunar_iron_ore_west")
        ).texture("particle", modLoc("block/lunar_iron_ore_north"));
        simpleBlock(
                ModBlocks.LUNAR_IRON_ORE.get(),
                ConfiguredModel.builder()
                        .modelFile(ironOreModel).nextModel()
                        .modelFile(ironOreModel).rotationY(90).nextModel()
                        .modelFile(ironOreModel).rotationY(180).nextModel()
                        .modelFile(ironOreModel).rotationY(270)
                        .build()
        );
        simpleBlockItem(ModBlocks.LUNAR_IRON_ORE.get(), ironOreModel);
        registerHelium3Ore();

        registerCubeAllBlock(ModBlocks.LUNAR_COBBLESTONE);
        registerCubeAllBlock(ModBlocks.POLISHED_LUNAR_BASALT);
        registerCubeAllBlock(ModBlocks.LUNAR_BASALT_BRICKS);
        registerCubeAllBlock(ModBlocks.CRACKED_LUNAR_BASALT_BRICKS);
        registerConnectedBlock(ModBlocks.TITANIUM_BLOCK, "solid", "solid");
        ModelFile hullWhiteModel = models().cubeAll("hull_plating_white", modLoc("block/hull_plating_white"));
        getVariantBuilder(ModBlocks.HULL_PLATING_WHITE.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(hullWhiteModel).build());
        simpleBlockItem(ModBlocks.HULL_PLATING_WHITE.get(), hullWhiteModel);
        ModelFile hullDarkModel = models().cubeAll("hull_plating_dark", modLoc("block/hull_plating_dark"));
        getVariantBuilder(ModBlocks.HULL_PLATING_DARK.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(hullDarkModel).build());
        simpleBlockItem(ModBlocks.HULL_PLATING_DARK.get(), hullDarkModel);
        ModelFile reinforcedCladdingModel = models().cubeAll("reinforced_hull_cladding", modLoc("block/reinforced_hull_cladding"));
        getVariantBuilder(ModBlocks.REINFORCED_HULL_CLADDING.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(reinforcedCladdingModel).build());
        simpleBlockItem(ModBlocks.REINFORCED_HULL_CLADDING.get(), reinforcedCladdingModel);
        registerCubeAllBlock(ModBlocks.HAZARD_STRIPE_BLOCK);
        simpleBlockWithItem(
                ModBlocks.INDUSTRIAL_GRATING.get(),
                models().cubeAll("industrial_grating", modLoc("block/industrial_grating")).renderType("cutout")
        );
        axisBlock((RotatedPillarBlock) ModBlocks.BULKHEAD_RIBBED_PILLAR.get(),
                modLoc("block/bulkhead_ribbed_pillar_side"),
                modLoc("block/bulkhead_ribbed_pillar_end"));
        simpleBlockItem(ModBlocks.BULKHEAD_RIBBED_PILLAR.get(),
                models().getExistingFile(modLoc("block/bulkhead_ribbed_pillar")));
        ModelFile lunarPanelModel = models().getExistingFile(modLoc("block/lunar_panel"));
        horizontalBlock(ModBlocks.LUNAR_PANEL.get(), lunarPanelModel);
        simpleBlockItem(ModBlocks.LUNAR_PANEL.get(), lunarPanelModel);

        ModelFile oxygenFernModel = models().getExistingFile(modLoc("block/oxygen_fern"));
        simpleBlock(ModBlocks.OXYGEN_FERN.get(), oxygenFernModel);
        itemModels().withExistingParent("oxygen_fern", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/oxygen_fern"));

        ModelFile sporeLanternModel = models().getExistingFile(modLoc("block/spore_lantern_mushroom"));
        simpleBlockWithItem(ModBlocks.SPORE_LANTERN_MUSHROOM.get(), sporeLanternModel);

        ModelFile vineHead1 = models().cross("glowing_selenite_vines_1", modLoc("block/glowing_selenite_vines_1")).renderType("cutout");
        ModelFile vineHead2 = models().cross("glowing_selenite_vines_2", modLoc("block/glowing_selenite_vines_2")).renderType("cutout");
        simpleBlock(
                ModBlocks.GLOWING_SELENITE_VINES.get(),
                ConfiguredModel.builder()
                        .modelFile(vineHead1).weight(1).nextModel()
                        .modelFile(vineHead2).weight(1)
                        .build()
        );
        ModelFile vineBody1 = models().cross("glowing_selenite_vines_plant_1", modLoc("block/glowing_selenite_vines_plant_1")).renderType("cutout");
        ModelFile vineBody2 = models().cross("glowing_selenite_vines_plant_2", modLoc("block/glowing_selenite_vines_plant_2")).renderType("cutout");
        simpleBlock(
                ModBlocks.GLOWING_SELENITE_VINES_PLANT.get(),
                ConfiguredModel.builder()
                        .modelFile(vineBody1).weight(1).nextModel()
                        .modelFile(vineBody2).weight(1)
                        .build()
        );
        itemModels().withExistingParent("glowing_selenite_vines", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/glowing_selenite_vines"));

        ModelFile thermalBerryBushModel = models().getExistingFile(modLoc("block/thermal_berry_bush"));
        getVariantBuilder(ModBlocks.THERMAL_BERRY_BUSH.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(thermalBerryBushModel).build());
        simpleBlockItem(ModBlocks.THERMAL_BERRY_BUSH.get(), thermalBerryBushModel);

        ModelFile icicleTipModel = models().getExistingFile(modLoc("block/icicle_tip"));
        ModelFile icicleBaseModel = models().getExistingFile(modLoc("block/icicle_base"));
        getVariantBuilder(ModBlocks.ICICLE.get())
                .forAllStates(state -> ConfiguredModel.builder()
                        .modelFile(state.getValue(com.samtche.lastonthemoon.block.IcicleBlock.TIP) ? icicleTipModel : icicleBaseModel)
                        .build());

        ModelFile airlockParticleModel = models().getBuilder("block/spaceship_airlock_door")
                .texture("particle", modLoc("block/spaceship_airlock_door"));
        getVariantBuilder(ModBlocks.SPACESHIP_AIRLOCK_DOOR.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(airlockParticleModel).build());
        itemModels().withExistingParent("spaceship_airlock_door", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/spaceship_airlock_door"));

        ModelFile lockerParticleModel = models().getBuilder("block/emergency_locker")
                .texture("particle", modLoc("block/emergency_locker"));
        getVariantBuilder(ModBlocks.EMERGENCY_LOCKER.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(lockerParticleModel).build());
        itemModels().withExistingParent("emergency_locker", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/emergency_locker"));

        ModelFile scrapModel = models().cube(
                "scrap_block",
                modLoc("block/scrap_block_bottom"),
                modLoc("block/scrap_block_top"),
                modLoc("block/scrap_block_front"),
                modLoc("block/scrap_block_back"),
                modLoc("block/scrap_block_right"),
                modLoc("block/scrap_block_left")
        ).texture("particle", modLoc("block/scrap_block_front"));
        ModelFile scrapAltModel = models().cube(
                "scrap_block_alt",
                modLoc("block/scrap_block_bottom"),
                modLoc("block/scrap_block_top"),
                modLoc("block/scrap_block_left"),
                modLoc("block/scrap_block_right"),
                modLoc("block/scrap_block_front"),
                modLoc("block/scrap_block_back")
        ).texture("particle", modLoc("block/scrap_block_front"));
        simpleBlock(
                ModBlocks.SCRAP_BLOCK.get(),
                ConfiguredModel.builder()
                        .modelFile(scrapModel).nextModel()
                        .modelFile(scrapModel).rotationY(90).nextModel()
                        .modelFile(scrapModel).rotationY(180).nextModel()
                        .modelFile(scrapModel).rotationY(270).nextModel()
                        .modelFile(scrapAltModel).nextModel()
                        .modelFile(scrapAltModel).rotationY(90).nextModel()
                        .modelFile(scrapAltModel).rotationY(180).nextModel()
                        .modelFile(scrapAltModel).rotationY(270)
                        .build()
        );
        simpleBlockItem(ModBlocks.SCRAP_BLOCK.get(), scrapModel);

        ModelFile geothermalSiphonModel = models().getExistingFile(modLoc("block/geothermal_siphon"));
        horizontalBlock(ModBlocks.GEOTHERMAL_SIPHON.get(), geothermalSiphonModel);
        simpleBlockItem(ModBlocks.GEOTHERMAL_SIPHON.get(), geothermalSiphonModel);

        registerCubeAllBlock(ModBlocks.LUNAR_LIGHT_PANEL);
        ModelFile fabricationBenchItemModel = models().getBuilder("block/fabrication_bench_icon")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .renderType("cutout")
                .texture("particle", modLoc("block/fabrication_bench_front"))
                .texture("up", modLoc("block/fabrication_bench_top"))
                .texture("down", modLoc("block/fabrication_bench_bottom"))
                .texture("north", modLoc("block/fabrication_bench_front"))
                .texture("south", modLoc("block/fabrication_bench_back"))
                .texture("west", modLoc("block/fabrication_bench_left"))
                .texture("east", modLoc("block/fabrication_bench_right"))
                .texture("up_glow", modLoc("block/fabrication_bench_top_glow"))
                .texture("north_glow", modLoc("block/fabrication_bench_front_glow"))
                .element()
                .from(0, 0, 0).to(16, 16, 16)
                .face(Direction.DOWN).texture("#down").cullface(Direction.DOWN).end()
                .face(Direction.UP).texture("#up").cullface(Direction.UP).end()
                .face(Direction.NORTH).texture("#north").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).texture("#south").cullface(Direction.SOUTH).end()
                .face(Direction.WEST).texture("#west").cullface(Direction.WEST).end()
                .face(Direction.EAST).texture("#east").cullface(Direction.EAST).end()
                .end()
                .element()
                .from(0, 0, 0).to(16, 16, 16)
                .shade(false)
                .emissivity(15, 15)
                .face(Direction.UP).texture("#up_glow").cullface(Direction.UP).end()
                .face(Direction.NORTH).texture("#north_glow").cullface(Direction.NORTH).end()
                .end();
        ModelFile fabricationBenchParticleModel = models().getBuilder("block/fabrication_bench")
                .texture("particle", modLoc("block/fabrication_bench_front"));
        getVariantBuilder(ModBlocks.FABRICATION_BENCH.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(fabricationBenchParticleModel).build());
        simpleBlockItem(ModBlocks.FABRICATION_BENCH.get(), fabricationBenchItemModel);

        registerConnectedBlock(ModBlocks.LUNAR_GLASS, "cutout", "cutout");

        logBlock((RotatedPillarBlock) ModBlocks.LUNAR_LOG.get());
        simpleBlockItem(ModBlocks.LUNAR_LOG.get(), models().getExistingFile(modLoc("block/lunar_log")));

        simpleBlockWithItem(
                ModBlocks.LUNAR_LEAVES.get(),
                models().cubeAll("lunar_leaves", blockTexture(ModBlocks.LUNAR_LEAVES.get())).renderType("cutout_mipped")
        );
        simpleBlockWithItem(
                ModBlocks.LUNAR_MOSS.get(),
                models().cubeBottomTop(
                        "lunar_moss",
                        modLoc("block/bioluminescent_lunar_moss_side"),
                        modLoc("block/bioluminescent_lunar_moss_bottom"),
                        modLoc("block/bioluminescent_lunar_moss_top")
                )
        );
        ModelFile selenite0 = models().cubeBottomTop("selenite_soil",
                modLoc("block/selenite_soil"), modLoc("block/selenite_soil_bottom"), modLoc("block/selenite_soil_top"));
        ModelFile selenite1 = models().cubeBottomTop("selenite_soil_alt1",
                modLoc("block/selenite_soil_alt1"), modLoc("block/selenite_soil_bottom"), modLoc("block/selenite_soil_top"));
        ModelFile selenite2 = models().cubeBottomTop("selenite_soil_alt2",
                modLoc("block/selenite_soil_alt2"), modLoc("block/selenite_soil_bottom"), modLoc("block/selenite_soil_top"));
        simpleBlock(ModBlocks.SELENITE_SOIL.get(),
                new ConfiguredModel(selenite0),
                new ConfiguredModel(selenite1),
                new ConfiguredModel(selenite2));
        simpleBlockItem(ModBlocks.SELENITE_SOIL.get(), selenite0);
        simpleBlockWithItem(
                ModBlocks.GEOTHERMAL_VENT.get(),
                models().cubeBottomTop(
                        "geothermal_vent",
                        modLoc("block/geothermal_vent_side"),
                        modLoc("block/geothermal_vent_bottom"),
                        modLoc("block/geothermal_vent_top")
                )
        );

        // Machines & Generators
        registerOxygenSealer();
        registerAlloySmelter();
        ModelFile electrolyzerParticle = models().getBuilder("block/electrolyzer")
                .texture("particle", modLoc("block/electrolyzer_front"));
        getVariantBuilder(ModBlocks.ELECTROLYZER.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(electrolyzerParticle).build());
        ModelFile electrolyzerItem = models().cube(
                "electrolyzer_icon",
                modLoc("block/electrolyzer_back"),
                modLoc("block/electrolyzer_back"),
                modLoc("block/electrolyzer_front"),
                modLoc("block/electrolyzer_back"),
                modLoc("block/electrolyzer_side_orange"),
                modLoc("block/electrolyzer_side_blue")
        ).texture("particle", modLoc("block/electrolyzer_front"));
        simpleBlockItem(ModBlocks.ELECTROLYZER.get(), electrolyzerItem);
        registerPoweredDirectionalMachine(
                ModBlocks.ELECTROSTATIC_SEPARATOR,
                "electrostatic_separator_back", "electrostatic_separator_back",
                "electrostatic_separator_front", "electrostatic_separator_back",
                "electrostatic_separator_side_vent", "electrostatic_separator_side_coil",
                "electrostatic_separator_back", "electrostatic_separator_back",
                "electrostatic_separator_front_off", "electrostatic_separator_back",
                "electrostatic_separator_side_vent_off", "electrostatic_separator_side_coil_off"
        );
        registerHorizontalCubeAllMachine(ModBlocks.HYDROPONIC_PLANTER);
        ModelFile cosmicParticle = models().getBuilder("block/cosmic_collector")
                .texture("particle", modLoc("block/cosmic_collector_front"));
        getVariantBuilder(ModBlocks.COSMIC_COLLECTOR.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(cosmicParticle).build());
        ModelFile cosmicItem = models().cube(
                "cosmic_collector_icon",
                modLoc("block/cosmic_collector_side_core"),
                modLoc("block/cosmic_collector_top"),
                modLoc("block/cosmic_collector_front"),
                modLoc("block/cosmic_collector_side_core"),
                modLoc("block/cosmic_collector_side_core"),
                modLoc("block/cosmic_collector_side_capacitor")
        ).texture("particle", modLoc("block/cosmic_collector_front"));
        simpleBlockItem(ModBlocks.COSMIC_COLLECTOR.get(), cosmicItem);
        registerHydrogenGenerator();
        registerCrimsonRtg();

        // Crimson Corruption Biome Expansion
        simpleBlockWithItem(
                ModBlocks.CORRUPTED_REGOLITH.get(),
                models().cubeBottomTop(
                        "corrupted_regolith",
                        modLoc("block/corrupted_regolith_side"),
                        modLoc("block/corrupted_regolith_bottom"),
                        modLoc("block/corrupted_regolith_top")
                )
        );
        registerCubeAllBlock(ModBlocks.CRIMSON_BIOMASS_BLOCK);
        registerInfestedAnorthosite();
        registerSporeGeyserConcave();
        registerSporeTendril3D();
        registerCrimsonSporePod3D();
        registerPulsingSporeCap3D();
        ModelFile spikesModel = models().getExistingFile(modLoc("block/crimson_crystalline_spikes"));
        simpleBlockWithItem(ModBlocks.CRIMSON_CRYSTALLINE_SPIKES.get(), spikesModel);
        simpleBlock(
                ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get(),
                models().cross("crystalline_crimson_cluster", modLoc("block/crystalline_crimson_cluster")).renderType("cutout")
        );
        ModelFile pillarModel = models().getBuilder("block/corrupted_hive_pillar")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("side", modLoc("block/corrupted_hive_pillar"))
                .texture("end", modLoc("block/corrupted_hive_pillar_top"))
                .texture("particle", modLoc("block/corrupted_hive_pillar"))
                .element()
                .from(2, 0, 2).to(14, 16, 14)
                .allFaces((dir, face) -> face.texture(dir.getAxis().isVertical() ? "#end" : "#side"))
                .end();
        axisBlock((RotatedPillarBlock) ModBlocks.CORRUPTED_HIVE_PILLAR.get(), pillarModel, pillarModel);
        simpleBlockItem(ModBlocks.CORRUPTED_HIVE_PILLAR.get(), pillarModel);
        registerMultifaceVein(ModBlocks.CRIMSON_VEIN_MESH);
    }

    private void registerCrossPlant(DeferredBlock<?> block) {
        String name = block.getId().getPath();
        simpleBlock(block.get(), models().cross(name, modLoc("block/" + name)).renderType("cutout"));
        itemModels().singleTexture(name, mcLoc("item/generated"), "layer0", modLoc("block/" + name));
    }

    private void registerCrimsonSporePod3D() {
        ModelFile podModel = models().getBuilder("block/crimson_spore_pod")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("body", modLoc("block/crimson_spore_pod_body"))
                .texture("top", modLoc("block/crimson_spore_pod_top"))
                .texture("particle", modLoc("block/crimson_spore_pod_body"))
                .renderType("cutout")
                // 4 creeping crimson root legs
                .element().from(1.5F, 0, 7).to(5, 1.5F, 9)
                .allFaces((d, f) -> f.texture("#body").uvs(0, 12, 16, 16)).end()
                .element().from(11, 0, 7).to(14.5F, 1.5F, 9)
                .allFaces((d, f) -> f.texture("#body").uvs(0, 12, 16, 16)).end()
                .element().from(7, 0, 1.5F).to(9, 1.5F, 5)
                .allFaces((d, f) -> f.texture("#body").uvs(0, 12, 16, 16)).end()
                .element().from(7, 0, 11).to(9, 1.5F, 14.5F)
                .allFaces((d, f) -> f.texture("#body").uvs(0, 12, 16, 16)).end()
                // Lower root collar
                .element().from(5, 0, 5).to(11, 2.5F, 11)
                .allFaces((d, f) -> f.texture("#body").uvs(2, 9, 14, 15)).end()
                // Main organic ribbed bulb
                .element().from(3.8F, 2.5F, 3.8F).to(12.2F, 8.8F, 12.2F)
                .allFaces((d, f) -> f.texture("#body").uvs(0, 0, 16, 12)).end()
                // Glowing fullbright spore crown
                .element().from(5.2F, 8.8F, 5.2F).to(10.8F, 11.2F, 10.8F)
                .shade(false)
                .allFaces((d, f) -> f.texture(d == Direction.UP ? "#top" : "#body")
                        .uvs(d == Direction.UP ? 0 : 2, 0, d == Direction.UP ? 16 : 14, d == Direction.UP ? 16 : 4)
                        .emissivity(15, 15))
                .end();
        simpleBlock(ModBlocks.CRIMSON_SPORE_POD.get(), podModel);
        simpleBlockItem(ModBlocks.CRIMSON_SPORE_POD.get(), podModel);
    }

    private void registerPulsingSporeCap3D() {
        ModelFile capModel = models().getBuilder("block/pulsing_spore_cap")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("stem", modLoc("block/pulsing_spore_cap_stem"))
                .texture("side", modLoc("block/pulsing_spore_cap_side"))
                .texture("top", modLoc("block/pulsing_spore_cap_top"))
                .texture("particle", modLoc("block/pulsing_spore_cap_side"))
                .renderType("cutout")
                // Base stem foot (2/3 scale)
                .element().from(6.0F, 0, 6.0F).to(10.0F, 1.7F, 10.0F)
                .allFaces((d, f) -> f.texture("#stem").uvs(2, 10, 14, 16)).end()
                // Upper stem stalk (2/3 scale)
                .element().from(6.7F, 1.7F, 6.7F).to(9.3F, 3.7F, 9.3F)
                .allFaces((d, f) -> f.texture("#stem").uvs(4, 2, 12, 10)).end()
                // Lower wide cap (2/3 scale)
                .element().from(4.0F, 3.7F, 4.0F).to(12.0F, 6.3F, 12.0F)
                .shade(false)
                .allFaces((d, f) -> f.texture(d.getAxis().isVertical() ? "#top" : "#side")
                        .uvs(0, 0, 16, d.getAxis().isVertical() ? 16 : 8)
                        .emissivity(12, 12))
                .end()
                // Upper glowing dome cap (2/3 scale)
                .element().from(5.3F, 6.3F, 5.3F).to(10.7F, 8.0F, 10.7F)
                .shade(false)
                .allFaces((d, f) -> f.texture(d.getAxis().isVertical() ? "#top" : "#side")
                        .uvs(0, 0, 16, d.getAxis().isVertical() ? 16 : 6)
                        .emissivity(15, 15))
                .end();
        simpleBlock(ModBlocks.PULSING_SPORE_CAP.get(), capModel);
        simpleBlockItem(ModBlocks.PULSING_SPORE_CAP.get(), capModel);
    }

    private void registerSporeTendril3D() {
        ModelFile tendrilModel = models().getBuilder("block/spore_tendril")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("cross", modLoc("block/spore_tendril"))
                .texture("stem", modLoc("block/spore_tendril_stem"))
                .texture("bulb", modLoc("block/spore_tendril_bulb"))
                .texture("particle", modLoc("block/spore_tendril"))
                .renderType("cutout")
                // Crossed curling base tendrils (2 diagonal planes)
                .element().from(0.8F, 0, 8).to(15.2F, 14, 8)
                .rotation().origin(8, 8, 8).axis(Direction.Axis.Y).angle(45).rescale(true).end()
                .shade(false)
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#cross").end()
                .face(Direction.SOUTH).uvs(0, 0, 16, 16).texture("#cross").end()
                .end()
                .element().from(0.8F, 0, 8).to(15.2F, 14, 8)
                .rotation().origin(8, 8, 8).axis(Direction.Axis.Y).angle(-45).rescale(true).end()
                .shade(false)
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#cross").end()
                .face(Direction.SOUTH).uvs(0, 0, 16, 16).texture("#cross").end()
                .end()
                // Central 3D trunk
                .element().from(6.8F, 0, 6.8F).to(9.2F, 5.8F, 9.2F)
                .allFaces((d, f) -> f.texture("#stem").uvs(2, 2, 14, 14)).end()
                // Left upper branch + glowing cube spore bulb
                .element().from(4.2F, 5.5F, 5.2F).to(5.6F, 10.5F, 6.6F)
                .rotation().origin(5, 5.5F, 6).axis(Direction.Axis.Z).angle(22.5F).end()
                .allFaces((d, f) -> f.texture("#stem").uvs(4, 0, 12, 16)).end()
                .element().from(3.2F, 10.2F, 4.2F).to(6.0F, 12.8F, 7.0F)
                .shade(false)
                .allFaces((d, f) -> f.texture("#bulb").uvs(0, 0, 16, 16).emissivity(12, 12)).end()
                // Right arching branch + tip spore bulb
                .element().from(8.8F, 5.2F, 8.8F).to(10.2F, 10.8F, 10.2F)
                .rotation().origin(9, 5.2F, 9).axis(Direction.Axis.Z).angle(-22.5F).end()
                .allFaces((d, f) -> f.texture("#stem").uvs(4, 0, 12, 16)).end()
                .element().from(10.2F, 9.8F, 9.5F).to(13.2F, 11.2F, 10.9F)
                .allFaces((d, f) -> f.texture("#stem").uvs(0, 4, 16, 12)).end()
                .element().from(12.2F, 8.2F, 9.2F).to(14.2F, 10.2F, 11.2F)
                .shade(false)
                .allFaces((d, f) -> f.texture("#bulb").uvs(0, 0, 16, 16).emissivity(12, 12)).end()
                // Lower side shoot + small cube bulb
                .element().from(8.5F, 2.8F, 4.5F).to(11.5F, 4.0F, 5.6F)
                .allFaces((d, f) -> f.texture("#stem").uvs(2, 4, 14, 10)).end()
                .element().from(10.8F, 3.8F, 3.6F).to(12.8F, 5.8F, 5.6F)
                .shade(false)
                .allFaces((d, f) -> f.texture("#bulb").uvs(0, 0, 16, 16).emissivity(12, 12)).end();
        simpleBlock(ModBlocks.SPORE_TENDRIL.get(), tendrilModel);
        simpleBlockItem(ModBlocks.SPORE_TENDRIL.get(), tendrilModel);
    }

    private void registerSporeGeyserConcave() {
        ModelFile geyserModel = models().getBuilder("block/spore_geyser")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", modLoc("block/spore_vent_side"))
                .texture("top", modLoc("block/spore_vent_top"))
                .texture("side", modLoc("block/spore_vent_side"))
                .texture("bottom", modLoc("block/spore_vent_bottom"))
                .texture("inner", modLoc("block/spore_vent_inner"))
                // Base [0,0,0] -> [16,8,16]
                .element().from(0, 0, 0).to(16, 8, 16)
                .face(Direction.NORTH).uvs(0, 8, 16, 16).texture("#side").cullface(Direction.NORTH).end()
                .face(Direction.EAST).uvs(0, 8, 16, 16).texture("#side").cullface(Direction.EAST).end()
                .face(Direction.SOUTH).uvs(0, 8, 16, 16).texture("#side").cullface(Direction.SOUTH).end()
                .face(Direction.WEST).uvs(0, 8, 16, 16).texture("#side").cullface(Direction.WEST).end()
                .face(Direction.DOWN).uvs(0, 0, 16, 16).texture("#bottom").cullface(Direction.DOWN).end()
                .face(Direction.UP).uvs(5, 5, 11, 11).texture("#inner").end()
                .end()
                // wall_north [0,8,0] -> [16,16,5]
                .element().from(0, 8, 0).to(16, 16, 5)
                .face(Direction.NORTH).uvs(0, 0, 16, 8).texture("#side").cullface(Direction.NORTH).end()
                .face(Direction.EAST).uvs(11, 0, 16, 8).texture("#side").cullface(Direction.EAST).end()
                .face(Direction.SOUTH).uvs(5, 0, 11, 8).texture("#inner").end()
                .face(Direction.WEST).uvs(0, 0, 5, 8).texture("#side").cullface(Direction.WEST).end()
                .face(Direction.UP).uvs(0, 0, 16, 5).texture("#top").cullface(Direction.UP).end()
                .end()
                // wall_south [0,8,11] -> [16,16,16]
                .element().from(0, 8, 11).to(16, 16, 16)
                .face(Direction.NORTH).uvs(5, 0, 11, 8).texture("#inner").end()
                .face(Direction.EAST).uvs(0, 0, 5, 8).texture("#side").cullface(Direction.EAST).end()
                .face(Direction.SOUTH).uvs(0, 0, 16, 8).texture("#side").cullface(Direction.SOUTH).end()
                .face(Direction.WEST).uvs(11, 0, 16, 8).texture("#side").cullface(Direction.WEST).end()
                .face(Direction.UP).uvs(0, 11, 16, 16).texture("#top").cullface(Direction.UP).end()
                .end()
                // wall_west [0,8,5] -> [5,16,11]
                .element().from(0, 8, 5).to(5, 16, 11)
                .face(Direction.EAST).uvs(5, 0, 11, 8).texture("#inner").end()
                .face(Direction.WEST).uvs(5, 0, 11, 8).texture("#side").cullface(Direction.WEST).end()
                .face(Direction.UP).uvs(0, 5, 5, 11).texture("#top").cullface(Direction.UP).end()
                .end()
                // wall_east [11,8,5] -> [16,16,11]
                .element().from(11, 8, 5).to(16, 16, 11)
                .face(Direction.EAST).uvs(5, 0, 11, 8).texture("#side").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(5, 0, 11, 8).texture("#inner").end()
                .face(Direction.UP).uvs(11, 5, 16, 11).texture("#top").cullface(Direction.UP).end()
                .end();
        simpleBlock(ModBlocks.SPORE_GEYSER.get(), geyserModel);
        simpleBlockItem(ModBlocks.SPORE_GEYSER.get(), geyserModel);
    }

    private void registerMultifaceVein(DeferredBlock<?> block) {
        String name = block.getId().getPath();
        ModelFile faceModel = models().getBuilder("block/" + name)
                .texture("vein", modLoc("block/" + name))
                .texture("particle", modLoc("block/" + name))
                .renderType("cutout")
                .ao(false)
                .element()
                .from(0, 0, 0.1F).to(16, 16, 0.1F)
                .shade(false)
                .face(Direction.NORTH).uvs(16, 0, 0, 16).texture("#vein").end()
                .face(Direction.SOUTH).uvs(0, 0, 16, 16).texture("#vein").end()
                .end();

        ModelFile downWithSideDrape = models().getBuilder("block/" + name + "_down")
                .texture("vein", modLoc("block/" + name))
                .texture("particle", modLoc("block/" + name))
                .renderType("cutout")
                .ao(false)
                .element()
                .from(0, 0.1F, 0).to(16, 0.1F, 16)
                .shade(false)
                .face(Direction.UP).uvs(0, 0, 16, 16).texture("#vein").end()
                .face(Direction.DOWN).uvs(0, 16, 16, 0).texture("#vein").end()
                .end()
                .element()
                .from(-0.05F, -5.0F, -0.05F).to(16.05F, 0.0F, 16.05F)
                .shade(false)
                .face(Direction.NORTH).uvs(0, 0, 16, 5).texture("#vein").end()
                .face(Direction.SOUTH).uvs(0, 0, 16, 5).texture("#vein").end()
                .face(Direction.EAST).uvs(0, 0, 16, 5).texture("#vein").end()
                .face(Direction.WEST).uvs(0, 0, 16, 5).texture("#vein").end()
                .end();

        MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get());
        addMultifacePart(builder, faceModel, net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(Direction.NORTH), 0, 0);
        addMultifacePart(builder, faceModel, net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(Direction.EAST), 0, 90);
        addMultifacePart(builder, faceModel, net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(Direction.SOUTH), 0, 180);
        addMultifacePart(builder, faceModel, net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(Direction.WEST), 0, 270);
        addMultifacePart(builder, faceModel, net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(Direction.UP), 270, 0);
        addMultifacePart(builder, downWithSideDrape, net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(Direction.DOWN), 0, 0);
        itemModels().singleTexture(name, mcLoc("item/generated"), "layer0", modLoc("block/" + name));
    }

    private void addMultifacePart(MultiPartBlockStateBuilder builder, ModelFile model, BooleanProperty prop, int rotX, int rotY) {
        builder.part().modelFile(model).rotationX(rotX).rotationY(rotY).uvLock(false).addModel().condition(prop, true).end();
    }

    private void registerCubeAllBlock(DeferredBlock<?> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }

    private void registerOxygenSealer() {
        ModelFile sealedModel = models().cube(
                "oxygen_sealer",
                modLoc("block/oxygen_sealer_bottom"),
                modLoc("block/oxygen_sealer_top"),
                modLoc("block/oxygen_sealer_front"),
                modLoc("block/oxygen_sealer_side"),
                modLoc("block/oxygen_sealer_side"),
                modLoc("block/oxygen_sealer_side")
        ).texture("particle", modLoc("block/oxygen_sealer_front"));

        ModelFile pressurizingModel = models().cube(
                "oxygen_sealer_pressurizing",
                modLoc("block/oxygen_sealer_bottom"),
                modLoc("block/oxygen_sealer_top"),
                modLoc("block/oxygen_sealer_front_pressurizing"),
                modLoc("block/oxygen_sealer_side"),
                modLoc("block/oxygen_sealer_side"),
                modLoc("block/oxygen_sealer_side")
        ).texture("particle", modLoc("block/oxygen_sealer_front_pressurizing"));

        ModelFile unsealedModel = models().cube(
                "oxygen_sealer_unsealed",
                modLoc("block/oxygen_sealer_bottom"),
                modLoc("block/oxygen_sealer_top"),
                modLoc("block/oxygen_sealer_front_unsealed"),
                modLoc("block/oxygen_sealer_side"),
                modLoc("block/oxygen_sealer_side"),
                modLoc("block/oxygen_sealer_side")
        ).texture("particle", modLoc("block/oxygen_sealer_front_unsealed"));

        getVariantBuilder(ModBlocks.OXYGEN_SEALER.get()).forAllStates(state -> {
            Direction dir = state.getValue(SimpleMachineBlock.FACING);
            OxygenSealerState sealerState = state.getValue(OxygenSealerBlock.SEALER_STATE);
            ModelFile model = switch (sealerState) {
                case SEALED -> sealedModel;
                case PRESSURIZING -> pressurizingModel;
                case UNSEALED -> unsealedModel;
            };
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationY(((int) dir.toYRot() + 180) % 360)
                    .build();
        });
        simpleBlockItem(ModBlocks.OXYGEN_SEALER.get(), sealedModel);
    }

    private void registerAlloySmelter() {
        ModelFile onModel = models().cube(
                "alloy_smelter",
                modLoc("block/alloy_smelter_bottom"),
                modLoc("block/alloy_smelter_top"),
                modLoc("block/alloy_smelter_front_on"),
                modLoc("block/alloy_smelter_back"),
                modLoc("block/alloy_smelter_side"),
                modLoc("block/alloy_smelter_side")
        ).texture("particle", modLoc("block/alloy_smelter_front_on"));

        ModelFile offModel = models().cube(
                "alloy_smelter_off",
                modLoc("block/alloy_smelter_bottom"),
                modLoc("block/alloy_smelter_top"),
                modLoc("block/alloy_smelter_front_off"),
                modLoc("block/alloy_smelter_back"),
                modLoc("block/alloy_smelter_side"),
                modLoc("block/alloy_smelter_side")
        ).texture("particle", modLoc("block/alloy_smelter_front_off"));

        getVariantBuilder(ModBlocks.ALLOY_SMELTER.get()).forAllStates(state -> {
            Direction dir = state.getValue(SimpleMachineBlock.FACING);
            boolean lit = state.getValue(com.samtche.lastonthemoon.block.AlloySmelterBlock.LIT);
            return ConfiguredModel.builder()
                    .modelFile(lit ? onModel : offModel)
                    .rotationY(((int) dir.toYRot() + 180) % 360)
                    .build();
        });
        simpleBlockItem(ModBlocks.ALLOY_SMELTER.get(), offModel);
    }

    private void registerHydrogenGenerator() {
        ModelFile onModel = models().cube(
                "hydrogen_generator",
                modLoc("block/hydrogen_generator_bottom"),
                modLoc("block/hydrogen_generator_top"),
                modLoc("block/hydrogen_generator_front_on"),
                modLoc("block/hydrogen_generator_back"),
                modLoc("block/hydrogen_generator_side"),
                modLoc("block/hydrogen_generator_side")
        ).texture("particle", modLoc("block/hydrogen_generator_front_on"));

        ModelFile offModel = models().cube(
                "hydrogen_generator_off",
                modLoc("block/hydrogen_generator_bottom"),
                modLoc("block/hydrogen_generator_top"),
                modLoc("block/hydrogen_generator_front_off"),
                modLoc("block/hydrogen_generator_back"),
                modLoc("block/hydrogen_generator_side"),
                modLoc("block/hydrogen_generator_side")
        ).texture("particle", modLoc("block/hydrogen_generator_front_off"));

        getVariantBuilder(ModBlocks.HYDROGEN_GENERATOR.get()).forAllStates(state -> {
            Direction dir = state.getValue(SimpleMachineBlock.FACING);
            boolean lit = state.getValue(com.samtche.lastonthemoon.block.HydrogenGeneratorBlock.LIT);
            return ConfiguredModel.builder()
                    .modelFile(lit ? onModel : offModel)
                    .rotationY(((int) dir.toYRot() + 180) % 360)
                    .build();
        });
        simpleBlockItem(ModBlocks.HYDROGEN_GENERATOR.get(), offModel);
    }

    private void registerCrimsonRtg() {
        ModelFile onModel = models().cube(
                "crimson_rtg_generator",
                modLoc("block/crimson_rtg_bottom"),
                modLoc("block/crimson_rtg_top"),
                modLoc("block/crimson_rtg_front_on"),
                modLoc("block/crimson_rtg_back"),
                modLoc("block/crimson_rtg_side"),
                modLoc("block/crimson_rtg_side")
        ).texture("particle", modLoc("block/crimson_rtg_front_on"));

        ModelFile offModel = models().cube(
                "crimson_rtg_generator_off",
                modLoc("block/crimson_rtg_bottom"),
                modLoc("block/crimson_rtg_top"),
                modLoc("block/crimson_rtg_front_off"),
                modLoc("block/crimson_rtg_back"),
                modLoc("block/crimson_rtg_side"),
                modLoc("block/crimson_rtg_side")
        ).texture("particle", modLoc("block/crimson_rtg_front_off"));

        getVariantBuilder(ModBlocks.CRIMSON_RTG_GENERATOR.get()).forAllStates(state -> {
            Direction dir = state.getValue(SimpleMachineBlock.FACING);
            boolean lit = state.getValue(com.samtche.lastonthemoon.block.CrimsonRtgBlock.LIT);
            return ConfiguredModel.builder()
                    .modelFile(lit ? onModel : offModel)
                    .rotationY(((int) dir.toYRot() + 180) % 360)
                    .build();
        });
        simpleBlockItem(ModBlocks.CRIMSON_RTG_GENERATOR.get(), offModel);
    }

    private void registerLunarRegolith() {
        ModelFile m0 = models().cubeAll("lunar_regolith", modLoc("block/lunar_regolith"));
        ModelFile m1 = models().cubeAll("lunar_regolith_1", modLoc("block/lunar_regolith_1"));
        ModelFile m2 = models().cubeAll("lunar_regolith_2", modLoc("block/lunar_regolith_2"));
        ModelFile m3 = models().cubeAll("lunar_regolith_3", modLoc("block/lunar_regolith_3"));

        simpleBlock(
                ModBlocks.LUNAR_REGOLITH.get(),
                new ConfiguredModel(m0),
                new ConfiguredModel(m1),
                new ConfiguredModel(m2),
                new ConfiguredModel(m3)
        );
        simpleBlockItem(ModBlocks.LUNAR_REGOLITH.get(), m0);
    }

    private void registerLunarBasalt() {
        ModelFile m0 = models().cubeAll("lunar_basalt", modLoc("block/lunar_basalt"));
        ModelFile m1 = models().cubeAll("lunar_basalt_1", modLoc("block/lunar_basalt_1"));
        ModelFile m2 = models().cubeAll("lunar_basalt_2", modLoc("block/lunar_basalt_2"));
        ModelFile m3 = models().cubeAll("lunar_basalt_3", modLoc("block/lunar_basalt_3"));

        simpleBlock(
                ModBlocks.LUNAR_BASALT.get(),
                new ConfiguredModel(m0),
                new ConfiguredModel(m1),
                new ConfiguredModel(m2),
                new ConfiguredModel(m3)
        );
        simpleBlockItem(ModBlocks.LUNAR_BASALT.get(), m0);
    }

    private void registerHelium3Ore() {
        ModelFile model = models().getBuilder("block/helium3_ore")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .renderType("cutout")
                .texture("particle", modLoc("block/helium3_ore_north"))
                .texture("up", modLoc("block/helium3_ore_top"))
                .texture("down", modLoc("block/helium3_ore_bottom"))
                .texture("north", modLoc("block/helium3_ore_north"))
                .texture("east", modLoc("block/helium3_ore_east"))
                .texture("south", modLoc("block/helium3_ore_south"))
                .texture("west", modLoc("block/helium3_ore_west"))
                .texture("up_glow", modLoc("block/helium3_ore_top_glow"))
                .texture("down_glow", modLoc("block/helium3_ore_bottom_glow"))
                .texture("north_glow", modLoc("block/helium3_ore_north_glow"))
                .texture("east_glow", modLoc("block/helium3_ore_east_glow"))
                .texture("south_glow", modLoc("block/helium3_ore_south_glow"))
                .texture("west_glow", modLoc("block/helium3_ore_west_glow"))
                .element()
                .from(0, 0, 0).to(16, 16, 16)
                .face(Direction.DOWN).texture("#down").cullface(Direction.DOWN).end()
                .face(Direction.UP).texture("#up").cullface(Direction.UP).end()
                .face(Direction.NORTH).texture("#north").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).texture("#south").cullface(Direction.SOUTH).end()
                .face(Direction.WEST).texture("#west").cullface(Direction.WEST).end()
                .face(Direction.EAST).texture("#east").cullface(Direction.EAST).end()
                .end()
                .element()
                .from(0, 0, 0).to(16, 16, 16)
                .shade(false)
                .emissivity(15, 15)
                .face(Direction.DOWN).texture("#down_glow").cullface(Direction.DOWN).end()
                .face(Direction.UP).texture("#up_glow").cullface(Direction.UP).end()
                .face(Direction.NORTH).texture("#north_glow").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).texture("#south_glow").cullface(Direction.SOUTH).end()
                .face(Direction.WEST).texture("#west_glow").cullface(Direction.WEST).end()
                .face(Direction.EAST).texture("#east_glow").cullface(Direction.EAST).end()
                .end();

        simpleBlock(
                ModBlocks.HELIUM3_ORE.get(),
                ConfiguredModel.builder()
                        .modelFile(model).nextModel()
                        .modelFile(model).rotationY(90).nextModel()
                        .modelFile(model).rotationY(180).nextModel()
                        .modelFile(model).rotationY(270)
                        .build()
        );
        simpleBlockItem(ModBlocks.HELIUM3_ORE.get(), model);
    }

    private void registerInfestedAnorthosite() {
        ModelFile model = models().cube(
                "infested_anorthosite",
                modLoc("block/infested_anorthosite_bottom"),
                modLoc("block/infested_anorthosite_top"),
                modLoc("block/infested_anorthosite_north"),
                modLoc("block/infested_anorthosite_south"),
                modLoc("block/infested_anorthosite_east"),
                modLoc("block/infested_anorthosite_west")
        ).texture("particle", modLoc("block/infested_anorthosite_north"));

        simpleBlock(
                ModBlocks.INFESTED_ANORTHOSITE.get(),
                ConfiguredModel.builder()
                        .modelFile(model).nextModel()
                        .modelFile(model).rotationY(90).nextModel()
                        .modelFile(model).rotationY(180).nextModel()
                        .modelFile(model).rotationY(270)
                        .build()
        );
        simpleBlockItem(ModBlocks.INFESTED_ANORTHOSITE.get(), model);
    }

    private void registerHorizontalCubeAllMachine(DeferredBlock<?> block) {
        ModelFile model = cubeAll(block.get());
        registerPoweredMachineStates(block, model, model);
        simpleBlockItem(block.get(), model);
    }

    private void registerPoweredDirectionalMachine(
            DeferredBlock<?> block,
            String upOn, String downOn, String frontOn, String backOn, String eastOn, String westOn,
            String upOff, String downOff, String frontOff, String backOff, String eastOff, String westOff) {
        String name = block.getId().getPath();
        ModelFile onModel = models().cube(
                name,
                modLoc("block/" + downOn),
                modLoc("block/" + upOn),
                modLoc("block/" + frontOn),
                modLoc("block/" + backOn),
                modLoc("block/" + eastOn),
                modLoc("block/" + westOn)
        ).texture("particle", modLoc("block/" + frontOn));
        ModelFile offModel = models().cube(
                name + "_off",
                modLoc("block/" + downOff),
                modLoc("block/" + upOff),
                modLoc("block/" + frontOff),
                modLoc("block/" + backOff),
                modLoc("block/" + eastOff),
                modLoc("block/" + westOff)
        ).texture("particle", modLoc("block/" + frontOff));
        registerPoweredMachineStates(block, onModel, offModel);
        simpleBlockItem(block.get(), onModel);
    }

    private void registerPoweredMachineStates(DeferredBlock<?> block, ModelFile onModel, ModelFile offModel) {
        getVariantBuilder(block.get()).forAllStates(state -> {
            Direction dir = state.getValue(SimpleMachineBlock.FACING);
            boolean powered = state.getValue(SimpleMachineBlock.POWERED);
            return ConfiguredModel.builder()
                    .modelFile(powered ? onModel : offModel)
                    .rotationY(((int) dir.toYRot() + 180) % 360)
                    .build();
        });
    }

    private void registerTranslucentCubeAllBlock(DeferredBlock<?> block) {
        String name = block.getId().getPath();
        simpleBlockWithItem(
                block.get(),
                models().cubeAll(name, blockTexture(block.get())).renderType("translucent")
        );
    }

    private void registerConnectedBlock(DeferredBlock<?> block, String centerRenderType, String edgeRenderType) {
        String name = block.getId().getPath();
        ModelFile centerModel = models()
                .cubeAll(name + "_center", modLoc("block/" + name + "_center"))
                .renderType(centerRenderType);

        ModelFile inventoryModel = models()
                .cubeAll(name + "_inventory", blockTexture(block.get()))
                .renderType(centerRenderType);

        MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get())
                .part().modelFile(centerModel).addModel().end();

        addConnectedEdgePart(builder, name, "up", LunarGlassBlock.UP, 0, 15, 0, 16, 16, 16, edgeRenderType,
                Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
        addConnectedEdgePart(builder, name, "down", LunarGlassBlock.DOWN, 0, 0, 0, 16, 1, 16, edgeRenderType,
                Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
        addConnectedEdgePart(builder, name, "north", LunarGlassBlock.NORTH, 0, 0, 0, 16, 16, 1, edgeRenderType,
                Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST);
        addConnectedEdgePart(builder, name, "south", LunarGlassBlock.SOUTH, 0, 0, 15, 16, 16, 16, edgeRenderType,
                Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST);
        addConnectedEdgePart(builder, name, "west", LunarGlassBlock.WEST, 0, 0, 0, 1, 16, 16, edgeRenderType,
                Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH);
        addConnectedEdgePart(builder, name, "east", LunarGlassBlock.EAST, 15, 0, 0, 16, 16, 16, edgeRenderType,
                Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH);

        simpleBlockItem(block.get(), inventoryModel);
    }

    private void addConnectedEdgePart(MultiPartBlockStateBuilder builder, String name, String suffix, BooleanProperty property,
                                      float x1, float y1, float z1, float x2, float y2, float z2,
                                      String edgeRenderType, Direction... faces) {
        BlockModelBuilder edgeModel = models().getBuilder("block/" + name + "_edge_" + suffix)
                .texture("frame", modLoc("block/" + name + "_frame"))
                .texture("particle", modLoc("block/" + name))
                .renderType(edgeRenderType);

        var element = edgeModel.element().from(x1, y1, z1).to(x2, y2, z2);
        for (Direction face : faces) {
            element.face(face).texture("#frame").cullface(face).end();
        }
        element.end();

        builder.part()
                .modelFile(edgeModel)
                .addModel()
                .condition(property, false)
                .end();
    }
}
