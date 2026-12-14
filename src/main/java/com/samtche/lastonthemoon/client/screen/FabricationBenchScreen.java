package com.samtche.lastonthemoon.client.screen;

import com.samtche.lastonthemoon.menu.FabricationBenchMenu;
import com.samtche.lastonthemoon.menu.FabricationBlueprints;
import com.samtche.lastonthemoon.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Sci-Fi Blueprint Fabrication Bench GUI with category tabs, scrollable list,
 * live ingredient availability check, and one-click blueprint crafting.
 */
public class FabricationBenchScreen extends AbstractContainerScreen<FabricationBenchMenu> {
    private static final int GUI_W = 292;
    private static final int GUI_H = 204;
    private static final int ROWS_VISIBLE = 6;

    private FabricationBlueprints.Category activeCategory = FabricationBlueprints.Category.ALL;
    private int scrollOffset = 0;
    private FabricationBlueprints.Blueprint selected;
    private Button craftButton;

    public FabricationBenchScreen(FabricationBenchMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_W;
        this.imageHeight = GUI_H;
        List<FabricationBlueprints.Blueprint> all = FabricationBlueprints.all();
        if (!all.isEmpty()) {
            this.selected = all.get(0);
        }
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;

        int tabX = x + 10;
        for (FabricationBlueprints.Category cat : FabricationBlueprints.Category.values()) {
            int w = 86;
            this.addRenderableWidget(Button.builder(Component.literal(cat.getLabel()), b -> {
                this.activeCategory = cat;
                this.scrollOffset = 0;
                List<FabricationBlueprints.Blueprint> filtered = filteredBlueprints();
                if (!filtered.isEmpty()) {
                    this.selected = filtered.get(0);
                    syncSelectedBlueprint();
                }
            }).bounds(tabX, y + 22, w, 16).build());
            tabX += w + 6;
        }

        this.craftButton = this.addRenderableWidget(Button.builder(Component.literal("FABRICAR"), b -> {
            if (this.selected != null) {
                PacketDistributor.sendToServer(new ModNetwork.CraftBlueprintPayload(this.selected.id()));
            }
        }).bounds(x + 168, y + 174, 112, 20).build());

        syncSelectedBlueprint();
    }

    private void syncSelectedBlueprint() {
        if (this.selected != null && this.menu.getBenchPos() != null) {
            PacketDistributor.sendToServer(new ModNetwork.SelectBlueprintPayload(
                    this.menu.getBenchPos(), this.selected.id()));
        }
    }

