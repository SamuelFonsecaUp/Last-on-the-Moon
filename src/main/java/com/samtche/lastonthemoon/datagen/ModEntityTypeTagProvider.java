package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Generates entity type tags (e.g. {@code lastonthemoon:corrupted_mobs}).
 */
public class ModEntityTypeTagProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, LunaDesolate.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.EntityTypes.CORRUPTED_MOBS)
                .add(ModEntities.LUNAR_CRAWLER.get())
                .add(ModEntities.RESONANCE_CYST.get())
                .add(ModEntities.CORRUPTED_DRILL_DRONE.get());
    }
}
