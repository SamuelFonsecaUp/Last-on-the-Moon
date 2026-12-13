package com.samtche.lastonthemoon.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ShareToLanScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.gui.ModListScreen;

/**
 * Custom sci-fi pause screen matching LastTitleScreen aesthetics.
 */
public class LastPauseScreen extends Screen {
    private static final ResourceLocation TITLE_LOGO =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/gui/title/lastonthemoon_logo.png");
    private static final int LOGO_TEX_W = 640;
    private static final int LOGO_TEX_H = 360;

    private static final float BUTTON_TEXT_SCALE = 0.84F;

    private int logoX;
    private int logoY;
    private int logoW;
    private int logoH;

    private int cardX;
    private int cardY;
    private int cardW;
    private int cardH;

    public LastPauseScreen() {
        super(Component.translatable("menu.game"));
    }

    @Override
    protected void init() {
        super.init();

        int btnW = 212;
        int halfW = 104;
        int gap = 4;
        int optW = 144;
        int modW = btnW - optW - gap; // 64
        int padX = 16;
        int padTop = 10;
        int padBottom = 12;

        // Adapt vertical metrics if window is compact so everything stays inside the card
        int availableH = Math.max(160, height - 36);
        int btnH = 22;
        int stepY = 26;
        int buttonsH = stepY * 4 + btnH;

        int maxLogoW = Math.max(110, Math.min(188, (int) (width * 0.24F)));
        int maxLogoH = Math.max(48, availableH - padTop - padBottom - buttonsH - 8);
        int computedLogoW = Math.min(maxLogoW, Math.round(maxLogoH * ((float) LOGO_TEX_W / LOGO_TEX_H)));
        this.logoW = Math.max(96, computedLogoW);
        this.logoH = Math.round(this.logoW * ((float) LOGO_TEX_H / LOGO_TEX_W));

        this.cardW = btnW + padX * 2;
        this.cardH = padTop + this.logoH + 8 + buttonsH + padBottom;
        this.cardX = (width - this.cardW) / 2;
        this.cardY = Math.max(10, (height - 20 - this.cardH) / 2);

        this.logoX = (width - this.logoW) / 2;
        this.logoY = this.cardY + padTop;

        int btnX = this.cardX + padX;
        int startY = this.logoY + this.logoH + 8;

        // 1. Return to Game
        addRenderableWidget(new LunarButton(btnX, startY, btnW, btnH,
                Component.literal("VOLTAR AO JOGO"),
                btn -> onClose(), BUTTON_TEXT_SCALE));

        // 2. Advancements + Stats
        addRenderableWidget(new LunarButton(btnX, startY + stepY, halfW, btnH,
                Component.literal("CONQUISTAS"),
                btn -> {
                    if (minecraft != null && minecraft.player != null) {
                        minecraft.setScreen(new AdvancementsScreen(minecraft.player.connection.getAdvancements(), this));
                    }
                }, BUTTON_TEXT_SCALE));

        addRenderableWidget(new LunarButton(btnX + halfW + gap, startY + stepY, halfW, btnH,
                Component.literal("ESTATÍSTICAS"),
                btn -> {
                    if (minecraft != null && minecraft.player != null) {
                        minecraft.setScreen(new StatsScreen(this, minecraft.player.getStats()));
                    }
                }, BUTTON_TEXT_SCALE));

        // 3. Options + Mods
        addRenderableWidget(new LunarButton(btnX, startY + stepY * 2, optW, btnH,
                Component.literal("OPÇÕES"),
                btn -> {
                    if (minecraft != null) {
                        minecraft.setScreen(new OptionsScreen(this, minecraft.options));
                    }
                }, BUTTON_TEXT_SCALE));

        addRenderableWidget(new LunarButton(btnX + optW + gap, startY + stepY * 2, modW, btnH,
                Component.literal("MODS"),
                btn -> {
                    if (minecraft != null) {
                        minecraft.setScreen(new ModListScreen(this));
                    }
                }, BUTTON_TEXT_SCALE));

        // 4. Open to LAN
        boolean canShareLan = minecraft != null && minecraft.hasSingleplayerServer()
                && minecraft.getSingleplayerServer() != null && !minecraft.getSingleplayerServer().isPublished();
        LunarButton lanBtn = new LunarButton(btnX, startY + stepY * 3, btnW, btnH,
                Component.literal("ABRIR PARA LAN"),
                btn -> {
                    if (minecraft != null) {
                        minecraft.setScreen(new ShareToLanScreen(this));
                    }
                }, BUTTON_TEXT_SCALE);
        lanBtn.active = canShareLan;
        addRenderableWidget(lanBtn);

        // 5. Save & Quit / Disconnect
        boolean isLocal = minecraft != null && minecraft.isLocalServer();
        addRenderableWidget(new LunarButton(btnX, startY + stepY * 4, btnW, btnH,
                Component.literal(isLocal ? "SALVAR E SAIR" : "DESCONECTAR"),
                btn -> onDisconnect(), BUTTON_TEXT_SCALE));
    }

