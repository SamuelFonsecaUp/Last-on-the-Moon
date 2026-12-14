package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Generates mining tool tags for Last on the Moon blocks.
 */
public class ModBlockTagProvider extends BlockTagsProvider {
    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, LunaDesolate.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ModBlocks.LUNAR_REGOLITH.get())
                .add(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get())
                .add(ModBlocks.CORRUPTED_REGOLITH.get())
                .add(ModBlocks.CRIMSON_BIOMASS_BLOCK.get())
                .add(ModBlocks.LUNAR_MOSS.get())
                .add(ModBlocks.SELENITE_SOIL.get());

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.LUNAR_LOG.get());

        tag(BlockTags.LOGS)
                .add(ModBlocks.LUNAR_LOG.get());

        tag(BlockTags.LEAVES)
                .add(ModBlocks.LUNAR_LEAVES.get());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.LUNAR_BASALT.get())
                .add(ModBlocks.LUNAR_ICE.get())
                .add(ModBlocks.CORRUPTED_LUNAR_BASALT.get())
                .add(ModBlocks.GEOTHERMAL_VENT.get())
                .add(ModBlocks.CORRUPTED_LUNAR_ICE.get())
                .add(ModBlocks.LUNAR_QUARTZ_ORE.get())
                .add(ModBlocks.LUNAR_CARBON_ORE.get())
                .add(ModBlocks.LUNAR_ILMENITE_ORE.get())
                .add(ModBlocks.LUNAR_IRON_ORE.get())
                .add(ModBlocks.HELIUM3_ORE.get())
                .add(ModBlocks.LUNAR_COBBLESTONE.get())
                .add(ModBlocks.POLISHED_LUNAR_BASALT.get())
                .add(ModBlocks.LUNAR_BASALT_BRICKS.get())
                .add(ModBlocks.CRACKED_LUNAR_BASALT_BRICKS.get())
                .add(ModBlocks.SCRAP_BLOCK.get())
                .add(ModBlocks.TITANIUM_BLOCK.get())
                .add(ModBlocks.HULL_PLATING_WHITE.get())
                .add(ModBlocks.HULL_PLATING_DARK.get())
                .add(ModBlocks.REINFORCED_HULL_CLADDING.get())
                .add(ModBlocks.HAZARD_STRIPE_BLOCK.get())
                .add(ModBlocks.INDUSTRIAL_GRATING.get())
                .add(ModBlocks.BULKHEAD_RIBBED_PILLAR.get())
                .add(ModBlocks.LUNAR_LIGHT_PANEL.get())
                .add(ModBlocks.FABRICATION_BENCH.get())
                .add(ModBlocks.UPGRADE_BENCH.get())
                .add(ModBlocks.OXYGEN_SEALER.get())
                .add(ModBlocks.ALLOY_SMELTER.get())
                .add(ModBlocks.ELECTROLYZER.get())
                .add(ModBlocks.ELECTROSTATIC_SEPARATOR.get())
                .add(ModBlocks.HYDROPONIC_PLANTER.get())
                .add(ModBlocks.COSMIC_COLLECTOR.get())
                .add(ModBlocks.HYDROGEN_GENERATOR.get())
                .add(ModBlocks.CRIMSON_RTG_GENERATOR.get())
                .add(ModBlocks.LUNAR_PANEL.get())
                .add(ModBlocks.GEOTHERMAL_SIPHON.get())
                .add(ModBlocks.SPACESHIP_AIRLOCK_DOOR.get())
                .add(ModBlocks.EMERGENCY_LOCKER.get())
                .add(ModBlocks.INFESTED_ANORTHOSITE.get())
                .add(ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get())
                .add(ModBlocks.CORRUPTED_HIVE_PILLAR.get())
                .add(ModBlocks.SPORE_GEYSER.get());

        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlocks.LUNAR_QUARTZ_ORE.get())
                .add(ModBlocks.LUNAR_CARBON_ORE.get())
                .add(ModBlocks.LUNAR_IRON_ORE.get())
                .add(ModBlocks.SCRAP_BLOCK.get());

        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.LUNAR_ILMENITE_ORE.get())
                .add(ModBlocks.HELIUM3_ORE.get())
                .add(ModBlocks.TITANIUM_BLOCK.get())
                .add(ModBlocks.HULL_PLATING_WHITE.get())
                .add(ModBlocks.HULL_PLATING_DARK.get())
                .add(ModBlocks.REINFORCED_HULL_CLADDING.get())
                .add(ModBlocks.HAZARD_STRIPE_BLOCK.get())
                .add(ModBlocks.INDUSTRIAL_GRATING.get())
                .add(ModBlocks.BULKHEAD_RIBBED_PILLAR.get())
                .add(ModBlocks.LUNAR_LIGHT_PANEL.get())
                .add(ModBlocks.FABRICATION_BENCH.get())
                .add(ModBlocks.UPGRADE_BENCH.get())
                .add(ModBlocks.OXYGEN_SEALER.get())
                .add(ModBlocks.ALLOY_SMELTER.get())
                .add(ModBlocks.ELECTROLYZER.get())
                .add(ModBlocks.ELECTROSTATIC_SEPARATOR.get())
                .add(ModBlocks.HYDROPONIC_PLANTER.get())
                .add(ModBlocks.COSMIC_COLLECTOR.get())
                .add(ModBlocks.HYDROGEN_GENERATOR.get())
                .add(ModBlocks.CRIMSON_RTG_GENERATOR.get())
                .add(ModBlocks.LUNAR_PANEL.get())
                .add(ModBlocks.GEOTHERMAL_SIPHON.get())
                .add(ModBlocks.SPACESHIP_AIRLOCK_DOOR.get())
                .add(ModBlocks.EMERGENCY_LOCKER.get())
                .add(ModBlocks.INFESTED_ANORTHOSITE.get())
                .add(ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get())
                .add(ModBlocks.CORRUPTED_HIVE_PILLAR.get())
                .add(ModBlocks.SPORE_GEYSER.get());

        tag(BlockTags.CLIMBABLE)
                .add(ModBlocks.GLOWING_SELENITE_VINES.get())
                .add(ModBlocks.GLOWING_SELENITE_VINES_PLANT.get());

        tag(ModTags.Blocks.CORRUPTION_SOURCES)
                .add(ModBlocks.CORRUPTED_REGOLITH.get())
                .add(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get())
                .add(ModBlocks.CRIMSON_BIOMASS_BLOCK.get())
                .add(ModBlocks.CORRUPTED_LUNAR_BASALT.get())
                .add(ModBlocks.CORRUPTED_LUNAR_ICE.get())
                .add(ModBlocks.SPORE_GEYSER.get())
                .add(ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get())
                .add(ModBlocks.CRIMSON_CRYSTALLINE_SPIKES.get())
                .add(ModBlocks.CRIMSON_SPORE_POD.get())
                .add(ModBlocks.CORRUPTED_HIVE_PILLAR.get())
                .add(ModBlocks.INFESTED_ANORTHOSITE.get());

        tag(ModTags.Blocks.BLUE_ENERGY_SOURCES)
                .add(ModBlocks.LUNAR_PANEL.get())
                .add(ModBlocks.OXYGEN_SEALER.get())
                .add(ModBlocks.ELECTROLYZER.get())
                .add(ModBlocks.HYDROGEN_GENERATOR.get())
                .add(ModBlocks.GEOTHERMAL_SIPHON.get())
                .add(ModBlocks.FABRICATION_BENCH.get())
                .add(ModBlocks.OXYGEN_FERN.get())
                .add(ModBlocks.SPORE_LANTERN_MUSHROOM.get())
                .add(ModBlocks.THERMAL_BERRY_BUSH.get())
                .add(ModBlocks.GLOWING_SELENITE_VINES.get())
                .add(ModBlocks.ICICLE.get())
                .add(ModBlocks.LUNAR_ICE.get());

        // Common c: tags for modpack / cross-mod compatibility (B-29)
        tag(Tags.Blocks.ORES)
                .add(ModBlocks.LUNAR_QUARTZ_ORE.get())
                .add(ModBlocks.LUNAR_CARBON_ORE.get())
                .add(ModBlocks.LUNAR_ILMENITE_ORE.get())
                .add(ModBlocks.LUNAR_IRON_ORE.get())
                .add(ModBlocks.HELIUM3_ORE.get());
        tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/quartz")))
                .add(ModBlocks.LUNAR_QUARTZ_ORE.get());
        tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/iron")))
                .add(ModBlocks.LUNAR_IRON_ORE.get());
        tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/ilmenite")))
                .add(ModBlocks.LUNAR_ILMENITE_ORE.get());
        tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/helium3")))
                .add(ModBlocks.HELIUM3_ORE.get());
        tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/carbon")))
                .add(ModBlocks.LUNAR_CARBON_ORE.get());
        tag(Tags.Blocks.STORAGE_BLOCKS)
                .add(ModBlocks.TITANIUM_BLOCK.get());
        tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/titanium")))
                .add(ModBlocks.TITANIUM_BLOCK.get());

        tag(ModTags.Blocks.CLAW_TIER_1_MINEABLE)
                .add(ModBlocks.LUNAR_REGOLITH.get())
                .add(ModBlocks.LUNAR_BASALT.get())
                .add(ModBlocks.LUNAR_COBBLESTONE.get())
                .add(ModBlocks.POLISHED_LUNAR_BASALT.get())
                .add(ModBlocks.LUNAR_BASALT_BRICKS.get())
                .add(ModBlocks.CRACKED_LUNAR_BASALT_BRICKS.get())
                .add(ModBlocks.LUNAR_IRON_ORE.get())
                .add(ModBlocks.LUNAR_CARBON_ORE.get())
                .add(ModBlocks.LUNAR_QUARTZ_ORE.get())
                .add(ModBlocks.LUNAR_ICE.get())
                .add(ModBlocks.SCRAP_BLOCK.get())
                .add(ModBlocks.SELENITE_SOIL.get());

        tag(ModTags.Blocks.CLAW_TIER_2_MINEABLE)
                .addTag(ModTags.Blocks.CLAW_TIER_1_MINEABLE)
                .add(ModBlocks.LUNAR_ILMENITE_ORE.get())
                .add(ModBlocks.TITANIUM_BLOCK.get())
                .add(ModBlocks.LUNAR_LOG.get())
                .add(ModBlocks.LUNAR_LEAVES.get())
                .add(ModBlocks.LUNAR_MOSS.get())
                .add(ModBlocks.LUNAR_GLASS.get());

        tag(ModTags.Blocks.CLAW_TIER_3_MINEABLE)
                .addTag(ModTags.Blocks.CLAW_TIER_2_MINEABLE)
                .add(ModBlocks.HELIUM3_ORE.get())
                .add(ModBlocks.HULL_PLATING_WHITE.get())
                .add(ModBlocks.HULL_PLATING_DARK.get())
                .add(ModBlocks.REINFORCED_HULL_CLADDING.get())
                .add(ModBlocks.HAZARD_STRIPE_BLOCK.get())
                .add(ModBlocks.INDUSTRIAL_GRATING.get())
                .add(ModBlocks.BULKHEAD_RIBBED_PILLAR.get())
                .add(ModBlocks.LUNAR_LIGHT_PANEL.get());

        tag(ModTags.Blocks.CLAW_TIER_4_MINEABLE)
                .addTag(ModTags.Blocks.CLAW_TIER_3_MINEABLE)
                .add(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get())
                .add(ModBlocks.CORRUPTED_LUNAR_BASALT.get())
                .add(ModBlocks.CORRUPTED_LUNAR_ICE.get())
                .add(ModBlocks.CORRUPTED_REGOLITH.get())
                .add(ModBlocks.INFESTED_ANORTHOSITE.get())
                .add(ModBlocks.CRIMSON_BIOMASS_BLOCK.get())
                .add(ModBlocks.SPORE_TENDRIL.get())
                .add(ModBlocks.CRIMSON_SPORE_POD.get())
                .add(ModBlocks.PULSING_SPORE_CAP.get())
                .add(ModBlocks.CRIMSON_VEIN_MESH.get());

        tag(ModTags.Blocks.CLAW_TIER_5_MINEABLE)
                .addTag(ModTags.Blocks.CLAW_TIER_4_MINEABLE)
                .add(ModBlocks.CRIMSON_CRYSTALLINE_SPIKES.get())
                .add(ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get())
                .add(ModBlocks.CORRUPTED_HIVE_PILLAR.get())
                .add(ModBlocks.SPORE_GEYSER.get())
                .add(ModBlocks.GEOTHERMAL_VENT.get());

        tag(ModTags.Blocks.CLAW_TIER_6_MINEABLE)
                .addTag(ModTags.Blocks.CLAW_TIER_5_MINEABLE)
                .add(ModBlocks.FABRICATION_BENCH.get())
                .add(ModBlocks.UPGRADE_BENCH.get())
                .add(ModBlocks.LUNAR_PANEL.get())
                .add(ModBlocks.GEOTHERMAL_SIPHON.get())
                .add(ModBlocks.SPACESHIP_AIRLOCK_DOOR.get())
                .add(ModBlocks.EMERGENCY_LOCKER.get())
                .add(ModBlocks.OXYGEN_SEALER.get())
                .add(ModBlocks.ALLOY_SMELTER.get())
                .add(ModBlocks.ELECTROLYZER.get())
                .add(ModBlocks.ELECTROSTATIC_SEPARATOR.get())
                .add(ModBlocks.HYDROPONIC_PLANTER.get())
                .add(ModBlocks.COSMIC_COLLECTOR.get())
                .add(ModBlocks.HYDROGEN_GENERATOR.get())
                .add(ModBlocks.CRIMSON_RTG_GENERATOR.get());
    }
}
