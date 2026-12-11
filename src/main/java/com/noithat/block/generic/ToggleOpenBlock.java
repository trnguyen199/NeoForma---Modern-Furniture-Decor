package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Pure static 4-way directional block with OPEN boolean state (shutters, trash bins, jewelry boxes, cabinets).
 */
public class ToggleOpenBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<ToggleOpenBlock> CODEC = createCodec(
            s -> new ToggleOpenBlock(s, null, new double[]{0, 0, 0, 16, 16, 16}));

    private final SoundEvent toggleSound;

    public ToggleOpenBlock(Settings settings, SoundEvent toggleSound, double[]... northBoxes) {
        super(settings, northBoxes);
        this.toggleSound = toggleSound;
        this.setDefaultState(this.getDefaultState().with(ModProperties.OPEN, false));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.OPEN);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean next = !state.get(ModProperties.OPEN);
            world.setBlockState(pos, state.with(ModProperties.OPEN, next), 3);
            if (toggleSound != null) {
                world.playSound(null, pos, toggleSound, SoundCategory.BLOCKS, 0.65f, next ? 1.15f : 0.9f);
            }
        }
        return ActionResult.SUCCESS;
    }
}
