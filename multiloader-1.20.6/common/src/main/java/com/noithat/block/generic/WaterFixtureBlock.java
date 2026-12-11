package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import com.noithat.block.SittableBlock;
import com.noithat.entity.SeatEntity;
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

public class WaterFixtureBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<WaterFixtureBlock> CODEC = simpleCodec(s -> new WaterFixtureBlock(s, false, VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)));

    public WaterFixtureBlock(Properties properties, boolean defaultFilled, double[]... northBoxes) {
        super(properties, northBoxes);
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.WATER_FILLED, defaultFilled));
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
                player.setItemInHand(hand, ItemUtils.createFilledResult(
                        stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.1f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean next = !state.getValue(ModProperties.WATER_FILLED);
            level.setBlock(pos, state.setValue(ModProperties.WATER_FILLED, next), 3);
            level.playSound(null, pos, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.65f, next ? 1.2f : 0.85f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static class BathtubBlock extends WaterFixtureBlock implements SittableBlock {
        public BathtubBlock(Properties properties, double[]... northBoxes) {
            super(properties, true, northBoxes);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player.isShiftKeyDown()) {
                return super.useWithoutItem(state, level, pos, player, hit);
            }
            return SeatEntity.sit(level, pos, player, getSeatHeight(state), state.getValue(FACING).toYRot());
        }

        @Override
        public double getSeatHeight(BlockState state) {
            return 0.25;
        }
    }
}
