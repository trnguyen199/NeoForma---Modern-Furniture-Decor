package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.entity.DisplayInventoryBlockEntity;
import com.noithat.registry.ModBlockEntities;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SingleDisplayBlock extends DirectionalFurnitureBlock implements EntityBlock {

    public static final MapCodec<SingleDisplayBlock> CODEC = simpleCodec(s -> new SingleDisplayBlock(s, true, VoxelShapeUtil.box(2, 0, 2, 14, 16, 14)));
    private final boolean wallMounted;

    public SingleDisplayBlock(Properties properties, boolean wallMounted, double[]... northBoxes) {
        super(properties, northBoxes);
        this.wallMounted = wallMounted;
    }

    public boolean isWallMounted() {
        return wallMounted;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SingleDisplayBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.getBlockEntity(pos) instanceof SingleDisplayBlockEntity be) {
            if (!level.isClientSide) {
                ItemStack prev = be.getItem(0);
                be.setItem(0, stack.split(1));
                be.sync();
                if (!prev.isEmpty() && !player.getInventory().add(prev)) player.drop(prev, false);
                level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 0.7f, 1.15f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof SingleDisplayBlockEntity be) {
            ItemStack stored = be.getItem(0);
            if (!stored.isEmpty()) {
                if (!level.isClientSide) {
                    be.setItem(0, ItemStack.EMPTY);
                    be.sync();
                    if (!player.getInventory().add(stored)) player.drop(stored, false);
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.0f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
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
