package com.samtche.lastonthemoon.client.screen;

import com.samtche.lastonthemoon.menu.EvaSuitMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Clean futuristic GUI for the EVA Suit Tier 1 modular backpack.
 */
public class EvaSuitScreen extends AbstractContainerScreen<EvaSuitMenu> {
    public EvaSuitScreen(EvaSuitMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 148;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Side polygon wings
        float[] leftWingX = {x - 5F, x + 2F, x + 2F, x - 5F};
        float[] leftWingY = {y + 18F, y + 13F, y + 53F, y + 48F};
        SciFiGuiShapes.fillPolygon(graphics, leftWingX, leftWingY, 0xCC0A121C);
        SciFiGuiShapes.strokePolygon(graphics, leftWingX, leftWingY, 1.0F, 0xFF38BDF8);

        float[] rightWingX = {x + imageWidth - 2F, x + imageWidth + 5F, x + imageWidth + 5F, x + imageWidth - 2F};
        float[] rightWingY = {y + 13F, y + 18F, y + 48F, y + 53F};
        SciFiGuiShapes.fillPolygon(graphics, rightWingX, rightWingY, 0xCC0A121C);
        SciFiGuiShapes.strokePolygon(graphics, rightWingX, rightWingY, 1.0F, 0xFF38BDF8);

        // Outer chamfered octagonal housing
        SciFiGuiShapes.fillChamferedRect(graphics, x, y, imageWidth, imageHeight, 7.0F, 0xEC101722);
        SciFiGuiShapes.strokeChamferedRect(graphics, x, y, imageWidth, imageHeight, 7.0F, 1.2F, 0xFF38BDF8);
        SciFiGuiShapes.fillRegularPolygon(graphics, x + imageWidth - 13F, y + 9F, 4.0F, 6, 0xFF38BDF8);

        // Top backpack module bay header (chamfered)
        SciFiGuiShapes.fillChamferedRect(graphics, x + 6, y + 17, imageWidth - 12, 34, 4.0F, 0xEE090E15);
        SciFiGuiShapes.strokeChamferedRect(graphics, x + 6, y + 17, imageWidth - 12, 34, 4.0F, 1.0F, 0xFF283A4E);

        // Slot backgrounds: O2, PWR, MOD1, MOD2
        drawSlotBox(graphics, x + 43, y + 27, 0xFF38BDF8);
        drawSlotBox(graphics, x + 70, y + 27, 0xFFFACC15);
        drawSlotBox(graphics, x + 97, y + 27, 0xFF94A3B8);
        drawSlotBox(graphics, x + 115, y + 27, 0xFF94A3B8);

        // Player inventory bay (chamfered)
        SciFiGuiShapes.fillChamferedRect(graphics, x + 5, y + 62, imageWidth - 10, 81, 4.0F, 0x990A0F17);
        SciFiGuiShapes.strokeChamferedRect(graphics, x + 5, y + 62, imageWidth - 10, 81, 4.0F, 0.9F, 0xFF243244);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 65 + row * 18, 0xFF334155);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 123, 0xFF475569);
        }
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y, int borderColor) {
        SciFiGuiShapes.fillChamferedRect(graphics, x, y, 18, 18, 2.2F, 0xFF080C12);
        SciFiGuiShapes.strokeChamferedRect(graphics, x, y, 18, 18, 2.2F, 0.9F, borderColor);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, 0xE2E8F0, false);
        graphics.drawString(font, "O2", 47, 19, 0x38BDF8, false);
        graphics.drawString(font, "PWR", 70, 19, 0xFACC15, false);
        graphics.drawString(font, "MODS", 102, 19, 0x94A3B8, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x94A3B8, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
