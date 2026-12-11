package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class ToggleLightBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<ToggleLightBlock> CODEC = simpleCodec(s -> new ToggleLightBlock(s, null, false, false, VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)));
    private final SoundEvent toggleSound;
    private final boolean emitSmokeWhenLit;

    public ToggleLightBlock(
            Properties properties, SoundEvent toggleSound, boolean defaultLit, boolean emitSmokeWhenLit, double[]... northBoxes) {
        super(properties, northBoxes);
        this.toggleSound = toggleSound;
        this.emitSmokeWhenLit = emitSmokeWhenLit;
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.LIT, defaultLit));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.LIT);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean next = !state.getValue(ModProperties.LIT);
            level.setBlock(pos, state.setValue(ModProperties.LIT, next), 3);
            if (toggleSound != null) {
                level.playSound(null, pos, toggleSound, SoundSource.BLOCKS, 0.55f, next ? 1.25f : 0.85f);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (emitSmokeWhenLit && state.getValue(ModProperties.LIT) && random.nextInt(4) == 0) {
            level.addParticle(
                    ParticleTypes.SMOKE,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3,
                    pos.getY() + 0.95,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3,
                    0.0, 0.02, 0.0
            );
        }
    }
}
