package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Xích đu (Garden Swing) - Pack 1.2
 * Pure BlockState + static JSON model + SeatEntity + 16 dyeable cushion colors.
 */
public class GardenSwingBlock extends DirectionalFurnitureBlock implements SittableBlock {

    public static final MapCodec<GardenSwingBlock> CODEC = createCodec(GardenSwingBlock::new);

    public GardenSwingBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(0, 0, 2, 2, 22, 4),    // left front post
                VoxelShapeUtil.box(0, 0, 12, 2, 22, 14),  // left back post
                VoxelShapeUtil.box(14, 0, 2, 16, 22, 4),  // right front post
                VoxelShapeUtil.box(14, 0, 12, 16, 22, 14),// right back post
                VoxelShapeUtil.box(0, 20, 6, 16, 23, 10), // overhead timber beam
                VoxelShapeUtil.box(3, 5, 5, 13, 8, 11)    // hanging swing seat & cushion
        );
        this.setDefaultState(this.getDefaultState().with(ModProperties.COLOR, DyeColor.GREEN));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.COLOR);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, world, pos, player, hand);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        return SeatEntity.sit(world, pos, player, getSeatHeight(state), state.get(FACING).asRotation());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.45;
    }
}
