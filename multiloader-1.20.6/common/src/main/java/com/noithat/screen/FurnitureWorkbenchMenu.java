package com.noithat.screen;

import com.noithat.registry.ModBlocks;
import com.noithat.registry.ModMenus;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class FurnitureWorkbenchMenu extends AbstractContainerMenu {

    public static final int PRIMARY_SLOT = 0;
    public static final int SECONDARY_SLOT = 1;

    private final ContainerLevelAccess access;
    private final DataSlot selectedRecipe = DataSlot.standalone();
    private final Container inputContainer = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            FurnitureWorkbenchMenu.this.slotsChanged(this);
        }
    };
    private final ResultContainer resultContainer = new ResultContainer();

    public FurnitureWorkbenchMenu(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, ContainerLevelAccess.NULL);
    }

    public FurnitureWorkbenchMenu(int syncId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModMenus.FURNITURE_WORKBENCH.get(), syncId);
        this.access = access;
        this.selectedRecipe.set(-1);
        this.addDataSlot(this.selectedRecipe);

        this.addSlot(new Slot(this.inputContainer, PRIMARY_SLOT, 20, 24));
        this.addSlot(new Slot(this.inputContainer, SECONDARY_SLOT, 20, 48));

        this.addSlot(new Slot(this.resultContainer, 0, 143, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                FurnitureRecipes.Entry entry = getSelectedEntry();
                if (entry != null) {
                    ItemStack p = inputContainer.getItem(PRIMARY_SLOT);
                    ItemStack s = inputContainer.getItem(SECONDARY_SLOT);
                    if (!p.isEmpty()) p.shrink(entry.primaryCount());
                    if (entry.secondaryCount() > 0 && !s.isEmpty()) s.shrink(entry.secondaryCount());
                    inputContainer.setChanged();
                    updateResult();
                    access.execute((level, pos) -> level.playSound(
                            null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 0.9f, 1.0f));
                }
                super.onTake(player, stack);
            }
        });

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public int getSelectedRecipe() {
        return this.selectedRecipe.get();
    }

    public Container getInputContainer() {
        return this.inputContainer;
    }

    public FurnitureRecipes.Entry getSelectedEntry() {
        int idx = this.selectedRecipe.get();
        List<FurnitureRecipes.Entry> all = FurnitureRecipes.getAll();
        if (idx >= 0 && idx < all.size()) return all.get(idx);
        return null;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.FURNITURE_WORKBENCH.get());
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        List<FurnitureRecipes.Entry> all = FurnitureRecipes.getAll();
        if (id >= 0 && id < all.size()) {
            this.selectedRecipe.set(id);
            updateResult();
            return true;
        }
        return false;
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        updateResult();
    }

    private void updateResult() {
        ItemStack primary = this.inputContainer.getItem(PRIMARY_SLOT);
        ItemStack secondary = this.inputContainer.getItem(SECONDARY_SLOT);
        FurnitureRecipes.Entry entry = getSelectedEntry();
        if (entry != null && entry.matches(primary, secondary)) {
            this.resultContainer.setItem(0, entry.createOutput());
        } else {
            this.resultContainer.setItem(0, ItemStack.EMPTY);
        }
        this.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack original = slot.getItem();
            copy = original.copy();
            if (slotIndex == 2) {
                if (!this.moveItemStackTo(original, 3, 39, true)) return ItemStack.EMPTY;
                slot.onQuickCraft(original, copy);
            } else if (slotIndex == 0 || slotIndex == 1) {
                if (!this.moveItemStackTo(original, 3, 39, false)) return ItemStack.EMPTY;
            } else {
                if (!this.moveItemStackTo(original, 0, 2, false)) {
                    if (slotIndex < 30) {
                        if (!this.moveItemStackTo(original, 30, 39, false)) return ItemStack.EMPTY;
                    } else if (!this.moveItemStackTo(original, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
            if (original.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (original.getCount() == copy.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, original);
        }
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.resultContainer.setItem(0, ItemStack.EMPTY);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputContainer));
    }
}
