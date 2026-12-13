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

    private int logoX;
    private int logoY;
    private int logoW;
    private int logoH;

    public LastPauseScreen() {
        super(Component.translatable("menu.game"));
    }

    @Override
    protected void init() {
        super.init();

        this.logoW = Math.max(150, Math.min(210, (int) (width * 0.25F)));
        this.logoH = Math.round(logoW * ((float) LOGO_TEX_H / LOGO_TEX_W));
        this.logoX = (width - logoW) / 2;

        int btnW = 204;
        int halfW = 100;
        int btnH = 24;
        int stepY = 28;
        int totalMenuH = logoH + 10 + stepY * 5;
        int topY = Math.max(16, (height - totalMenuH) / 2);

        this.logoY = topY;
        int btnX = (width - btnW) / 2;
        int startY = topY + logoH + 8;

        // 1. Return to Game
        addRenderableWidget(new LunarButton(btnX, startY, btnW, btnH,
                Component.literal("VOLTAR AO JOGO"),
                btn -> onClose()));

        // 2. Advancements + Stats
        addRenderableWidget(new LunarButton(btnX, startY + stepY, halfW, btnH,
                Component.literal("CONQUISTAS"),
                btn -> {
                    if (minecraft != null && minecraft.player != null) {
                        minecraft.setScreen(new AdvancementsScreen(minecraft.player.connection.getAdvancements(), this));
                    }
                }));

        addRenderableWidget(new LunarButton(btnX + halfW + 4, startY + stepY, halfW, btnH,
                Component.literal("ESTATÍSTICAS"),
                btn -> {
                    if (minecraft != null && minecraft.player != null) {
                        minecraft.setScreen(new StatsScreen(this, minecraft.player.getStats()));
                    }
                }));

        // 3. Options + Mods
        addRenderableWidget(new LunarButton(btnX, startY + stepY * 2, 140, btnH,
                Component.literal("OPÇÕES"),
                btn -> {
                    if (minecraft != null) {
                        minecraft.setScreen(new OptionsScreen(this, minecraft.options));
                    }
                }));

        addRenderableWidget(new LunarButton(btnX + 144, startY + stepY * 2, 60, btnH,
                Component.literal("MODS"),
                btn -> {
                    if (minecraft != null) {
                        minecraft.setScreen(new ModListScreen(this));
                    }
                }));

        // 4. Open to LAN
        boolean canShareLan = minecraft != null && minecraft.hasSingleplayerServer()
                && minecraft.getSingleplayerServer() != null && !minecraft.getSingleplayerServer().isPublished();
        LunarButton lanBtn = new LunarButton(btnX, startY + stepY * 3, btnW, btnH,
                Component.literal("ABRIR PARA LAN"),
                btn -> {
                    if (minecraft != null) {
                        minecraft.setScreen(new ShareToLanScreen(this));
                    }
                });
        lanBtn.active = canShareLan;
        addRenderableWidget(lanBtn);

        // 5. Save & Quit / Disconnect
        boolean isLocal = minecraft != null && minecraft.isLocalServer();
        addRenderableWidget(new LunarButton(btnX, startY + stepY * 4, btnW, btnH,
                Component.literal(isLocal ? "SALVAR E SAIR" : "DESCONECTAR"),
                btn -> onDisconnect()));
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
        guiGraphics.fillGradient(0, 0, width, height, 0xB8040812, 0xD4060B16);

        // Subtle sci-fi frame behind the pause stack
        int frameW = 236;
        int frameX = (width - frameW) / 2;
        int frameY = Math.max(10, logoY - 6);
        int frameH = Math.min(height - frameY - 24, logoH + 10 + 28 * 5 + 10);
        guiGraphics.fill(frameX, frameY, frameX + frameW, frameY + frameH, 0x8807101C);
        guiGraphics.renderOutline(frameX, frameY, frameW, frameH, 0x6638BDF8);
        // Crimson top accent bar
        guiGraphics.fill(frameX + 1, frameY + 1, frameX + frameW - 1, frameY + 3, 0xCCEF4444);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(TITLE_LOGO, logoX, logoY, logoW, logoH, 0.0F, 0.0F, LOGO_TEX_W, LOGO_TEX_H, LOGO_TEX_W, LOGO_TEX_H);
        RenderSystem.disableBlend();

        guiGraphics.drawString(font, "LAST ON THE MOON // MISSÃO PAUSADA", 12, height - 16, 0xFF94A3B8, true);
        String statusLine = "SISTEMA DE SUPORTE DE VIDA EM ESPERA";
        guiGraphics.drawString(font, statusLine, width - font.width(statusLine) - 12, height - 16, 0xFF38BDF8, true);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
