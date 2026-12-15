package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.item.DroneBatteryItem;
import com.samtche.lastonthemoon.item.ExtractionClawItem;
import com.samtche.lastonthemoon.item.Helium3CrystalItem;
import com.samtche.lastonthemoon.item.Helium3DustItem;
import com.samtche.lastonthemoon.item.OxygenTankItem;
import com.samtche.lastonthemoon.item.SuitModuleItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers all items for Last on the Moon.
 */
public final class ModItems {
    public static final int BASIC_TANK_MAX_OXYGEN = 6000;
    public static final int TIER2_TANK_MAX_OXYGEN = 12000;
    public static final int TIER3_TANK_MAX_OXYGEN = 24000;
    public static final int TIER4_TANK_MAX_OXYGEN = 48000;

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LunaDesolate.MODID);

    public static final DeferredItem<OxygenTankItem> OXYGEN_TANK_BASIC = ITEMS.register(
            "oxygen_tank_basic",
            () -> new OxygenTankItem(new Item.Properties(), BASIC_TANK_MAX_OXYGEN, 1, false)
    );
    public static final DeferredItem<OxygenTankItem> OXYGEN_TANK_TIER2 = ITEMS.register(
            "oxygen_tank_tier2",
            () -> new OxygenTankItem(new Item.Properties(), TIER2_TANK_MAX_OXYGEN, 2, false)
    );
    public static final DeferredItem<OxygenTankItem> OXYGEN_TANK_TIER3 = ITEMS.register(
            "oxygen_tank_tier3",
            () -> new OxygenTankItem(new Item.Properties(), TIER3_TANK_MAX_OXYGEN, 3, false)
    );
    public static final DeferredItem<OxygenTankItem> OXYGEN_TANK_TIER4 = ITEMS.register(
            "oxygen_tank_tier4",
            () -> new OxygenTankItem(new Item.Properties(), TIER4_TANK_MAX_OXYGEN, 4, false)
    );
    public static final DeferredItem<OxygenTankItem> OXYGEN_TANK_ETERNAL = ITEMS.register(
            "oxygen_tank_eternal",
            () -> new OxygenTankItem(new Item.Properties(), TIER4_TANK_MAX_OXYGEN, 5, true)
    );

    public static final DeferredItem<Item> LUNAR_FILAMENT = ITEMS.registerSimpleItem("lunar_filament");
    public static final DeferredItem<Item> LUMINESCENT_SELENITE_DUST = ITEMS.registerSimpleItem("luminescent_selenite_dust");

    // Hard Sci-Fi Resource & Refining Chain
    public static final DeferredItem<Item> RAW_LUNAR_QUARTZ = ITEMS.registerSimpleItem("raw_lunar_quartz");
    public static final DeferredItem<Item> LUNAR_QUARTZ_CRYSTAL = ITEMS.registerSimpleItem("lunar_quartz_crystal");
    public static final DeferredItem<Item> LUNAR_QUARTZ_DUST = ITEMS.registerSimpleItem("lunar_quartz_dust");
    public static final DeferredItem<Item> RAW_LUNAR_CARBON = ITEMS.registerSimpleItem("raw_lunar_carbon");
    public static final DeferredItem<Item> REFINED_CARBON_INGOT = ITEMS.registerSimpleItem("refined_carbon_ingot");
    public static final DeferredItem<Item> TITANIUM_IRON_ALLOY_INGOT = ITEMS.registerSimpleItem("titanium_iron_alloy_ingot");
    public static final DeferredItem<Item> SILICON_INGOT = ITEMS.registerSimpleItem("silicon_ingot");
    public static final DeferredItem<Item> SLAG = ITEMS.registerSimpleItem("slag");
    public static final DeferredItem<Item> LUNAR_ICE_SHARD = ITEMS.registerSimpleItem("lunar_ice_shard");
    public static final DeferredItem<Item> DISTILLED_WATER_CELL = ITEMS.registerSimpleItem("distilled_water_cell");
    public static final DeferredItem<Item> COSMIC_WAFER = ITEMS.registerSimpleItem("cosmic_wafer");
    public static final DeferredItem<com.samtche.lastonthemoon.item.CircuitItem> CIRCUIT_TIER_1 = ITEMS.register(
            "circuit_tier_1",
            () -> new com.samtche.lastonthemoon.item.CircuitItem(1, new Item.Properties().rarity(Rarity.COMMON))
    );
    public static final DeferredItem<com.samtche.lastonthemoon.item.CircuitItem> CIRCUIT_TIER_2 = ITEMS.register(
            "circuit_tier_2",
            () -> new com.samtche.lastonthemoon.item.CircuitItem(2, new Item.Properties().rarity(Rarity.COMMON))
    );
    public static final DeferredItem<com.samtche.lastonthemoon.item.CircuitItem> CIRCUIT_TIER_3 = ITEMS.register(
            "circuit_tier_3",
            () -> new com.samtche.lastonthemoon.item.CircuitItem(3, new Item.Properties().rarity(Rarity.UNCOMMON))
    );
    public static final DeferredItem<com.samtche.lastonthemoon.item.CircuitItem> CIRCUIT_TIER_4 = ITEMS.register(
            "circuit_tier_4",
            () -> new com.samtche.lastonthemoon.item.CircuitItem(4, new Item.Properties().rarity(Rarity.RARE))
    );
    public static final DeferredItem<com.samtche.lastonthemoon.item.CircuitItem> CIRCUIT_TIER_5 = ITEMS.register(
            "circuit_tier_5",
            () -> new com.samtche.lastonthemoon.item.CircuitItem(5, new Item.Properties().rarity(Rarity.EPIC))
    );
    public static final DeferredItem<Item> HYDROGEN_CELL = ITEMS.registerSimpleItem("hydrogen_cell");
    public static final DeferredItem<Item> HELIUM_3_CELL = ITEMS.registerSimpleItem("helium_3_cell");

    public static final DeferredItem<Item> RAW_SILICON = ITEMS.registerSimpleItem("raw_silicon");
    public static final DeferredItem<Item> LUNAR_DUST = ITEMS.registerSimpleItem("lunar_dust");
    public static final DeferredItem<Item> RAW_ILMENITE = ITEMS.registerSimpleItem("raw_ilmenite");
    public static final DeferredItem<Helium3CrystalItem> HELIUM3_CRYSTAL = ITEMS.register(
            "helium3_crystal",
            () -> new Helium3CrystalItem(new Item.Properties().rarity(Rarity.RARE))
    );
    public static final DeferredItem<Helium3DustItem> HELIUM3_DUST = ITEMS.register(
            "helium3_dust",
            () -> new Helium3DustItem(new Item.Properties().rarity(Rarity.RARE))
    );
    public static final DeferredItem<Item> SCRAP_METAL = ITEMS.registerSimpleItem("scrap_metal");
    public static final DeferredItem<Item> CRIMSON_SHARD = ITEMS.registerSimpleItem("crimson_shard");
    public static final DeferredItem<Item> DAMAGED_THRUSTER = ITEMS.registerSimpleItem("damaged_thruster");
    public static final DeferredItem<DroneBatteryItem> DRONE_BATTERY = ITEMS.register(
            "drone_battery",
            () -> new DroneBatteryItem(new Item.Properties(), 10000)
    );
    public static final DeferredItem<ExtractionClawItem> EXTRACTION_CLAW_TIER1 = ITEMS.register(
            "extraction_claw_tier1",
            () -> new ExtractionClawItem(ExtractionClawItem.ClawTier.TIER_1, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<ExtractionClawItem> EXTRACTION_CLAW_TIER2 = ITEMS.register(
            "extraction_claw_tier2",
            () -> new ExtractionClawItem(ExtractionClawItem.ClawTier.TIER_2, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<ExtractionClawItem> EXTRACTION_CLAW_TIER3 = ITEMS.register(
            "extraction_claw_tier3",
            () -> new ExtractionClawItem(ExtractionClawItem.ClawTier.TIER_3, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<ExtractionClawItem> EXTRACTION_CLAW_TIER4 = ITEMS.register(
            "extraction_claw_tier4",
            () -> new ExtractionClawItem(ExtractionClawItem.ClawTier.TIER_4, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<ExtractionClawItem> EXTRACTION_CLAW_TIER5 = ITEMS.register(
            "extraction_claw_tier5",
            () -> new ExtractionClawItem(ExtractionClawItem.ClawTier.TIER_5, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<ExtractionClawItem> EXTRACTION_CLAW_TIER6 = ITEMS.register(
            "extraction_claw_tier6",
            () -> new ExtractionClawItem(ExtractionClawItem.ClawTier.TIER_6, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<com.samtche.lastonthemoon.item.PlasmaPistolItem> PLASMA_PISTOL = ITEMS.register(
            "plasma_pistol",
            () -> new com.samtche.lastonthemoon.item.PlasmaPistolItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON))
    );
    public static final DeferredItem<com.samtche.lastonthemoon.item.PlasmaRifleItem> PLASMA_RIFLE = ITEMS.register(
            "plasma_rifle",
            () -> new com.samtche.lastonthemoon.item.PlasmaRifleItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE))
    );

    // Tier 1 EVA Suit
    public static final DeferredItem<ArmorItem> BASIC_EVA_HELMET = ITEMS.register(
            "basic_eva_helmet",
            () -> new ArmorItem(ModArmorMaterials.BASIC_EVA, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(16)))
    );
    public static final DeferredItem<BasicEvaChestplateItem> BASIC_EVA_CHESTPLATE = ITEMS.register(
            "basic_eva_chestplate",
            () -> new BasicEvaChestplateItem(ModArmorMaterials.BASIC_EVA,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(16)))
    );
    public static final DeferredItem<ArmorItem> BASIC_EVA_LEGGINGS = ITEMS.register(
            "basic_eva_leggings",
            () -> new ArmorItem(ModArmorMaterials.BASIC_EVA, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(16)))
    );
    public static final DeferredItem<ArmorItem> BASIC_EVA_BOOTS = ITEMS.register(
            "basic_eva_boots",
            () -> new ArmorItem(ModArmorMaterials.BASIC_EVA, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(16)))
    );

    // Tier 1 Suit Modules
    public static final DeferredItem<SuitModuleItem> REBREATHER_MODULE = ITEMS.register(
            "rebreather_module",
            () -> new SuitModuleItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.lastonthemoon.module.rebreather")
    );
    public static final DeferredItem<SuitModuleItem> VISOR_LAMP_MODULE = ITEMS.register(
            "visor_lamp_module",
            () -> new SuitModuleItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.lastonthemoon.module.visor_lamp")
    );
    public static final DeferredItem<SuitModuleItem> GRAV_DAMPER_MODULE = ITEMS.register(
            "grav_damper_module",
            () -> new SuitModuleItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.lastonthemoon.module.grav_damper")
    );
    public static final DeferredItem<SuitModuleItem> SEISMIC_PING_MODULE = ITEMS.register(
            "seismic_ping_module",
            () -> new SuitModuleItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.lastonthemoon.module.seismic_ping")
    );
    public static final DeferredItem<SuitModuleItem> SCANNER_MODULE = ITEMS.register(
            "scanner_module",
            () -> new SuitModuleItem(new Item.Properties().rarity(Rarity.RARE), "tooltip.lastonthemoon.module.scanner")
    );

    public static final DeferredItem<DeferredSpawnEggItem> LUNAR_CRAWLER_SPAWN_EGG = ITEMS.register(
            "lunar_crawler_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.LUNAR_CRAWLER, 0x261E33, 0xFF3B4D, new Item.Properties())
    );

    public static final DeferredItem<DeferredSpawnEggItem> RESONANCE_CYST_SPAWN_EGG = ITEMS.register(
            "resonance_cyst_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.RESONANCE_CYST, 0x301724, 0xD93845, new Item.Properties())
    );

    public static final DeferredItem<DeferredSpawnEggItem> CORRUPTED_DRILL_DRONE_SPAWN_EGG = ITEMS.register(
            "corrupted_drill_drone_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CORRUPTED_DRILL_DRONE, 0x3A3D45, 0xFF4D2E, new Item.Properties())
    );

    public static final DeferredItem<DeferredSpawnEggItem> ANORTHOSITE_TORTOISE_SPAWN_EGG = ITEMS.register(
            "anorthosite_tortoise_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ANORTHOSITE_TORTOISE, 0xD8D4C8, 0x99F6FF, new Item.Properties())
    );

    public static final DeferredItem<DeferredSpawnEggItem> SELENE_MOTH_SPAWN_EGG = ITEMS.register(
            "selene_moth_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SELENE_MOTH, 0xE2E8F0, 0x22D3EE, new Item.Properties())
    );

    public static final DeferredItem<DeferredSpawnEggItem> SELENITE_WEAVER_SPAWN_EGG = ITEMS.register(
            "selenite_weaver_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SELENITE_WEAVER, 0x1E293B, 0x22D3EE, new Item.Properties())
    );

    public static final DeferredItem<Item> THERMAL_BERRY = ITEMS.register(
            "thermal_berry",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.UNCOMMON)
                    .food(new net.minecraft.world.food.FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.4F)
                            .alwaysEdible()
                            .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                    net.minecraft.world.effect.MobEffects.REGENERATION, 160, 0), 1.0F)
                            .build()))
    );

    public static final DeferredItem<DeferredSpawnEggItem> SPORE_LURE_SPAWN_EGG = ITEMS.register(
            "spore_lure_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SPORE_LURE, 0x2A4A45, 0x00E5FF, new Item.Properties())
    );

    // Vermilion Encounter & Boss Rewards
    public static final DeferredItem<Item> CORRUPTED_KEY = ITEMS.register(
            "corrupted_key",
            () -> new com.samtche.lastonthemoon.item.CorruptedKeyItem(
                    new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<Item> CRIMSON_RESONANCE_CORE = ITEMS.register(
            "crimson_resonance_core",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<Item> STABILIZED_CRIMSON_CRYSTAL = ITEMS.register(
            "stabilized_crimson_crystal",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<Item> VERMILION_CARAPACE_FRAGMENT = ITEMS.register(
            "vermilion_carapace_fragment",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<Item> CRYSTALLIZED_MANDIBLE = ITEMS.register(
            "crystallized_mandible",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<DeferredSpawnEggItem> VERMILION_SPAWN_EGG = ITEMS.register(
            "vermilion_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.VERMILION, 0x4A0A14, 0xFF2E4C, new Item.Properties())
    );

    static {
        // B-51: IDs removed upstream without an alias. Old saves read them as their replacements.
        ITEMS.addAlias(LunaDesolate.id("titanium_ingot"), TITANIUM_IRON_ALLOY_INGOT.getId()); // 3d68366
        ITEMS.addAlias(LunaDesolate.id("circuit_board_t1"), CIRCUIT_TIER_1.getId()); // dc36684
        ITEMS.addAlias(LunaDesolate.id("ancient_scrap_block"), LunaDesolate.id("scrap_block")); // f557971
        // B-59: the icicle lost its item in df5c7ac; the block now drops ice shards, so old icicle items become those.
        ITEMS.addAlias(LunaDesolate.id("icicle"), LUNAR_ICE_SHARD.getId());
        // B-61 (05ef2ae): the cluster lost its item and drops crimson shards; the rib was removed (see ModBlocks).
        ITEMS.addAlias(LunaDesolate.id("crystalline_crimson_cluster"), CRIMSON_SHARD.getId());
        ITEMS.addAlias(LunaDesolate.id("corrupted_fossilized_rib"), ResourceLocation.withDefaultNamespace("bone_block"));
    }

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
