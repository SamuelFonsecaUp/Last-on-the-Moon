package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Generates item tags for equipment modules and mod items.
 */
public class ModItemTagProvider extends ItemTagsProvider {
    public static final TagKey<Item> EQUIPMENT_MODULES = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "equipment_modules")
    );

    public ModItemTagProvider(PackOutput output,
                              CompletableFuture<HolderLookup.Provider> lookupProvider,
                              CompletableFuture<TagKey<Block>> unusedPlaceholder) {
        this(output, lookupProvider, CompletableFuture.completedFuture(TagLookup.empty()), null);
    }

    public ModItemTagProvider(PackOutput output,
                              CompletableFuture<HolderLookup.Provider> lookupProvider,
                              CompletableFuture<TagLookup<Block>> blockTags,
                              @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, LunaDesolate.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(EQUIPMENT_MODULES)
                .add(ModItems.REBREATHER_MODULE.get())
                .add(ModItems.VISOR_LAMP_MODULE.get())
                .add(ModItems.GRAV_DAMPER_MODULE.get())
                .add(ModItems.SEISMIC_PING_MODULE.get())
                .add(ModItems.SCANNER_MODULE.get());

        // B-58 (decision D21): with no vanilla stone on the Moon, lunar cobblestone makes the vanilla
        // furnace and stone tools.
        tag(ItemTags.STONE_CRAFTING_MATERIALS).add(ModBlocks.LUNAR_COBBLESTONE.get().asItem());
        tag(ItemTags.STONE_TOOL_MATERIALS).add(ModBlocks.LUNAR_COBBLESTONE.get().asItem());
        tag(ItemTags.PICKAXES).add(
                ModItems.EXTRACTION_CLAW_TIER1.get(),
                ModItems.EXTRACTION_CLAW_TIER2.get(),
                ModItems.EXTRACTION_CLAW_TIER3.get(),
                ModItems.EXTRACTION_CLAW_TIER4.get(),
                ModItems.EXTRACTION_CLAW_TIER5.get(),
                ModItems.EXTRACTION_CLAW_TIER6.get()
        );
        tag(ItemTags.MINING_ENCHANTABLE).add(
                ModItems.EXTRACTION_CLAW_TIER1.get(),
                ModItems.EXTRACTION_CLAW_TIER2.get(),
                ModItems.EXTRACTION_CLAW_TIER3.get(),
                ModItems.EXTRACTION_CLAW_TIER4.get(),
                ModItems.EXTRACTION_CLAW_TIER5.get(),
                ModItems.EXTRACTION_CLAW_TIER6.get()
        );

        tag(ModTags.Items.OXYGEN_TANKS)
                .add(ModItems.OXYGEN_TANK_BASIC.get())
                .add(ModItems.OXYGEN_TANK_TIER2.get())
                .add(ModItems.OXYGEN_TANK_TIER3.get())
                .add(ModItems.OXYGEN_TANK_TIER4.get())
                .add(ModItems.OXYGEN_TANK_ETERNAL.get());

        tag(ModTags.Items.CORRUPTED_ITEMS)
                .add(ModItems.CRIMSON_SHARD.get())
                .add(ModBlocks.CRIMSON_BIOMASS_BLOCK.get().asItem());

        // Common c: tags for modpack / cross-mod compatibility (B-29)
        tag(Tags.Items.INGOTS)
                .add(ModItems.TITANIUM_IRON_ALLOY_INGOT.get())
                .add(ModItems.SILICON_INGOT.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/titanium")))
                .add(ModItems.TITANIUM_IRON_ALLOY_INGOT.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/silicon")))
                .add(ModItems.SILICON_INGOT.get());

        tag(Tags.Items.RAW_MATERIALS)
                .add(ModItems.RAW_ILMENITE.get())
                .add(ModItems.RAW_SILICON.get())
                .add(ModItems.RAW_LUNAR_QUARTZ.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "raw_materials/ilmenite")))
                .add(ModItems.RAW_ILMENITE.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "raw_materials/silicon")))
                .add(ModItems.RAW_SILICON.get());

        tag(Tags.Items.DUSTS)
                .add(ModItems.LUNAR_QUARTZ_DUST.get())
                .add(ModItems.HELIUM3_DUST.get())
                .add(ModItems.LUMINESCENT_SELENITE_DUST.get())
                .add(ModItems.LUNAR_DUST.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/quartz")))
                .add(ModItems.LUNAR_QUARTZ_DUST.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/helium3")))
                .add(ModItems.HELIUM3_DUST.get());

        tag(Tags.Items.GEMS)
                .add(ModItems.CRIMSON_SHARD.get())
                .add(ModItems.HELIUM3_CRYSTAL.get())
                .add(ModItems.RAW_LUNAR_QUARTZ.get());

        tag(Tags.Items.STORAGE_BLOCKS)
                .add(ModBlocks.TITANIUM_BLOCK.get().asItem());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/titanium")))
                .add(ModBlocks.TITANIUM_BLOCK.get().asItem());
    }
}
