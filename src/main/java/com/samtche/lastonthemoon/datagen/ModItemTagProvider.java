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

        tag(ModTags.Items.OXYGEN_TANKS)
                .add(ModItems.OXYGEN_TANK_BASIC.get())
                .add(ModItems.OXYGEN_TANK_TIER2.get())
                .add(ModItems.OXYGEN_TANK_TIER3.get())
                .add(ModItems.OXYGEN_TANK_TIER4.get())
                .add(ModItems.OXYGEN_TANK_ETERNAL.get());

        tag(ModTags.Items.CORRUPTED_ITEMS)
                .add(ModItems.CRIMSON_SHARD.get())
                .add(ModBlocks.CRIMSON_BIOMASS_BLOCK.get().asItem());
    }
}
