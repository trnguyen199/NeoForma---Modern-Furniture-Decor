package com.noithat.block;

import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FoodPlateBlock extends DirectionalFurnitureBlock implements EntityBlock {

    public FoodPlateBlock(Properties properties) {
        super(
                properties,
                VoxelShapeUtil.box(2, 0, 2, 14, 1, 14),
                VoxelShapeUtil.box(3, 1, 3, 13, 2, 13)
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoodPlateBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FoodPlateBlockEntity plate)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && !player.isShiftKeyDown() && plate.isEmpty()) {
            if (!level.isClientSide) {
                plate.setItem(0, stack.split(1));
                plate.sync();
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7f, 1.2f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        ItemStack plated = plate.getItem(0);
        if (plated.isEmpty()) return InteractionResult.PASS;

        if (!level.isClientSide) {
            FoodProperties food = plated.getItem().getFoodProperties();
            if (!player.isShiftKeyDown() && food != null && player.canEat(food.canAlwaysEat())) {
                ItemStack remainder = plated.copy().finishUsingItem(level, player);
                plate.setItem(0, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
                plate.sync();
            } else {
                plate.setItem(0, ItemStack.EMPTY);
                plate.sync();
                if (!player.getInventory().add(plated)) {
                    player.drop(plated, false);
                }
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof FoodPlateBlockEntity inv) {
                Containers.dropContents(level, pos, inv);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }
}
