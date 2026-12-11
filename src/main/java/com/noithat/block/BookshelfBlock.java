package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Kệ sách (Bookshelf) - Pack 1.0
 * Pure BlockState + static JSON models (0..4 book fill levels) — zero BlockEntity lag!
 */
public class BookshelfBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<BookshelfBlock> CODEC = createCodec(BookshelfBlock::new);

    public BookshelfBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(0, 0, 2, 16, 1, 16),   // bottom base
                VoxelShapeUtil.box(0, 15, 2, 16, 16, 16), // top crown
                VoxelShapeUtil.box(0, 1, 2, 1, 15, 16),   // left side
                VoxelShapeUtil.box(15, 1, 2, 16, 15, 16), // right side
                VoxelShapeUtil.box(1, 1, 14, 15, 15, 16), // back board
                VoxelShapeUtil.box(1, 7, 2, 15, 8, 14)    // middle shelf
        );
        this.setDefaultState(this.getDefaultState().with(ModProperties.BOOKS, 3));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.BOOKS);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (stack.isOf(Items.BOOK) || stack.isOf(Items.WRITABLE_BOOK) || stack.isOf(Items.WRITTEN_BOOK)) {
            int current = state.get(ModProperties.BOOKS);
            if (current < 4) {
                if (!world.isClient) {
                    world.setBlockState(pos, state.with(ModProperties.BOOKS, current + 1), 3);
                    world.playSound(null, pos, SoundEvents.BLOCK_CHISELED_BOOKSHELF_INSERT, SoundCategory.BLOCKS, 0.8f, 1.0f);
                }
                return ItemActionResult.success(world.isClient);
            }
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            int next = (state.get(ModProperties.BOOKS) + 1) % 5;
            world.setBlockState(pos, state.with(ModProperties.BOOKS, next), 3);
            world.playSound(null, pos, SoundEvents.BLOCK_CHISELED_BOOKSHELF_PICKUP, SoundCategory.BLOCKS, 0.7f, 1.05f);
        }
        return ActionResult.SUCCESS;
    }
}
