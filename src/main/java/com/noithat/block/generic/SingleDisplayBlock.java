package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.entity.DisplayInventoryBlockEntity;
import com.noithat.registry.ModBlockEntities;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Reusable single-item display furniture (Shield Rack, Helmet Stand) rendered with distance-culled BER.
 */
public class SingleDisplayBlock extends DirectionalFurnitureBlock implements BlockEntityProvider {

    public static final MapCodec<SingleDisplayBlock> CODEC = createCodec(
            s -> new SingleDisplayBlock(s, true, new double[]{2, 0, 2, 14, 16, 14}));

    private final boolean wallMounted;

    public SingleDisplayBlock(Settings settings, boolean wallMounted, double[]... northBoxes) {
        super(settings, northBoxes);
        this.wallMounted = wallMounted;
    }

    public boolean isWallMounted() {
        return wallMounted;
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SingleDisplayBlockEntity(pos, state);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world.getBlockEntity(pos) instanceof SingleDisplayBlockEntity be) {
            if (!world.isClient) {
                ItemStack prev = be.getStack(0);
                be.setStack(0, stack.split(1));
                be.sync();
                if (!prev.isEmpty() && !player.getInventory().insertStack(prev)) {
                    player.dropItem(prev, false);
                }
                world.playSound(null, pos, SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), SoundCategory.BLOCKS, 0.7f, 1.15f);
            }
            return ItemActionResult.success(world.isClient);
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof SingleDisplayBlockEntity be) {
            ItemStack stored = be.getStack(0);
            if (!stored.isEmpty()) {
                if (!world.isClient) {
                    be.setStack(0, ItemStack.EMPTY);
                    be.sync();
                    if (!player.getInventory().insertStack(stored)) {
                        player.dropItem(stored, false);
                    }
                    world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.6f, 1.0f);
                }
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
    }

    @Override
    protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (world.getBlockEntity(pos) instanceof Inventory inv) {
                ItemScatterer.spawn(world, pos, inv);
                world.updateComparators(pos, this);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }

    public static class SingleDisplayBlockEntity extends DisplayInventoryBlockEntity {
        public SingleDisplayBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.SINGLE_DISPLAY, pos, state, 1);
        }

        @Override
        public int getMaxCountPerStack() {
            return 1;
        }
    }
}
