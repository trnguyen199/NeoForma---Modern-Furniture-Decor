package com.noithat.client.gui;

import com.noithat.screen.FurnitureRecipes;
import com.noithat.screen.FurnitureWorkbenchMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FurnitureWorkbenchScreen extends AbstractContainerScreen<FurnitureWorkbenchMenu> {

    private static final int GRID_X = 46;
    private static final int GRID_Y = 16;
    private static final int COLS = 4;
    private static final int VISIBLE_ROWS = 3;
    private static final int CELL = 18;
    private static final int SCROLL_BTN_X = 120;

    private int scrollRow = 0;

    public FurnitureWorkbenchScreen(FurnitureWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 5;
        this.inventoryLabelY = 74;
    }

    private int getMaxScrollRow() {
        int totalRows = (FurnitureRecipes.getAll().size() + COLS - 1) / COLS;
        return Math.max(0, totalRows - VISIBLE_ROWS);
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        gfx.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        drawOutline(gfx, x, y, imageWidth, imageHeight, 0xFF373737);

        drawSlotBox(gfx, x + 19, y + 23);
        drawSlotBox(gfx, x + 19, y + 47);
        drawSlotBox(gfx, x + 142, y + 35);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gfx, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gfx, x + 7 + col * 18, y + 141);
        }

        int sx = x + SCROLL_BTN_X;
        int sy = y + GRID_Y;
        gfx.fill(sx, sy, sx + 14, sy + 53, 0xFF555555);
        gfx.fill(sx + 1, sy + 1, sx + 13, sy + 13, 0xFF9E9E9E);
        gfx.fill(sx + 1, sy + 40, sx + 13, sy + 52, 0xFF9E9E9E);
        gfx.drawCenteredString(this.font, "^", sx + 7, sy + 3, 0xFFFFFFFF);
        gfx.drawCenteredString(this.font, "v", sx + 7, sy + 42, 0xFFFFFFFF);

        int maxScroll = getMaxScrollRow();
        int thumbY = sy + 15 + (maxScroll > 0 ? (scrollRow * 16 / maxScroll) : 0);
        gfx.fill(sx + 2, thumbY, sx + 12, thumbY + 7, 0xFFD8AE48);

        List<FurnitureRecipes.Entry> recipes = FurnitureRecipes.getAll();
        ItemStack primary = menu.getInputContainer().getItem(FurnitureWorkbenchMenu.PRIMARY_SLOT);
        ItemStack secondary = menu.getInputContainer().getItem(FurnitureWorkbenchMenu.SECONDARY_SLOT);
        int selected = menu.getSelectedRecipe();

        int startIdx = scrollRow * COLS;
        int endIdx = Math.min(recipes.size(), startIdx + COLS * VISIBLE_ROWS);
        for (int i = startIdx; i < endIdx; i++) {
            int local = i - startIdx;
            int col = local % COLS;
            int row = local / COLS;
            int cx = x + GRID_X + col * CELL;
            int cy = y + GRID_Y + row * CELL;
            FurnitureRecipes.Entry entry = recipes.get(i);
            boolean canCraft = entry.matches(primary, secondary);
            boolean isSelected = (i == selected);
            boolean hovered = mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL;

            int bg = isSelected ? 0xFF4F7A4F : (canCraft ? 0xFF8B9E8B : 0xFF8B8B8B);
            if (hovered) bg = isSelected ? 0xFF669B66 : 0xFFA2B2A2;
            gfx.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, bg);
            drawOutline(gfx, cx, cy, CELL - 1, CELL - 1, isSelected ? 0xFFFFD859 : 0xFF555555);
            gfx.renderItem(entry.createOutput(), cx + 1, cy + 1);
        }
    }

    private void drawOutline(GuiGraphics gfx, int x, int y, int width, int height, int color) {
        gfx.fill(x, y, x + width, y + 1, color);
        gfx.fill(x, y + height - 1, x + width, y + height, color);
        gfx.fill(x, y, x + 1, y + height, color);
        gfx.fill(x + width - 1, y, x + width, y + height, color);
    }

    private void drawSlotBox(GuiGraphics gfx, int sx, int sy) {
        gfx.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B);
        gfx.fill(sx, sy, sx + 17, sy + 1, 0xFF373737);
        gfx.fill(sx, sy, sx + 1, sy + 17, 0xFF373737);
        gfx.fill(sx + 1, sy + 17, sx + 18, sy + 18, 0xFFFFFFFF);
        gfx.fill(sx + 17, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        super.render(gfx, mouseX, mouseY, partialTick);
        this.renderTooltip(gfx, mouseX, mouseY);
        renderRecipeTooltip(gfx, mouseX, mouseY);
    }

    private void renderRecipeTooltip(GuiGraphics gfx, int mouseX, int mouseY) {
        List<FurnitureRecipes.Entry> recipes = FurnitureRecipes.getAll();
        int startIdx = scrollRow * COLS;
        int endIdx = Math.min(recipes.size(), startIdx + COLS * VISIBLE_ROWS);
        for (int i = startIdx; i < endIdx; i++) {
            int local = i - startIdx;
            int col = local % COLS;
            int row = local / COLS;
            int cx = this.leftPos + GRID_X + col * CELL;
            int cy = this.topPos + GRID_Y + row * CELL;
            if (mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL) {
                FurnitureRecipes.Entry entry = recipes.get(i);
                List<Component> tip = new ArrayList<>();
                tip.add(entry.createOutput().getHoverName().copy().append(" x" + entry.count()).withStyle(ChatFormatting.GOLD));
                tip.add(Component.literal("• " + entry.primaryCount() + "x ")
                        .append(Component.translatable(entry.primaryLabelKey())).withStyle(ChatFormatting.GRAY));
                if (entry.secondaryCount() > 0) {
                    tip.add(Component.literal("• " + entry.secondaryCount() + "x ")
                            .append(Component.translatable(entry.secondaryLabelKey())).withStyle(ChatFormatting.GRAY));
                }
                gfx.setTooltipForNextFrame(this.font, tip, Optional.empty(), mouseX, mouseY);
                break;
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxScroll = getMaxScrollRow();
        if (maxScroll > 0) {
            scrollRow = Math.max(0, Math.min(maxScroll, scrollRow - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int sx = this.leftPos + SCROLL_BTN_X;
        int sy = this.topPos + GRID_Y;
        if (mouseX >= sx && mouseX < sx + 14) {
            if (mouseY >= sy && mouseY < sy + 14) {
                scrollRow = Math.max(0, scrollRow - 1);
                return true;
            }
            if (mouseY >= sy + 39 && mouseY < sy + 53) {
                scrollRow = Math.min(getMaxScrollRow(), scrollRow + 1);
                return true;
            }
        }

        List<FurnitureRecipes.Entry> recipes = FurnitureRecipes.getAll();
        int startIdx = scrollRow * COLS;
        int endIdx = Math.min(recipes.size(), startIdx + COLS * VISIBLE_ROWS);
        for (int i = startIdx; i < endIdx; i++) {
            int local = i - startIdx;
            int col = local % COLS;
            int row = local / COLS;
            int cx = this.leftPos + GRID_X + col * CELL;
            int cy = this.topPos + GRID_Y + row * CELL;
            if (mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL) {
                if (this.minecraft != null && this.minecraft.gameMode != null) {
                    this.menu.clickMenuButton(this.minecraft.player, i);
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, i);
                    Minecraft.getInstance().getSoundManager()
                            .play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0f));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
