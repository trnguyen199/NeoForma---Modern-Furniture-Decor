package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * Lò sưởi (Fireplace) - Pack 1.2
 * Pure BlockState (LIT, FACING) + client-only randomDisplayTick embers/smoke (zero BlockEntity).
 */
public class FireplaceBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<FireplaceBlock> CODEC = createCodec(FireplaceBlock::new);

    public FireplaceBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(0, 0, 2, 16, 2, 16),   // hearth stone
                VoxelShapeUtil.box(0, 2, 3, 4, 13, 16),   // left brick pillar
                VoxelShapeUtil.box(12, 2, 3, 16, 13, 16), // right brick pillar
                VoxelShapeUtil.box(4, 2, 12, 12, 13, 16), // fireback wall
                VoxelShapeUtil.box(0, 13, 1, 16, 16, 16)  // oak mantel shelf
        );
        this.setDefaultState(this.getDefaultState().with(ModProperties.LIT, true));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.LIT);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        boolean lit = state.get(ModProperties.LIT);
        if (!lit && (stack.isOf(Items.FLINT_AND_STEEL) || stack.isOf(Items.FIRE_CHARGE))) {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(ModProperties.LIT, true), 3);
                world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 0.9f, 1.0f);
                if (stack.isOf(Items.FIRE_CHARGE) && !player.isCreative()) {
                    stack.decrement(1);
                }
            }
            return ItemActionResult.success(world.isClient);
        }
        if (lit && stack.isOf(Items.WATER_BUCKET)) {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(ModProperties.LIT, false), 3);
                world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.7f, 1.0f);
            }
            return ItemActionResult.success(world.isClient);
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean nextLit = !state.get(ModProperties.LIT);
            world.setBlockState(pos, state.with(ModProperties.LIT, nextLit), 3);
            world.playSound(null, pos,
                    nextLit ? SoundEvents.ITEM_FLINTANDSTEEL_USE : SoundEvents.BLOCK_FIRE_EXTINGUISH,
                    SoundCategory.BLOCKS, 0.7f, 1.0f);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (!state.get(ModProperties.LIT)) {
            return;
        }
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
            double y = pos.getY() + 0.25 + random.nextDouble() * 0.2;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
            world.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.015, 0.0);
        }
        if (random.nextInt(5) == 0) {
            world.addParticle(
                    ParticleTypes.SMOKE,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2,
                    pos.getY() + 0.45,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2,
                    0.0, 0.025, 0.0
            );
        }
        if (random.nextInt(18) == 0) {
            world.playSound(
                    pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5,
                    SoundEvents.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.BLOCKS,
                    0.5f + random.nextFloat() * 0.3f, 0.8f + random.nextFloat() * 0.4f, false
            );
        }
    }
}
