package com.noithat.block.entity;

import com.noithat.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class DisplayInventoryBlockEntity extends BlockEntity implements ImplementedContainer {

    private final NonNullList<ItemStack> items;

    protected DisplayInventoryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slotCount) {
        super(type, pos, state);
        this.items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public void sync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static class WeaponRackBlockEntity extends DisplayInventoryBlockEntity {
        public WeaponRackBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.WEAPON_RACK.get(), pos, state, 2);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    public static class DisplayPedestalBlockEntity extends DisplayInventoryBlockEntity {
        public DisplayPedestalBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.DISPLAY_PEDESTAL.get(), pos, state, 1);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    public static class FoodPlateBlockEntity extends DisplayInventoryBlockEntity {
        public FoodPlateBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.FOOD_PLATE.get(), pos, state, 1);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
