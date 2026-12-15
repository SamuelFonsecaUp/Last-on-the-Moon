package com.samtche.lastonthemoon;

import com.mojang.logging.LogUtils;
import com.samtche.lastonthemoon.client.ModClientConfig;
import com.samtche.lastonthemoon.config.ModCommonConfig;
import com.samtche.lastonthemoon.config.ModServerConfig;
import com.samtche.lastonthemoon.registry.ModArmorMaterials;
import com.samtche.lastonthemoon.registry.ModAttachments;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModCreativeTabs;
import com.samtche.lastonthemoon.registry.ModDataComponents;
import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModFeatures;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModMenuTypes;
import com.samtche.lastonthemoon.registry.ModParticles;
import com.samtche.lastonthemoon.registry.ModRecipes;
import com.samtche.lastonthemoon.registry.ModStructures;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Main entry point for the Last on the Moon mod.
 */
@Mod(LunaDesolate.MODID)
public class LunaDesolate {
    public static final String MODID = "lastonthemoon";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LunaDesolate(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, ModClientConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, ModCommonConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, ModServerConfig.SPEC);
        ModDataComponents.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModArmorMaterials.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModStructures.register(modEventBus);
        ModParticles.register(modEventBus);
        com.samtche.lastonthemoon.registry.ModSounds.register(modEventBus);
        com.samtche.lastonthemoon.sound.AirlockSounds.register(modEventBus);
        LOGGER.info("Last on the Moon initialized.");
    }

    /** A resource location in the mod namespace. */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
