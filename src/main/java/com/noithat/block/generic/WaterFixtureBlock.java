package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.ModProperties;
import com.noithat.block.SittableBlock;
import com.noithat.entity.SeatEntity;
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
 * Pure static water fixture (Shower, Bathroom Vanity, Garden Fountain, Bathtub).
 * Zero BlockEntity — supports water toggle and bucket/bottle filling.
 */
public class WaterFixtureBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<WaterFixtureBlock> CODEC = createCodec(
            s -> new WaterFixtureBlock(s, false, new double[]{0, 0, 0, 16, 16, 16}));

    public WaterFixtureBlock(Settings settings, boolean defaultFilled, double[]... northBoxes) {
        super(settings, northBoxes);
        this.setDefaultState(this.getDefaultState().with(ModProperties.WATER_FILLED, defaultFilled));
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
                player.setStackInHand(hand, ItemUsage.exchangeStack(
                        stack, player, PotionContentsComponent.createStack(Items.POTION, Potions.WATER)));
                world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 0.8f, 1.1f);
            }
            return ItemActionResult.success(world.isClient);
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean next = !state.get(ModProperties.WATER_FILLED);
            world.setBlockState(pos, state.with(ModProperties.WATER_FILLED, next), 3);
            world.playSound(null, pos, SoundEvents.BLOCK_WATER_AMBIENT, SoundCategory.BLOCKS, 0.65f, next ? 1.2f : 0.85f);
        }
        return ActionResult.SUCCESS;
    }

    /**
     * Bathtub variant allowing players to both fill/drain water (Sneak+Click) and sit inside (Click).
     */
    public static class BathtubBlock extends WaterFixtureBlock implements SittableBlock {
        public BathtubBlock(Settings settings, double[]... northBoxes) {
            super(settings, true, northBoxes);
        }

        @Override
        protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
            if (player.isSneaking()) {
                return super.onUse(state, world, pos, player, hit);
            }
            return SeatEntity.sit(world, pos, player, getSeatHeight(state), state.get(FACING).asRotation());
        }

        @Override
        public double getSeatHeight(BlockState state) {
            return 0.25;
        }
    }
}
