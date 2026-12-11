package com.noithat.block.generic;

import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.entity.DisplayInventoryBlockEntity;
import com.noithat.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SingleDisplayBlock extends DirectionalFurnitureBlock implements EntityBlock {

    private final boolean wallMounted;

    public SingleDisplayBlock(Properties properties, boolean wallMounted, double[]... northBoxes) {
        super(properties, northBoxes);
        this.wallMounted = wallMounted;
    }

    public boolean isWallMounted() {
        return wallMounted;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SingleDisplayBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SingleDisplayBlockEntity be)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty()) {
            if (!level.isClientSide) {
                ItemStack prev = be.getItem(0);
                be.setItem(0, stack.split(1));
                be.sync();
                if (!prev.isEmpty() && !player.getInventory().add(prev)) {
                    player.drop(prev, false);
                }
                level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON, SoundSource.BLOCKS, 0.7f, 1.15f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        ItemStack stored = be.getItem(0);
        if (!stored.isEmpty()) {
            if (!level.isClientSide) {
                be.setItem(0, ItemStack.EMPTY);
                be.sync();
                if (!player.getInventory().add(stored)) {
                    player.drop(stored, false);
                }
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof SingleDisplayBlockEntity inv) {
                Containers.dropContents(level, pos, inv);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }

    public static class SingleDisplayBlockEntity extends DisplayInventoryBlockEntity {
        public SingleDisplayBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.SINGLE_DISPLAY.get(), pos, state, 1);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
