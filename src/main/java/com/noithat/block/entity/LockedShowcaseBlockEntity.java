package com.noithat.block.entity;

import com.noithat.registry.ModBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

/**
 * Tủ kính khóa (Locked Showcase) BlockEntity - Pack 1.1
 * Holds 1 protected treasure item + owner UUID/name.
 */
public class LockedShowcaseBlockEntity extends DisplayInventoryBlockEntity {

    private UUID ownerUuid;
    private String ownerName = "";

    public LockedShowcaseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOCKED_SHOWCASE, pos, state, 1);
    }

    @Override
    public int getMaxCountPerStack() {
        return 1;
    }

    public void setOwner(PlayerEntity player) {
        this.ownerUuid = player.getUuid();
        this.ownerName = player.getName().getString();
        sync();
    }

    public boolean isOwner(PlayerEntity player) {
        return ownerUuid == null || ownerUuid.equals(player.getUuid()) || player.hasPermissionLevel(2);
    }

    public String getOwnerName() {
        return ownerName == null || ownerName.isEmpty() ? "?" : ownerName;
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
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
        this.ownerUuid = nbt.containsUuid("OwnerUuid") ? nbt.getUuid("OwnerUuid") : null;
        this.ownerName = nbt.getString("OwnerName");
    }
}
