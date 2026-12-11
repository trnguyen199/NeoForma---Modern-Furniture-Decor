package com.noithat;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class StorageTileEntity extends LockableLootTileEntity {
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);

    public StorageTileEntity() {
        super(NoiThatMod.STORAGE_TILE.get());
    }

    @Override public int getContainerSize() { return 27; }
    @Override protected NonNullList<ItemStack> getItems() { return this.items; }
    @Override protected void setItems(NonNullList<ItemStack> items) { this.items = items; }
    @Override protected ITextComponent getDefaultName() { return new TranslationTextComponent("container.noithat.storage"); }
    @Override protected Container createMenu(int id, PlayerInventory inv) { return ChestContainer.threeRows(id, inv, this); }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.items = NonNullList.withSize(27, ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) {
            ItemStackHelper.loadAllItems(tag, this.items);
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        if (!this.trySaveLootTable(tag)) {
            ItemStackHelper.saveAllItems(tag, this.items);
        }
        return tag;
    }

    @Override
    public void startOpen(PlayerEntity player) {
        if (this.level != null && !this.level.isClientSide) {
            BlockState st = this.getBlockState();
            if (st.hasProperty(ModProperties.OPEN) && !st.getValue(ModProperties.OPEN)) {
                this.level.setBlock(this.worldPosition, st.setValue(ModProperties.OPEN, true), 3);
            }
        }
    }

    @Override
    public void stopOpen(PlayerEntity player) {
        if (this.level != null && !this.level.isClientSide) {
            BlockState st = this.getBlockState();
            if (st.hasProperty(ModProperties.OPEN) && st.getValue(ModProperties.OPEN)) {
                this.level.setBlock(this.worldPosition, st.setValue(ModProperties.OPEN, false), 3);
            }
        }
    }
}
