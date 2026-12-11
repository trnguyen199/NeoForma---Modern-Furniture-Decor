package com.noithat.block;

import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class ArmchairBlock extends DirectionalFurnitureBlock implements SittableBlock {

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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.COLOR);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult dyed = DyeableFurnitureHelper.tryDyeWithItem(player.getItemInHand(hand), state, level, pos, player);
        if (dyed != InteractionResult.PASS) return dyed;
        return SeatEntity.sit(level, pos, player, getSeatHeight(state), state.getValue(FACING).toYRot());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.48;
    }
}
