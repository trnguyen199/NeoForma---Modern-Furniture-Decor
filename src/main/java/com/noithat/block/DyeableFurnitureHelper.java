package com.noithat.block;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Shared helper for blocks with {@link ModProperties#COLOR} so vanilla dyes also work directly.
 */
public final class DyeableFurnitureHelper {

    private DyeableFurnitureHelper() {}

    public static ItemActionResult tryDyeWithItem(
            ItemStack stack,
            BlockState state,
            World world,
            BlockPos pos,
            PlayerEntity player,
            Hand hand) {
        if (!(stack.getItem() instanceof DyeItem dyeItem) || !state.contains(ModProperties.COLOR)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        DyeColor target = dyeItem.getColor();
        if (state.get(ModProperties.COLOR) == target) {
            return ItemActionResult.CONSUME;
        }
        if (!world.isClient) {
            world.setBlockState(pos, state.with(ModProperties.COLOR, target), 3);
            world.playSound(null, pos, SoundEvents.ITEM_DYE_USE, SoundCategory.BLOCKS, 0.85f, 1.05f);
            if (!player.isCreative()) {
                stack.decrement(1);
            }
        }
        return ItemActionResult.success(world.isClient);
    }
}
