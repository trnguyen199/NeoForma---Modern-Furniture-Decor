package com.noithat.block.entity;

import com.noithat.registry.ModBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

/**
 * Shared synced single/multi-slot display BlockEntity base (used by Weapon Rack, Pedestal, Showcase, Food Plate).
 * Zero server ticking — only syncs to clients when items change.
 */
public abstract class DisplayInventoryBlockEntity extends BlockEntity implements ImplementedInventory {

    private final DefaultedList<ItemStack> items;

    protected DisplayInventoryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slotCount) {
        super(type, pos, state);
        this.items = DefaultedList.ofSize(slotCount, ItemStack.EMPTY);
    }

    @Override
    public DefaultedList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        Inventories.writeNbt(nbt, items, registryLookup);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        items.clear();
        Inventories.readNbt(nbt, items, registryLookup);
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }

    public void sync() {
        markDirty();
        if (world != null && !world.isClient) {
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
        }
    }

    public static class WeaponRackBlockEntity extends DisplayInventoryBlockEntity {
        public WeaponRackBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.WEAPON_RACK, pos, state, 2);
        }

        @Override
        public int getMaxCountPerStack() {
            return 1;
        }
    }

    public static class DisplayPedestalBlockEntity extends DisplayInventoryBlockEntity {
        public DisplayPedestalBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.DISPLAY_PEDESTAL, pos, state, 1);
        }

        @Override
        public int getMaxCountPerStack() {
            return 1;
        }
    }

    public static class FoodPlateBlockEntity extends DisplayInventoryBlockEntity {
        public FoodPlateBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.FOOD_PLATE, pos, state, 1);
        }

        @Override
        public int getMaxCountPerStack() {
            return 1;
        }
    }
}
