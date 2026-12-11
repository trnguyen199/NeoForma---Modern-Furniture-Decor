package com.noithat.block.entity;

import com.noithat.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class LockedShowcaseBlockEntity extends DisplayInventoryBlockEntity {

    private UUID ownerUuid;
    private String ownerName = "";

    public LockedShowcaseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOCKED_SHOWCASE.get(), pos, state, 1);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    public void setOwner(Player player) {
        this.ownerUuid = player.getUUID();
        this.ownerName = player.getName().getString();
        sync();
    }

    public boolean isOwner(Player player) {
        return ownerUuid == null || ownerUuid.equals(player.getUUID()) || player.hasPermissions(2);
    }

    public String getOwnerName() {
        return ownerName == null || ownerName.isEmpty() ? "?" : ownerName;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (ownerUuid != null) tag.putUUID("OwnerUuid", ownerUuid);
        if (ownerName != null && !ownerName.isEmpty()) tag.putString("OwnerName", ownerName);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.ownerUuid = tag.hasUUID("OwnerUuid") ? tag.getUUID("OwnerUuid") : null;
        this.ownerName = tag.getString("OwnerName");
    }
}
