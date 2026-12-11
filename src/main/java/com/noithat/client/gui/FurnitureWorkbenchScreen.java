package com.noithat.client.gui;

import com.noithat.screen.FurnitureRecipes;
import com.noithat.screen.FurnitureWorkbenchScreenHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Scrollable catalog GUI for the Furniture Workbench displaying all 101 craftable furniture items.
 * Supports mouse-wheel scrolling, Up/Down arrow clicks, and live craftability highlighting.
 */
public class FurnitureWorkbenchScreen extends HandledScreen<FurnitureWorkbenchScreenHandler> {

    private static final int GRID_X = 46;
    private static final int GRID_Y = 16;
    private static final int COLS = 4;
    private static final int VISIBLE_ROWS = 3;
    private static final int CELL = 18;
    private static final int SCROLL_BTN_X = 120;

    private int scrollRow = 0;

    public FurnitureWorkbenchScreen(FurnitureWorkbenchScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
        this.titleX = 8;
        this.titleY = 5;
        this.playerInventoryTitleY = 74;
    }

    private int getMaxScrollRow() {
        int totalRows = (FurnitureRecipes.getAll().size() + COLS - 1) / COLS;
        return Math.max(0, totalRows - VISIBLE_ROWS);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = this.x;
        int y = this.y;

        // Main panel background
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFFC6C6C6);
        context.drawBorder(x, y, backgroundWidth, backgroundHeight, 0xFF373737);

        // Input & output slots
        drawSlotBox(context, x + 19, y + 23);
        drawSlotBox(context, x + 19, y + 47);
        drawSlotBox(context, x + 142, y + 35);

        // Player inventory slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(context, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(context, x + 7 + col * 18, y + 141);
        }

        // Scroll track & Up/Down controls
        int sx = x + SCROLL_BTN_X;
        int sy = y + GRID_Y;
        context.fill(sx, sy, sx + 14, sy + 53, 0xFF555555);
        context.fill(sx + 1, sy + 1, sx + 13, sy + 13, 0xFF9E9E9E); // Up button
        context.fill(sx + 1, sy + 40, sx + 13, sy + 52, 0xFF9E9E9E); // Down button
        context.drawCenteredTextWithShadow(this.textRenderer, "^", sx + 7, sy + 3, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "v", sx + 7, sy + 42, 0xFFFFFF);

        int maxScroll = getMaxScrollRow();
        int thumbY = sy + 15 + (maxScroll > 0 ? (scrollRow * 16 / maxScroll) : 0);
        context.fill(sx + 2, thumbY, sx + 12, thumbY + 7, 0xFFD8AE48);

        // Visible 4x3 recipe grid
        List<FurnitureRecipes.Entry> recipes = FurnitureRecipes.getAll();
        ItemStack primary = handler.getInputInventory().getStack(FurnitureWorkbenchScreenHandler.PRIMARY_SLOT);
        ItemStack secondary = handler.getInputInventory().getStack(FurnitureWorkbenchScreenHandler.SECONDARY_SLOT);
        int selected = handler.getSelectedRecipe();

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
            if (hovered) {
                bg = isSelected ? 0xFF669B66 : 0xFFA2B2A2;
            }
            context.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, bg);
            context.drawBorder(cx, cy, CELL - 1, CELL - 1, isSelected ? 0xFFFFD859 : 0xFF555555);
            context.drawItem(entry.createOutput(), cx + 1, cy + 1);
        }
    }

    private void drawSlotBox(DrawContext context, int sx, int sy) {
        context.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B);
        context.fill(sx, sy, sx + 17, sy + 1, 0xFF373737);
        context.fill(sx, sy, sx + 1, sy + 17, 0xFF373737);
        context.fill(sx + 1, sy + 17, sx + 18, sy + 18, 0xFFFFFFFF);
        context.fill(sx + 17, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
        drawRecipeTooltip(context, mouseX, mouseY);
    }

    private void drawRecipeTooltip(DrawContext context, int mouseX, int mouseY) {
        List<FurnitureRecipes.Entry> recipes = FurnitureRecipes.getAll();
        int startIdx = scrollRow * COLS;
        int endIdx = Math.min(recipes.size(), startIdx + COLS * VISIBLE_ROWS);
        for (int i = startIdx; i < endIdx; i++) {
            int local = i - startIdx;
            int col = local % COLS;
            int row = local / COLS;
            int cx = this.x + GRID_X + col * CELL;
            int cy = this.y + GRID_Y + row * CELL;
            if (mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL) {
                FurnitureRecipes.Entry entry = recipes.get(i);
                List<Text> tip = new ArrayList<>();
                tip.add(entry.createOutput().getName().copy().append(" x" + entry.count()).formatted(Formatting.GOLD));
                tip.add(Text.literal("• " + entry.primaryCount() + "x ")
                        .append(Text.translatable(entry.primaryLabelKey())).formatted(Formatting.GRAY));
                if (entry.secondaryCount() > 0) {
                    tip.add(Text.literal("• " + entry.secondaryCount() + "x ")
                            .append(Text.translatable(entry.secondaryLabelKey())).formatted(Formatting.GRAY));
                }
                context.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
                break;
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = getMaxScrollRow();
        if (maxScroll > 0) {
            scrollRow = Math.max(0, Math.min(maxScroll, scrollRow - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int sx = this.x + SCROLL_BTN_X;
        int sy = this.y + GRID_Y;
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
            int cx = this.x + GRID_X + col * CELL;
            int cy = this.y + GRID_Y + row * CELL;
            if (mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL) {
                if (this.client != null && this.client.interactionManager != null) {
                    this.handler.onButtonClick(this.client.player, i);
                    this.client.interactionManager.clickButton(this.handler.syncId, i);
                    MinecraftClient.getInstance().getSoundManager()
                            .play(PositionedSoundInstance.master(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0f));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
