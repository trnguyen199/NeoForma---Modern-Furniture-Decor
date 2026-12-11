package com.noithat.block.entity;

import com.noithat.block.ModProperties;
import com.noithat.registry.ModBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

/**
 * Hòm thư (Mailbox) BlockEntity - Pack 1.1
 * 9-slot package storage with owner check and HAS_MAIL flag updates.
 */
public class MailboxBlockEntity extends BlockEntity implements ImplementedInventory, NamedScreenHandlerFactory {

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(9, ItemStack.EMPTY);
    private UUID ownerUuid;
    private String ownerName = "";

    public MailboxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MAILBOX, pos, state);
    }

    @Override
    public DefaultedList<ItemStack> getItems() {
        return items;
    }

    public void setOwner(PlayerEntity player) {
        this.ownerUuid = player.getUuid();
        this.ownerName = player.getName().getString();
        markDirty();
    }

    public boolean isOwner(PlayerEntity player) {
        return ownerUuid == null || ownerUuid.equals(player.getUuid()) || player.hasPermissionLevel(2);
    }

    public String getOwnerName() {
        return ownerName == null || ownerName.isEmpty() ? "?" : ownerName;
    }

    /**
     * Inserts a mail stack from another player into the first matching/empty slot.
     */
    public boolean depositMail(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ItemStack remaining = stack.copy();
        for (int i = 0; i < items.size(); i++) {
            ItemStack slotStack = items.get(i);
            if (!slotStack.isEmpty() && ItemStack.areItemsAndComponentsEqual(slotStack, remaining)) {
                int space = slotStack.getMaxCount() - slotStack.getCount();
                if (space > 0) {
                    int move = Math.min(space, remaining.getCount());
                    slotStack.increment(move);
                    remaining.decrement(move);
                    if (remaining.isEmpty()) {
                        stack.setCount(0);
                        updateMailFlag();
                        return true;
                    }
                }
            }
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, remaining.copy());
                stack.setCount(0);
                updateMailFlag();
                return true;
            }
        }
        if (remaining.getCount() < stack.getCount()) {
            stack.setCount(remaining.getCount());
            updateMailFlag();
            return true;
        }
        return false;
    }

    public void updateMailFlag() {
        markDirty();
        if (world != null && !world.isClient) {
            BlockState state = getCachedState();
            boolean hasMail = !isEmpty();
            if (state.contains(ModProperties.HAS_MAIL) && state.get(ModProperties.HAS_MAIL) != hasMail) {
                world.setBlockState(pos, state.with(ModProperties.HAS_MAIL, hasMail), 3);
            }
        }
    }

    @Override
    public void onClose(PlayerEntity player) {
        ImplementedInventory.super.onClose(player);
        updateMailFlag();
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.noithat.mailbox");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new Generic3x3ContainerScreenHandler(syncId, playerInventory, this);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        Inventories.writeNbt(nbt, items, registryLookup);
        if (ownerUuid != null) {
            nbt.putUuid("OwnerUuid", ownerUuid);
        }
        if (ownerName != null && !ownerName.isEmpty()) {
            nbt.putString("OwnerName", ownerName);
        }
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        items.clear();
        Inventories.readNbt(nbt, items, registryLookup);
        this.ownerUuid = nbt.containsUuid("OwnerUuid") ? nbt.getUuid("OwnerUuid") : null;
        this.ownerName = nbt.getString("OwnerName");
    }
}
