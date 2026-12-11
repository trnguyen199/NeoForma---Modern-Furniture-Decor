package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Bệ trưng bày xoay (Rotating Display Pedestal) - Pack 1.1
 * Pure client-side rotation inside distance-culled ItemRenderer BER (zero server tick cost).
 */
public class DisplayPedestalBlock extends DirectionalFurnitureBlock implements BlockEntityProvider {

    public static final MapCodec<DisplayPedestalBlock> CODEC = createCodec(DisplayPedestalBlock::new);

    public DisplayPedestalBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(2, 0, 2, 14, 2, 14),  // stepped stone plinth
                VoxelShapeUtil.box(4, 2, 4, 12, 9, 12),  // fluted column
                VoxelShapeUtil.box(2, 9, 2, 14, 11, 14), // top stone cap
                VoxelShapeUtil.box(3, 11, 3, 13, 12, 13) // crimson velvet cushion
        );
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new DisplayPedestalBlockEntity(pos, state);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world.getBlockEntity(pos) instanceof DisplayPedestalBlockEntity pedestal) {
            if (!world.isClient) {
                ItemStack existing = pedestal.getStack(0);
                pedestal.setStack(0, stack.split(1));
                pedestal.sync();
                if (!existing.isEmpty() && !player.getInventory().insertStack(existing)) {
                    player.dropItem(existing, false);
                }
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, SoundCategory.BLOCKS, 0.75f, 1.1f);
            }
            return ItemActionResult.success(world.isClient);
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof DisplayPedestalBlockEntity pedestal) {
            ItemStack stored = pedestal.getStack(0);
            if (!stored.isEmpty()) {
                if (!world.isClient) {
                    pedestal.setStack(0, ItemStack.EMPTY);
                    pedestal.sync();
                    if (!player.getInventory().insertStack(stored)) {
                        player.dropItem(stored, false);
                    }
                    world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_REMOVE_ITEM, SoundCategory.BLOCKS, 0.75f, 1.0f);
                }
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
    }

    @Override
    protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (world.getBlockEntity(pos) instanceof Inventory inv) {
                ItemScatterer.spawn(world, pos, inv);
                world.updateComparators(pos, this);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }
}
