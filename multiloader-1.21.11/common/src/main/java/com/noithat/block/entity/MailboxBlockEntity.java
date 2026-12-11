package com.noithat.block.entity;

import com.noithat.block.ModProperties;
import com.noithat.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;

public class MailboxBlockEntity extends BlockEntity implements ImplementedContainer, MenuProvider {

    private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
    private UUID ownerUuid;
    private String ownerName = "";

    public MailboxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MAILBOX.get(), pos, state);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return items;
    }

    public void setOwner(Player player) {
        this.ownerUuid = player.getUUID();
        this.ownerName = player.getName().getString();
        setChanged();
    }

    public boolean isOwner(Player player) {
        return ownerUuid == null || ownerUuid.equals(player.getUUID())
                || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    public String getOwnerName() {
        return ownerName == null || ownerName.isEmpty() ? "?" : ownerName;
    }

    public boolean depositMail(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ItemStack remaining = stack.copy();
        for (int i = 0; i < items.size(); i++) {
            ItemStack slotStack = items.get(i);
            if (!slotStack.isEmpty() && ItemStack.isSameItemSameComponents(slotStack, remaining)) {
                int space = slotStack.getMaxStackSize() - slotStack.getCount();
                if (space > 0) {
                    int move = Math.min(space, remaining.getCount());
                    slotStack.grow(move);
                    remaining.shrink(move);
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
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            boolean hasMail = !isEmpty();
            if (state.hasProperty(ModProperties.HAS_MAIL) && state.getValue(ModProperties.HAS_MAIL) != hasMail) {
                level.setBlock(worldPosition, state.setValue(ModProperties.HAS_MAIL, hasMail), 3);
            }
        }
    }

    @Override
    public void stopOpen(ContainerUser user) {
        ImplementedContainer.super.stopOpen(user);
        updateMailFlag();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.noithat.mailbox");
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new DispenserMenu(syncId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        if (ownerUuid != null) output.store("OwnerUuid", UUIDUtil.CODEC, ownerUuid);
        if (ownerName != null && !ownerName.isEmpty()) output.putString("OwnerName", ownerName);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        this.ownerUuid = input.read("OwnerUuid", UUIDUtil.CODEC).orElse(null);
        this.ownerName = input.getStringOr("OwnerName", "");
    }
}
