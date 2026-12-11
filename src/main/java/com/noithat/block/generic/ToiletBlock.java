package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import com.noithat.block.SittableBlock;
import com.noithat.entity.SeatEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Porcelain Toilet block (zero BlockEntity): Click to sit, Sneak+Click to open/close lid + flush sound.
 */
public class ToiletBlock extends DirectionalFurnitureBlock implements SittableBlock {

    public static final MapCodec<ToiletBlock> CODEC = createCodec(
            s -> new ToiletBlock(s, new double[]{3, 0, 2, 13, 14, 15}));

    public ToiletBlock(Settings settings, double[]... northBoxes) {
        super(settings, northBoxes);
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
        if (player.isSneaking()) {
            if (!world.isClient) {
                boolean next = !state.get(ModProperties.OPEN);
                world.setBlockState(pos, state.with(ModProperties.OPEN, next), 3);
                world.playSound(null, pos, SoundEvents.BLOCK_WATER_AMBIENT, SoundCategory.BLOCKS, 0.7f, 1.3f);
            }
            return ActionResult.SUCCESS;
        }
        return SeatEntity.sit(world, pos, player, getSeatHeight(state), state.get(FACING).asRotation());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.44;
    }
}
