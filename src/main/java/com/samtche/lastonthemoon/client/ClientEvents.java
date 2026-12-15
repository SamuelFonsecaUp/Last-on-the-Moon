package com.samtche.lastonthemoon.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.math.Axis;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.client.model.BasicEvaArmorModel;
import com.samtche.lastonthemoon.client.particle.CorruptedGeyserSteamParticle;
import com.samtche.lastonthemoon.client.particle.SporeSmokeParticle;
import com.samtche.lastonthemoon.client.renderer.AnorthositeTortoiseRenderer;
import com.samtche.lastonthemoon.client.renderer.ClawLaserRenderer;
import com.samtche.lastonthemoon.client.renderer.CorruptedDrillDroneRenderer;
import com.samtche.lastonthemoon.client.renderer.EvaHelmetVisorLayer;
import com.samtche.lastonthemoon.client.renderer.LunarCrawlerRenderer;
import com.samtche.lastonthemoon.client.renderer.PlasmaBoltRenderer;
import com.samtche.lastonthemoon.client.renderer.ResonanceCystRenderer;
import com.samtche.lastonthemoon.client.gui.LastPauseScreen;
import com.samtche.lastonthemoon.client.gui.LastTitleScreen;
import com.samtche.lastonthemoon.client.screen.EvaSuitScreen;
import com.samtche.lastonthemoon.client.screen.MachineScreen;
import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.item.ExtractionClawItem;
import com.samtche.lastonthemoon.item.PlasmaPistolItem;
import com.samtche.lastonthemoon.item.PlasmaRifleItem;
import com.samtche.lastonthemoon.network.ModNetwork;
import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModMenuTypes;
import com.samtche.lastonthemoon.registry.ModParticles;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Registers client-only rendering hooks, screens, keybinds, and HUD layers for Last on the Moon.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    public static final KeyMapping OPEN_SUIT_KEY = new KeyMapping(
            "key.lastonthemoon.open_suit_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.lastonthemoon"
    );
    public static final KeyMapping HUD_SCALE_UP_KEY = new KeyMapping(
            "key.lastonthemoon.hud_scale_up",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_BRACKET,
            "key.categories.lastonthemoon"
    );
    public static final KeyMapping HUD_SCALE_DOWN_KEY = new KeyMapping(
            "key.lastonthemoon.hud_scale_down",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_BRACKET,
            "key.categories.lastonthemoon"
    );
    public static final KeyMapping HUD_LANG_KEY = new KeyMapping(
            "key.lastonthemoon.hud_lang",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.categories.lastonthemoon"
    );
    public static final KeyMapping TOGGLE_RIFLE_MODE_KEY = new KeyMapping(
            "key.lastonthemoon.toggle_rifle_mode",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.lastonthemoon"
    );

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerDimensionSpecialEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(ModWorldGen.LUNAR_SKY_EFFECTS, new LunarSkyEffects());
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LUNAR_CRAWLER.get(), LunarCrawlerRenderer::new);
        event.registerEntityRenderer(ModEntities.RESONANCE_CYST.get(), ResonanceCystRenderer::new);
        event.registerEntityRenderer(ModEntities.CORRUPTED_DRILL_DRONE.get(), CorruptedDrillDroneRenderer::new);
        event.registerEntityRenderer(ModEntities.ANORTHOSITE_TORTOISE.get(), AnorthositeTortoiseRenderer::new);
        event.registerEntityRenderer(ModEntities.SELENE_MOTH.get(), com.samtche.lastonthemoon.client.renderer.SeleneMothRenderer::new);
        event.registerEntityRenderer(ModEntities.SELENITE_WEAVER.get(), com.samtche.lastonthemoon.client.renderer.SeleniteWeaverRenderer::new);
        event.registerEntityRenderer(ModEntities.SPORE_LURE.get(), com.samtche.lastonthemoon.client.renderer.SporeLureRenderer::new);
        event.registerEntityRenderer(ModEntities.VERMILION.get(), com.samtche.lastonthemoon.client.renderer.VermilionRenderer::new);
        event.registerEntityRenderer(ModEntities.SPORE_PROJECTILE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.PLASMA_BOLT.get(), PlasmaBoltRenderer::new);
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.SPACESHIP_AIRLOCK_DOOR.get(),
                com.samtche.lastonthemoon.client.renderer.SpaceshipAirlockDoorRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.EMERGENCY_LOCKER.get(),
                com.samtche.lastonthemoon.client.renderer.EmergencyLockerRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.FABRICATION_BENCH.get(),
                com.samtche.lastonthemoon.client.renderer.FabricationBenchRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.UPGRADE_BENCH.get(),
                com.samtche.lastonthemoon.client.renderer.UpgradeBenchRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.ALLOY_SMELTER.get(),
                com.samtche.lastonthemoon.client.renderer.AlloySmelterRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.OXYGEN_SEALER.get(),
                com.samtche.lastonthemoon.client.renderer.OxygenSealerRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.ELECTROLYZER.get(),
                com.samtche.lastonthemoon.client.renderer.ElectrolyzerRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.ELECTROSTATIC_SEPARATOR.get(),
                com.samtche.lastonthemoon.client.renderer.ElectrostaticSeparatorRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.COSMIC_COLLECTOR.get(),
                com.samtche.lastonthemoon.client.renderer.CosmicCollectorRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.HYDROGEN_GENERATOR.get(),
                com.samtche.lastonthemoon.client.renderer.HydrogenGeneratorRenderer::new
        );
        event.registerBlockEntityRenderer(
                com.samtche.lastonthemoon.registry.ModBlockEntities.CRIMSON_RTG_GENERATOR.get(),
                com.samtche.lastonthemoon.client.renderer.CrimsonRtgRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BasicEvaArmorModel.LAYER_1, BasicEvaArmorModel::createLayer1);
        event.registerLayerDefinition(BasicEvaArmorModel.LAYER_2, BasicEvaArmorModel::createLayer2);
        event.registerLayerDefinition(EvaHelmetVisorLayer.VISOR_LAYER, EvaHelmetVisorLayer::createVisorLayer);
        event.registerLayerDefinition(
                com.samtche.lastonthemoon.client.model.SeleneMothModel.LAYER_LOCATION,
                com.samtche.lastonthemoon.client.model.SeleneMothModel::createBodyLayer
        );
        event.registerLayerDefinition(
                com.samtche.lastonthemoon.client.model.SeleniteWeaverModel.LAYER_LOCATION,
                com.samtche.lastonthemoon.client.model.SeleniteWeaverModel::createBodyLayer
        );
        event.registerLayerDefinition(
                com.samtche.lastonthemoon.client.model.SporeLureModel.LAYER_LOCATION,
                com.samtche.lastonthemoon.client.model.SporeLureModel::createBodyLayer
        );
    }

    @SubscribeEvent
    public static void addPlayerLayers(EntityRenderersEvent.AddLayers event) {
        // Golden visor is now rendered directly as part of BasicEvaArmorModel (traje_espacial_eva_brasil_v3).
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        IClientItemExtensions layer1Extensions = new IClientItemExtensions() {
            private BasicEvaArmorModel model;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                                                          EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if (model == null) {
                    model = new BasicEvaArmorModel(true);
                }
                boolean hasTank = equipmentSlot == EquipmentSlot.CHEST
                        && !BasicEvaChestplateItem.getSlotStack(itemStack, BasicEvaChestplateItem.SLOT_OXYGEN).isEmpty();
                model.setHasOxygenTank(hasTank);
                return model;
            }
        };
        IClientItemExtensions layer2Extensions = new IClientItemExtensions() {
            private BasicEvaArmorModel model;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                                                          EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if (model == null) {
                    model = new BasicEvaArmorModel(false);
                }
                return model;
            }
        };
        event.registerItem(
                layer1Extensions,
                ModItems.BASIC_EVA_HELMET.get(),
                ModItems.BASIC_EVA_CHESTPLATE.get(),
                ModItems.BASIC_EVA_BOOTS.get()
        );
        event.registerItem(layer2Extensions, ModItems.BASIC_EVA_LEGGINGS.get());

        IClientItemExtensions clawExtensions = new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
                if (entityLiving == Minecraft.getInstance().player
                        && hand == InteractionHand.MAIN_HAND
                        && clientClawLaserActive) {
                    return HumanoidModel.ArmPose.BOW_AND_ARROW;
                }
                return HumanoidModel.ArmPose.ITEM;
            }
        };
        event.registerItem(
                clawExtensions,
                ModItems.EXTRACTION_CLAW_TIER1.get(),
                ModItems.EXTRACTION_CLAW_TIER2.get(),
                ModItems.EXTRACTION_CLAW_TIER3.get(),
                ModItems.EXTRACTION_CLAW_TIER4.get(),
                ModItems.EXTRACTION_CLAW_TIER5.get(),
                ModItems.EXTRACTION_CLAW_TIER6.get()
        );

        IClientItemExtensions plasmaWeaponExtensions = new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
                if (entityLiving == Minecraft.getInstance().player
                        && hand == InteractionHand.MAIN_HAND
                        && (plasmaAdsProgress > 0.05F
                        || plasmaArmPoseTicks > 0
                        || Minecraft.getInstance().options.keyAttack.isDown())) {
                    return HumanoidModel.ArmPose.BOW_AND_ARROW;
                }
                return HumanoidModel.ArmPose.ITEM;
            }
        };
        event.registerItem(
                plasmaWeaponExtensions,
                ModItems.PLASMA_PISTOL.get(),
                ModItems.PLASMA_RIFLE.get()
        );

        IClientItemExtensions animatedBlockItemExtensions = new IClientItemExtensions() {
            private com.samtche.lastonthemoon.client.renderer.AnimatedBlockItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new com.samtche.lastonthemoon.client.renderer.AnimatedBlockItemRenderer();
                }
                return renderer;
            }
        };
        event.registerItem(
                animatedBlockItemExtensions,
                com.samtche.lastonthemoon.registry.ModBlocks.ALLOY_SMELTER.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.FABRICATION_BENCH.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.UPGRADE_BENCH.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.SPACESHIP_AIRLOCK_DOOR.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.EMERGENCY_LOCKER.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.OXYGEN_SEALER.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.ELECTROLYZER.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.ELECTROSTATIC_SEPARATOR.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.COSMIC_COLLECTOR.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.HYDROGEN_GENERATOR.asItem(),
                com.samtche.lastonthemoon.registry.ModBlocks.CRIMSON_RTG_GENERATOR.asItem()
        );
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.EVA_SUIT_MENU.get(), EvaSuitScreen::new);
        event.register(ModMenuTypes.MACHINE_MENU.get(), MachineScreen::new);
        event.register(ModMenuTypes.FABRICATION_BENCH_MENU.get(), com.samtche.lastonthemoon.client.screen.FabricationBenchScreen::new);
        event.register(ModMenuTypes.EMERGENCY_LOCKER_MENU.get(), com.samtche.lastonthemoon.client.screen.EmergencyLockerScreen::new);
        event.register(ModMenuTypes.UPGRADE_BENCH_MENU.get(), com.samtche.lastonthemoon.client.screen.UpgradeBenchScreen::new);
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SPORE_SMOKE.get(), SporeSmokeParticle.Provider::new);
        event.registerSpriteSet(ModParticles.CORRUPTED_GEYSER_STEAM.get(), CorruptedGeyserSteamParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SELENITE_SPORE.get(), com.samtche.lastonthemoon.client.particle.SeleniteSporeParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_SUIT_KEY);
        event.register(HUD_SCALE_UP_KEY);
        event.register(HUD_SCALE_DOWN_KEY);
        event.register(HUD_LANG_KEY);
        event.register(TOGGLE_RIFLE_MODE_KEY);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.HOTBAR, EvaVisorHudOverlay.HOTBAR_BACKDROP_ID, EvaVisorHudOverlay::renderHotbarBackdrop);
        event.registerAbove(VanillaGuiLayers.HOTBAR, EvaVisorHudOverlay.ID, EvaVisorHudOverlay::render);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, PlasmaPistolHudOverlay.ID, PlasmaPistolHudOverlay::render);
        ModNetwork.setClientHitmarkerHandler(ClientEvents::triggerPlasmaHitmarker);
    }

    @SubscribeEvent
    public static void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getName().equals(VanillaGuiLayers.CROSSHAIR)
                && mc.player != null
                && (mc.player.getMainHandItem().getItem() instanceof PlasmaPistolItem
                || mc.player.getMainHandItem().getItem() instanceof PlasmaRifleItem)) {
            event.setCanceled(true);
            return;
        }
        if (!ModClientConfig.hideVanillaVitals() || !EvaVisorHudOverlay.isEvaVisorActive(mc)) {
            return;
        }
        if (event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)
                || event.getName().equals(VanillaGuiLayers.ARMOR_LEVEL)
                || event.getName().equals(VanillaGuiLayers.FOOD_LEVEL)) {
            event.setCanceled(true);
        }
    }

    private static boolean clientClawLaserActive = false;
    private static BlockPos clientMiningPos = null;
    private static int clientMiningTicks = 0;
    private static int clientMiningRequiredTicks = 1;
    private static final DustParticleOptions CLAW_BLUE_DUST =
            new DustParticleOptions(new Vector3f(0.18F, 0.78F, 1.00F), 0.90F);

    private static float plasmaAdsProgress = 0.0F;
    private static float prevPlasmaAdsProgress = 0.0F;
    private static float plasmaRecoilProgress = 0.0F;
    private static float prevPlasmaRecoilProgress = 0.0F;
    private static int plasmaHitmarkerTicks = 0;
    private static int plasmaClientFireCooldown = 0;
    private static int plasmaArmPoseTicks = 0;
    private static boolean wasRifleShiftRight = false;

    public static void triggerPlasmaHitmarker() {
        plasmaHitmarkerTicks = 8;
    }

    public static float getPlasmaAdsProgress(float partialTick) {
        return Mth.lerp(partialTick, prevPlasmaAdsProgress, plasmaAdsProgress);
    }

    public static float getPlasmaRecoilProgress(float partialTick) {
        return Mth.lerp(partialTick, prevPlasmaRecoilProgress, plasmaRecoilProgress);
    }

    public static int getPlasmaHitmarkerTicks() {
        return plasmaHitmarkerTicks;
    }

    public static float getClientMiningProgress(BlockPos pos, float partialTick) {
        if (!clientClawLaserActive || clientMiningPos == null || !clientMiningPos.equals(pos)) {
            return 0.0F;
        }
        return Mth.clamp((clientMiningTicks + partialTick) / (float) Math.max(1, clientMiningRequiredTicks), 0.0F, 1.0F);
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            ItemStack mainHand = mc.player.getMainHandItem();
            if (mainHand.getItem() instanceof ExtractionClawItem
                    || mainHand.getItem() instanceof PlasmaPistolItem
                    || mainHand.getItem() instanceof PlasmaRifleItem) {
                if (event.isAttack() || event.isUseItem()) {
                    event.setCanceled(true);
                    event.setSwingHand(false);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        // Plasma Pistol ADS, recoil, hitmarker & C2S firing
        prevPlasmaAdsProgress = plasmaAdsProgress;
        prevPlasmaRecoilProgress = plasmaRecoilProgress;
        plasmaRecoilProgress *= 0.62F;
        if (plasmaRecoilProgress < 0.01F) {
            plasmaRecoilProgress = 0.0F;
        }
        if (plasmaHitmarkerTicks > 0) {
            plasmaHitmarkerTicks--;
        }
        if (plasmaClientFireCooldown > 0) {
            plasmaClientFireCooldown--;
        }
        if (plasmaArmPoseTicks > 0) {
            plasmaArmPoseTicks--;
        }

        boolean holdingPistol = mc.player != null
                && mc.level != null
                && mc.screen == null
                && mc.player.getMainHandItem().getItem() instanceof PlasmaPistolItem;
        boolean holdingRifle = mc.player != null
                && mc.level != null
                && mc.screen == null
                && mc.player.getMainHandItem().getItem() instanceof PlasmaRifleItem;

        // Toggle Plasma Rifle mode via V key or Shift + Right-Click
        boolean shiftRightNow = holdingRifle && mc.player.isShiftKeyDown() && mc.options.keyUse.isDown();
        if (holdingRifle && (TOGGLE_RIFLE_MODE_KEY.consumeClick() || (shiftRightNow && !wasRifleShiftRight))) {
            PacketDistributor.sendToServer(new ModNetwork.ToggleRifleModePayload());
        }
        wasRifleShiftRight = shiftRightNow;

        float adsTarget = ((holdingPistol && mc.options.keyUse.isDown())
                || (holdingRifle && mc.options.keyUse.isDown() && !mc.player.isShiftKeyDown())) ? 1.0F : 0.0F;
        if (plasmaAdsProgress < adsTarget) {
            plasmaAdsProgress = Math.min(1.0F, plasmaAdsProgress + 0.24F);
        } else if (plasmaAdsProgress > adsTarget) {
            plasmaAdsProgress = Math.max(0.0F, plasmaAdsProgress - 0.24F);
        }

        if (holdingPistol && mc.options.keyAttack.isDown() && plasmaClientFireCooldown == 0) {
            ItemStack pistolStack = mc.player.getMainHandItem();
            PlasmaPistolItem pistol = (PlasmaPistolItem) pistolStack.getItem();
            if (!mc.player.getCooldowns().isOnCooldown(pistol)
                    && (mc.player.isCreative() || pistol.getEnergy(pistolStack) >= PlasmaPistolItem.ENERGY_PER_SHOT)) {
                PacketDistributor.sendToServer(new ModNetwork.PlasmaPistolFirePayload(plasmaAdsProgress > 0.5F));
                plasmaRecoilProgress = 1.0F;
                plasmaArmPoseTicks = 12;
                plasmaClientFireCooldown = PlasmaPistolItem.COOLDOWN_TICKS;
            }
        } else if (holdingRifle && mc.options.keyAttack.isDown() && plasmaClientFireCooldown == 0) {
            ItemStack rifleStack = mc.player.getMainHandItem();
            PlasmaRifleItem rifle = (PlasmaRifleItem) rifleStack.getItem();
            if (!mc.player.getCooldowns().isOnCooldown(rifle)
                    && (mc.player.isCreative() || rifle.getEnergy(rifleStack) >= rifle.getShotEnergyCost(rifleStack))) {
                PacketDistributor.sendToServer(new ModNetwork.PlasmaRifleFirePayload(plasmaAdsProgress > 0.5F));
                plasmaRecoilProgress = rifle.isPiercingMode(rifleStack) ? 1.25F : 0.65F;
                plasmaArmPoseTicks = 12;
                plasmaClientFireCooldown = rifle.getCooldownTicks(rifleStack);
            }
        }

        boolean laserNow = mc.player != null
                && mc.level != null
                && mc.screen == null
                && mc.player.getMainHandItem().getItem() instanceof ExtractionClawItem
                && mc.options.keyAttack.isDown();
        if (laserNow != clientClawLaserActive) {
            clientClawLaserActive = laserNow;
            if (!laserNow) {
                clientMiningPos = null;
                clientMiningTicks = 0;
            }
            if (mc.getConnection() != null) {
                PacketDistributor.sendToServer(new ModNetwork.ClawLaserPayload(laserNow));
            }
        }

        if (clientClawLaserActive && mc.player != null && mc.level != null
                && mc.player.getMainHandItem().getItem() instanceof ExtractionClawItem clawItem) {
            ExtractionClawItem.ClawTier tier = clawItem.getClawTier();
            Vec3 eye = mc.player.getEyePosition(1.0F);
            Vec3 look = mc.player.getLookAngle();
            Vec3 end = eye.add(look.scale(tier.laserRange()));
            BlockHitResult hit = mc.level.clip(new ClipContext(
                    eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos targetPos = hit.getBlockPos();
                BlockState targetState = mc.level.getBlockState(targetPos);
                float destroySpeed = targetState.getDestroySpeed(mc.level, targetPos);
                if (!targetState.isAir() && targetState.is(tier.mineableTag()) && destroySpeed >= 0.0F) {
                    if (!targetPos.equals(clientMiningPos)) {
                        clientMiningPos = targetPos.immutable();
                        clientMiningTicks = 0;
                    }
                    clientMiningRequiredTicks = Math.max(4, Math.round((destroySpeed * 45.0F) / tier.getSpeed()));
                    clientMiningTicks++;

                    // Subtle blue particles on the block while breaking
                    if (clientMiningTicks % 2 == 0) {
                        double px = targetPos.getX() + 0.15 + mc.level.random.nextDouble() * 0.7;
                        double py = targetPos.getY() + 0.15 + mc.level.random.nextDouble() * 0.7;
                        double pz = targetPos.getZ() + 0.15 + mc.level.random.nextDouble() * 0.7;
                        mc.level.addParticle(CLAW_BLUE_DUST, px, py, pz, 0.0, 0.02, 0.0);
                    }
                    if (clientMiningTicks >= clientMiningRequiredTicks) {
                        clientMiningTicks = 0;
                        clientMiningPos = null;
                    }
                } else {
                    clientMiningPos = null;
                    clientMiningTicks = 0;
                }
            } else {
                clientMiningPos = null;
                clientMiningTicks = 0;
            }
        }

        if (mc.player != null && mc.screen == null) {
            if (OPEN_SUIT_KEY.consumeClick()) {
                PacketDistributor.sendToServer(new ModNetwork.OpenSuitMenuPayload());
            }
            if (HUD_SCALE_UP_KEY.consumeClick()) {
                adjustHudScale(mc, 0.05);
            }
            if (HUD_SCALE_DOWN_KEY.consumeClick()) {
                adjustHudScale(mc, -0.05);
            }
            if (HUD_LANG_KEY.consumeClick()) {
                cycleHudLanguage(mc);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (clientClawLaserActive && stack.getItem() instanceof ExtractionClawItem) {
            event.getPoseStack().translate(-0.04F, 0.04F, -0.03F);
        } else if (stack.getItem() instanceof PlasmaPistolItem) {
            float pt = event.getPartialTick();
            float ads = getPlasmaAdsProgress(pt);
            float recoil = getPlasmaRecoilProgress(pt);
            if (ads > 0.001F || recoil > 0.001F) {
                event.getPoseStack().translate(
                        -0.255F * ads,
                        0.045F * ads,
                        0.060F * ads + 0.085F * recoil
                );
                if (recoil > 0.001F) {
                    event.getPoseStack().mulPose(Axis.XP.rotationDegrees(recoil * 6.5F));
                }
            }
        } else if (stack.getItem() instanceof PlasmaRifleItem) {
            float pt = event.getPartialTick();
            float ads = getPlasmaAdsProgress(pt);
            float recoil = getPlasmaRecoilProgress(pt);
            if (ads > 0.001F || recoil > 0.001F) {
                event.getPoseStack().translate(
                        -0.255F * ads,
                        0.048F * ads,
                        0.075F * ads + 0.085F * recoil
                );
                if (recoil > 0.001F) {
                    event.getPoseStack().mulPose(Axis.XP.rotationDegrees(recoil * 5.5F));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ItemStack mainHand = mc.player.getMainHandItem();
        if (mainHand.getItem() instanceof PlasmaPistolItem) {
            float ads = Mth.lerp(0.5F, prevPlasmaAdsProgress, plasmaAdsProgress);
            if (ads > 0.001F) {
                event.setNewFovModifier(event.getNewFovModifier() * Mth.lerp(ads, 1.0F, 0.88F));
            }
        } else if (mainHand.getItem() instanceof PlasmaRifleItem) {
            float ads = Mth.lerp(0.5F, prevPlasmaAdsProgress, plasmaAdsProgress);
            if (ads > 0.001F) {
                event.setNewFovModifier(event.getNewFovModifier() * Mth.lerp(ads, 1.0F, 0.68F));
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (clientClawLaserActive && event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            ClawLaserRenderer.render(event);
        }
    }

    private static void cycleHudLanguage(Minecraft mc) {
        ModClientConfig.HudLanguage[] vals = ModClientConfig.HudLanguage.values();
        ModClientConfig.HudLanguage current = ModClientConfig.HUD_LANGUAGE.get();
        ModClientConfig.HudLanguage next = vals[(current.ordinal() + 1) % vals.length];
        ModClientConfig.HUD_LANGUAGE.set(next);
        ModClientConfig.SPEC.save();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("EVA HUD Lang: " + next.name()), true);
        }
    }

    private static void adjustHudScale(Minecraft mc, double delta) {
        double next = Mth.clamp(Math.round((ModClientConfig.HUD_SCALE.get() + delta) * 20.0) / 20.0, 0.55, 1.20);
        ModClientConfig.HUD_SCALE.set(next);
        ModClientConfig.SPEC.save();
        if (mc.player != null) {
            mc.player.displayClientMessage(
                    Component.literal("EVA HUD: " + Math.round(next * 100.0) + "%"), true);
        }
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        for (var entry : event.getModels().entrySet()) {
            var mrl = entry.getKey();
            if (!LunaDesolate.MODID.equals(mrl.id().getNamespace()) || "inventory".equals(mrl.getVariant())) {
                continue;
            }
            String path = mrl.id().getPath();
            if ("hull_plating_white".equals(path)) {
                entry.setValue(new com.samtche.lastonthemoon.client.model.HullPlatingBakedModel(
                        entry.getValue(),
                        com.samtche.lastonthemoon.registry.ModBlocks.HULL_PLATING_WHITE.get(),
                        "hull_plating_white"));
            } else if ("hull_plating_dark".equals(path)) {
                entry.setValue(new com.samtche.lastonthemoon.client.model.HullPlatingBakedModel(
                        entry.getValue(),
                        com.samtche.lastonthemoon.registry.ModBlocks.HULL_PLATING_DARK.get(),
                        "hull_plating_dark"));
            } else if ("reinforced_hull_cladding".equals(path)) {
                entry.setValue(new com.samtche.lastonthemoon.client.model.HullPlatingBakedModel(
                        entry.getValue(),
                        com.samtche.lastonthemoon.registry.ModBlocks.REINFORCED_HULL_CLADDING.get(),
                        "reinforced_hull_cladding"));
            }
        }
    }

    @SubscribeEvent
    public static void onScreenOpen(ScreenEvent.Opening event) {
        if (ModClientConfig.customTitleScreen()
                && event.getNewScreen() instanceof TitleScreen && !(event.getNewScreen() instanceof LastTitleScreen)) {
            event.setNewScreen(new LastTitleScreen());
        } else if (ModClientConfig.customPauseScreen()
                && event.getNewScreen() instanceof PauseScreen pause && pause.showsPauseMenu()) {
            event.setNewScreen(new LastPauseScreen());
        }
    }
}
