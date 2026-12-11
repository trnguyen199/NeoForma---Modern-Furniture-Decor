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

public class GardenSwingBlock extends DirectionalFurnitureBlock implements SittableBlock {

    public GardenSwingBlock(Properties properties) {
        super(
                properties,
                VoxelShapeUtil.box(0, 0, 2, 2, 22, 4),
                VoxelShapeUtil.box(0, 0, 12, 2, 22, 14),
                VoxelShapeUtil.box(14, 0, 2, 16, 22, 4),
                VoxelShapeUtil.box(14, 0, 12, 16, 22, 14),
                VoxelShapeUtil.box(0, 20, 6, 16, 23, 10),
                VoxelShapeUtil.box(3, 5, 5, 13, 8, 11)
        );
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.COLOR, DyeColor.GREEN));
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
        return 0.45;
    }
}
