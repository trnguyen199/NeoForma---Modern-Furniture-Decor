package com.noithat.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class DyeableFurnitureHelper {

    private DyeableFurnitureHelper() {}

    public static InteractionResult tryDyeWithItem(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        DyeColor target = stack.get(DataComponents.DYE);
        if (target == null || !state.hasProperty(ModProperties.COLOR)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (state.getValue(ModProperties.COLOR) == target) {
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(ModProperties.COLOR, target), 3);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.85f, 1.05f);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
