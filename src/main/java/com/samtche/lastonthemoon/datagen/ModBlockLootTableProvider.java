package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Set;

/**
 * Generates block loot tables for Last on the Moon.
 */
public class ModBlockLootTableProvider extends BlockLootSubProvider {
    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.LUNAR_REGOLITH.get());
        dropSelf(ModBlocks.LUNAR_BASALT.get());
        add(ModBlocks.LUNAR_ICE.get(), block -> createSilkTouchDispatchTable(block,
                applyExplosionDecay(block, LootItem.lootTableItem(ModItems.LUNAR_ICE_SHARD.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))))));

        dropSelf(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get());
        dropSelf(ModBlocks.CORRUPTED_LUNAR_BASALT.get());
        dropSelf(ModBlocks.CORRUPTED_LUNAR_ICE.get());

        add(ModBlocks.LUNAR_QUARTZ_ORE.get(), block -> createSilkTouchDispatchTable(block,
                applyExplosionDecay(block, LootItem.lootTableItem(ModItems.RAW_LUNAR_QUARTZ.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(ApplyBonusCount.addOreBonusCount(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))))));
        add(ModBlocks.LUNAR_CARBON_ORE.get(), block -> createSilkTouchDispatchTable(block,
                applyExplosionDecay(block, LootItem.lootTableItem(ModItems.RAW_LUNAR_CARBON.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .apply(ApplyBonusCount.addOreBonusCount(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))))));
        add(ModBlocks.LUNAR_ILMENITE_ORE.get(), block -> createOreDrop(block, ModItems.RAW_ILMENITE.get()));
        add(ModBlocks.LUNAR_IRON_ORE.get(), block -> createOreDrop(block, Items.RAW_IRON));
        add(ModBlocks.HELIUM3_ORE.get(), block -> createOreDrop(block, ModItems.HELIUM3_CRYSTAL.get()));

        dropSelf(ModBlocks.LUNAR_COBBLESTONE.get());
        dropSelf(ModBlocks.POLISHED_LUNAR_BASALT.get());
        dropSelf(ModBlocks.LUNAR_BASALT_BRICKS.get());
        dropSelf(ModBlocks.CRACKED_LUNAR_BASALT_BRICKS.get());
        dropSelf(ModBlocks.SCRAP_BLOCK.get());
        dropSelf(ModBlocks.TITANIUM_BLOCK.get());
        dropSelf(ModBlocks.HULL_PLATING_WHITE.get());
        dropSelf(ModBlocks.HULL_PLATING_DARK.get());
        dropSelf(ModBlocks.REINFORCED_HULL_CLADDING.get());
        dropSelf(ModBlocks.HAZARD_STRIPE_BLOCK.get());
        dropSelf(ModBlocks.INDUSTRIAL_GRATING.get());
        dropSelf(ModBlocks.BULKHEAD_RIBBED_PILLAR.get());
        dropSelf(ModBlocks.LUNAR_LIGHT_PANEL.get());
        add(ModBlocks.FABRICATION_BENCH.get(), block -> net.minecraft.world.level.storage.loot.LootTable.lootTable()
                .withPool(applyExplosionCondition(block,
                        net.minecraft.world.level.storage.loot.LootPool.lootPool()
                                .setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1.0F))
                                .add(net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(block)
                                        .when(net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
                                                .hasBlockStateProperties(block)
                                                .setProperties(net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties()
                                                        .hasProperty(com.samtche.lastonthemoon.block.FabricationBenchBlock.HALF,
                                                                net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
                                                        .hasProperty(com.samtche.lastonthemoon.block.FabricationBenchBlock.PART_X, 1)))))));
        dropSelf(ModBlocks.UPGRADE_BENCH.get());
        dropSelf(ModBlocks.LUNAR_PANEL.get());
        dropSelf(ModBlocks.GEOTHERMAL_SIPHON.get());
        add(ModBlocks.SPACESHIP_AIRLOCK_DOOR.get(), this::createDoorTable);
        add(ModBlocks.EMERGENCY_LOCKER.get(), this::createDoorTable);
        dropSelf(ModBlocks.LUNAR_GLASS.get());
        dropSelf(ModBlocks.LUNAR_LOG.get());
        add(ModBlocks.LUNAR_LEAVES.get(), block -> createLeavesDrops(block, ModBlocks.LUNAR_MOSS.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(ModBlocks.LUNAR_MOSS.get());
        dropSelf(ModBlocks.OXYGEN_FERN.get());
        dropSelf(ModBlocks.SPORE_LANTERN_MUSHROOM.get());
        dropSelf(ModBlocks.GLOWING_SELENITE_VINES.get());
        dropOther(ModBlocks.GLOWING_SELENITE_VINES_PLANT.get(), ModBlocks.GLOWING_SELENITE_VINES.get());
        var fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        add(ModBlocks.THERMAL_BERRY_BUSH.get(), block -> createSelfDropDispatchTable(
                block,
                this.hasSilkTouch().or(net.minecraft.world.level.storage.loot.predicates.MatchTool.toolMatches(
                        net.minecraft.advancements.critereon.ItemPredicate.Builder.item()
                                .of(net.neoforged.neoforge.common.Tags.Items.TOOLS_SHEAR))),
                applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(ModItems.THERMAL_BERRY.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                                .apply(ApplyBonusCount.addUniformBonusCount(fortune))
                )
        ));
        dropSelf(ModBlocks.SELENITE_SOIL.get());
        dropOther(ModBlocks.ICICLE.get(), ModItems.LUNAR_ICE_SHARD.get());
        dropSelf(ModBlocks.GEOTHERMAL_VENT.get());

        // Machines & Generators
        dropSelf(ModBlocks.OXYGEN_SEALER.get());
        dropSelf(ModBlocks.ALLOY_SMELTER.get());
        dropSelf(ModBlocks.ELECTROLYZER.get());
        dropSelf(ModBlocks.ELECTROSTATIC_SEPARATOR.get());
        dropSelf(ModBlocks.HYDROPONIC_PLANTER.get());
        dropSelf(ModBlocks.COSMIC_COLLECTOR.get());
        dropSelf(ModBlocks.HYDROGEN_GENERATOR.get());
        dropSelf(ModBlocks.CRIMSON_RTG_GENERATOR.get());

        // Crimson Corruption Biome Expansion
        dropSelf(ModBlocks.CORRUPTED_REGOLITH.get());
        dropSelf(ModBlocks.CRIMSON_BIOMASS_BLOCK.get());
        dropSelf(ModBlocks.INFESTED_ANORTHOSITE.get());
        dropSelf(ModBlocks.SPORE_TENDRIL.get());
        dropSelf(ModBlocks.CRIMSON_SPORE_POD.get());
        dropSelf(ModBlocks.PULSING_SPORE_CAP.get());
        dropSelf(ModBlocks.CRIMSON_VEIN_MESH.get());
        dropSelf(ModBlocks.CRIMSON_CRYSTALLINE_SPIKES.get());
        add(ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get(), block -> net.minecraft.world.level.storage.loot.LootTable.lootTable()
                .withPool(net.minecraft.world.level.storage.loot.LootPool.lootPool()
                        .setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1.0F))
                        .add(applyExplosionDecay(
                                block,
                                LootItem.lootTableItem(ModItems.CRIMSON_SHARD.get())
                                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F)))
                                        .apply(ApplyBonusCount.addOreBonusCount(fortune))
                        ))));
        dropSelf(ModBlocks.CORRUPTED_HIVE_PILLAR.get());
        dropSelf(ModBlocks.SPORE_GEYSER.get());
        add(ModBlocks.CRIMSON_RESONANCE_PORTAL.get(), noDrop());
        add(ModBlocks.CORRUPTED_ARENA_GATE.get(), noDrop());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream()
                .<Block>map(DeferredHolder::value)
                .toList();
    }
}
