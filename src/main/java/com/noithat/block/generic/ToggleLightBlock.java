package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * Pure static 4-way directional block with LIT state (lamps, TVs, stoves, grills, chandeliers).
 */
public class ToggleLightBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<ToggleLightBlock> CODEC = createCodec(
            s -> new ToggleLightBlock(s, null, false, false, new double[]{0, 0, 0, 16, 16, 16}));

    private final SoundEvent toggleSound;
    private final boolean emitSmokeWhenLit;

    public ToggleLightBlock(
            Settings settings, SoundEvent toggleSound, boolean defaultLit, boolean emitSmokeWhenLit, double[]... northBoxes) {
        super(settings, northBoxes);
        this.toggleSound = toggleSound;
        this.emitSmokeWhenLit = emitSmokeWhenLit;
        this.setDefaultState(this.getDefaultState().with(ModProperties.LIT, defaultLit));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.LIT);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean next = !state.get(ModProperties.LIT);
            world.setBlockState(pos, state.with(ModProperties.LIT, next), 3);
            if (toggleSound != null) {
                world.playSound(null, pos, toggleSound, SoundCategory.BLOCKS, 0.55f, next ? 1.25f : 0.85f);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (emitSmokeWhenLit && state.get(ModProperties.LIT) && random.nextInt(4) == 0) {
            world.addParticle(
                    ParticleTypes.SMOKE,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3,
                    pos.getY() + 0.95,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3,
                    0.0, 0.02, 0.0
            );
        }
    }
}
