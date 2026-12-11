package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class BookshelfBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<BookshelfBlock> CODEC = simpleCodec(BookshelfBlock::new);

    public BookshelfBlock(Properties properties) {
        super(
                properties,
                VoxelShapeUtil.box(0, 0, 2, 16, 1, 16),
                VoxelShapeUtil.box(0, 15, 2, 16, 16, 16),
                VoxelShapeUtil.box(0, 1, 2, 1, 15, 16),
                VoxelShapeUtil.box(15, 1, 2, 16, 15, 16),
                VoxelShapeUtil.box(1, 1, 14, 15, 15, 16),
                VoxelShapeUtil.box(1, 7, 2, 15, 8, 14)
        );
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.BOOKS, 3));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.BOOKS);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.BOOK) || stack.is(Items.WRITABLE_BOOK) || stack.is(Items.WRITTEN_BOOK)) {
            int current = state.getValue(ModProperties.BOOKS);
            if (current < 4) {
                if (!level.isClientSide) {
                    level.setBlock(pos, state.setValue(ModProperties.BOOKS, current + 1), 3);
                    level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_INSERT, SoundSource.BLOCKS, 0.8f, 1.0f);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            int next = (state.getValue(ModProperties.BOOKS) + 1) % 5;
            level.setBlock(pos, state.setValue(ModProperties.BOOKS, next), 3);
            level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.BLOCKS, 0.7f, 1.05f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