    private List<FabricationBlueprints.Blueprint> filteredBlueprints() {
        if (activeCategory == FabricationBlueprints.Category.ALL) {
            return FabricationBlueprints.all();
        }
        return FabricationBlueprints.all().stream()
                .filter(bp -> bp.category() == activeCategory)
                .toList();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Translucent dark EVA panel with cyan HUD outline
        g.fill(x, y, x + GUI_W, y + GUI_H, 0xEE07131E);
        g.renderOutline(x, y, GUI_W, GUI_H, 0xFF38BDF8);
        // Header strip
        g.fill(x + 1, y + 1, x + GUI_W - 1, y + 18, 0xFF0C2238);
        g.drawString(this.font, "ESTAÇÃO DE FABRICAÇÃO // EVA FAB", x + 10, y + 6, 0xFF38BDF8, false);

        // Left blueprint list panel
        int listX = x + 10;
        int listY = y + 44;
        int listW = 148;
        int rowH = 24;
        g.fill(listX, listY, listX + listW, listY + ROWS_VISIBLE * rowH + 4, 0xAA040A12);
        g.renderOutline(listX, listY, listW, ROWS_VISIBLE * rowH + 4, 0x6638BDF8);

        List<FabricationBlueprints.Blueprint> list = filteredBlueprints();
        for (int i = 0; i < ROWS_VISIBLE; i++) {
            int idx = scrollOffset + i;
            if (idx >= list.size()) break;
            FabricationBlueprints.Blueprint bp = list.get(idx);
            int ry = listY + 2 + i * rowH;
            boolean isSelected = selected != null && selected.id().equals(bp.id());
            boolean hovered = mouseX >= listX + 2 && mouseX <= listX + listW - 2 && mouseY >= ry && mouseY <= ry + rowH - 2;
            int bg = isSelected ? 0xFF0E3A5A : (hovered ? 0xFF0A2438 : 0x6607131E);
            int border = isSelected ? 0xFF00E5FF : 0x3338BDF8;
            g.fill(listX + 2, ry, listX + listW - 2, ry + rowH - 2, bg);
            g.renderOutline(listX + 2, ry, listW - 4, rowH - 2, border);

            ItemStack out = bp.createOutput();
            g.renderItem(out, listX + 6, ry + 3);
            String label = out.getHoverName().getString();
            if (label.length() > 17) label = label.substring(0, 16) + "…";
            boolean canCraft = this.minecraft != null && this.minecraft.player != null && bp.canCraft(this.minecraft.player);
            g.drawString(this.font, label, listX + 26, ry + 7, canCraft ? 0xFFF8FAFC : 0xFF94A3B8, false);
        }

        // Right inspector panel
        int inspX = x + 166;
        int inspY = y + 44;
        int inspW = 116;
        int inspH = 124;
        g.fill(inspX, inspY, inspX + inspW, inspY + inspH, 0xAA040A12);
        g.renderOutline(inspX, inspY, inspW, inspH, 0x6638BDF8);

        if (selected != null && this.minecraft != null && this.minecraft.player != null) {
            ItemStack out = selected.createOutput();
            g.fill(inspX + 8, inspY + 8, inspX + 32, inspY + 32, 0xFF0C2238);
            g.renderOutline(inspX + 8, inspY + 8, 24, 24, 0xFF38BDF8);
            g.renderItem(out, inspX + 12, inspY + 12);
            g.renderItemDecorations(this.font, out, inspX + 12, inspY + 12);

            g.drawString(this.font, "Qtd: " + selected.outputCount() + "x", inspX + 38, inspY + 12, 0xFF38BDF8, false);
            g.drawString(this.font, selected.category().getLabel(), inspX + 38, inspY + 22, 0xFF94A3B8, false);
            g.drawString(this.font, "MATERIAIS:", inspX + 8, inspY + 40, 0xFFCBD5E1, false);

            int iy = inspY + 52;
            for (FabricationBlueprints.IngredientCost cost : selected.ingredients()) {
                ItemStack ingStack = new ItemStack(cost.item().get(), cost.count());
                int owned = this.minecraft.player.isCreative()
                        ? cost.count()
                        : FabricationBlueprints.countItem(this.minecraft.player.getInventory(), cost.item().get());
                boolean ok = owned >= cost.count();
                g.renderItem(ingStack, inspX + 8, iy);
                String text = owned + "/" + cost.count();
                g.drawString(this.font, text, inspX + 28, iy + 4, ok ? 0xFF10B981 : 0xFFEF4444, false);
                String ingName = ingStack.getHoverName().getString();
                if (ingName.length() > 11) ingName = ingName.substring(0, 10) + "…";
                g.drawString(this.font, ingName, inspX + 54, iy + 4, 0xFFE2E8F0, false);
                iy += 18;
            }
            this.craftButton.active = selected.canCraft(this.minecraft.player);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // Rendered inside renderBg
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int listX = this.leftPos + 10;
        int listY = this.topPos + 44;
        int listW = 148;
        int rowH = 24;
        List<FabricationBlueprints.Blueprint> list = filteredBlueprints();
        for (int i = 0; i < ROWS_VISIBLE; i++) {
            int idx = scrollOffset + i;
            if (idx >= list.size()) break;
            int ry = listY + 2 + i * rowH;
            if (mouseX >= listX + 2 && mouseX <= listX + listW - 2 && mouseY >= ry && mouseY <= ry + rowH - 2) {
                this.selected = list.get(idx);
                syncSelectedBlueprint();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        List<FabricationBlueprints.Blueprint> list = filteredBlueprints();
        int maxOffset = Math.max(0, list.size() - ROWS_VISIBLE);
        if (scrollY < 0 && scrollOffset < maxOffset) {
            scrollOffset++;
            return true;
        }
        if (scrollY > 0 && scrollOffset > 0) {
            scrollOffset--;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
    }
}
