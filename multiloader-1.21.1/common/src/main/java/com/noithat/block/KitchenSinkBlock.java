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
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class KitchenSinkBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<KitchenSinkBlock> CODEC = simpleCodec(KitchenSinkBlock::new);

    public KitchenSinkBlock(Properties properties) {
        super(
                properties,
                VoxelShapeUtil.box(0, 0, 1, 16, 13, 16),
                VoxelShapeUtil.box(0, 13, 0, 16, 16, 4),
                VoxelShapeUtil.box(0, 13, 12, 16, 16, 16),
                VoxelShapeUtil.box(0, 13, 4, 2, 16, 12),
                VoxelShapeUtil.box(14, 13, 4, 16, 16, 12),
                VoxelShapeUtil.box(7, 16, 13, 9, 21, 15)
        );
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.WATER_FILLED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.WATER_FILLED);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean filled = state.getValue(ModProperties.WATER_FILLED);
        if (stack.is(Items.BUCKET) && filled) {
            if (!level.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
                level.setBlock(pos, state.setValue(ModProperties.WATER_FILLED, false), 3);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.WATER_BUCKET) && !filled) {
            if (!level.isClientSide) {
                if (!player.isCreative()) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                }
                level.setBlock(pos, state.setValue(ModProperties.WATER_FILLED, true), 3);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.GLASS_BOTTLE) && filled) {
            if (!level.isClientSide) {
                ItemStack waterBottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, waterBottle));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.1f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean nextFilled = !state.getValue(ModProperties.WATER_FILLED);
            level.setBlock(pos, state.setValue(ModProperties.WATER_FILLED, nextFilled), 3);
            level.playSound(null, pos, nextFilled ? SoundEvents.BUCKET_EMPTY : SoundEvents.WATER_AMBIENT,
                    SoundSource.BLOCKS, 0.6f, nextFilled ? 1.2f : 0.9f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
