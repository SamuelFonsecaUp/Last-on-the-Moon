package com.samtche.lastonthemoon.client.screen;

import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Polygon-styled sci-fi GUI for all Last on the Moon machines and power generators.
 * Renders chamfered octagonal housings, angled telemetry wings, FE/O2 gauges, and polygonal progress arrows.
 */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    public MachineScreen(MachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        MachineKind kind = menu.getKind();
        int accent = getAccentColor(kind);

        // Side polygon wings
        float[] leftWingX = {x - 6F, x + 2F, x + 2F, x - 6F};
        float[] leftWingY = {y + 22F, y + 16F, y + 66F, y + 60F};
        SciFiGuiShapes.fillPolygon(graphics, leftWingX, leftWingY, 0xCC0A121C);
        SciFiGuiShapes.strokePolygon(graphics, leftWingX, leftWingY, 1.0F, accent);

        float[] rightWingX = {x + imageWidth - 2F, x + imageWidth + 6F, x + imageWidth + 6F, x + imageWidth - 2F};
        float[] rightWingY = {y + 16F, y + 22F, y + 60F, y + 66F};
        SciFiGuiShapes.fillPolygon(graphics, rightWingX, rightWingY, 0xCC0A121C);
        SciFiGuiShapes.strokePolygon(graphics, rightWingX, rightWingY, 1.0F, accent);

        // Outer chamfered octagonal housing
        SciFiGuiShapes.fillChamferedRect(graphics, x, y, imageWidth, imageHeight, 7.0F, 0xEC101722);
        SciFiGuiShapes.strokeChamferedRect(graphics, x, y, imageWidth, imageHeight, 7.0F, 1.2F, accent);

        // Top title ribbon polygon
        float[] headerX = {x + 8F, x + imageWidth - 18F, x + imageWidth - 8F, x + 8F};
        float[] headerY = {y + 3F, y + 3F, y + 14F, y + 14F};
        SciFiGuiShapes.fillPolygon(graphics, headerX, headerY, 0xAA162232);

        // Hexagonal telemetry indicator on top right
        SciFiGuiShapes.fillRegularPolygon(graphics, x + imageWidth - 13F, y + 9F, 4.2F, 6, accent);

        // Top machine telemetry bay (chamfered)
        SciFiGuiShapes.fillChamferedRect(graphics, x + 6, y + 17, imageWidth - 12, 54, 4.5F, 0xEE090E15);
        SciFiGuiShapes.strokeChamferedRect(graphics, x + 6, y + 17, imageWidth - 12, 54, 4.5F, 1.0F, 0xFF283A4E);

        // Left FE Energy Bar (10x48 chamfered)
        drawVerticalGauge(graphics, x + 10, y + 20, 10, 48,
                menu.getEnergy(), menu.getMaxEnergy(), 0xFFF59E0B, 0xFF38BDF8);

        // Right O2 Tank Bar (10x48 chamfered) if applicable
        if (kind.hasOxygenBar) {
            drawVerticalGauge(graphics, x + 156, y + 20, 10, 48,
                    menu.getOxygen(), menu.getMaxOxygen(), 0xFF00E5FF, 0xFF0284C7);
        }

        // Machine slots
        renderMachineSlots(graphics, x, y, kind);

        // Progress or Burn bar (polygonal chevron track)
        if (kind.hasProgressBar) {
            int barX = kind == MachineKind.ALLOY_SMELTER ? x + 62 : x + 69;
            int barY = kind == MachineKind.ELECTROLYZER ? y + 31 : y + 38;
            drawPolygonalProgressArrow(graphics, barX, barY, 34, 8,
                    menu.getProgress(), menu.getMaxProgress(), 0xFF00E5FF);
        } else if (kind.isGenerator) {
            drawPolygonalProgressArrow(graphics, x + 56, y + 57, 64, 7,
                    menu.getProgress(), menu.getMaxProgress(),
                    kind == MachineKind.CRIMSON_RTG_GENERATOR ? 0xFFEF4444 : 0xFF38BDF8);
        }

        // Player inventory bay (chamfered)
        SciFiGuiShapes.fillChamferedRect(graphics, x + 5, y + 80, imageWidth - 10, 81, 4.0F, 0x990A0F17);
        SciFiGuiShapes.strokeChamferedRect(graphics, x + 5, y + 80, imageWidth - 10, 81, 4.0F, 0.9F, 0xFF243244);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 83 + row * 18, 0xFF334155);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 141, 0xFF475569);
        }
    }

    private static int getAccentColor(MachineKind kind) {
        return switch (kind) {
            case CRIMSON_RTG_GENERATOR -> 0xFFEF4444;
            case HYDROPONIC_PLANTER -> 0xFF10B981;
            case ALLOY_SMELTER -> 0xFFF59E0B;
            default -> 0xFF38BDF8;
        };
    }

    private void renderMachineSlots(GuiGraphics graphics, int x, int y, MachineKind kind) {
        switch (kind) {
            case ELECTROLYZER -> {
                drawSlotBox(graphics, x + 43, y + 33, 0xFF38BDF8);
                drawSlotBox(graphics, x + 79, y + 49, 0xFF00E5FF);
                drawSlotBox(graphics, x + 115, y + 33, 0xFFF59E0B);
            }
            case ELECTROSTATIC_SEPARATOR -> {
                drawSlotBox(graphics, x + 43, y + 33, 0xFF94A3B8);
                drawSlotBox(graphics, x + 107, y + 25, 0xFF38BDF8);
                drawSlotBox(graphics, x + 107, y + 47, 0xFFA855F7);
            }
            case ALLOY_SMELTER -> {
                drawSlotBox(graphics, x + 35, y + 25, 0xFF38BDF8);
                drawSlotBox(graphics, x + 35, y + 47, 0xFF38BDF8);
                drawSlotBox(graphics, x + 111, y + 25, 0xFFF59E0B);
                drawSlotBox(graphics, x + 111, y + 47, 0xFF64748B);
            }
            case HYDROPONIC_PLANTER -> {
                drawSlotBox(graphics, x + 47, y + 33, 0xFF10B981);
                drawSlotBox(graphics, x + 111, y + 33, 0xFF38BDF8);
            }
            case OXYGEN_SEALER -> drawSlotBox(graphics, x + 79, y + 33, 0xFF00E5FF);
            case HYDROGEN_GENERATOR -> drawSlotBox(graphics, x + 79, y + 33, 0xFF38BDF8);
            case CRIMSON_RTG_GENERATOR -> drawSlotBox(graphics, x + 79, y + 33, 0xFFEF4444);
            case COSMIC_COLLECTOR -> {
                SciFiGuiShapes.fillChamferedRect(graphics, x + 30, y + 25, 116, 36, 4.0F, 0xFF111A26);
                SciFiGuiShapes.strokeChamferedRect(graphics, x + 30, y + 25, 116, 36, 4.0F, 1.0F, 0xFF1E4976);
            }
        }
    }

    private void drawVerticalGauge(GuiGraphics graphics, int x, int y, int w, int h,
                                   int value, int max, int topColor, int bottomColor) {
        SciFiGuiShapes.fillChamferedRect(graphics, x, y, w, h, 2.0F, 0xFF070B10);
        SciFiGuiShapes.strokeChamferedRect(graphics, x, y, w, h, 2.0F, 0.9F, 0xFF334155);
        int fillH = max > 0 ? Math.min(h - 2, (int) ((long) value * (h - 2) / max)) : 0;
        if (fillH > 0) {
            graphics.fillGradient(x + 1, y + h - 1 - fillH, x + w - 1, y + h - 1, topColor, bottomColor);
        }
        // Gauge tick marks
        for (int ty = y + 8; ty < y + h - 4; ty += 8) {
            graphics.fill(x + 1, ty, x + 4, ty + 1, 0x6694A3B8);
        }
    }

    private void drawPolygonalProgressArrow(GuiGraphics graphics, int x, int y, int w, int h,
                                            int value, int max, int color) {
        float tip = 4.0F;
        float[] bgX = {x, x + w - tip, x + w, x + w - tip, x};
        float[] bgY = {y, y, y + h * 0.5F, y + h, y + h};
        SciFiGuiShapes.fillPolygon(graphics, bgX, bgY, 0xFF080D14);
        SciFiGuiShapes.strokePolygon(graphics, bgX, bgY, 0.85F, 0xFF334155);

        float ratio = max > 0 ? Math.min(1.0F, Math.max(0.0F, (float) value / max)) : 0.0F;
        float fillW = (w - 2) * ratio;
        if (fillW > 2.0F) {
            float fTip = Math.min(tip, fillW * 0.4F);
            float fx = x + 1;
            float fy = y + 1;
            float fh = h - 2;
            float[] fX = {fx, fx + fillW - fTip, fx + fillW, fx + fillW - fTip, fx};
            float[] fY = {fy, fy, fy + fh * 0.5F, fy + fh, fy + fh};
            SciFiGuiShapes.fillPolygon(graphics, fX, fY, color);
        }
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y, int borderColor) {
        SciFiGuiShapes.fillChamferedRect(graphics, x, y, 18, 18, 2.2F, 0xFF080C12);
        SciFiGuiShapes.strokeChamferedRect(graphics, x, y, 18, 18, 2.2F, 0.9F, borderColor);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        MachineKind kind = menu.getKind();
        graphics.drawString(font, title, 10, 5, 0xE2E8F0, false);
        graphics.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x94A3B8, false);

        String status = buildStatusText(kind);
        int statusColor = switch (kind) {
            case OXYGEN_SEALER -> menu.getStatusFlag() > 0 ? 0x10B981 : 0xEF4444;
            case HYDROPONIC_PLANTER -> menu.getStatusFlag() > 0 ? 0x10B981 : 0xF59E0B;
            case COSMIC_COLLECTOR -> menu.getStatusFlag() > 0 ? 0x38BDF8 : 0xEF4444;
            default -> 0x38BDF8;
        };
        int textX = (imageWidth - font.width(status)) / 2;
        int textY = kind == MachineKind.COSMIC_COLLECTOR ? 39 : 21;
        graphics.drawString(font, status, textX, textY, statusColor, false);

        if (kind == MachineKind.ELECTROLYZER) {
            graphics.drawString(font, "O2", 79, 41, 0x38BDF8, false);
        }
    }

    private String buildStatusText(MachineKind kind) {
        return switch (kind) {
            case OXYGEN_SEALER -> menu.getStatusFlag() > 0
                    ? "SELADO (" + menu.getStatusFlag() + " bl.)"
                    : "VAZAMENTO";
            case HYDROPONIC_PLANTER -> menu.getStatusFlag() > 0
                    ? "UV ATIVA (+5 O2/t)"
                    : "SEM PRESSAO/FE";
            case COSMIC_COLLECTOR -> menu.getStatusFlag() > 0
                    ? "ATIVO (+15 FE/t)"
                    : "CEU BLOQUEADO";
            case HYDROGEN_GENERATOR -> menu.getProgress() > 0 ? "+80 FE/t" : "AGUARDANDO H2";
            case CRIMSON_RTG_GENERATOR -> menu.getProgress() > 0 ? "+160 FE/t" : "AGUARDANDO CRISTAL";
            case ELECTROLYZER -> menu.getOxygen() + " mB O2";
            case ELECTROSTATIC_SEPARATOR -> "60-90 FE/t | +O2";
            case ALLOY_SMELTER -> "40 FE/t | LIGAS";
        };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHovering(10, 20, 10, 48, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.literal(
                    "Energia: " + menu.getEnergy() + " / " + menu.getMaxEnergy() + " FE"), mouseX, mouseY);
        } else if (menu.getKind().hasOxygenBar && isHovering(156, 20, 10, 48, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.literal(
                    "Oxigênio: " + menu.getOxygen() + " / " + menu.getMaxOxygen() + " mB"), mouseX, mouseY);
        }
    }
}
