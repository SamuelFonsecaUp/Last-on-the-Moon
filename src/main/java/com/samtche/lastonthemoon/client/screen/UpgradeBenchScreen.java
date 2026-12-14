package com.samtche.lastonthemoon.client.screen;

import com.samtche.lastonthemoon.item.CircuitItem;
import com.samtche.lastonthemoon.item.ExtractionClawItem;
import com.samtche.lastonthemoon.menu.UpgradeBenchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * Aerospace GUI for the Upgrade Bench ("Bancada de Melhoria").
 * Renders the FE energy bar, calibration progress bar, 4 dedicated slots,
 * and a live diagnostic panel showing Extraction Claw attributes & mineable blocks.
 */
public class UpgradeBenchScreen extends AbstractContainerScreen<UpgradeBenchMenu> {
    private static final int ENERGY_X = 12;
    private static final int ENERGY_Y = 18;
    private static final int ENERGY_W = 10;
    private static final int ENERGY_H = 34;

    private final List<HoveredBlockEntry> renderedBlockIcons = new ArrayList<>();

    public UpgradeBenchScreen(UpgradeBenchMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 196;
        this.imageHeight = 212;
        this.titleLabelX = 12;
        this.titleLabelY = 6;
        this.inventoryLabelX = 18;
        this.inventoryLabelY = 120;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Outer metallic hull frame
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF10151D);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF2B3543);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF151C26);

        // Top hazard accent bar
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + 4, 0xFF2BE0FF);

        // Slot frames: base, circuit, material, output
        drawSlotFrame(g, x + 31, y + 25, 0xFF2BE0FF);
        drawSlotFrame(g, x + 55, y + 25, 0xFFF5A623);
        drawSlotFrame(g, x + 79, y + 25, 0xFF5D728A);
        drawSlotFrame(g, x + 145, y + 25, 0xFF39E58C);

        // Slot mini labels
        g.drawString(font, "BASE", x + 30, y + 45, 0xFF7FDFFF, false);
        g.drawString(font, "CIRC", x + 55, y + 45, 0xFFF5A623, false);
        g.drawString(font, "MAT", x + 80, y + 45, 0xFF9FB0C4, false);
        g.drawString(font, "OUT", x + 146, y + 45, 0xFF39E58C, false);

        // FE Energy Bar
        int ex = x + ENERGY_X;
        int ey = y + ENERGY_Y;
        g.fill(ex - 1, ey - 1, ex + ENERGY_W + 1, ey + ENERGY_H + 1, 0xFF3A4758);
        g.fill(ex, ey, ex + ENERGY_W, ey + ENERGY_H, 0xFF0A0F15);
        int energy = menu.getEnergyStored();
        int maxEnergy = menu.getMaxEnergyStored();
        int fillH = Math.round((energy / (float) maxEnergy) * ENERGY_H);
        if (fillH > 0) {
            g.fill(ex, ey + ENERGY_H - fillH, ex + ENERGY_W, ey + ENERGY_H, 0xFF2BE0FF);
            g.fill(ex + 2, ey + ENERGY_H - fillH, ex + 4, ey + ENERGY_H, 0xFF9EF4FF);
        }

        // Calibration progress arrow (x=102..138, y=30..38)
        int ax = x + 102;
        int ay = y + 30;
        int aw = 36;
        g.fill(ax, ay, ax + aw, ay + 8, 0xFF0A0F15);
        int prog = menu.getProgress();
        int maxProg = menu.getMaxProgress();
        if (prog > 0) {
            int pw = Math.round((prog / (float) maxProg) * aw);
            g.fill(ax, ay + 1, ax + pw, ay + 7, 0xFFF5A623);
        }

        // Diagnostic / Telemetry Panel (y=56..116)
        int px = x + 10;
        int py = y + 56;
        int pw = imageWidth - 20;
        int ph = 60;
        g.fill(px, py, px + pw, py + ph, 0xFF0C1118);
        g.fill(px, py, px + pw, py + 1, 0xFF2B3A4D);
        g.fill(px, py + ph - 1, px + pw, py + ph, 0xFF2B3A4D);

        renderDiagnosticPanel(g, px + 5, py + 4);

        // Player inventory slot backgrounds
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotFrame(g, x + 17 + col * 18, y + 129 + row * 18, 0xFF2D3947);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotFrame(g, x + 17 + col * 18, y + 187, 0xFF2D3947);
        }
    }

    private void renderDiagnosticPanel(GuiGraphics g, int px, int py) {
        renderedBlockIcons.clear();
        ItemStack base = menu.getBaseStack();
        if (base.isEmpty()) {
            g.drawString(font, Component.translatable("gui.lastonthemoon.upgrade_bench.empty"),
                    px, py + 2, 0xFF6B7E94, false);
            return;
        }

        if (base.getItem() instanceof ExtractionClawItem claw) {
            ExtractionClawItem.ClawTier tier = claw.getClawTier();
            String stats = String.format("Tier %d | Vel %.1f | Alc %.1fm | Dur %d/%d",
                    tier.tierLevel(), tier.getSpeed(), tier.laserRange(),
                    base.getMaxDamage() - base.getDamageValue(), base.getMaxDamage());
            g.drawString(font, stats, px, py, 0xFF2BE0FF, false);
            g.drawString(font, Component.translatable("gui.lastonthemoon.upgrade_bench.mineable"),
                    px, py + 11, 0xFF9FB0C4, false);

            List<Block> blocks = claw.getMineableBlocks();
            int cols = 10;
            int maxIcons = 20;
            for (int i = 0; i < Math.min(blocks.size(), maxIcons); i++) {
                Block block = blocks.get(i);
                ItemStack icon = new ItemStack(block.asItem());
                if (icon.isEmpty()) {
                    continue;
                }
                int bx = px + (i % cols) * 16;
                int by = py + 22 + (i / cols) * 16;
                g.renderFakeItem(icon, bx, by);
                renderedBlockIcons.add(new HoveredBlockEntry(bx, by, icon));
            }
            if (blocks.size() > maxIcons) {
                g.drawString(font, "+" + (blocks.size() - maxIcons),
                        px + cols * 16 - 12, py + 42, 0xFFF5A623, false);
            }
        } else if (base.getItem() instanceof CircuitItem circuit) {
            g.drawString(font, base.getHoverName(), px, py, 0xFF2BE0FF, false);
            g.drawString(font, "Tech Tier " + circuit.getTier(), px, py + 12, 0xFFF5A623, false);
        } else {
            g.drawString(font, base.getHoverName(), px, py, 0xFF2BE0FF, false);
            if (base.isDamageableItem()) {
                g.drawString(font, "Durabilidade: " + (base.getMaxDamage() - base.getDamageValue()) + "/" + base.getMaxDamage(),
                        px, py + 12, 0xFF9FB0C4, false);
            }
        }
    }

    private void drawSlotFrame(GuiGraphics g, int x, int y, int accentBorder) {
        g.fill(x, y, x + 18, y + 18, accentBorder);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF0E131B);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0xFF2BE0FF, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF9FB0C4, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);

        int ex = leftPos + ENERGY_X;
        int ey = topPos + ENERGY_Y;
        if (mouseX >= ex && mouseX <= ex + ENERGY_W && mouseY >= ey && mouseY <= ey + ENERGY_H) {
            g.renderTooltip(font,
                    Component.literal(menu.getEnergyStored() + " / " + menu.getMaxEnergyStored() + " FE"),
                    mouseX, mouseY);
        }

        for (HoveredBlockEntry entry : renderedBlockIcons) {
            if (mouseX >= entry.x && mouseX < entry.x + 16 && mouseY >= entry.y && mouseY < entry.y + 16) {
                g.renderTooltip(font, entry.stack, mouseX, mouseY);
                break;
            }
        }
    }

    private record HoveredBlockEntry(int x, int y, ItemStack stack) {
    }
}
