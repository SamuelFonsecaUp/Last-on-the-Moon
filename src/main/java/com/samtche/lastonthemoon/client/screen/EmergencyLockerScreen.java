package com.samtche.lastonthemoon.client.screen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.menu.EmergencyLockerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * Custom aerospace GUI screen for {@code emergency_locker} (108-slot dual-bay storage).
 */
public class EmergencyLockerScreen extends AbstractContainerScreen<EmergencyLockerMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/gui/emergency_locker.png");

    public EmergencyLockerScreen(EmergencyLockerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 232;
        this.imageHeight = 274;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 35;
        this.inventoryLabelY = 183;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 280);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, "EMERGENCY LOCKER // 02-BAY", titleLabelX, titleLabelY, 0x38BDF8, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x94A3B8, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