    private void onDisconnect() {
        if (minecraft == null) {
            return;
        }
        boolean local = minecraft.isLocalServer();
        if (minecraft.level != null) {
            minecraft.level.disconnect();
        }
        if (local) {
            minecraft.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
            minecraft.setScreen(new LastTitleScreen());
        } else {
            minecraft.disconnect();
            minecraft.setScreen(new JoinMultiplayerScreen(new LastTitleScreen()));
        }
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Dark translucent visor overlay over the paused world
        guiGraphics.fillGradient(0, 0, width, height, 0xB8040812, 0xD8060B16);

        // Main pause card with crimson red sci-fi frame
        guiGraphics.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xB8070B14);
        guiGraphics.renderOutline(cardX, cardY, cardW, cardH, 0xCCEF4444);
        guiGraphics.renderOutline(cardX + 2, cardY + 2, cardW - 4, cardH - 4, 0x38EF4444);

        // Top & bottom crimson accent bars
        guiGraphics.fill(cardX + 1, cardY + 1, cardX + cardW - 1, cardY + 3, 0xE6EF4444);
        guiGraphics.fill(cardX + 1, cardY + cardH - 2, cardX + cardW - 1, cardY + cardH - 1, 0x99DC2626);

        // Corner brackets (crimson red)
        int cLen = 10;
        int cCol = 0xFFFF5555;
        // Top-left
        guiGraphics.fill(cardX, cardY, cardX + cLen, cardY + 2, cCol);
        guiGraphics.fill(cardX, cardY, cardX + 2, cardY + cLen, cCol);
        // Top-right
        guiGraphics.fill(cardX + cardW - cLen, cardY, cardX + cardW, cardY + 2, cCol);
        guiGraphics.fill(cardX + cardW - 2, cardY, cardX + cardW, cardY + cLen, cCol);
        // Bottom-left
        guiGraphics.fill(cardX, cardY + cardH - 2, cardX + cLen, cardY + cardH, cCol);
        guiGraphics.fill(cardX, cardY + cardH - cLen, cardX + 2, cardY + cardH, cCol);
        // Bottom-right
        guiGraphics.fill(cardX + cardW - cLen, cardY + cardH - 2, cardX + cardW, cardY + cardH, cCol);
        guiGraphics.fill(cardX + cardW - 2, cardY + cardH - cLen, cardX + cardW, cardY + cardH, cCol);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(TITLE_LOGO, logoX, logoY, logoW, logoH, 0.0F, 0.0F, LOGO_TEX_W, LOGO_TEX_H, LOGO_TEX_W, LOGO_TEX_H);
        RenderSystem.disableBlend();

        float footerScale = 0.80F;
        String leftLine = "LAST ON THE MOON // MISSÃO PAUSADA";
        String rightLine = "SUPORTE DE VIDA EM ESPERA";

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(12, height - 14, 0.0F);
        guiGraphics.pose().scale(footerScale, footerScale, 1.0F);
        guiGraphics.drawString(font, leftLine, 0, 0, 0xFF94A3B8, true);
        guiGraphics.pose().popPose();

        float rightW = font.width(rightLine) * footerScale;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(width - rightW - 12, height - 14, 0.0F);
        guiGraphics.pose().scale(footerScale, footerScale, 1.0F);
        guiGraphics.drawString(font, rightLine, 0, 0, 0xFFEF4444, true);
        guiGraphics.pose().popPose();
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
