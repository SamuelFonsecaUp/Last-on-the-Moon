package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.WorldPresetTagsProvider;
import net.minecraft.tags.WorldPresetTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Adds the Lunar WorldPreset to the normal WorldPreset tag so it appears in Create World.
 */
public class ModWorldPresetTagsProvider extends WorldPresetTagsProvider {
    public ModWorldPresetTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                      @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, LunaDesolate.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(WorldPresetTags.NORMAL).addOptional(ModWorldGen.LUNAR_WORLD_PRESET.location());
    }
}
