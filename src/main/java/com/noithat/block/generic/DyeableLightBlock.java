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
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Pure static dyeable + LIT light fixture (e.g., Floor Lamp).
 */
public class DyeableLightBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<DyeableLightBlock> CODEC = createCodec(
            s -> new DyeableLightBlock(s, DyeColor.YELLOW, true, new double[]{4, 0, 4, 12, 24, 12}));

    public DyeableLightBlock(Settings settings, DyeColor defaultColor, boolean defaultLit, double[]... northBoxes) {
        super(settings, northBoxes);
        this.setDefaultState(this.getDefaultState()
                .with(ModProperties.LIT, defaultLit)
                .with(ModProperties.COLOR, defaultColor));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.LIT, ModProperties.COLOR);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, world, pos, player, hand);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean next = !state.get(ModProperties.LIT);
            world.setBlockState(pos, state.with(ModProperties.LIT, next), 3);
            world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.5f, next ? 1.3f : 0.85f);
        }
        return ActionResult.SUCCESS;
    }
}
