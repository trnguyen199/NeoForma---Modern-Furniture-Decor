package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SimpleDecorBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<SimpleDecorBlock> CODEC = simpleCodec(s -> new SimpleDecorBlock(s, null, VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)));
    private final SoundEvent interactSound;
    private final boolean musicalPitch;

    public SimpleDecorBlock(Properties properties, SoundEvent interactSound, double[]... northBoxes) {
        this(properties, interactSound, false, northBoxes);
    }

    public SimpleDecorBlock(Properties properties, SoundEvent interactSound, boolean musicalPitch, double[]... northBoxes) {
        super(properties, northBoxes);
        this.interactSound = interactSound;
        this.musicalPitch = musicalPitch;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (interactSound == null) return InteractionResult.PASS;
        if (!level.isClientSide) {
            float pitch = musicalPitch ? (0.6f + level.random.nextFloat() * 0.9f) : 1.0f;
            level.playSound(null, pos, interactSound, SoundSource.BLOCKS, 0.7f, pitch);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
