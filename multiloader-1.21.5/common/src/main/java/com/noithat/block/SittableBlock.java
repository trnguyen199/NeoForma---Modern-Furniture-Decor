package com.noithat.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface SittableBlock {

    default double getSeatHeight(BlockState state) {
        return 0.42;
    }

    default boolean canSit(Level level, BlockPos pos, BlockState state) {
        return true;
    }
}
