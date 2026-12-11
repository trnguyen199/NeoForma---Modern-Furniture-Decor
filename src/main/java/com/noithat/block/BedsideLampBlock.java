package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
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
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * Đèn ngủ (Bedside Lamp) - Pack 1.0
 * Pure BlockState (LIT + COLOR) + static JSON models. Zero BlockEntity lag.
 */
public class BedsideLampBlock extends Block {

    public static final MapCodec<BedsideLampBlock> CODEC = createCodec(BedsideLampBlock::new);

    private static final VoxelShape SHAPE = VoxelShapeUtil.combineRotated(
            net.minecraft.util.math.Direction.NORTH,
            VoxelShapeUtil.box(4, 0, 4, 12, 2, 12),   // ceramic/wood base
            VoxelShapeUtil.box(7, 2, 7, 9, 6, 9),     // brass neck
            VoxelShapeUtil.box(3, 6, 3, 13, 13, 13)   // fabric shade
    );

    public BedsideLampBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState()
                .with(ModProperties.LIT, true)
                .with(ModProperties.COLOR, DyeColor.YELLOW));
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(ModProperties.LIT, ModProperties.COLOR);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, world, pos, player, hand);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean nextLit = !state.get(ModProperties.LIT);
            world.setBlockState(pos, state.with(ModProperties.LIT, nextLit), 3);
            world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.5f, nextLit ? 1.3f : 0.85f);
        }
        return ActionResult.SUCCESS;
    }
}
