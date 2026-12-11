package com.noithat.block.generic;

import com.noithat.block.DirectionalFurnitureBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SimpleDecorBlock extends DirectionalFurnitureBlock {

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
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (interactSound == null) return InteractionResult.PASS;
        if (!level.isClientSide) {
            float pitch = musicalPitch ? (0.6f + level.random.nextFloat() * 0.9f) : 1.0f;
            level.playSound(null, pos, interactSound, SoundSource.BLOCKS, 0.7f, pitch);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
