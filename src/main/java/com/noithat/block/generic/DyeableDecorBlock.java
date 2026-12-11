package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.DyeableFurnitureHelper;
import com.noithat.block.ModProperties;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Pure static 4-way directional dyeable decor block (zero BlockEntity, 16 colors via BlockState).
 */
public class DyeableDecorBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<DyeableDecorBlock> CODEC = createCodec(
            s -> new DyeableDecorBlock(s, DyeColor.WHITE, new double[]{0, 0, 0, 16, 16, 16}));

    public DyeableDecorBlock(Settings settings, DyeColor defaultColor, double[]... northBoxes) {
        super(settings, northBoxes);
        this.setDefaultState(this.getDefaultState().with(ModProperties.COLOR, defaultColor));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.COLOR);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, world, pos, player, hand);
    }
}
