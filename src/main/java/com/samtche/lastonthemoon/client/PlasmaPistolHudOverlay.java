package com.samtche.lastonthemoon.client;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.item.PlasmaPistolItem;
import com.samtche.lastonthemoon.item.PlasmaRifleItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Renders the custom sci-fi holographic reticle HUD when holding the Plasma Pistol or Plasma Rifle.
 * - Plasma Pistol: open 4-tick hip-fire reticle; Red Dot 1x reflex sight in ADS.
 * - Plasma Rifle: expanding 4-tick hip-fire reticle; precision holographic sight in ADS
 *   (cyan in Automatic mode, amber/gold in Piercing mode) with mini FE bar & hitmarker.
 */
public final class PlasmaPistolHudOverlay {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "plasma_pistol_hud");

    private PlasmaPistolHudOverlay() {
    }

    public static void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null) {
            return;
        }
        ItemStack stack = mc.player.getMainHandItem();
        boolean isPistol = stack.getItem() instanceof PlasmaPistolItem;
        boolean isRifle = stack.getItem() instanceof PlasmaRifleItem;
        if (!isPistol && !isRifle) {
            return;
        }

        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        float ads = ClientEvents.getPlasmaAdsProgress(partialTick);
        float recoil = ClientEvents.getPlasmaRecoilProgress(partialTick);

        if (isPistol) {
            PlasmaPistolItem pistol = (PlasmaPistolItem) stack.getItem();
            float energyRatio = pistol.getEnergy(stack) / (float) pistol.getMaxEnergy();
            boolean onCooldown = mc.player.getCooldowns().isOnCooldown(pistol);
            int color = (energyRatio < 0.20F || onCooldown) ? 0xFFF5A623 : 0xFF2BE0FF;
            int dimColor = (color & 0x00FFFFFF) | 0x66000000;
            renderPistolReticle(g, cx, cy, ads, recoil, energyRatio, onCooldown, color, dimColor);
        } else {
            PlasmaRifleItem rifle = (PlasmaRifleItem) stack.getItem();
            float energyRatio = rifle.getEnergy(stack) / (float) rifle.getMaxEnergy();
            boolean piercing = rifle.isPiercingMode(stack);
            int color = (piercing || energyRatio < 0.20F) ? 0xFFF5A623 : 0xFF2BE0FF;
            int dimColor = (color & 0x00FFFFFF) | 0x77000000;
            renderRifleReticle(g, mc, cx, cy, ads, recoil, energyRatio, piercing, color, dimColor);
        }

        // Hitmarker X flash
        if (ClientEvents.getPlasmaHitmarkerTicks() > 0) {
            int hmColor = 0xFFFFFFFF;
            for (int i = 2; i <= 5; i++) {
                g.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, hmColor);
                g.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, hmColor);
                g.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, hmColor);
                g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, hmColor);
            }
        }
    }

    private static void renderPistolReticle(GuiGraphics g, int cx, int cy, float ads, float recoil,
                                            float energyRatio, boolean onCooldown, int color, int dimColor) {
        if (ads < 0.5F) {
            int gap = Math.round(6 + recoil * 5);
            int len = 5;
            g.fill(cx - gap - len, cy, cx - gap, cy + 1, color);
            g.fill(cx + gap + 1, cy, cx + gap + 1 + len, cy + 1, color);
            g.fill(cx, cy - gap - len, cx + 1, cy - gap, color);
            g.fill(cx, cy + gap + 1, cx + 1, cy + gap + 1 + len, color);
        } else {
            int redDotGlow = onCooldown ? 0x99F5A623 : 0xAAFF2A2A;
            int redDotCore = onCooldown ? 0xFFFFD166 : 0xFFFF6B6B;

            g.fill(cx - 1, cy - 1, cx + 2, cy + 2, redDotGlow);
            g.fill(cx, cy, cx + 1, cy + 1, redDotCore);

            int r = 11;
            g.fill(cx - 6, cy - r, cx + 7, cy - r + 1, dimColor);
            g.fill(cx - 6, cy + r, cx + 7, cy + r + 1, dimColor);
            g.fill(cx - r, cy - 6, cx - r + 1, cy + 7, dimColor);
            g.fill(cx + r, cy - 6, cx + r + 1, cy + 7, dimColor);
            g.fill(cx - 9, cy - 9, cx - 6, cy - 8, dimColor);
            g.fill(cx + 7, cy - 9, cx + 10, cy - 8, dimColor);
            g.fill(cx - 9, cy + 8, cx - 6, cy + 9, dimColor);
            g.fill(cx + 7, cy + 8, cx + 10, cy + 9, dimColor);

            g.fill(cx - 15, cy, cx - 12, cy + 1, color);
            g.fill(cx + 13, cy, cx + 16, cy + 1, color);

            int barH = 11;
            int fillH = Math.round(barH * energyRatio);
            g.fill(cx + 18, cy - 5, cx + 20, cy + 6, 0x88081018);
            if (fillH > 0) {
                g.fill(cx + 18, cy + 6 - fillH, cx + 20, cy + 6, color);
            }
        }
    }

    private static void renderRifleReticle(GuiGraphics g, Minecraft mc, int cx, int cy, float ads, float recoil,
                                           float energyRatio, boolean piercing, int color, int dimColor) {
        if (ads < 0.5F) {
            // Hip-fire: 4 cyan/amber ticks that expand dynamically during continuous fire
            int gap = Math.round(7 + recoil * 6);
            int len = 6;
            g.fill(cx - gap - len, cy, cx - gap, cy + 1, color);
            g.fill(cx + gap + 1, cy, cx + gap + 1 + len, cy + 1, color);
            g.fill(cx, cy - gap - len, cx + 1, cy - gap, color);
            g.fill(cx, cy + gap + 1, cx + 1, cy + gap + 1 + len, color);
        } else {
            // ADS: precision holographic rifle optic (cyan in Auto, amber/gold in Piercing)
            int spread = Math.round(Mth.lerp(ads, 6.0F, 3.0F) + recoil * 2.0F);
            int len = 6;

            // Bright center dot
            g.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
            // Precision cross brackets
            g.fill(cx - spread - len, cy, cx - spread, cy + 1, color);
            g.fill(cx + spread + 1, cy, cx + spread + 1 + len, cy + 1, color);
            g.fill(cx, cy - spread - len, cx + 1, cy - spread, color);
            g.fill(cx, cy + spread + 1, cx + 1, cy + spread + 1 + len, color);

            // Outer holographic frame brackets
            g.fill(cx - 17, cy - 9, cx - 16, cy + 10, dimColor);
            g.fill(cx + 17, cy - 9, cx + 18, cy + 10, dimColor);
            g.fill(cx - 17, cy - 9, cx - 12, cy - 8, dimColor);
            g.fill(cx - 17, cy + 9, cx - 12, cy + 10, dimColor);
            g.fill(cx + 13, cy - 9, cx + 18, cy - 8, dimColor);
            g.fill(cx + 13, cy + 9, cx + 18, cy + 10, dimColor);

            // Mini FE energy bar on right
            int barH = 17;
            int fillH = Math.round(barH * energyRatio);
            g.fill(cx + 21, cy - 8, cx + 23, cy + 9, 0x88081018);
            if (fillH > 0) {
                g.fill(cx + 21, cy + 9 - fillH, cx + 23, cy + 9, color);
            }

            // Compact mode label below reticle
            String badge = piercing ? "PERF" : "AUTO";
            g.drawString(mc.font, badge, cx - mc.font.width(badge) / 2, cy + 14, color, true);
        }
    }
}
