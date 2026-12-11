package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class ToggleOpenBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<ToggleOpenBlock> CODEC = simpleCodec(s -> new ToggleOpenBlock(s, null, VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)));
    private final SoundEvent toggleSound;

    public ToggleOpenBlock(Properties properties, SoundEvent toggleSound, double[]... northBoxes) {
        super(properties, northBoxes);
        this.toggleSound = toggleSound;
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
        if (!level.isClientSide) {
            boolean next = !state.getValue(ModProperties.OPEN);
            level.setBlock(pos, state.setValue(ModProperties.OPEN, next), 3);
            if (toggleSound != null) {
                level.playSound(null, pos, toggleSound, SoundSource.BLOCKS, 0.65f, next ? 1.15f : 0.9f);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
