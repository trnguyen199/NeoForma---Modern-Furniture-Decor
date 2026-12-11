package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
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

public class DisplayPedestalBlock extends DirectionalFurnitureBlock implements EntityBlock {

    public static final MapCodec<DisplayPedestalBlock> CODEC = simpleCodec(DisplayPedestalBlock::new);

    public DisplayPedestalBlock(Properties properties) {
        super(
                properties,
                VoxelShapeUtil.box(2, 0, 2, 14, 2, 14),
                VoxelShapeUtil.box(4, 2, 4, 12, 9, 12),
                VoxelShapeUtil.box(2, 9, 2, 14, 11, 14),
                VoxelShapeUtil.box(3, 11, 3, 13, 12, 13)
        );
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DisplayPedestalBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.getBlockEntity(pos) instanceof DisplayPedestalBlockEntity pedestal) {
            if (!level.isClientSide) {
                ItemStack existing = pedestal.getItem(0);
                pedestal.setItem(0, stack.split(1));
                pedestal.sync();
                if (!existing.isEmpty() && !player.getInventory().add(existing)) player.drop(existing, false);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75f, 1.1f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof DisplayPedestalBlockEntity pedestal) {
            ItemStack stored = pedestal.getItem(0);
            if (!stored.isEmpty()) {
                if (!level.isClientSide) {
                    pedestal.setItem(0, ItemStack.EMPTY);
                    pedestal.sync();
                    if (!player.getInventory().add(stored)) player.drop(stored, false);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.75f, 1.0f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof DisplayPedestalBlockEntity inv) {
                Containers.dropContents(level, pos, inv);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }
}
