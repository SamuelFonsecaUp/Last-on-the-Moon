package com.samtche.lastonthemoon.worldgen;

import com.mojang.datafixers.util.Pair;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModFeatures;
import net.minecraft.world.entity.MobCategory;
import com.samtche.lastonthemoon.worldgen.structure.LunarOutpostStructure;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

import java.util.List;
import java.util.Map;
import java.util.OptionalLong;

/**
 * Defines all worldgen keys and DataGen bootstrap methods for the Lunar world preset,
 * including 4 distinct lunar biomes, underground caves, ice stalagmites, hidden lunar forest,
 * corrupted zones, and the Lunar Outpost structure.
 */
public final class ModWorldGen {
    public static final ResourceLocation LUNAR_SKY_EFFECTS =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_sky");

    // Biomes
    public static final ResourceKey<Biome> LUNAR_SURFACE_BIOME =
            ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_surface"));
    public static final ResourceKey<Biome> LUNAR_ICE_FIELDS_BIOME =
            ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_ice_fields"));
    public static final ResourceKey<Biome> LUNAR_CORRUPTED_WASTES_BIOME =
            ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_corrupted_wastes"));
    public static final ResourceKey<Biome> LUNAR_HIDDEN_FOREST_BIOME =
            ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_hidden_forest"));

    // Dimension, Noise, Preset
    public static final ResourceKey<DimensionType> LUNAR_DIMENSION_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_dimension_type"));
    public static final ResourceKey<NoiseGeneratorSettings> LUNAR_NOISE_SETTINGS =
            ResourceKey.create(Registries.NOISE_SETTINGS, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_noise_settings"));
    public static final ResourceKey<WorldPreset> LUNAR_WORLD_PRESET =
            ResourceKey.create(Registries.WORLD_PRESET, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_world"));

    // Crimson Nest Boss Dimension & Biome
    public static final ResourceKey<net.minecraft.world.level.Level> CRIMSON_NEST_DIMENSION =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "crimson_nest"));
    public static final ResourceKey<DimensionType> CRIMSON_NEST_DIMENSION_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "crimson_nest_type"));
    public static final ResourceKey<Biome> CRIMSON_NEST_BIOME =
            ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "crimson_nest_biome"));

    // Structures
    public static final ResourceKey<Structure> LUNAR_OUTPOST_STRUCTURE =
            ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_outpost"));
    public static final ResourceKey<StructureSet> LUNAR_OUTPOST_STRUCTURE_SET =
            ResourceKey.create(Registries.STRUCTURE_SET, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_outpost"));
    public static final ResourceKey<Structure> CRIMSON_STATION_STRUCTURE =
            ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "crimson_station"));
    public static final ResourceKey<StructureSet> CRIMSON_STATION_STRUCTURE_SET =
            ResourceKey.create(Registries.STRUCTURE_SET, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "crimson_station"));

    // Configured Features
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LUNAR_QUARTZ_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_lunar_quartz"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LUNAR_CARBON_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_lunar_carbon"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LUNAR_ILMENITE_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_lunar_ilmenite"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LUNAR_IRON_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_lunar_iron"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_HELIUM3_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_helium3"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> POCKET_LUNAR_ICE_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "pocket_lunar_ice"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> POCKET_CORRUPTED_ICE_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "pocket_corrupted_ice"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ICE_STALAGMITE_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ice_stalagmite"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUNAR_TREE_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUNAR_CRATER_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_crater"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRIMSON_CORRUPTION_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "crimson_corruption"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_SELENITE_SOIL_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_selenite_soil"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_GEOTHERMAL_VENT_CF =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_geothermal_vent"));

    // Placed Features
    public static final ResourceKey<PlacedFeature> ORE_LUNAR_QUARTZ_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_lunar_quartz"));
    public static final ResourceKey<PlacedFeature> ORE_LUNAR_CARBON_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_lunar_carbon"));
    public static final ResourceKey<PlacedFeature> ORE_LUNAR_ILMENITE_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_lunar_ilmenite"));
    public static final ResourceKey<PlacedFeature> ORE_LUNAR_IRON_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_lunar_iron"));
    public static final ResourceKey<PlacedFeature> ORE_HELIUM3_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_helium3"));
    public static final ResourceKey<PlacedFeature> POCKET_LUNAR_ICE_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "pocket_lunar_ice"));
    public static final ResourceKey<PlacedFeature> POCKET_CORRUPTED_ICE_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "pocket_corrupted_ice"));
    public static final ResourceKey<PlacedFeature> ICE_STALAGMITE_SURFACE_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ice_stalagmite_surface"));
    public static final ResourceKey<PlacedFeature> LUNAR_TREE_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_tree"));
    public static final ResourceKey<PlacedFeature> LUNAR_CRATER_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_crater"));
    public static final ResourceKey<PlacedFeature> CRIMSON_CORRUPTION_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "crimson_corruption"));
    public static final ResourceKey<PlacedFeature> ORE_SELENITE_SOIL_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_selenite_soil"));
    public static final ResourceKey<PlacedFeature> ORE_GEOTHERMAL_VENT_PF =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "ore_geothermal_vent"));

    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModWorldGen::bootstrapConfiguredFeatures)
            .add(Registries.PLACED_FEATURE, ModWorldGen::bootstrapPlacedFeatures)
            .add(Registries.BIOME, ModWorldGen::bootstrapBiomes)
            .add(Registries.STRUCTURE, ModWorldGen::bootstrapStructures)
            .add(Registries.STRUCTURE_SET, ModWorldGen::bootstrapStructureSets)
            .add(Registries.DIMENSION_TYPE, ModWorldGen::bootstrapDimensionTypes)
            .add(Registries.NOISE_SETTINGS, ModWorldGen::bootstrapNoiseSettings)
            .add(Registries.WORLD_PRESET, ModWorldGen::bootstrapWorldPresets);

    private ModWorldGen() {
    }

    private static void bootstrapConfiguredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest basaltReplace = new BlockMatchTest(ModBlocks.LUNAR_BASALT.get());
        RuleTest regolithReplace = new BlockMatchTest(ModBlocks.LUNAR_REGOLITH.get());
        RuleTest corruptedBasaltReplace = new BlockMatchTest(ModBlocks.CORRUPTED_LUNAR_BASALT.get());
        RuleTest corruptedRegolithReplace = new BlockMatchTest(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get());

        context.register(ORE_LUNAR_QUARTZ_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(basaltReplace, ModBlocks.LUNAR_QUARTZ_ORE.get().defaultBlockState(), 7)
        ));
        context.register(ORE_LUNAR_CARBON_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(basaltReplace, ModBlocks.LUNAR_CARBON_ORE.get().defaultBlockState(), 8)
        ));
        context.register(ORE_LUNAR_ILMENITE_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(basaltReplace, ModBlocks.LUNAR_ILMENITE_ORE.get().defaultBlockState(), 6)
        ));
        context.register(ORE_LUNAR_IRON_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(basaltReplace, ModBlocks.LUNAR_IRON_ORE.get().defaultBlockState(), 8)
        ));
        context.register(ORE_HELIUM3_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(basaltReplace, ModBlocks.HELIUM3_ORE.get().defaultBlockState(), 4)
        ));
        context.register(POCKET_LUNAR_ICE_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(List.of(
                        OreConfiguration.target(regolithReplace, ModBlocks.LUNAR_ICE.get().defaultBlockState()),
                        OreConfiguration.target(basaltReplace, ModBlocks.LUNAR_ICE.get().defaultBlockState())
                ), 12)
        ));
        context.register(POCKET_CORRUPTED_ICE_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(List.of(
                        OreConfiguration.target(corruptedRegolithReplace, ModBlocks.CORRUPTED_LUNAR_ICE.get().defaultBlockState()),
                        OreConfiguration.target(corruptedBasaltReplace, ModBlocks.CORRUPTED_LUNAR_ICE.get().defaultBlockState())
                ), 10)
        ));
        context.register(ICE_STALAGMITE_CF, new ConfiguredFeature<>(
                ModFeatures.ICE_STALAGMITE.get(),
                NoneFeatureConfiguration.INSTANCE
        ));
        context.register(LUNAR_TREE_CF, new ConfiguredFeature<>(
                ModFeatures.LUNAR_TREE.get(),
                NoneFeatureConfiguration.INSTANCE
        ));
        context.register(LUNAR_CRATER_CF, new ConfiguredFeature<>(
                ModFeatures.LUNAR_CRATER.get(),
                NoneFeatureConfiguration.INSTANCE
        ));
        context.register(CRIMSON_CORRUPTION_CF, new ConfiguredFeature<>(
                ModFeatures.CRIMSON_CORRUPTION.get(),
                NoneFeatureConfiguration.INSTANCE
        ));
        // B-02 (decision D8): selenite soil and geothermal vents existed as blocks but never generated.
        context.register(ORE_SELENITE_SOIL_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(List.of(
                        OreConfiguration.target(basaltReplace, ModBlocks.SELENITE_SOIL.get().defaultBlockState()),
                        OreConfiguration.target(regolithReplace, ModBlocks.SELENITE_SOIL.get().defaultBlockState())
                ), 16)
        ));
        context.register(ORE_GEOTHERMAL_VENT_CF, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(basaltReplace, ModBlocks.GEOTHERMAL_VENT.get().defaultBlockState(), 3)
        ));
    }

    private static void bootstrapPlacedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(ORE_LUNAR_QUARTZ_PF, new PlacedFeature(
                configured.getOrThrow(ORE_LUNAR_QUARTZ_CF),
                orePlacement(8, HeightRangePlacement.uniform(VerticalAnchor.absolute(-20), VerticalAnchor.absolute(52)))
        ));
        context.register(ORE_LUNAR_CARBON_PF, new PlacedFeature(
                configured.getOrThrow(ORE_LUNAR_CARBON_CF),
                orePlacement(9, HeightRangePlacement.uniform(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(30)))
        ));
        context.register(ORE_LUNAR_ILMENITE_PF, new PlacedFeature(
                configured.getOrThrow(ORE_LUNAR_ILMENITE_CF),
                orePlacement(7, HeightRangePlacement.triangle(VerticalAnchor.absolute(-20), VerticalAnchor.absolute(40)))
        ));
        context.register(ORE_LUNAR_IRON_PF, new PlacedFeature(
                configured.getOrThrow(ORE_LUNAR_IRON_CF),
                orePlacement(9, HeightRangePlacement.uniform(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(52)))
        ));
        context.register(ORE_HELIUM3_PF, new PlacedFeature(
                configured.getOrThrow(ORE_HELIUM3_CF),
                orePlacement(4, HeightRangePlacement.triangle(VerticalAnchor.absolute(-60), VerticalAnchor.absolute(12)))
        ));
        context.register(POCKET_LUNAR_ICE_PF, new PlacedFeature(
                configured.getOrThrow(POCKET_LUNAR_ICE_CF),
                orePlacement(8, HeightRangePlacement.uniform(VerticalAnchor.absolute(10), VerticalAnchor.absolute(45)))
        ));
        context.register(POCKET_CORRUPTED_ICE_PF, new PlacedFeature(
                configured.getOrThrow(POCKET_CORRUPTED_ICE_CF),
                orePlacement(6, HeightRangePlacement.uniform(VerticalAnchor.absolute(40), VerticalAnchor.absolute(115)))
        ));
        context.register(ICE_STALAGMITE_SURFACE_PF, new PlacedFeature(
                configured.getOrThrow(ICE_STALAGMITE_CF),
                List.of(
                        RarityFilter.onAverageOnceEvery(3),
                        CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));
        context.register(LUNAR_TREE_PF, new PlacedFeature(
                configured.getOrThrow(LUNAR_TREE_CF),
                List.of(
                        CountPlacement.of(16),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(48)),
                        BiomeFilter.biome()
                )
        ));
        context.register(LUNAR_CRATER_PF, new PlacedFeature(
                configured.getOrThrow(LUNAR_CRATER_CF),
                List.of(
                        RarityFilter.onAverageOnceEvery(4),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));
        context.register(ORE_SELENITE_SOIL_PF, new PlacedFeature(
                configured.getOrThrow(ORE_SELENITE_SOIL_CF),
                orePlacement(6, HeightRangePlacement.uniform(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(46)))
        ));
        context.register(ORE_GEOTHERMAL_VENT_PF, new PlacedFeature(
                configured.getOrThrow(ORE_GEOTHERMAL_VENT_CF),
                orePlacement(3, HeightRangePlacement.uniform(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(40)))
        ));
        context.register(CRIMSON_CORRUPTION_PF, new PlacedFeature(
                configured.getOrThrow(CRIMSON_CORRUPTION_CF),
                List.of(
                        CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()
                )
        ));
    }

    private static List<PlacementModifier> orePlacement(int countPerChunk, PlacementModifier heightRange) {
        return List.of(
                CountPlacement.of(countPerChunk),
                InSquarePlacement.spread(),
                heightRange,
                BiomeFilter.biome()
        );
    }

    private static BiomeGenerationSettings.Builder createBaseLunarGen(
            HolderGetter<PlacedFeature> placedFeatures,
            HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        // Underground caves & canyons
        builder.addCarver(GenerationStep.Carving.AIR, Carvers.CAVE);
        builder.addCarver(GenerationStep.Carving.AIR, Carvers.CAVE_EXTRA_UNDERGROUND);
        builder.addCarver(GenerationStep.Carving.AIR, Carvers.CANYON);
        // Lunar ores & surface impact craters
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ORE_LUNAR_QUARTZ_PF);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ORE_LUNAR_CARBON_PF);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ORE_LUNAR_ILMENITE_PF);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ORE_LUNAR_IRON_PF);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ORE_HELIUM3_PF);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, POCKET_LUNAR_ICE_PF);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, LUNAR_CRATER_PF);
        return builder;
    }

    private static void bootstrapBiomes(BootstrapContext<Biome> context) {
        HolderGetter<PlacedFeature> placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<ConfiguredWorldCarver<?>> carvers = context.lookup(Registries.CONFIGURED_CARVER);

        // 1. Standard Lunar Surface
        BiomeGenerationSettings.Builder surfaceGen = createBaseLunarGen(placedFeatures, carvers);
        context.register(LUNAR_SURFACE_BIOME, buildLunarBiome(surfaceGen, 0x030306));

        // 2. Lunar Ice Fields (Ice Stalagmites)
        BiomeGenerationSettings.Builder iceGen = createBaseLunarGen(placedFeatures, carvers);
        iceGen.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ICE_STALAGMITE_SURFACE_PF);
        context.register(LUNAR_ICE_FIELDS_BIOME, buildLunarBiome(iceGen, 0x050C17));

        // 3. Corrupted Lunar Wastes
        BiomeGenerationSettings.Builder corruptedGen = createBaseLunarGen(placedFeatures, carvers);
        corruptedGen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, POCKET_CORRUPTED_ICE_PF);
        corruptedGen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CRIMSON_CORRUPTION_PF);
        context.register(LUNAR_CORRUPTED_WASTES_BIOME, buildLunarBiome(corruptedGen, 0x170408));

        // 4. Hidden Lunar Forest (Lunar Trees + Bioluminescent Moss)
        BiomeGenerationSettings.Builder forestGen = createBaseLunarGen(placedFeatures, carvers);
        forestGen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ORE_SELENITE_SOIL_PF);
        forestGen.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ORE_GEOTHERMAL_VENT_PF);
        forestGen.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, LUNAR_TREE_PF);
        context.register(LUNAR_HIDDEN_FOREST_BIOME, buildLunarBiome(forestGen, 0x041414));

        // 5. Crimson Nest (Void boss dimension biome — no natural mob spawns)
        BiomeGenerationSettings.Builder nestGen = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        context.register(CRIMSON_NEST_BIOME, new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.5F)
                .downfall(0.0F)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .skyColor(0x0A0205)
                        .fogColor(0x1D050A)
                        .waterColor(0x4A0A14)
                        .waterFogColor(0x1D050A)
                        .build())
                .mobSpawnSettings(new MobSpawnSettings.Builder().build())
                .generationSettings(nestGen.build())
                .build());
    }

    private static Biome buildLunarBiome(BiomeGenerationSettings.Builder genBuilder, int fogColor) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder()
                .creatureGenerationProbability(0.007F)
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(ModEntities.LUNAR_CRAWLER.get(), 3, 1, 1))
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(ModEntities.RESONANCE_CYST.get(), 1, 1, 1))
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(ModEntities.CORRUPTED_DRILL_DRONE.get(), 3, 1, 1))
                .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(ModEntities.ANORTHOSITE_TORTOISE.get(), 1, 1, 1));

        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.5F)
                .downfall(0.0F)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .skyColor(0x000000)
                        .fogColor(fogColor)
                        .waterColor(0x1E3A5F)
                        .waterFogColor(0x0A1526)
                        .build())
                .mobSpawnSettings(spawnBuilder.build())
                .generationSettings(genBuilder.build())
                .build();
    }

    private static void bootstrapStructures(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderSet<Biome> outpostBiomes = HolderSet.direct(
                biomes.getOrThrow(LUNAR_SURFACE_BIOME),
                biomes.getOrThrow(LUNAR_ICE_FIELDS_BIOME),
                biomes.getOrThrow(LUNAR_CORRUPTED_WASTES_BIOME),
                biomes.getOrThrow(LUNAR_HIDDEN_FOREST_BIOME)
        );
        context.register(LUNAR_OUTPOST_STRUCTURE, new LunarOutpostStructure(new Structure.StructureSettings(
                outpostBiomes,
                Map.of(),
                GenerationStep.Decoration.SURFACE_STRUCTURES,
                TerrainAdjustment.BEARD_THIN
        )));

        HolderSet<Biome> crimsonStationBiomes = HolderSet.direct(
                biomes.getOrThrow(LUNAR_CORRUPTED_WASTES_BIOME),
                biomes.getOrThrow(LUNAR_SURFACE_BIOME)
        );
        context.register(CRIMSON_STATION_STRUCTURE, new com.samtche.lastonthemoon.worldgen.structure.CrimsonStationStructure(
                new Structure.StructureSettings(
                        crimsonStationBiomes,
                        Map.of(),
                        GenerationStep.Decoration.SURFACE_STRUCTURES,
                        TerrainAdjustment.BEARD_THIN
                )
        ));
    }

    private static void bootstrapStructureSets(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);
        context.register(LUNAR_OUTPOST_STRUCTURE_SET, new StructureSet(
                structures.getOrThrow(LUNAR_OUTPOST_STRUCTURE),
                new RandomSpreadStructurePlacement(10, 4, RandomSpreadType.LINEAR, 142857)
        ));
        context.register(CRIMSON_STATION_STRUCTURE_SET, new StructureSet(
                structures.getOrThrow(CRIMSON_STATION_STRUCTURE),
                new RandomSpreadStructurePlacement(18, 8, RandomSpreadType.LINEAR, 74207)
        ));
    }

    private static void bootstrapDimensionTypes(BootstrapContext<DimensionType> context) {
        context.register(LUNAR_DIMENSION_TYPE, new DimensionType(
                OptionalLong.of(18000L),
                true,
                false,
                false,
                true,
                1.0,
                true,
                false,
                -64,
                384,
                384,
                BlockTags.INFINIBURN_OVERWORLD,
                LUNAR_SKY_EFFECTS,
                0.04F,
                new DimensionType.MonsterSettings(false, false, UniformInt.of(0, 7), 0)
        ));
        context.register(CRIMSON_NEST_DIMENSION_TYPE, new DimensionType(
                OptionalLong.of(18000L),
                false,
                true,
                false,
                false,
                1.0,
                true,
                false,
                0,
                256,
                256,
                BlockTags.INFINIBURN_OVERWORLD,
                LUNAR_SKY_EFFECTS,
                0.08F,
                new DimensionType.MonsterSettings(false, false, UniformInt.of(0, 7), 0)
        ));
    }

    private static void bootstrapNoiseSettings(BootstrapContext<NoiseGeneratorSettings> context) {
        NoiseGeneratorSettings base = NoiseGeneratorSettings.overworld(context, false, false);
        HolderGetter<net.minecraft.world.level.levelgen.synth.NormalNoise.NoiseParameters> noises =
                context.lookup(Registries.NOISE);

        // Dynamic lunar terrain: broad plains/maria, stepped highlands, and dramatic mountain ridges
        DensityFunction baseGradient = DensityFunctions.yClampedGradient(-64, 192, 1.6, -1.6);
        DensityFunction highlands = DensityFunctions.mul(
                DensityFunctions.constant(0.32),
                DensityFunctions.noise(noises.getOrThrow(Noises.CONTINENTALNESS), 0.3, 0.3)
        );
        DensityFunction erosionBasins = DensityFunctions.mul(
                DensityFunctions.constant(0.18),
                DensityFunctions.noise(noises.getOrThrow(Noises.EROSION), 0.45, 0.45)
        );
        DensityFunction mountainRidges = DensityFunctions.mul(
                DensityFunctions.constant(0.50),
                DensityFunctions.max(
                        DensityFunctions.zero(),
                        DensityFunctions.noise(noises.getOrThrow(Noises.RIDGE), 0.4, 0.4)
                )
        );
        DensityFunction surfaceDetail = DensityFunctions.mul(
                DensityFunctions.constant(0.06),
                DensityFunctions.noise(noises.getOrThrow(Noises.SURFACE), 0.85, 0.85)
        );

        DensityFunction lunarDensity = DensityFunctions.interpolated(
                DensityFunctions.add(
                        baseGradient,
                        DensityFunctions.add(
                                highlands,
                                DensityFunctions.add(erosionBasins, DensityFunctions.add(mountainRidges, surfaceDetail))
                        )
                )
        );

        NoiseRouter baseRouter = base.noiseRouter();
        NoiseRouter lunarRouter = new NoiseRouter(
                baseRouter.barrierNoise(),
                baseRouter.fluidLevelFloodednessNoise(),
                baseRouter.fluidLevelSpreadNoise(),
                baseRouter.lavaNoise(),
                baseRouter.temperature(),
                baseRouter.vegetation(),
                baseRouter.continents(),
                baseRouter.erosion(),
                baseRouter.depth(),
                baseRouter.ridges(),
                lunarDensity,
                lunarDensity,
                baseRouter.veinToggle(),
                baseRouter.veinRidged(),
                baseRouter.veinGap()
        );

        context.register(LUNAR_NOISE_SETTINGS, new NoiseGeneratorSettings(
                base.noiseSettings(),
                ModBlocks.LUNAR_BASALT.get().defaultBlockState(),
                Blocks.AIR.defaultBlockState(),
                lunarRouter,
                lunarSurfaceRules(),
                List.of(),
                -64,
                false,
                false,
                false,
                false
        ));
    }

    private static SurfaceRules.RuleSource lunarSurfaceRules() {
        SurfaceRules.RuleSource bedrock = SurfaceRules.state(Blocks.BEDROCK.defaultBlockState());
        SurfaceRules.RuleSource regolith = SurfaceRules.state(ModBlocks.LUNAR_REGOLITH.get().defaultBlockState());
        SurfaceRules.RuleSource corruptedRegolith = SurfaceRules.state(ModBlocks.CORRUPTED_REGOLITH.get().defaultBlockState());
        SurfaceRules.RuleSource crimsonBiomass = SurfaceRules.state(ModBlocks.CRIMSON_BIOMASS_BLOCK.get().defaultBlockState());
        SurfaceRules.RuleSource infestedAnorthosite = SurfaceRules.state(ModBlocks.INFESTED_ANORTHOSITE.get().defaultBlockState());
        SurfaceRules.RuleSource corruptedBasalt = SurfaceRules.state(ModBlocks.CORRUPTED_LUNAR_BASALT.get().defaultBlockState());

        SurfaceRules.RuleSource bedrockFloor = SurfaceRules.ifTrue(
                SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)),
                bedrock
        );

        SurfaceRules.RuleSource corruptedSurfaceMix = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.steep(), corruptedBasalt),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.25, 1.0), crimsonBiomass),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.25), infestedAnorthosite),
                corruptedRegolith
        );

        SurfaceRules.RuleSource corruptedRules = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(LUNAR_CORRUPTED_WASTES_BIOME),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, corruptedSurfaceMix),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, corruptedBasalt)
                )
        );

        SurfaceRules.RuleSource defaultSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, regolith),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, regolith)
        );

        SurfaceRules.RuleSource surfaceSelector = SurfaceRules.ifTrue(
                SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.sequence(corruptedRules, defaultSurface)
        );

        return SurfaceRules.sequence(bedrockFloor, surfaceSelector);
    }

    private static void bootstrapWorldPresets(BootstrapContext<WorldPreset> context) {
        HolderGetter<DimensionType> dimensionTypes = context.lookup(Registries.DIMENSION_TYPE);
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<NoiseGeneratorSettings> noiseSettings = context.lookup(Registries.NOISE_SETTINGS);

        Holder<Biome> surfaceBiome = biomes.getOrThrow(LUNAR_SURFACE_BIOME);
        Holder<Biome> iceBiome = biomes.getOrThrow(LUNAR_ICE_FIELDS_BIOME);
        Holder<Biome> corruptedBiome = biomes.getOrThrow(LUNAR_CORRUPTED_WASTES_BIOME);
        Holder<Biome> forestBiome = biomes.getOrThrow(LUNAR_HIDDEN_FOREST_BIOME);

        Climate.Parameter fullRange = Climate.Parameter.span(-1.0F, 1.0F);
        Climate.ParameterList<Holder<Biome>> biomeList = new Climate.ParameterList<>(List.of(
                // Ice Fields (cold sector — balanced within vanilla temperature noise distribution)
                Pair.of(Climate.parameters(Climate.Parameter.span(-1.0F, -0.22F), fullRange, fullRange, fullRange, fullRange, fullRange, 0.0F), iceBiome),
                // Corrupted Wastes (warm/tainted sector)
                Pair.of(Climate.parameters(Climate.Parameter.span(0.22F, 1.0F), fullRange, fullRange, fullRange, fullRange, fullRange, 0.0F), corruptedBiome),
                // Hidden Lunar Forest (humid sector — caves below Y=50)
                Pair.of(Climate.parameters(Climate.Parameter.span(-0.22F, 0.22F), Climate.Parameter.span(0.18F, 1.0F), fullRange, fullRange, fullRange, fullRange, 0.0F), forestBiome),
                // Standard Lunar Surface (central plains & mountains)
                Pair.of(Climate.parameters(Climate.Parameter.span(-0.22F, 0.22F), Climate.Parameter.span(-1.0F, 0.18F), fullRange, fullRange, fullRange, fullRange, 0.0F), surfaceBiome)
        ));

        LevelStem lunarOverworld = new LevelStem(
                dimensionTypes.getOrThrow(LUNAR_DIMENSION_TYPE),
                new NoiseBasedChunkGenerator(
                        MultiNoiseBiomeSource.createFromList(biomeList),
                        noiseSettings.getOrThrow(LUNAR_NOISE_SETTINGS)
                )
        );

        HolderGetter<MultiNoiseBiomeSourceParameterList> multiNoiseParams =
                context.lookup(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
        LevelStem netherStem = new LevelStem(
                dimensionTypes.getOrThrow(BuiltinDimensionTypes.NETHER),
                new NoiseBasedChunkGenerator(
                        MultiNoiseBiomeSource.createFromPreset(multiNoiseParams.getOrThrow(MultiNoiseBiomeSourceParameterLists.NETHER)),
                        noiseSettings.getOrThrow(NoiseGeneratorSettings.NETHER)
                )
        );
        LevelStem endStem = new LevelStem(
                dimensionTypes.getOrThrow(BuiltinDimensionTypes.END),
                new NoiseBasedChunkGenerator(
                        TheEndBiomeSource.create(biomes),
                        noiseSettings.getOrThrow(NoiseGeneratorSettings.END)
                )
        );

        context.register(LUNAR_WORLD_PRESET, new WorldPreset(Map.of(
                LevelStem.OVERWORLD, lunarOverworld,
                LevelStem.NETHER, netherStem,
                LevelStem.END, endStem
        )));
    }
}
