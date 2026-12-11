package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import com.noithat.block.SittableBlock;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class ToiletBlock extends DirectionalFurnitureBlock implements SittableBlock {

    public static final MapCodec<ToiletBlock> CODEC = simpleCodec(s -> new ToiletBlock(s, VoxelShapeUtil.box(3, 0, 2, 13, 14, 15)));

    public ToiletBlock(Properties properties, double[]... northBoxes) {
        super(properties, northBoxes);
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.OPEN, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.OPEN);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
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
