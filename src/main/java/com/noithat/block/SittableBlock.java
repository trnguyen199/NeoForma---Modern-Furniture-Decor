package com.noithat.block;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Marker interface for furniture blocks that players can sit on via {@link com.noithat.entity.SeatEntity}.
 * When the block is broken or changed, any SeatEntity above it discards automatically.
 */
public interface SittableBlock {

    /**
     * Vertical offset from the block bottom (0.0 .. 1.0) where the player sits.
     */
    default double getSeatHeight(BlockState state) {
        return 0.42;
    }

    /**
     * Allows blocks to verify whether a given state is currently valid for sitting.
     */
    default boolean canSit(World world, BlockPos pos, BlockState state) {
        return true;
    }
}
