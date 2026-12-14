package com.samtche.lastonthemoon.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.AnorthositeTortoiseEntity;
import com.samtche.lastonthemoon.entity.CorruptedDrillDroneEntity;
import com.samtche.lastonthemoon.entity.LunarCrawlerEntity;
import com.samtche.lastonthemoon.entity.ResonanceCystEntity;
import com.samtche.lastonthemoon.event.PlayerOxygenHandler;
import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.item.DroneBatteryItem;
import com.samtche.lastonthemoon.item.OxygenTankItem;
import com.samtche.lastonthemoon.registry.ModAttachments;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.world.atmosphere.LunarEnvironmentHelper;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * Constructed, rounded sci-fi EVA Helmet Visor HUD for Last on the Moon:
 * - Active only when wearing an EVA helmet in first-person view.
 * - Uses smooth rounded polygon panels, glowing header bars, rounded pill bars,
 *   a rounded capsule Corruption Level Thermometer, framed compass, and vitals dock.
 */
public final class EvaVisorHudOverlay {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "eva_visor_hud");
    public static final ResourceLocation HOTBAR_BACKDROP_ID =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "eva_hotbar_backdrop");

    public static void renderHotbarBackdrop(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || !isEvaVisorActive(mc)) {
            return;
        }
        Player player = mc.player;
        if (player == null || player.isSpectator() || !ModClientConfig.blueHotbarOverlay()) {
            return;
        }
        renderBlueHotbarOverlay(graphics, player, graphics.guiWidth(), graphics.guiHeight(),
                player.tickCount, deltaTracker.getGameTimeDeltaPartialTick(true));
    }

    private static final String[] COMPASS_LABELS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static final double VANILLA_GRAVITY = 0.08;
    private static final int CORNER_STEPS = 5;

    private static int lastScanTick = -100;
    private static float cachedNearestCorruptionDist = -1.0F;
    private static float cachedNearestBlueDist = -1.0F;
    private static double lastPlayerY = 0.0;
    private static float smoothCorruptionBar = 0.0F;

    private EvaVisorHudOverlay() {
    }

    public static boolean isEvaVisorActive(Minecraft mc) {
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            return false;
        }
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        return !head.isEmpty() && head.is(ModItems.BASIC_EVA_HELMET.get());
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }

        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        Font font = mc.font;
        boolean pt = ModClientConfig.isPortuguese(mc);
        boolean isOnMoon = LunarEnvironmentHelper.isMoon(player.level());

        // Dark-red vision overlay whenever player exceeds armor corruption tolerance
        renderCorruptionDarkRedVision(graphics, w, h, player);

        if (!isEvaVisorActive(mc)) {
            if (isOnMoon && !player.isCreative() && !player.isSpectator()) {
                int lungO2 = player.getData(ModAttachments.PLAYER_OXYGEN);
                boolean pressurized = player.getData(ModAttachments.IN_PRESSURIZED_AREA);
                if (!pressurized && lungO2 <= 1200) {
                    boolean blink = !ModClientConfig.disableHudBlink() && (player.tickCount / 6) % 2 == 0;
                    String msg = lungO2 == 0
                            ? (pt ? "! SUFOCAMENTO NO VÁCUO — EQUIPE O CAPACETE EVA !" : "! VACUUM SUFFOCATION — EQUIP EVA HELMET !")
                            : (pt ? "O2 BAIXO (" + formatTime(lungO2, 1) + ") — EQUIPE O CAPACETE EVA" : "LOW O2 (" + formatTime(lungO2, 1) + ") — EQUIP EVA HELMET");
                    graphics.drawCenteredString(font, msg, w / 2, h / 2 + 24,
                            blink ? 0xFFEF4444 : 0xFFFCA5A5);
                }
            }
            return;
        }

        int interference = player.getData(ModAttachments.SONIC_INTERFERENCE);
        boolean scrambled = interference > 0;
        boolean pressurized = player.getData(ModAttachments.IN_PRESSURIZED_AREA);
        int accentColor = scrambled ? 0xFFEF4444 : 0xFF38BDF8;

        if (player.tickCount - lastScanTick >= 10 || player.tickCount < lastScanTick) {
            lastScanTick = player.tickCount;
            cachedNearestCorruptionDist = scanNearestCorruption(player);
            cachedNearestBlueDist = scanNearestBlueEnergy(player);
        }
        float proximityLevel = computeCorruptionLevel(scrambled, cachedNearestCorruptionDist);
        float exposureLevel = player.getData(ModAttachments.PLAYER_CORRUPTION) / 1000.0F;
        float corruptionLevel = Math.max(exposureLevel, proximityLevel);
        float armorLimitRatio = PlayerOxygenHandler.getArmorCorruptionLimit(player) / 1000.0F;

        // 1. Rounded Visor Glass Frame, Curved Arcs, Frost Vignette & Reticle
        renderVisorFrame(graphics, w, h, scrambled, player.tickCount);
        int hypothermia = player.getData(ModAttachments.HYPOTHERMIA_TICKS);
        if (hypothermia > 40) {
            int frostAlpha = Math.min(0x44, (hypothermia - 40) / 3) << 24;
            int frostColor = frostAlpha | 0x00BAE6FD;
            graphics.fill(0, 0, w, 12, frostColor);
            graphics.fill(0, h - 12, w, h, frostColor);
            graphics.fill(0, 12, 12, h - 12, frostColor);
            graphics.fill(w - 12, 12, w, h - 12, frostColor);
        }

        // 2, 3 & 4. Responsive Zero-Overlap Top HUD (user-configurable scale clamped to screen width)
        float userScale = ModClientConfig.HUD_SCALE.get().floatValue();
        float fitTopScale = Math.min(1.0F, (w - 16.0F) / 584.0F);
        float topScale = Math.max(0.45F, Math.min(userScale, fitTopScale));

        graphics.pose().pushPose();
        graphics.pose().scale(topScale, topScale, 1.0F);
        int sw = Math.round(w / topScale);

        renderLifeSupportPanel(graphics, font, player, isOnMoon, pressurized, scrambled, accentColor, pt);
        renderCompass(graphics, font, player, sw, scrambled, pt);
        renderTelemetryPanel(graphics, font, player, sw, isOnMoon, pressurized, scrambled, corruptionLevel, accentColor, pt);
        renderCorruptionThermometer(graphics, font, sw, corruptionLevel, armorLimitRatio, player.tickCount);

        graphics.pose().popPose();

        // 5. Vitals Dock above hotbar (hotbar glow & tint are rendered behind HOTBAR via renderHotbarBackdrop)
        if (!player.isCreative() && !player.isSpectator() && ModClientConfig.hideVanillaVitals()) {
            renderVitalsAboveHotbar(graphics, font, player, w, h, corruptionLevel);
        }

        // 6. Bottom Corners: Raised & Scaled Diagnostic Pills (well above bottom visor arc)
        float botScale = Math.max(0.55F, Math.min(userScale, Math.min(1.0F, (w - 16.0F) / 480.0F)));
        graphics.pose().pushPose();
        graphics.pose().scale(botScale, botScale, 1.0F);
        int bw = Math.round(w / botScale);
        int bh = Math.round(h / botScale);
        renderSystemDiagnostics(graphics, font, player, bw, bh, scrambled, pt);
        graphics.pose().popPose();
    }

    private static void renderBlueHotbarOverlay(GuiGraphics graphics, Player player, int w, int h,
                                                int tickCount, float partialTick) {
        int hotbarX = w / 2 - 91;
        int hotbarY = h - 22;
        int hotbarW = 182;
        int hotbarH = 22;

        // Soft outer blue holographic aura around the hotbar
        graphics.fill(hotbarX - 2, hotbarY - 2, hotbarX + hotbarW + 2, hotbarY + hotbarH + 2, 0x220EA5E9);
        // Subtle blue glass tint over the hotbar slots (keeps item icons clear)
        graphics.fill(hotbarX + 1, hotbarY + 1, hotbarX + hotbarW - 1, hotbarY + hotbarH - 1, 0x260284C7);
        // Blue tech border + corner brackets
        graphics.renderOutline(hotbarX, hotbarY, hotbarW, hotbarH, 0xCC38BDF8);
        graphics.fill(hotbarX, hotbarY, hotbarX + 6, hotbarY + 1, 0xFF7DD3FC);
        graphics.fill(hotbarX + hotbarW - 6, hotbarY, hotbarX + hotbarW, hotbarY + 1, 0xFF7DD3FC);
        graphics.fill(hotbarX, hotbarY + hotbarH - 1, hotbarX + 6, hotbarY + hotbarH, 0xFF7DD3FC);
        graphics.fill(hotbarX + hotbarW - 6, hotbarY + hotbarH - 1, hotbarX + hotbarW, hotbarY + hotbarH, 0xFF7DD3FC);

        // Subtle blue dividers between the 9 slots
        for (int i = 1; i < 9; i++) {
            int divX = hotbarX + 1 + i * 20;
            graphics.fill(divX, hotbarY + 2, divX + 1, hotbarY + hotbarH - 2, 0x4438BDF8);
        }

        // Offhand slot blue frame if offhand has an item
        if (!player.getOffhandItem().isEmpty()) {
            int offX = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT
                    ? (hotbarX - 29)
                    : (hotbarX + hotbarW + 7);
            graphics.fill(offX - 1, hotbarY - 1, offX + 23, hotbarY + 23, 0x220EA5E9);
            graphics.fill(offX + 1, hotbarY + 1, offX + 21, hotbarY + 21, 0x260284C7);
            graphics.renderOutline(offX, hotbarY, 22, 22, 0xCC38BDF8);
        }

        // Selected slot animated cyan-blue glow
        int selected = Mth.clamp(player.getInventory().selected, 0, 8);
        int selX = hotbarX - 1 + selected * 20;
        int selY = hotbarY - 1;
        int selSize = 24;

        float pulse = 0.55F + 0.45F * Mth.sin((tickCount + partialTick) * 0.14F);
        int outerAlpha = Math.round(52 + 48 * pulse) << 24;
        int innerAlpha = Math.round(40 + 45 * pulse) << 24;
        int borderAlpha = Math.round(215 + 40 * pulse) << 24;

        // Multi-layer outer glow
        graphics.fill(selX - 2, selY - 2, selX + selSize + 2, selY + selSize + 2, outerAlpha | 0x000EA5E9);
        graphics.fill(selX - 1, selY - 1, selX + selSize + 1, selY + selSize + 1, (outerAlpha >>> 1) | 0x0038BDF8);
        // Inner cyan wash
        graphics.fill(selX + 2, selY + 2, selX + selSize - 2, selY + selSize - 2, innerAlpha | 0x0038BDF8);

        // Crisp double border + bright corner ticks + bottom indicator bar
        graphics.renderOutline(selX, selY, selSize, selSize, borderAlpha | 0x0038BDF8);
        graphics.renderOutline(selX + 1, selY + 1, selSize - 2, selSize - 2, 0xAAE0F2FE);

        int cornerCol = 0xFFFFFFFF;
        // Top-left & top-right
        graphics.fill(selX, selY, selX + 4, selY + 1, cornerCol);
        graphics.fill(selX, selY, selX + 1, selY + 4, cornerCol);
        graphics.fill(selX + selSize - 4, selY, selX + selSize, selY + 1, cornerCol);
        graphics.fill(selX + selSize - 1, selY, selX + selSize, selY + 4, cornerCol);
        // Bottom-left & bottom-right
        graphics.fill(selX, selY + selSize - 1, selX + 4, selY + selSize, cornerCol);
        graphics.fill(selX, selY + selSize - 4, selX + 1, selY + selSize, cornerCol);
        graphics.fill(selX + selSize - 4, selY + selSize - 1, selX + selSize, selY + selSize, cornerCol);
        graphics.fill(selX + selSize - 1, selY + selSize - 4, selX + selSize, selY + selSize, cornerCol);
        // Active bottom bar
        graphics.fill(selX + 4, selY + selSize - 2, selX + selSize - 4, selY + selSize - 1, 0xFF7DD3FC);
    }

    private static float computeCorruptionLevel(boolean scrambled, float nearestDist) {
        float distFactor = 0.0F;
        if (nearestDist >= 0.0F && nearestDist <= 16.0F) {
            distFactor = 1.0F - (nearestDist / 16.0F);
        }
        float interferenceBoost = scrambled ? 0.45F : 0.0F;
        return Mth.clamp(distFactor * 0.85F + interferenceBoost, 0.0F, 1.0F);
    }

    private static void renderVisorFrame(GuiGraphics graphics, int w, int h, boolean scrambled, int tickCount) {
        int edgeGlow = scrambled
                ? (((tickCount / 3) % 2 == 0) ? 0x24EF4444 : 0x10EF4444)
                : 0x1538BDF8;
        int innerVignette = scrambled ? 0x0AEF4444 : 0x0938BDF8;

        graphics.fill(0, 0, w, 3, edgeGlow);
        graphics.fill(0, 3, w, 9, innerVignette);
        graphics.fill(0, h - 3, w, h, edgeGlow);
        graphics.fill(0, h - 9, w, h - 3, innerVignette);
        graphics.fill(0, 3, 3, h - 3, edgeGlow);
        graphics.fill(w - 3, 3, w, h - 3, edgeGlow);

        // Smooth curved top & bottom visor glass arcs
        int archColor = scrambled ? 0x77EF4444 : 0x6638BDF8;
        int segments = 24;
        float startX = w * 0.12F;
        float endX = w * 0.88F;
        float prevX = startX;
        float prevTopY = 12.0F;
        float prevBotY = h - 10.0F;
        for (int i = 1; i <= segments; i++) {
            float t = i / (float) segments;
            float nx = Mth.lerp(t, startX, endX);
            float arch = (float) Math.sin(t * Math.PI) * 7.5F;
            float nTopY = 12.0F - arch;
            float nBotY = (h - 10.0F) + arch * 0.55F;
            drawThickSegment(graphics, prevX, prevTopY, nx, nTopY, 1.2F, archColor);
            drawThickSegment(graphics, prevX, prevBotY, nx, nBotY, 1.0F, archColor & 0x44FFFFFF);
            prevX = nx;
            prevTopY = nTopY;
            prevBotY = nBotY;
        }

        // 4 Smooth Rounded Corner HUD Brackets
        int bracket = scrambled ? 0xB0EF4444 : 0xB038BDF8;
        float pad = 6.0F;
        float r = 7.0F;
        float arm = 18.0F;
        drawRoundedCornerBracket(graphics, pad, pad, r, arm, true, true, 1.6F, bracket);
        drawRoundedCornerBracket(graphics, w - pad, pad, r, arm, false, true, 1.6F, bracket);
        drawRoundedCornerBracket(graphics, pad, h - pad, r, arm, true, false, 1.6F, bracket);
        drawRoundedCornerBracket(graphics, w - pad, h - pad, r, arm, false, false, 1.6F, bracket);

        // Subtle visor micro-reticle around crosshair
        int cx = w / 2;
        int cy = h / 2;
        int retColor = scrambled ? 0x66EF4444 : 0x5538BDF8;
        graphics.fill(cx - 14, cy, cx - 9, cy + 1, retColor);
        graphics.fill(cx + 9, cy, cx + 14, cy + 1, retColor);
        graphics.fill(cx, cy - 14, cx + 1, cy - 9, retColor);
        graphics.fill(cx, cy + 9, cx + 1, cy + 14, retColor);
    }

    private static void renderLifeSupportPanel(GuiGraphics graphics, Font font, Player player,
                                               boolean isOnMoon, boolean pressurized,
                                               boolean scrambled, int accentColor, boolean pt) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean wearingSuit = !chest.isEmpty() && chest.getItem() instanceof BasicEvaChestplateItem;

        int lungO2 = player.getData(ModAttachments.PLAYER_OXYGEN);
        int tankO2 = 0;
        int tankMax = 0;
        boolean infiniteTank = false;
        int energy = 0;
        int maxEnergy = 1;
        if (wearingSuit) {
            ItemStack tankStack = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_OXYGEN);
            if (!tankStack.isEmpty() && tankStack.getItem() instanceof OxygenTankItem tank) {
                tankO2 += tank.getOxygen(tankStack);
                tankMax += tank.getMaxOxygen();
                if (tank.isInfinite()) {
                    infiniteTank = true;
                }
            }
            ItemStack batStack = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY);
            if (!batStack.isEmpty() && batStack.getItem() instanceof DroneBatteryItem bat) {
                energy = bat.getEnergy(batStack);
                maxEnergy = bat.getMaxEnergy();
            }
        }

        int totalO2 = lungO2 + tankO2;
        int totalMax = 6000 + tankMax;
        float o2Ratio = infiniteTank ? 1.0F : (totalMax > 0 ? Mth.clamp(totalO2 / (float) totalMax, 0.0F, 1.0F) : 0.0F);
        float pwrRatio = Mth.clamp(energy / (float) maxEnergy, 0.0F, 1.0F);

        boolean highDrain = player.isSprinting() || player.swinging || !player.onGround()
                || scrambled || (cachedNearestCorruptionDist >= 0 && cachedNearestCorruptionDist <= 6.0F);
        int drainRate = pressurized ? 1 : (highDrain ? 2 : 1);

        int lx = 14;
        int ly = 14;
        int lw = 184;
        int lh = 78;
        drawRoundedPanel(graphics, lx, ly, lw, lh, 8.0F, 14.0F, accentColor);

        // Circular glowing status LED + header title
        int ledColor = (o2Ratio < 0.2F || scrambled) ? 0xFFEF4444 : (infiniteTank ? 0xFFC084FC : (pressurized ? 0xFF10B981 : 0xFF00E5FF));
        fillRegularPolygon(graphics, lx + 10.0F, ly + 7.5F, 2.3F, 10, ledColor);
        graphics.drawString(font, pt ? "EVA-01 // SUPORTE VIDA" : "EVA-01 // LIFE SUPPORT", lx + 16, ly + 4, 0xFF94A3B8, false);

        String timeStr = infiniteTank ? "∞" : ((scrambled && (player.tickCount / 2) % 2 == 0) ? "??:??" : formatTime(totalO2, drainRate));
        graphics.drawString(font, "O2 " + timeStr, lx + 8, ly + 18, scrambled ? 0xFFF87171 : (infiniteTank ? 0xFFE879F9 : 0xFFE0F2FE), true);

        if (infiniteTank) {
            graphics.drawString(font, "✦", lx + 56, ly + 18, 0xFFE879F9, false);
        } else if (pressurized) {
            graphics.drawString(font, "▲", lx + 62, ly + 18, 0xFF10B981, false);
        } else if (isOnMoon) {
            if (highDrain) {
                graphics.drawString(font, "▼▼▼", lx + 58, ly + 18, 0xFFEF4444, false);
            } else {
                graphics.drawString(font, "▼", lx + 62, ly + 18, 0xFF38BDF8, false);
            }
        }

        // State pill badge
        String stateTag = scrambled ? (pt ? "INTERFER." : "INTERFERENCE")
                : (infiniteTank ? (pt ? "ETERNO" : "ETERNAL")
                : (pressurized ? (pt ? "PRESSURIZ." : "PRESSURIZED")
                : (isOnMoon ? (pt ? "VÁCUO" : "VACUUM") : "ATMOS OK")));
        int tagW = font.width(stateTag);
        int tagBg = scrambled ? 0x557F1D1D : (infiniteTank ? 0x55581C87 : (pressurized ? 0x55064E3B : 0x660F172A));
        int tagFg = scrambled ? 0xFFFCA5A5 : (infiniteTank ? 0xFFE879F9 : (pressurized ? 0xFF34D399 : 0xFF94A3B8));
        fillRoundedRect(graphics, lx + lw - tagW - 13, ly + 16.5F, tagW + 7, 10.5F, 3.5F, tagBg);
        graphics.drawString(font, stateTag, lx + lw - tagW - 9, ly + 18, tagFg, false);

        // 12-segment Rounded Oxygen Bar
        drawRoundedSegmentedBar(graphics, lx + 8, ly + 29, lw - 16, 8, 12, o2Ratio,
                scrambled ? 0xFFEF4444 : (infiniteTank ? 0xFFC084FC : 0xFF00E5FF), 0xFF091B29);

        // 12-segment Rounded Power Bar
        int pwrPct = (int) (pwrRatio * 100);
        graphics.drawString(font, "PWR " + pwrPct + "%", lx + 8, ly + 41, 0xFFFDE047, true);
        drawRoundedSegmentedBar(graphics, lx + 8, ly + 51, lw - 16, 8, 12, pwrRatio,
                0xFFFBBF24, 0xFF241A08);

        // Bottom status line + active modules
        String bottomStatus;
        int bottomColor;
        if (infiniteTank) {
            bottomStatus = pt ? "FILTRO ETERNO ATIVO" : "ETERNAL FILTER ACTIVE";
            bottomColor = 0xFFE879F9;
        } else if (o2Ratio < 0.20F) {
            boolean blink = (player.tickCount / 5) % 2 == 0;
            bottomStatus = pt ? "CRÍTICO - O2 BAIXO" : "CRITICAL - LOW O2";
            bottomColor = blink ? 0xFFEF4444 : 0xFFFCA5A5;
        } else if (pressurized) {
            bottomStatus = pt ? "RECARREGANDO" : "RECHARGING";
            bottomColor = 0xFF34D399;
        } else {
            bottomStatus = wearingSuit
                    ? (pt ? "SUPORTE: ATIVO" : "LIFE SUPPORT: ACTIVE")
                    : (pt ? "APENAS RESERVA" : "RESERVE ONLY");
            bottomColor = 0xFF38BDF8;
        }
        StringBuilder modTag = new StringBuilder();
        if (wearingSuit) {
            if (BasicEvaChestplateItem.hasModule(chest, ModItems.REBREATHER_MODULE.get())) modTag.append("[REB]");
            if (BasicEvaChestplateItem.hasModule(chest, ModItems.VISOR_LAMP_MODULE.get())) modTag.append("[LMP]");
            if (BasicEvaChestplateItem.hasModule(chest, ModItems.GRAV_DAMPER_MODULE.get())) modTag.append("[DMP]");
            if (BasicEvaChestplateItem.hasModule(chest, ModItems.SEISMIC_PING_MODULE.get())) modTag.append("[PNG]");
        }
        graphics.drawString(font, bottomStatus, lx + 8, ly + 64, bottomColor, false);
        if (modTag.length() > 0) {
            int mw = font.width(modTag.toString());
            graphics.drawString(font, modTag.toString(), lx + lw - mw - 8, ly + 64, 0xFF7DD3FC, false);
        }
    }

    private static void renderTelemetryPanel(GuiGraphics graphics, Font font, Player player, int scaledW,
                                             boolean isOnMoon, boolean pressurized,
                                             boolean scrambled, float corruptionLevel, int accentColor, boolean pt) {
        int rw = 168;
        int rh = 78;
        int rx = scaledW - rw - 14;
        int ry = 14;
        drawRoundedPanel(graphics, rx, ry, rw, rh, 8.0F, 14.0F, accentColor);

        fillRegularPolygon(graphics, rx + 10.0F, ry + 7.5F, 2.3F, 10,
                corruptionLevel > 0.5F ? 0xFFEF4444 : 0xFF38BDF8);
        graphics.drawString(font, pt ? "AMB // TELEMETRIA" : "ENV // TELEMETRY", rx + 16, ry + 4, 0xFF94A3B8, false);

        double gravRatio = player.getAttributeValue(Attributes.GRAVITY) / VANILLA_GRAVITY;
        String gravStr = String.format("GRAV: %.2fG", gravRatio);

        double dy = player.getY() - lastPlayerY;
        lastPlayerY = player.getY();
        String altArrow = dy > 0.03 ? " ▲" : (dy < -0.03 ? " ▼" : "");
        String altStr = "ALT: Y=" + player.getBlockY() + altArrow;

        String envStr = pressurized ? (pt ? "AMB: PRESSURIZADO" : "ENV: PRESSURIZED")
                : (isOnMoon ? (pt ? "AMB: VÁCUO" : "ENV: VACUUM") : (pt ? "AMB: ATMOSFERA" : "ENV: ATMOSPHERE"));
        int envColor = pressurized ? 0xFF34D399 : (isOnMoon ? 0xFFF59E0B : 0xFF38BDF8);

        float msv = 0.04F + corruptionLevel * 2.40F;
        String radStr = corruptionLevel > 0.15F
                ? String.format("CORR: %.0f%% / %.2f mSv", corruptionLevel * 100.0F, msv)
                : "RAD: NORMAL / 0.04 mSv";
        int radColor = corruptionLevel > 0.60F ? 0xFFEF4444
                : (corruptionLevel > 0.15F ? 0xFFF59E0B : 0xFF94A3B8);

        graphics.drawString(font, gravStr, rx + 8, ry + 18, 0xFFE0F2FE, true);
        graphics.drawString(font, altStr, rx + 8, ry + 29, 0xFFBAE6FD, true);
        graphics.drawString(font, envStr, rx + 8, ry + 40, envColor, true);
        graphics.drawString(font, radStr, rx + 8, ry + 51, radColor, false);

        // Recessed rounded micro-oscilloscope / radiation ruler
        int scaleX = rx + 8;
        int scaleY = ry + 62;
        int scaleW = rw - 16;
        fillRoundedRect(graphics, scaleX, scaleY, scaleW, 8.0F, 3.0F, 0xFF040A10);
        strokeRoundedRect(graphics, scaleX, scaleY, scaleW, 8.0F, 3.0F, 1.0F, 0xFF1E293B);
        for (int tx = scaleX + 5; tx < scaleX + scaleW - 3; tx += 4) {
            int tickH = ((tx - scaleX) % 12 == 0) ? 5 : 3;
            graphics.fill(tx, scaleY + 1, tx + 1, scaleY + 1 + tickH, 0xFF475569);
        }
        int markerPos = scaleX + 6 + (int) ((Math.sin(player.tickCount * 0.09) * 0.5 + 0.5) * (scaleW - 14));
        fillRoundedRect(graphics, markerPos, scaleY + 1.5F, 3.0F, 5.0F, 1.2F,
                corruptionLevel > 0.5F ? 0xFFEF4444 : 0xFF38BDF8);
    }

    /**
     * Rounded-capsule vertical Corruption Level Thermometer below the top-right telemetry panel.
     */
    private static void renderCorruptionDarkRedVision(GuiGraphics graphics, int w, int h, Player player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        int corruption = player.getData(ModAttachments.PLAYER_CORRUPTION);
        int limit = PlayerOxygenHandler.getArmorCorruptionLimit(player);
        if (corruption <= limit) {
            return;
        }
        float excess = Math.min(1.0F, (corruption - limit) / Math.max(100.0F, 1000.0F - limit));
        float pulse = 0.75F + 0.25F * Mth.sin(player.tickCount * 0.16F);
        int centerAlpha = Math.round((45 + 75 * excess) * pulse) << 24;
        int edgeAlpha = Math.round((110 + 95 * excess) * pulse) << 24;
        graphics.fill(0, 0, w, h, centerAlpha | 0x0045050A);
        graphics.fillGradient(0, 0, w, 34, edgeAlpha | 0x002B0205, 0x002B0205);
        graphics.fillGradient(0, h - 34, w, h, 0x002B0205, edgeAlpha | 0x002B0205);
    }

    private static void renderCorruptionThermometer(GuiGraphics graphics, Font font, int scaledW,
                                                    float targetLevel, float armorLimitRatio, int tickCount) {
        float blueLevel = (cachedNearestBlueDist >= 0.0F && cachedNearestBlueDist <= 16.0F)
                ? (1.0F - (cachedNearestBlueDist / 16.0F)) * 0.90F
                : 0.0F;
        boolean redMode = targetLevel > 0.05F && targetLevel >= blueLevel;
        float desiredBar = redMode ? targetLevel : Math.max(0.12F, blueLevel);

        smoothCorruptionBar += (desiredBar - smoothCorruptionBar) * 0.14F;
        float level = Mth.clamp(smoothCorruptionBar, 0.0F, 1.0F);
        boolean overLimit = redMode && targetLevel > armorLimitRatio;

        int bx = scaledW - 42;
        int by = 98;
        int bw = 28;
        int bh = 92;

        int topColor;
        int bottomColor;
        int borderColor;
        if (redMode) {
            topColor = overLimit
                    ? (((tickCount / 4) % 2 == 0) ? 0xFFEF4444 : 0xFFDC2626)
                    : lerpHexColor(0xFFF97316, 0xFFEF4444, level);
            bottomColor = 0xFF991B1B;
            borderColor = overLimit
                    ? (((tickCount / 4) % 2 == 0) ? 0xFFEF4444 : 0xFF7F1D1D)
                    : 0xFFEF4444;
        } else {
            topColor = lerpHexColor(0xFF0EA5E9, 0xFF38BDF8, level);
            bottomColor = 0xFF0369A1;
            borderColor = 0xFF38BDF8;
        }

        drawRoundedPanel(graphics, bx, by, bw, bh, 9.0F, 12.0F, borderColor);
        graphics.drawCenteredString(font, redMode ? "COR" : "ENG", bx + bw / 2, by + 3,
                redMode ? 0xFFFCA5A5 : 0xFF7DD3FC);

        // Rounded glass thermometer tube
        int tubeX = bx + 9;
        int tubeY = by + 16;
        int tubeW = 9;
        int tubeH = 46;
        fillRoundedRect(graphics, tubeX, tubeY, tubeW, tubeH, 4.0F, 0xFF040910);
        strokeRoundedRect(graphics, tubeX - 0.5F, tubeY - 0.5F, tubeW + 1.0F, tubeH + 1.0F, 4.5F, 1.0F,
                redMode ? 0xFF7F1D1D : 0xFF1E3A5F);

        // Graduated degree scale ticks tinted in matching blue/red gradient
        for (int ty = 4; ty <= tubeH - 4; ty += 6) {
            float tickFrac = 1.0F - (ty / (float) tubeH);
            int tickLen = (ty % 12 == 4) ? 4 : 2;
            int tickColor = redMode
                    ? lerpHexColor(0xFF7F1D1D, 0xFFFCA5A5, tickFrac)
                    : lerpHexColor(0xFF0369A1, 0xFF7DD3FC, tickFrac);
            graphics.fill(tubeX + tubeW + 2, tubeY + ty, tubeX + tubeW + 2 + tickLen, tubeY + ty + 1, tickColor);
        }

        int fillH = Math.max(4, Math.round((tubeH - 2) * level));
        int fillTop = tubeY + tubeH - 1 - fillH;
        int fillBottom = tubeY + tubeH - 1;
        graphics.fillGradient(tubeX + 2, fillTop, tubeX + tubeW - 2, fillBottom, topColor, bottomColor);
        // Bright inner core highlight on the rising column
        graphics.fill(tubeX + 3, fillTop + 1, tubeX + 4, fillBottom - 1, 0x66FFFFFF);

        // Animated rising pulse wave inside the bar
        if (fillH > 6) {
            int waveOffset = (tickCount * 2) % Math.max(6, fillH);
            int waveY = tubeY + tubeH - 2 - waveOffset;
            if (waveY >= fillTop + 1 && waveY < tubeY + tubeH - 2) {
                graphics.fill(tubeX + 2, waveY, tubeX + tubeW - 2, waveY + 2, 0x77FFFFFF);
            }
        }

        // Armor tolerance threshold line (when in red/corruption mode)
        if (redMode) {
            int limitY = tubeY + tubeH - 1 - Math.round((tubeH - 2) * Mth.clamp(armorLimitRatio, 0.0F, 1.0F));
            graphics.fill(tubeX - 2, limitY, tubeX + tubeW + 2, limitY + 1, overLimit ? 0xFFFFFFFF : 0xCCFACC15);
        }

        // Specular glass highlight stripe
        graphics.fill(tubeX + 2, tubeY + 3, tubeX + 3, tubeY + tubeH - 2, 0x38FFFFFF);

        // Polygonal pointer triangle
        float[] triX = {tubeX - 5.5F, tubeX - 1.5F, tubeX - 5.5F};
        float[] triY = {fillTop - 2.5F, fillTop, fillTop + 2.5F};
        fillPolygon(graphics, triX, triY, topColor);

        // Smooth circular glowing bulb at bottom
        float bulbCx = tubeX + tubeW * 0.5F;
        float bulbCy = tubeY + tubeH + 4.5F;
        fillRegularPolygon(graphics, bulbCx, bulbCy, 6.8F, 16, 0xFF1E293B);
        fillRegularPolygon(graphics, bulbCx, bulbCy, 5.1F, 16, topColor);
        fillRegularPolygon(graphics, bulbCx - 1.5F, bulbCy - 1.5F, 1.6F, 8, 0x77FFFFFF);

        String pctStr = Math.round(level * 100.0F) + "%";
        graphics.drawCenteredString(font, pctStr, bx + bw / 2, by + bh - 11, topColor);
    }

    private static int lerpHexColor(int c0, int c1, float t) {
        float k = Mth.clamp(t, 0.0F, 1.0F);
        int a = Math.round(((c0 >>> 24) & 0xFF) + (((c1 >>> 24) & 0xFF) - ((c0 >>> 24) & 0xFF)) * k);
        int r = Math.round(((c0 >> 16) & 0xFF) + (((c1 >> 16) & 0xFF) - ((c0 >> 16) & 0xFF)) * k);
        int g = Math.round(((c0 >> 8) & 0xFF) + (((c1 >> 8) & 0xFF) - ((c0 >> 8) & 0xFF)) * k);
        int b = Math.round((c0 & 0xFF) + ((c1 & 0xFF) - (c0 & 0xFF)) * k);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int lerpCorruptionColor(float t, int tickCount, boolean overLimit) {
        if (overLimit) {
            return ((tickCount / 4) % 2 == 0) ? 0xFFEF4444 : 0xFF991B1B;
        }
        int c0, c1;
        float local;
        if (t < 0.35F) {
            c0 = 0x10B981;
            c1 = 0xF59E0B;
            local = t / 0.35F;
        } else if (t < 0.70F) {
            c0 = 0xF59E0B;
            c1 = 0xF97316;
            local = (t - 0.35F) / 0.35F;
        } else {
            c0 = 0xF97316;
            c1 = 0xEF4444;
            local = (t - 0.70F) / 0.30F;
        }
        int r = Math.round(((c0 >> 16) & 0xFF) + (((c1 >> 16) & 0xFF) - ((c0 >> 16) & 0xFF)) * local);
        int g = Math.round(((c0 >> 8) & 0xFF) + (((c1 >> 8) & 0xFF) - ((c0 >> 8) & 0xFF)) * local);
        int b = Math.round((c0 & 0xFF) + ((c1 & 0xFF) - (c0 & 0xFF)) * local);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static void renderCompass(GuiGraphics graphics, Font font, Player player, int scaledW, boolean scrambled, boolean pt) {
        int cx = scaledW / 2;
        int panelW = 176;
        int px = cx - panelW / 2;
        int py = 10;
        int ph = 34;

        Entity signalTarget = findNearestSignalEntity(player);
        boolean hasSignal = scrambled || signalTarget != null;
        boolean isTortoiseSignal = signalTarget instanceof AnorthositeTortoiseEntity;
        boolean isCorruptedSignal = !isTortoiseSignal && hasSignal;

        int borderCol = isCorruptedSignal ? 0x99EF4444 : (isTortoiseSignal ? 0x9922D3EE : 0x7738BDF8);
        int accentCol = isCorruptedSignal ? 0xFFEF4444 : (isTortoiseSignal ? 0xFF22D3EE : 0xFF00E5FF);

        // Angled polygonal side stabilizer wings
        float[] leftWingX = {px - 10.0F, px, px, px - 5.0F};
        float[] leftWingY = {py + 10.0F, py + 6.0F, py + ph - 6.0F, py + ph - 10.0F};
        fillPolygon(graphics, leftWingX, leftWingY, 0x5506111B);
        strokePolygon(graphics, leftWingX, leftWingY, 1.0F, borderCol);

        float[] rightWingX = {px + panelW, px + panelW + 10.0F, px + panelW + 5.0F, px + panelW};
        float[] rightWingY = {py + 6.0F, py + 10.0F, py + ph - 10.0F, py + ph - 6.0F};
        fillPolygon(graphics, rightWingX, rightWingY, 0x5506111B);
        strokePolygon(graphics, rightWingX, rightWingY, 1.0F, borderCol);

        // Rounded compass housing
        fillRoundedRect(graphics, px, py, panelW, ph, 8.0F, 0x7806111B);
        strokeRoundedRect(graphics, px, py, panelW, ph, 8.0F, 1.0F, borderCol);

        // Degree ruler ticks
        for (int tx = px + 14; tx <= px + panelW - 14; tx += 10) {
            int tickH = ((tx - cx) % 30 == 0) ? 3 : 2;
            graphics.fill(tx, py + 17, tx + 1, py + 17 + tickH, 0x5564748B);
        }

        float wrappedYaw = Mth.wrapDegrees(player.getYRot()) + 180.0F;
        int degInt = Math.round(wrappedYaw) % 360;
        int idx = Math.round(wrappedYaw / 45.0F) & 7;
        String leftDir = COMPASS_LABELS[(idx + 7) & 7];
        String midDir = COMPASS_LABELS[idx];
        String rightDir = COMPASS_LABELS[(idx + 1) & 7];

        boolean aligned = false;
        int signalOffsetPx = 0;
        if (signalTarget != null) {
            double targetAngleDeg = Math.toDegrees(Math.atan2(
                    signalTarget.getZ() - player.getZ(),
                    signalTarget.getX() - player.getX()
            )) - 90.0;
            float delta = Mth.wrapDegrees((float) targetAngleDeg - player.getYRot());
            aligned = Math.abs(delta) <= 15.0F;
            signalOffsetPx = Mth.clamp(Math.round(delta * 0.72F), -58, 58);
        } else if (scrambled) {
            aligned = true;
        }

        // Top polygonal diamond beacon + heading degree readout
        fillRegularPolygon(graphics, cx, py + 5.5F, 3.3F, 4, (hasSignal && aligned) ? accentCol : 0xFF475569);
        if (hasSignal && aligned) {
            fillRegularPolygon(graphics, cx, py + 5.5F, 1.5F, 4, 0xFFFFFFFF);
        }
        graphics.drawString(font, String.format("%03d°", degInt), px + 8, py + 3, 0xFF64748B, false);
        String statusWord = hasSignal ? (isTortoiseSignal ? (pt ? "SÍLICA" : "SILICA") : (pt ? "CORR." : "CORR")) : (pt ? "OCIOSO" : "IDLE");
        graphics.drawString(font, statusWord,
                px + panelW - font.width(statusWord) - 8, py + 3, hasSignal ? accentCol : 0xFF64748B, false);

        String tape = leftDir + "   ·   " + midDir + "   ·   " + rightDir;
        graphics.drawCenteredString(font, tape, cx, py + 11, 0xFFE2E8F0);

        if (hasSignal) {
            float markerX = cx + signalOffsetPx;
            float[] chevX = {markerX, markerX + 3.5F, markerX - 3.5F};
            float[] chevY = {py + 21.0F, py + 25.0F, py + 25.0F};
            int sigCol = isCorruptedSignal ? (aligned ? 0xFFEF4444 : 0xFFF87171) : (aligned ? 0xFF22D3EE : 0xFF34D399);
            fillPolygon(graphics, chevX, chevY, sigCol);

            String marker = pt ? "[▲ SINAL DETECTADO]" : "[▲ SIGN. DETECTED]";
            graphics.drawCenteredString(font, marker, cx + signalOffsetPx, py + 25, sigCol);
        } else {
            graphics.drawCenteredString(font, pt ? "SEM SINAL NO ALCANCE" : "NO SIGNAL IN RANGE", cx, py + 24, 0xFF475569);
        }
    }

    private static void renderVitalsAboveHotbar(GuiGraphics graphics, Font font, Player player,
                                                int w, int h, float corruptionLevel) {
        int dockW = 192;
        int dockH = 26;
        int dockX = w / 2 - dockW / 2;
        int dockY = h - 56;
        fillRoundedRect(graphics, dockX, dockY, dockW, dockH, 5.0F, 0x99050D16);
        strokeRoundedRect(graphics, dockX, dockY, dockW, dockH, 5.0F, 1.0F, 0x6638BDF8);

        // 1. Health (Top-Left)
        int leftX = dockX + 5;
        int rightX = dockX + dockW / 2 + 3;
        int topRowY = dockY + 4;
        int halfBarW = 74;

        float hp = player.getHealth();
        float maxHp = Math.max(1.0F, player.getMaxHealth());
        float hpRatio = Mth.clamp(hp / maxHp, 0.0F, 1.0F);
        int hpTop, hpBot;
        if (player.hasEffect(MobEffects.POISON) || player.hasEffect(MobEffects.WITHER) || corruptionLevel > 0.75F) {
            hpTop = 0xFFC084FC;
            hpBot = 0xFF7E22CE;
        } else if (hpRatio < 0.25F) {
            boolean flash = (player.tickCount / 4) % 2 == 0;
            hpTop = flash ? 0xFFF87171 : 0xFFDC2626;
            hpBot = 0xFF7F1D1D;
        } else if (hpRatio <= 0.50F) {
            hpTop = 0xFFFBBF24;
            hpBot = 0xFFD97706;
        } else {
            hpTop = 0xFF38BDF8;
            hpBot = 0xFF0284C7;
        }
        drawTechHeartIcon(graphics, leftX, topRowY + 1, hpTop);
        drawTechBar(graphics, leftX + 10, topRowY, halfBarW, 8, hpRatio, hpTop, hpBot, 0xFF081826);
        String hpTxt = String.valueOf((int) Math.ceil(hp));
        graphics.drawString(font, hpTxt, leftX + 12, topRowY, 0xFFFFFFFF, true);

        // 2. Hunger (Top-Right)
        int food = player.getFoodData().getFoodLevel();
        float foodRatio = Mth.clamp(food / 20.0F, 0.0F, 1.0F);
        float satRatio = Mth.clamp(player.getFoodData().getSaturationLevel() / 20.0F, 0.0F, 1.0F);
        drawTechFoodIcon(graphics, rightX, topRowY + 1, 0xFFFBBF24);
        drawTechBar(graphics, rightX + 10, topRowY, halfBarW, 8, foodRatio, 0xFFFBBF24, 0xFFB45309, 0xFF211606);
        if (satRatio > 0.0F) {
            int satW = Math.max(2, Math.round(halfBarW * satRatio));
            graphics.fill(rightX + 10, topRowY + 7, rightX + 10 + satW, topRowY + 8, 0xFFFEF08A);
        }
        String foodTxt = String.valueOf(food);
        graphics.drawString(font, foodTxt, rightX + 10 + halfBarW - font.width(foodTxt) - 2, topRowY, 0xFFFFFFFF, true);

        // 3. Armor (Bottom Full-Width Tech Bar)
        int botRowY = dockY + 15;
        int armor = player.getArmorValue();
        float armorRatio = Mth.clamp(armor / 20.0F, 0.0F, 1.0F);
        int armorBarW = dockW - 22;
        drawTechShieldIcon(graphics, leftX, botRowY, armor > 0 ? 0xFF7DD3FC : 0xFF475569);
        drawTechBar(graphics, leftX + 10, botRowY, armorBarW, 7, armorRatio, 0xFF7DD3FC, 0xFF0369A1, 0xFF0A1420);
        String armorTxt = armor + "/20";
        graphics.drawString(font, armorTxt, leftX + 10 + armorBarW - font.width(armorTxt) - 2, botRowY - 1,
                armor > 0 ? 0xFFE0F2FE : 0xFF64748B, true);
    }

    private static void drawTechBar(GuiGraphics g, int x, int y, int w, int h, float ratio,
                                    int topColor, int botColor, int bgColor) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF1E293B);
        g.fill(x, y, x + w, y + h, bgColor);
        int fillW = Math.round(w * Mth.clamp(ratio, 0.0F, 1.0F));
        if (fillW > 0) {
            g.fillGradient(x, y, x + fillW, y + h, topColor, botColor);
            g.fill(x, y, x + fillW, y + 1, 0x55FFFFFF);
        }
        // Subtle tech tick dividers
        for (int tx = x + 16; tx < x + w - 4; tx += 16) {
            g.fill(tx, y, tx + 1, y + h, 0x33040810);
        }
    }

    private static void drawTechHeartIcon(GuiGraphics g, int x, int y, int color) {
        g.fill(x + 1, y, x + 3, y + 1, color);
        g.fill(x + 4, y, x + 6, y + 1, color);
        g.fill(x, y + 1, x + 7, y + 3, color);
        g.fill(x + 1, y + 3, x + 6, y + 4, color);
        g.fill(x + 2, y + 4, x + 5, y + 5, color);
        g.fill(x + 3, y + 5, x + 4, y + 6, color);
        g.fill(x + 1, y + 1, x + 2, y + 2, 0xAAFFFFFF);
    }

    private static void drawTechFoodIcon(GuiGraphics g, int x, int y, int color) {
        g.fill(x + 2, y, x + 6, y + 1, color);
        g.fill(x + 1, y + 1, x + 7, y + 3, color);
        g.fill(x + 2, y + 3, x + 5, y + 4, color);
        g.fill(x + 1, y + 4, x + 3, y + 5, 0xFFE2E8F0);
        g.fill(x, y + 5, x + 2, y + 6, 0xFFE2E8F0);
        g.fill(x + 2, y + 1, x + 4, y + 2, 0xAAFFFFFF);
    }

    private static void drawTechShieldIcon(GuiGraphics g, int x, int y, int color) {
        g.fill(x + 1, y, x + 6, y + 1, color);
        g.fill(x, y + 1, x + 7, y + 4, color);
        g.fill(x + 1, y + 4, x + 6, y + 5, color);
        g.fill(x + 2, y + 5, x + 5, y + 6, color);
        g.fill(x + 3, y + 6, x + 4, y + 7, color);
        g.fill(x + 1, y + 1, x + 2, y + 3, 0x88FFFFFF);
    }

    private static void renderSystemDiagnostics(GuiGraphics graphics, Font font, Player player,
                                                int w, int h, boolean scrambled, boolean pt) {
        int integrity = computeSuitIntegrity(player);
        String sysLine = (pt ? "INTEGRIDADE DO TRAJE " : "SUIT INTEGRITY ") + integrity + "%";
        String commLine = scrambled
                ? (pt ? "COMM: SINAL RECEBIDO" : "COMM: INCOMING SIGNAL")
                : (pt ? "COMM: EM ESPERA" : "COMM: STANDBY");

        int sysColor = integrity < 30 ? 0xFFEF4444 : 0xFF94A3B8;
        int commColor = scrambled ? 0xFF00E5FF : 0xFF64748B;

        int boxW = Math.max(font.width(sysLine), font.width(commLine)) + 16;
        int bx = w - boxW - 14;
        int by = h - 42;
        // Polygonal accent tab on right edge
        float[] rTabX = {bx + boxW, bx + boxW + 4.0F, bx + boxW + 4.0F, bx + boxW};
        float[] rTabY = {by + 4.0F, by + 7.0F, by + 15.0F, by + 18.0F};
        fillPolygon(graphics, rTabX, rTabY, scrambled ? 0x88EF4444 : 0x8838BDF8);

        fillRoundedRect(graphics, bx, by, boxW, 22.0F, 5.5F, 0x7006111B);
        strokeRoundedRect(graphics, bx, by, boxW, 22.0F, 5.5F, 1.0F, scrambled ? 0x66EF4444 : 0x5538BDF8);
        graphics.drawString(font, sysLine, bx + 8, by + 3, sysColor, false);
        graphics.drawString(font, commLine, bx + 8, by + 12, commColor, false);

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean wearingSuit = !chest.isEmpty() && chest.getItem() instanceof BasicEvaChestplateItem;
        String hint = wearingSuit
                ? (pt ? "[C] MOCHILA EVA | [[ / ]] HUD | [K] IDIOMA" : "[C] EVA BACKPACK | [[ / ]] HUD | [K] LANG")
                : (pt ? "[[ / ]] HUD | [K] IDIOMA" : "[[ / ]] HUD | [K] LANG");
        int hw = font.width(hint) + 16;
        int hx = 14;
        int hy = h - 34;
        float[] lTabX = {hx - 4.0F, hx, hx, hx - 4.0F};
        float[] lTabY = {hy + 3.0F, hy + 1.0F, hy + 13.0F, hy + 11.0F};
        fillPolygon(graphics, lTabX, lTabY, 0x8838BDF8);

        fillRoundedRect(graphics, hx, hy, hw, 14.0F, 4.5F, 0x7006111B);
        strokeRoundedRect(graphics, hx, hy, hw, 14.0F, 4.5F, 1.0F, 0x5538BDF8);
        graphics.drawString(font, hint, hx + 8, hy + 3, 0xFF7DD3FC, false);
    }

    private static void drawRoundedPanel(GuiGraphics graphics, float x, float y, float w, float h,
                                         float r, float headerH, int accentColor) {
        // Outer soft glow
        strokeRoundedRect(graphics, x - 1.0F, y - 1.0F, w + 2.0F, h + 2.0F, r + 1.0F, 2.0F, (accentColor & 0x00FFFFFF) | 0x22000000);
        // Translucent dark glass body
        fillRoundedRect(graphics, x, y, w, h, r, 0x8206111B);
        // Darker top header strip
        fillTopRoundedRect(graphics, x, y, w, headerH, r, 0x9C0A1B2C);
        graphics.fill((int) (x + 2), (int) (y + headerH), (int) (x + w - 2), (int) (y + headerH + 1), 0x4438BDF8);
        // Crisp perimeter
        strokeRoundedRect(graphics, x, y, w, h, r, 1.1F, 0x6638BDF8);

        // Polygonal side accent fins
        float midY = y + h * 0.52F;
        float[] leftFinX = {x - 3.5F, x, x, x - 3.5F};
        float[] leftFinY = {midY - 8.0F, midY - 11.0F, midY + 11.0F, midY + 8.0F};
        fillPolygon(graphics, leftFinX, leftFinY, (accentColor & 0x00FFFFFF) | 0x88000000);

        float[] rightFinX = {x + w, x + w + 3.5F, x + w + 3.5F, x + w};
        float[] rightFinY = {midY - 11.0F, midY - 8.0F, midY + 8.0F, midY + 11.0F};
        fillPolygon(graphics, rightFinX, rightFinY, (accentColor & 0x00FFFFFF) | 0x88000000);

        // Glowing rounded corner arcs
        drawRoundedCornerBracket(graphics, x, y, r, 12.0F, true, true, 1.6F, accentColor);
        drawRoundedCornerBracket(graphics, x + w, y, r, 12.0F, false, true, 1.6F, accentColor);
        drawRoundedCornerBracket(graphics, x, y + h, r, 12.0F, true, false, 1.6F, accentColor);
        drawRoundedCornerBracket(graphics, x + w, y + h, r, 12.0F, false, false, 1.6F, accentColor);
    }

    private static void drawRoundedSegmentedBar(GuiGraphics graphics, int x, int y, int w, int h,
                                                int segments, float ratio, int fillColor, int emptyColor) {
        fillRoundedRect(graphics, x - 1.0F, y - 1.0F, w + 2.0F, h + 2.0F, 3.0F, 0xFF040A10);
        strokeRoundedRect(graphics, x - 1.0F, y - 1.0F, w + 2.0F, h + 2.0F, 3.0F, 1.0F, 0xFF1E293B);

        int gap = 1;
        float segW = Math.max(3.0F, (w - (segments - 1) * gap) / (float) segments);
        float segR = Math.min(2.0F, Math.min(segW * 0.35F, h * 0.35F));
        int filled = Math.round(segments * Mth.clamp(ratio, 0.0F, 1.0F));
        for (int i = 0; i < segments; i++) {
            float sx = x + i * (segW + gap);
            if (i < filled) {
                fillRoundedRect(graphics, sx, y, segW, h, segR, fillColor);
                fillRoundedRect(graphics, sx + 0.5F, y + 0.5F, segW - 1.0F, 1.4F, 0.6F, 0x55FFFFFF);
            } else {
                fillRoundedRect(graphics, sx, y, segW, h, segR, emptyColor);
            }
        }
    }

    private static void drawRoundedCornerBracket(GuiGraphics graphics, float cx, float cy, float r, float arm,
                                                 boolean left, boolean top, float thickness, int color) {
        float sx = left ? 1.0F : -1.0F;
        float sy = top ? 1.0F : -1.0F;
        float arcCx = cx + sx * r;
        float arcCy = cy + sy * r;

        // Straight arms leading into the rounded corner
        drawThickSegment(graphics, cx + sx * r, cy, cx + sx * arm, cy, thickness, color);
        drawThickSegment(graphics, cx, cy + sy * r, cx, cy + sy * arm, thickness, color);

        // Quarter-circle arc
        float startAng;
        if (left && top) startAng = (float) Math.PI;
        else if (!left && top) startAng = (float) (1.5 * Math.PI);
        else if (!left) startAng = 0.0F;
        else startAng = (float) (0.5 * Math.PI);

        float prevX = arcCx + (float) Math.cos(startAng) * r;
        float prevY = arcCy + (float) Math.sin(startAng) * r;
        for (int i = 1; i <= CORNER_STEPS; i++) {
            float ang = startAng + (float) (Math.PI * 0.5 * i / CORNER_STEPS);
            float nx = arcCx + (float) Math.cos(ang) * r;
            float ny = arcCy + (float) Math.sin(ang) * r;
            drawThickSegment(graphics, prevX, prevY, nx, ny, thickness, color);
            prevX = nx;
            prevY = ny;
        }
    }

    private static void fillRoundedRect(GuiGraphics graphics, float x, float y, float w, float h, float r, int color) {
        float cr = Math.min(r, Math.min(w * 0.5F, h * 0.5F));
        float[][] pts = buildRoundedRectPoints(x, y, w, h, cr);
        fillPolygon(graphics, pts[0], pts[1], color);
    }

    private static void fillTopRoundedRect(GuiGraphics graphics, float x, float y, float w, float h, float r, int color) {
        float cr = Math.min(r, Math.min(w * 0.5F, h));
        int count = (CORNER_STEPS + 1) * 2 + 2;
        float[] xs = new float[count];
        float[] ys = new float[count];
        int idx = 0;
        for (int i = 0; i <= CORNER_STEPS; i++) {
            double a = Math.PI + (Math.PI * 0.5 * i / CORNER_STEPS);
            xs[idx] = x + cr + (float) Math.cos(a) * cr;
            ys[idx] = y + cr + (float) Math.sin(a) * cr;
            idx++;
        }
        for (int i = 0; i <= CORNER_STEPS; i++) {
            double a = 1.5 * Math.PI + (Math.PI * 0.5 * i / CORNER_STEPS);
            xs[idx] = x + w - cr + (float) Math.cos(a) * cr;
            ys[idx] = y + cr + (float) Math.sin(a) * cr;
            idx++;
        }
        xs[idx] = x + w;
        ys[idx] = y + h;
        idx++;
        xs[idx] = x;
        ys[idx] = y + h;
        fillPolygon(graphics, xs, ys, color);
    }

    private static void strokeRoundedRect(GuiGraphics graphics, float x, float y, float w, float h, float r,
                                          float thickness, int color) {
        float cr = Math.min(r, Math.min(w * 0.5F, h * 0.5F));
        float[][] pts = buildRoundedRectPoints(x, y, w, h, cr);
        strokePolygon(graphics, pts[0], pts[1], thickness, color);
    }

    private static float[][] buildRoundedRectPoints(float x, float y, float w, float h, float r) {
        int count = (CORNER_STEPS + 1) * 4;
        float[] xs = new float[count];
        float[] ys = new float[count];
        int idx = 0;
        // Top-left, Top-right, Bottom-right, Bottom-left
        float[] cxs = {x + r, x + w - r, x + w - r, x + r};
        float[] cys = {y + r, y + r, y + h - r, y + h - r};
        double[] starts = {Math.PI, 1.5 * Math.PI, 0.0, 0.5 * Math.PI};
        for (int c = 0; c < 4; c++) {
            for (int i = 0; i <= CORNER_STEPS; i++) {
                double a = starts[c] + (Math.PI * 0.5 * i / CORNER_STEPS);
                xs[idx] = cxs[c] + (float) Math.cos(a) * r;
                ys[idx] = cys[c] + (float) Math.sin(a) * r;
                idx++;
            }
        }
        return new float[][]{xs, ys};
    }

    private static void fillRegularPolygon(GuiGraphics graphics, float cx, float cy, float radius, int sides, int color) {
        float[] xs = new float[sides];
        float[] ys = new float[sides];
        for (int i = 0; i < sides; i++) {
            double angle = (2.0 * Math.PI * i) / sides - Math.PI / 2.0;
            xs[i] = cx + (float) (Math.cos(angle) * radius);
            ys[i] = cy + (float) (Math.sin(angle) * radius);
        }
        fillPolygon(graphics, xs, ys, color);
    }

    private static void fillPolygon(GuiGraphics graphics, float[] xs, float[] ys, int color) {
        if (xs.length < 3 || xs.length != ys.length) {
            return;
        }
        int a = (color >>> 24) & 0xFF;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < xs.length; i++) {
            buffer.addVertex(matrix, xs[i], ys[i], 0.0F).setColor(r, g, b, a);
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.enableCull();
    }

    private static void strokePolygon(GuiGraphics graphics, float[] xs, float[] ys, float thickness, int color) {
        if (xs.length < 2 || xs.length != ys.length) {
            return;
        }
        for (int i = 0; i < xs.length; i++) {
            int next = (i + 1) % xs.length;
            drawThickSegment(graphics, xs[i], ys[i], xs[next], ys[next], thickness, color);
        }
    }

    private static void drawThickSegment(GuiGraphics graphics, float x1, float y1, float x2, float y2,
                                         float thickness, int color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = Mth.sqrt(dx * dx + dy * dy);
        if (len < 0.001F) {
            return;
        }
        float halfT = thickness * 0.5F;
        float nx = (-dy / len) * halfT;
        float ny = (dx / len) * halfT;

        int a = (color >>> 24) & 0xFF;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        buffer.addVertex(matrix, x1 + nx, y1 + ny, 0.0F).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2 + nx, y2 + ny, 0.0F).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2 - nx, y2 - ny, 0.0F).setColor(r, g, b, a);

        buffer.addVertex(matrix, x1 + nx, y1 + ny, 0.0F).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2 - nx, y2 - ny, 0.0F).setColor(r, g, b, a);
        buffer.addVertex(matrix, x1 - nx, y1 - ny, 0.0F).setColor(r, g, b, a);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.enableCull();
    }

    @Nullable
    private static Entity findNearestSignalEntity(Player player) {
        AABB box = player.getBoundingBox().inflate(48.0);
        Entity closest = null;
        double closestDist = Double.MAX_VALUE;
        for (AnorthositeTortoiseEntity tortoise : player.level().getEntitiesOfClass(AnorthositeTortoiseEntity.class, box)) {
            double d = tortoise.distanceToSqr(player);
            if (d < closestDist) {
                closestDist = d;
                closest = tortoise;
            }
        }
        for (ResonanceCystEntity cyst : player.level().getEntitiesOfClass(ResonanceCystEntity.class, box)) {
            double d = cyst.distanceToSqr(player);
            if (d < closestDist) {
                closestDist = d;
                closest = cyst;
            }
        }
        for (CorruptedDrillDroneEntity drone : player.level().getEntitiesOfClass(CorruptedDrillDroneEntity.class, box)) {
            double d = drone.distanceToSqr(player);
            if (d < closestDist) {
                closestDist = d;
                closest = drone;
            }
        }
        for (LunarCrawlerEntity crawler : player.level().getEntitiesOfClass(LunarCrawlerEntity.class, box)) {
            double d = crawler.distanceToSqr(player);
            if (d < closestDist) {
                closestDist = d;
                closest = crawler;
            }
        }
        return closest;
    }

    private static float scanNearestCorruption(Player player) {
        Vec3 pos = player.position();
        double minDistSq = Double.MAX_VALUE;

        AABB box = player.getBoundingBox().inflate(16.0);
        for (ResonanceCystEntity cyst : player.level().getEntitiesOfClass(ResonanceCystEntity.class, box)) {
            minDistSq = Math.min(minDistSq, cyst.distanceToSqr(pos));
        }

        BlockPos center = player.blockPosition();
        for (int dx = -12; dx <= 12; dx += 2) {
            for (int dy = -6; dy <= 6; dy += 2) {
                for (int dz = -12; dz <= 12; dz += 2) {
                    BlockPos p = center.offset(dx, dy, dz);
                    BlockState state = player.level().getBlockState(p);
                    if (state.is(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get())
                            || state.is(ModBlocks.CORRUPTED_REGOLITH.get())
                            || state.is(ModBlocks.CRIMSON_BIOMASS_BLOCK.get())
                            || state.is(ModBlocks.CORRUPTED_LUNAR_BASALT.get())
                            || state.is(ModBlocks.CORRUPTED_LUNAR_ICE.get())
                            || state.is(ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get())
                            || state.is(ModBlocks.CRIMSON_SPORE_POD.get())
                            || state.is(ModBlocks.SPORE_GEYSER.get())) {
                        minDistSq = Math.min(minDistSq, p.distToCenterSqr(pos));
                    }
                }
            }
        }
        return minDistSq < Double.MAX_VALUE ? (float) Math.sqrt(minDistSq) : -1.0F;
    }

    private static float scanNearestBlueEnergy(Player player) {
        Vec3 pos = player.position();
        double minDistSq = Double.MAX_VALUE;
        BlockPos center = player.blockPosition();
        for (int dx = -12; dx <= 12; dx += 2) {
            for (int dy = -6; dy <= 6; dy += 2) {
                for (int dz = -12; dz <= 12; dz += 2) {
                    BlockPos p = center.offset(dx, dy, dz);
                    BlockState state = player.level().getBlockState(p);
                    if (state.is(ModBlocks.LUNAR_PANEL.get())
                            || state.is(ModBlocks.OXYGEN_SEALER.get())
                            || state.is(ModBlocks.ELECTROLYZER.get())
                            || state.is(ModBlocks.HYDROGEN_GENERATOR.get())
                            || state.is(ModBlocks.GEOTHERMAL_SIPHON.get())
                            || state.is(ModBlocks.FABRICATION_BENCH.get())
                            || state.is(ModBlocks.OXYGEN_FERN.get())
                            || state.is(ModBlocks.SPORE_LANTERN_MUSHROOM.get())
                            || state.is(ModBlocks.THERMAL_BERRY_BUSH.get())
                            || state.is(ModBlocks.GLOWING_SELENITE_VINES.get())
                            || state.is(ModBlocks.ICICLE.get())
                            || state.is(ModBlocks.LUNAR_ICE.get())) {
                        minDistSq = Math.min(minDistSq, p.distToCenterSqr(pos));
                    }
                }
            }
        }
        return minDistSq < Double.MAX_VALUE ? (float) Math.sqrt(minDistSq) : -1.0F;
    }

    private static int computeSuitIntegrity(Player player) {
        int totalMax = 0;
        int totalDamage = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.isDamageableItem()) {
                totalMax += stack.getMaxDamage();
                totalDamage += stack.getDamageValue();
            }
        }
        if (totalMax <= 0) {
            return 100;
        }
        return Math.max(0, Math.round(100.0F * (totalMax - totalDamage) / (float) totalMax));
    }

    private static String formatTime(int ticks, int rate) {
        int effectiveRate = Math.max(1, rate);
        int totalSeconds = Math.max(0, (ticks / effectiveRate) / 20);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
