package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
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
 * Bồn rửa (Kitchen Sink) - Pack 1.2
 * Pure BlockState (WATER_FILLED) — zero BlockEntity overhead.
 * Supports toggling water tap and filling/emptying buckets & water bottles.
 */
public class KitchenSinkBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<KitchenSinkBlock> CODEC = createCodec(KitchenSinkBlock::new);

    public KitchenSinkBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(0, 0, 1, 16, 13, 16),  // lower cabinet
                VoxelShapeUtil.box(0, 13, 0, 16, 16, 4),  // front counter lip
                VoxelShapeUtil.box(0, 13, 12, 16, 16, 16),// back counter deck
                VoxelShapeUtil.box(0, 13, 4, 2, 16, 12),  // left rim
                VoxelShapeUtil.box(14, 13, 4, 16, 16, 12),// right rim
                VoxelShapeUtil.box(7, 16, 13, 9, 21, 15)  // gooseneck chrome faucet
        );
        this.setDefaultState(this.getDefaultState().with(ModProperties.WATER_FILLED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.WATER_FILLED);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        boolean filled = state.get(ModProperties.WATER_FILLED);

        if (stack.isOf(Items.BUCKET) && filled) {
            if (!world.isClient) {
                player.setStackInHand(hand, ItemUsage.exchangeStack(stack, player, new ItemStack(Items.WATER_BUCKET)));
                world.setBlockState(pos, state.with(ModProperties.WATER_FILLED, false), 3);
                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 0.8f, 1.0f);
            }
            return ItemActionResult.success(world.isClient);
        }

        if (stack.isOf(Items.WATER_BUCKET) && !filled) {
            if (!world.isClient) {
                if (!player.isCreative()) {
                    player.setStackInHand(hand, ItemUsage.exchangeStack(stack, player, new ItemStack(Items.BUCKET)));
                }
                world.setBlockState(pos, state.with(ModProperties.WATER_FILLED, true), 3);
                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.8f, 1.0f);
            }
            return ItemActionResult.success(world.isClient);
        }

        if (stack.isOf(Items.GLASS_BOTTLE) && filled) {
            if (!world.isClient) {
                ItemStack waterBottle = PotionContentsComponent.createStack(Items.POTION, Potions.WATER);
                player.setStackInHand(hand, ItemUsage.exchangeStack(stack, player, waterBottle));
                world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 0.8f, 1.1f);
            }
            return ItemActionResult.success(world.isClient);
        }

        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean nextFilled = !state.get(ModProperties.WATER_FILLED);
            world.setBlockState(pos, state.with(ModProperties.WATER_FILLED, nextFilled), 3);
            world.playSound(null, pos,
                    nextFilled ? SoundEvents.ITEM_BUCKET_EMPTY : SoundEvents.BLOCK_WATER_AMBIENT,
                    SoundCategory.BLOCKS, 0.6f, nextFilled ? 1.2f : 0.9f);
        }
        return ActionResult.SUCCESS;
    }
}
