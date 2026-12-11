package com.noithat.screen;

import com.noithat.registry.ModBlocks;
import com.noithat.registry.ModScreenHandlers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.List;

/**
 * 2-input + scrollable catalog ScreenHandler for the Furniture Workbench.
 */
public class FurnitureWorkbenchScreenHandler extends ScreenHandler {

    public static final int PRIMARY_SLOT = 0;
    public static final int SECONDARY_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;

    private final ScreenHandlerContext context;
    private final Property selectedRecipe = Property.create();
    private final Inventory inputInventory = new SimpleInventory(2) {
        @Override
        public void markDirty() {
            super.markDirty();
            FurnitureWorkbenchScreenHandler.this.onContentChanged(this);
        }
    };
    private final CraftingResultInventory outputInventory = new CraftingResultInventory();

    public FurnitureWorkbenchScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ScreenHandlerContext.EMPTY);
    }

    public FurnitureWorkbenchScreenHandler(int syncId, PlayerInventory playerInventory, ScreenHandlerContext context) {
        super(ModScreenHandlers.FURNITURE_WORKBENCH, syncId);
        this.context = context;
        this.selectedRecipe.set(-1);
        this.addProperty(this.selectedRecipe);

        // Input A (Primary Material) and Input B (Secondary Accent)
        this.addSlot(new Slot(this.inputInventory, PRIMARY_SLOT, 20, 24));
        this.addSlot(new Slot(this.inputInventory, SECONDARY_SLOT, 20, 48));

        // Output slot
        this.addSlot(new Slot(this.outputInventory, 0, 143, 36) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return false;
            }

            @Override
            public void onTakeItem(PlayerEntity player, ItemStack stack) {
                FurnitureRecipes.Entry entry = getSelectedEntry();
                if (entry != null) {
                    ItemStack p = inputInventory.getStack(PRIMARY_SLOT);
                    ItemStack s = inputInventory.getStack(SECONDARY_SLOT);
                    if (!p.isEmpty()) {
                        p.decrement(entry.primaryCount());
                    }
                    if (entry.secondaryCount() > 0 && !s.isEmpty()) {
                        s.decrement(entry.secondaryCount());
                    }
                    inputInventory.markDirty();
                    updateResult();
                    context.run((world, pos) -> world.playSound(
                            null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundCategory.BLOCKS, 0.9f, 1.0f));
                }
                super.onTakeItem(player, stack);
            }
        });

        // Player inventory (3 rows)
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Player hotbar
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public int getSelectedRecipe() {
        return this.selectedRecipe.get();
    }

    public Inventory getInputInventory() {
        return this.inputInventory;
    }

    public FurnitureRecipes.Entry getSelectedEntry() {
        int idx = this.selectedRecipe.get();
        List<FurnitureRecipes.Entry> all = FurnitureRecipes.getAll();
        if (idx >= 0 && idx < all.size()) {
            return all.get(idx);
        }
        return null;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return canUse(this.context, player, ModBlocks.FURNITURE_WORKBENCH);
    }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        List<FurnitureRecipes.Entry> all = FurnitureRecipes.getAll();
        if (id >= 0 && id < all.size()) {
            this.selectedRecipe.set(id);
            updateResult();
            return true;
        }
        return false;
    }

    @Override
    public void onContentChanged(Inventory inventory) {
        super.onContentChanged(inventory);
        updateResult();
    }

    private void updateResult() {
        ItemStack primary = this.inputInventory.getStack(PRIMARY_SLOT);
        ItemStack secondary = this.inputInventory.getStack(SECONDARY_SLOT);
        FurnitureRecipes.Entry entry = getSelectedEntry();
        if (entry != null && entry.matches(primary, secondary)) {
            this.outputInventory.setStack(0, entry.createOutput());
        } else {
            this.outputInventory.setStack(0, ItemStack.EMPTY);
        }
        this.sendContentUpdates();
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasStack()) {
            ItemStack original = slot.getStack();
            copy = original.copy();
            if (slotIndex == 2) {
                if (!this.insertItem(original, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickTransfer(original, copy);
            } else if (slotIndex == 0 || slotIndex == 1) {
                if (!this.insertItem(original, 3, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.insertItem(original, 0, 2, false)) {
                    if (slotIndex < 30) {
                        if (!this.insertItem(original, 30, 39, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.insertItem(original, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (original.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }

            if (original.getCount() == copy.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTakeItem(player, original);
        }
        return copy;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        this.outputInventory.setStack(0, ItemStack.EMPTY);
        this.context.run((world, pos) -> this.dropInventory(player, this.inputInventory));
    }
}
