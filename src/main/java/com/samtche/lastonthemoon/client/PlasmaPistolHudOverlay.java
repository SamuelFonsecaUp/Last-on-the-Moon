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
            // ADS: precision holographic reticle + center dot + mini FE energy indicator
            int spread = Math.round(Mth.lerp(ads, 6.0F, 3.0F) + recoil * 2.5F);
            int len = 4;

            // Center dot
            g.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
            // Precision brackets
            g.fill(cx - spread - len, cy, cx - spread, cy + 1, color);
            g.fill(cx + spread + 1, cy, cx + spread + 1 + len, cy + 1, color);
            g.fill(cx, cy - spread - len, cx + 1, cy - spread, color);
            g.fill(cx, cy + spread + 1, cx + 1, cy + spread + 1 + len, color);

            // Outer tactical side arcs
            g.fill(cx - 14, cy - 5, cx - 13, cy + 6, dimColor);
            g.fill(cx + 14, cy - 5, cx + 15, cy + 6, dimColor);

            // Mini vertical FE energy bar on right arc
            int barH = 11;
            int fillH = Math.round(barH * energyRatio);
            g.fill(cx + 17, cy - 5, cx + 19, cy + 6, 0x88081018);
            if (fillH > 0) {
                g.fill(cx + 17, cy + 6 - fillH, cx + 19, cy + 6, color);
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
