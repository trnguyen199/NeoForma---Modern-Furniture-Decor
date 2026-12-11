package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class ArmchairBlock extends DirectionalFurnitureBlock implements SittableBlock {

    public static final MapCodec<ArmchairBlock> CODEC = simpleCodec(ArmchairBlock::new);

    public ArmchairBlock(Properties properties) {
        super(
                properties,
                VoxelShapeUtil.box(2, 5, 2, 14, 8, 14),
                VoxelShapeUtil.box(2, 8, 11, 14, 16, 14),
                VoxelShapeUtil.box(1, 5, 2, 3, 11, 14),
                VoxelShapeUtil.box(13, 5, 2, 15, 11, 14),
                VoxelShapeUtil.box(2, 0, 2, 4, 5, 4),
                VoxelShapeUtil.box(12, 0, 2, 14, 5, 4),
                VoxelShapeUtil.box(2, 0, 12, 4, 5, 14),
                VoxelShapeUtil.box(12, 0, 12, 14, 5, 14)
        );
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.COLOR, DyeColor.BROWN));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.COLOR);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return SeatEntity.sit(level, pos, player, getSeatHeight(state), state.getValue(FACING).toYRot());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.48;
    }
}
