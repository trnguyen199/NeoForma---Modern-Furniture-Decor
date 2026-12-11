package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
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
 * Đĩa bày thức ăn (Food Plate) - Pack 1.2
 * Displays plated food with a distance-culled ItemRenderer BER; players can eat right off the plate or take it back.
 */
public class FoodPlateBlock extends DirectionalFurnitureBlock implements BlockEntityProvider {

    public static final MapCodec<FoodPlateBlock> CODEC = createCodec(FoodPlateBlock::new);

    public FoodPlateBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(2, 0, 2, 14, 1, 14), // glazed ceramic plate
                VoxelShapeUtil.box(3, 1, 3, 13, 2, 13)  // raised rim
        );
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FoodPlateBlockEntity(pos, state);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (stack.isEmpty() || player.isSneaking()) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world.getBlockEntity(pos) instanceof FoodPlateBlockEntity plate && plate.isEmpty()) {
            if (!world.isClient) {
                plate.setStack(0, stack.split(1));
                plate.sync();
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, SoundCategory.BLOCKS, 0.7f, 1.2f);
            }
            return ItemActionResult.success(world.isClient);
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof FoodPlateBlockEntity plate)) {
            return ActionResult.PASS;
        }
        ItemStack plated = plate.getStack(0);
        if (plated.isEmpty()) {
            return ActionResult.PASS;
        }

        if (!world.isClient) {
            FoodComponent food = plated.get(DataComponentTypes.FOOD);
            if (!player.isSneaking() && food != null && player.canConsume(food.canAlwaysEat())) {
                ItemStack remainder = plated.copy().finishUsing(world, player);
                plate.setStack(0, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
                plate.sync();
            } else {
                plate.setStack(0, ItemStack.EMPTY);
                plate.sync();
                if (!player.getInventory().insertStack(plated)) {
                    player.dropItem(plated, false);
                }
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.6f, 1.1f);
            }
        }
        return ActionResult.SUCCESS;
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
