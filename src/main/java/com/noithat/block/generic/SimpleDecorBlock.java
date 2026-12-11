package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Pure static 4-way directional decor block (zero BlockEntity).
 */
public class SimpleDecorBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<SimpleDecorBlock> CODEC = createCodec(s -> new SimpleDecorBlock(s, null, new double[]{0, 0, 0, 16, 16, 16}));

    private final SoundEvent interactSound;
    private final boolean musicalPitch;

    public SimpleDecorBlock(Settings settings, SoundEvent interactSound, double[]... northBoxes) {
        this(settings, interactSound, false, northBoxes);
    }

    public SimpleDecorBlock(Settings settings, SoundEvent interactSound, boolean musicalPitch, double[]... northBoxes) {
        super(settings, northBoxes);
        this.interactSound = interactSound;
        this.musicalPitch = musicalPitch;
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (interactSound == null) {
            return ActionResult.PASS;
        }
        if (!world.isClient) {
            float pitch = musicalPitch ? (0.6f + world.random.nextFloat() * 0.9f) : 1.0f;
            world.playSound(null, pos, interactSound, SoundCategory.BLOCKS, 0.7f, pitch);
        }
        return ActionResult.SUCCESS;
    }
}
