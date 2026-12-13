package com.samtche.lastonthemoon.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Custom sci-fi button for LastTitleScreen using btn_normal / btn_hover card textures.
 */
public class LunarButton extends Button {
    private static final ResourceLocation TEX_NORMAL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/gui/title/btn_normal.png");
    private static final ResourceLocation TEX_HOVER =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/gui/title/btn_hover.png");

    public LunarButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        boolean active = this.isHoveredOrFocused();
        ResourceLocation tex = active ? TEX_HOVER : TEX_NORMAL;
        guiGraphics.blit(tex, getX(), getY(), getWidth(), getHeight(), 0.0F, 0.0F, 440, 64, 440, 64);

        Font font = Minecraft.getInstance().font;
        String label = active ? "> " + getMessage().getString() : getMessage().getString();
        int textColor = active ? 0xFFFFFFFF : 0xFFE2E8F0;
        int textY = getY() + (getHeight() - font.lineHeight) / 2;
        guiGraphics.drawString(font, label, getX() + 18, textY, textColor, true);

        RenderSystem.disableBlend();
    }
}
