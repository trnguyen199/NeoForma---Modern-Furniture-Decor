package com.noithat.block.generic;

import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.DyeableFurnitureHelper;
import com.noithat.block.ModProperties;
import com.noithat.block.SittableBlock;
import com.noithat.entity.SeatEntity;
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

public class DyeableSeatBlock extends DirectionalFurnitureBlock implements SittableBlock {

    private final double seatHeight;

    public DyeableSeatBlock(Properties properties, DyeColor defaultColor, double seatHeight, double[]... northBoxes) {
        super(properties, northBoxes);
        this.seatHeight = seatHeight;
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.COLOR, defaultColor));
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
        return seatHeight;
    }
}
