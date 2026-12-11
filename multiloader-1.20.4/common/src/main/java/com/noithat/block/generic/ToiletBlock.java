package com.noithat.block.generic;

import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import com.noithat.block.SittableBlock;
import com.noithat.entity.SeatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class ToiletBlock extends DirectionalFurnitureBlock implements SittableBlock {

    public ToiletBlock(Properties properties, double[]... northBoxes) {
        super(properties, northBoxes);
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.OPEN);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                boolean next = !state.getValue(ModProperties.OPEN);
                level.setBlock(pos, state.setValue(ModProperties.OPEN, next), 3);
                level.playSound(null, pos, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.7f, 1.3f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return SeatEntity.sit(level, pos, player, getSeatHeight(state), state.getValue(FACING).toYRot());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.44;
    }
}
