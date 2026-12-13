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

    private final float textScale;

    public LunarButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        this(x, y, width, height, message, onPress, 1.0F);
    }

    public LunarButton(int x, int y, int width, int height, Component message, OnPress onPress, float textScale) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.textScale = textScale;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        boolean hovered = this.active && this.isHoveredOrFocused();
        ResourceLocation tex = hovered ? TEX_HOVER : TEX_NORMAL;
        if (!this.active) {
            RenderSystem.setShaderColor(0.55F, 0.55F, 0.62F, 0.85F);
        }
        guiGraphics.blit(tex, getX(), getY(), getWidth(), getHeight(), 0.0F, 0.0F, 440, 64, 440, 64);
        if (!this.active) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }

        Font font = Minecraft.getInstance().font;
        String label = hovered ? "> " + getMessage().getString() : getMessage().getString();
        int textColor = !this.active ? 0xFF64748B : (hovered ? 0xFFFFFFFF : 0xFFE2E8F0);

        int padLeft = getWidth() <= 115 ? 10 : 16;
        int padRight = 8;
        int maxTextW = Math.max(16, getWidth() - padLeft - padRight);
        int rawW = Math.max(1, font.width(label));
        float scale = Math.min(this.textScale, (float) maxTextW / rawW);

        float textX = getX() + padLeft;
        float textY = getY() + (getHeight() - font.lineHeight * scale) / 2.0F;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(textX, textY, 0.0F);
        guiGraphics.pose().scale(scale, scale, 1.0F);
        guiGraphics.drawString(font, label, 0, 0, textColor, true);
        guiGraphics.pose().popPose();

        RenderSystem.disableBlend();
    }
}
