package com.noithat.block.entity;

import com.noithat.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
        return ownerUuid == null || ownerUuid.equals(player.getUUID())
                || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    public String getOwnerName() {
        return ownerName == null || ownerName.isEmpty() ? "?" : ownerName;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (ownerUuid != null) output.store("OwnerUuid", UUIDUtil.CODEC, ownerUuid);
        if (ownerName != null && !ownerName.isEmpty()) output.putString("OwnerName", ownerName);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.ownerUuid = input.read("OwnerUuid", UUIDUtil.CODEC).orElse(null);
        this.ownerName = input.getStringOr("OwnerName", "");
    }
}
