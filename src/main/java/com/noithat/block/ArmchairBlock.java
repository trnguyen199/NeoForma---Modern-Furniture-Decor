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
 * Ghế tựa (Armchair) - Pack 1.0
 * Pure BlockState + static JSON model + SeatEntity + 16 dyeable colors.
 */
public class ArmchairBlock extends DirectionalFurnitureBlock implements SittableBlock {

    public static final MapCodec<ArmchairBlock> CODEC = createCodec(ArmchairBlock::new);

    public ArmchairBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(2, 5, 2, 14, 8, 14),   // cushion
                VoxelShapeUtil.box(2, 8, 11, 14, 16, 14), // backrest
                VoxelShapeUtil.box(1, 5, 2, 3, 11, 14),   // left armrest
                VoxelShapeUtil.box(13, 5, 2, 15, 11, 14), // right armrest
                VoxelShapeUtil.box(2, 0, 2, 4, 5, 4),     // front-left leg
                VoxelShapeUtil.box(12, 0, 2, 14, 5, 4),   // front-right leg
                VoxelShapeUtil.box(2, 0, 12, 4, 5, 14),   // back-left leg
                VoxelShapeUtil.box(12, 0, 12, 14, 5, 14)  // back-right leg
        );
        this.setDefaultState(this.getDefaultState().with(ModProperties.COLOR, DyeColor.BROWN));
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
        return 0.48;
    }
}
