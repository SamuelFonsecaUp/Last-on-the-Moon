package com.samtche.lastonthemoon.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.gui.ModListScreen;

/**
 * Custom space-survival title screen for Last on the Moon.
 * Replaces the vanilla TitleScreen with cover-scaled space art, crimson logo, and LunarButtons.
 */
public class LastTitleScreen extends Screen {
    private static final ResourceLocation TITLE_BG =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/gui/title/title_bg.png");
    private static final ResourceLocation TITLE_LOGO =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/gui/title/lastonthemoon_logo.png");

    private static final int BG_W = 1920;
    private static final int BG_H = 1080;
    private static final int LOGO_TEX_W = 640;
    private static final int LOGO_TEX_H = 360;

    private int logoX = 28;
    private int logoY = 18;
    private int logoW = 210;
    private int logoH = 118;

    public LastTitleScreen() {
        super(Component.literal("Last on the Moon"));
    }

    @Override
    protected void init() {
        super.init();

        this.logoX = 28;
        this.logoY = Math.max(12, Math.min(24, height / 18));
        this.logoW = Math.max(160, Math.min(230, (int) (width * 0.28F)));
        this.logoH = Math.round(logoW * ((float) LOGO_TEX_H / LOGO_TEX_W));

        int btnX = 28;
        int btnW = 200;
        int btnH = 26;
        int stepY = 30;
        int startY = Math.max(logoY + logoH + 8, height - 156);
        if (startY + stepY * 4 > height - 24) {
            startY = Math.max(70, height - 24 - stepY * 4);
        }

        addRenderableWidget(new LunarButton(btnX, startY, btnW, btnH,
                Component.literal("JOGAR SOLO"),
                btn -> minecraft.setScreen(new SelectWorldScreen(this))));

        addRenderableWidget(new LunarButton(btnX, startY + stepY, btnW, btnH,
                Component.literal("MULTIJOGADOR"),
                btn -> minecraft.setScreen(new JoinMultiplayerScreen(this))));

        addRenderableWidget(new LunarButton(btnX, startY + stepY * 2, 138, btnH,
                Component.literal("OPÇÕES"),
                btn -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));

        addRenderableWidget(new LunarButton(btnX + 142, startY + stepY * 2, 58, btnH,
                Component.literal("MODS"),
                btn -> minecraft.setScreen(new ModListScreen(this))));

        addRenderableWidget(new LunarButton(btnX, startY + stepY * 3, btnW, btnH,
                Component.literal("SAIR DO JOGO"),
                btn -> minecraft.stop()));
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Aspect-ratio-preserving cover mode (16:9)
        float scale = Math.max((float) width / BG_W, (float) height / BG_H);
        int drawW = Math.round(BG_W * scale);
        int drawH = Math.round(BG_H * scale);
        int drawX = (width - drawW) / 2;
        int drawY = (height - drawH) / 2;

        guiGraphics.blit(TITLE_BG, drawX, drawY, drawW, drawH, 0.0F, 0.0F, BG_W, BG_H, BG_W, BG_H);
        // Subtle left-side dark vignette for crisp button & logo contrast
        guiGraphics.fillGradient(0, 0, Math.min(width, 280), height, 0x66040810, 0x44040810);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        // Modpack Crimson Logo
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(TITLE_LOGO, logoX, logoY, logoW, logoH, 0.0F, 0.0F, LOGO_TEX_W, LOGO_TEX_H, LOGO_TEX_W, LOGO_TEX_H);
        RenderSystem.disableBlend();

        // Footer Telemetry
        guiGraphics.drawString(font, "LAST ON THE MOON // NEOFORGE 1.21.1", 12, height - 16, 0xFF94A3B8, true);

        String locLine = "LOC: SOUTH POLE CRATER // S.V. BRASÍLIS CRASH SITE";
        String suitLine = "SUIT O2: CRITICAL // BIOME: CRIMSON CORRUPTION";
        guiGraphics.drawString(font, locLine, width - font.width(locLine) - 12, height - 26, 0xFF94A3B8, true);
        guiGraphics.drawString(font, suitLine, width - font.width(suitLine) - 12, height - 15, 0xFFEF4444, true);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
