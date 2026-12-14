package com.samtche.lastonthemoon.client;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.item.PlasmaPistolItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Renders the custom sci-fi holographic reticle HUD when holding the Plasma Pistol.
 * - Hip-fire: open 4-tick cyan tactical reticle.
 * - ADS: closed precision holographic sight with center dot & mini FE energy bar.
 * - Low energy (<20%) or cooldown: shifts color from cyan to amber.
 * - Hitmarker: crisp white/cyan X flash on entity hit.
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
        if (!(stack.getItem() instanceof PlasmaPistolItem pistol)) {
            return;
        }

        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        float ads = ClientEvents.getPlasmaAdsProgress(partialTick);
        float recoil = ClientEvents.getPlasmaRecoilProgress(partialTick);

        float energyRatio = pistol.getEnergy(stack) / (float) pistol.getMaxEnergy();
        boolean onCooldown = mc.player.getCooldowns().isOnCooldown(pistol);
        int color = (energyRatio < 0.20F || onCooldown) ? 0xFFF5A623 : 0xFF2BE0FF;
        int dimColor = (color & 0x00FFFFFF) | 0x66000000;

        if (ads < 0.5F) {
            // Hip-fire: open 4-tick reticle
            int gap = Math.round(6 + recoil * 5);
            int len = 5;
            g.fill(cx - gap - len, cy, cx - gap, cy + 1, color);
            g.fill(cx + gap + 1, cy, cx + gap + 1 + len, cy + 1, color);
            g.fill(cx, cy - gap - len, cx + 1, cy - gap, color);
            g.fill(cx, cy + gap + 1, cx + 1, cy + gap + 1 + len, color);
        } else {
            // ADS: Red Dot reflex sight with 1x tactical frame, glowing red dot & mini FE bar
            int redDotGlow = onCooldown ? 0x99F5A623 : 0xAAFF2A2A;
            int redDotCore = onCooldown ? 0xFFFFD166 : 0xFFFF6B6B;

            // Glowing red dot in center (3x3 soft halo + 1x1 bright core)
            g.fill(cx - 1, cy - 1, cx + 2, cy + 2, redDotGlow);
            g.fill(cx, cy, cx + 1, cy + 1, redDotCore);

            // Subtle holographic circular/octagonal lens ring (radius ~11px)
            int r = 11;
            g.fill(cx - 6, cy - r, cx + 7, cy - r + 1, dimColor);
            g.fill(cx - 6, cy + r, cx + 7, cy + r + 1, dimColor);
            g.fill(cx - r, cy - 6, cx - r + 1, cy + 7, dimColor);
            g.fill(cx + r, cy - 6, cx + r + 1, cy + 7, dimColor);
            // Corner notches
            g.fill(cx - 9, cy - 9, cx - 6, cy - 8, dimColor);
            g.fill(cx + 7, cy - 9, cx + 10, cy - 8, dimColor);
            g.fill(cx - 9, cy + 8, cx - 6, cy + 9, dimColor);
            g.fill(cx + 7, cy + 8, cx + 10, cy + 9, dimColor);

            // Subtle side alignment ticks
            g.fill(cx - 15, cy, cx - 12, cy + 1, color);
            g.fill(cx + 13, cy, cx + 16, cy + 1, color);

            // Mini vertical FE energy bar on right side
            int barH = 11;
            int fillH = Math.round(barH * energyRatio);
            g.fill(cx + 18, cy - 5, cx + 20, cy + 6, 0x88081018);
            if (fillH > 0) {
                g.fill(cx + 18, cy + 6 - fillH, cx + 20, cy + 6, color);
            }
        }

        // Hitmarker X flash
        int hitTicks = ClientEvents.getPlasmaHitmarkerTicks();
        if (hitTicks > 0) {
            int hmColor = 0xFFFFFFFF;
            for (int i = 2; i <= 5; i++) {
                g.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, hmColor);
                g.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, hmColor);
                g.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, hmColor);
                g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, hmColor);
            }
        }
    }
}
