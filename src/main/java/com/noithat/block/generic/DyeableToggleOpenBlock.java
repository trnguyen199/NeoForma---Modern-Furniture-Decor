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
 * Pure static dyeable + open/close block (e.g., Roller Blind).
 */
public class DyeableToggleOpenBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<DyeableToggleOpenBlock> CODEC = createCodec(
            s -> new DyeableToggleOpenBlock(s, DyeColor.WHITE, new double[]{0, 0, 13, 16, 16, 15}));

    public DyeableToggleOpenBlock(Settings settings, DyeColor defaultColor, double[]... northBoxes) {
        super(settings, northBoxes);
        this.setDefaultState(this.getDefaultState()
                .with(ModProperties.OPEN, false)
                .with(ModProperties.COLOR, defaultColor));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.OPEN, ModProperties.COLOR);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, world, pos, player, hand);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean next = !state.get(ModProperties.OPEN);
            world.setBlockState(pos, state.with(ModProperties.OPEN, next), 3);
            world.playSound(null, pos, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.BLOCKS, 0.5f, next ? 1.25f : 0.9f);
        }
        return ActionResult.SUCCESS;
    }
}
