package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;

/**
 * Centralized TagKeys for blocks, items, entity types, and dimension types (B-26).
 */
public final class ModTags {
    private ModTags() {
    }

    public static final class Blocks {
        public static final TagKey<Block> CORRUPTION_SOURCES = tag("corruption_sources");
        public static final TagKey<Block> BLUE_ENERGY_SOURCES = tag("blue_energy_sources");
        public static final TagKey<Block> CLAW_TIER_1_MINEABLE = tag("claw_tier_1_mineable");
        public static final TagKey<Block> CLAW_TIER_2_MINEABLE = tag("claw_tier_2_mineable");
        public static final TagKey<Block> CLAW_TIER_3_MINEABLE = tag("claw_tier_3_mineable");
        public static final TagKey<Block> CLAW_TIER_4_MINEABLE = tag("claw_tier_4_mineable");
        public static final TagKey<Block> CLAW_TIER_5_MINEABLE = tag("claw_tier_5_mineable");
        public static final TagKey<Block> CLAW_TIER_6_MINEABLE = tag("claw_tier_6_mineable");

        private Blocks() {
        }

        private static TagKey<Block> tag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, name));
        }
    }

    public static final class Items {
        public static final TagKey<Item> EQUIPMENT_MODULES = tag("equipment_modules");
        public static final TagKey<Item> CIRCUITS = tag("circuits");
        public static final TagKey<Item> OXYGEN_TANKS = tag("oxygen_tanks");
        public static final TagKey<Item> CORRUPTED_ITEMS = tag("corrupted_items");

        private Items() {
        }

        private static TagKey<Item> tag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, name));
        }
    }

    public static final class EntityTypes {
        public static final TagKey<EntityType<?>> CORRUPTED_MOBS = TagKey.create(
                Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "corrupted_mobs")
        );

        private EntityTypes() {
        }
    }

    public static final class DimensionTypes {
        public static final TagKey<DimensionType> VACUUM = TagKey.create(
                Registries.DIMENSION_TYPE,
                ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "vacuum")
        );

        private DimensionTypes() {
        }
    }

    public static final class Biomes {
        public static final TagKey<Biome> IS_LUNAR = TagKey.create(
                Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "is_lunar")
        );

        private Biomes() {
        }
    }
}
