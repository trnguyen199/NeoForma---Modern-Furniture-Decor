package com.noithat.block;

import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class KitchenSinkBlock extends DirectionalFurnitureBlock {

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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.WATER_FILLED);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        boolean filled = state.getValue(ModProperties.WATER_FILLED);

        if (stack.is(Items.BUCKET) && filled) {
            if (!level.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
                level.setBlock(pos, state.setValue(ModProperties.WATER_FILLED, false), 3);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.WATER_BUCKET) && !filled) {
            if (!level.isClientSide) {
                if (!player.isCreative()) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                }
                level.setBlock(pos, state.setValue(ModProperties.WATER_FILLED, true), 3);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.GLASS_BOTTLE) && filled) {
            if (!level.isClientSide) {
                ItemStack waterBottle = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, waterBottle));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.1f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            boolean nextFilled = !filled;
            level.setBlock(pos, state.setValue(ModProperties.WATER_FILLED, nextFilled), 3);
            level.playSound(null, pos, nextFilled ? SoundEvents.BUCKET_EMPTY : SoundEvents.WATER_AMBIENT,
                    SoundSource.BLOCKS, 0.6f, nextFilled ? 1.2f : 0.9f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
