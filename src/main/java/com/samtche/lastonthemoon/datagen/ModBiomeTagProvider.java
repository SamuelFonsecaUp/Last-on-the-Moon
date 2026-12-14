package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModTags;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Generates biome tags ({@code lastonthemoon:is_lunar}) for lunar biomes.
 */
public class ModBiomeTagProvider extends BiomeTagsProvider {
    public ModBiomeTagProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, LunaDesolate.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.Biomes.IS_LUNAR)
                .add(ModWorldGen.LUNAR_SURFACE_BIOME)
                .add(ModWorldGen.LUNAR_ICE_FIELDS_BIOME)
                .add(ModWorldGen.LUNAR_CORRUPTED_WASTES_BIOME)
                .add(ModWorldGen.LUNAR_HIDDEN_FOREST_BIOME);
    }
}
