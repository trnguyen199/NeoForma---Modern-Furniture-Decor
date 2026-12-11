package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class LockedShowcaseBlock extends DirectionalFurnitureBlock implements EntityBlock {

    public static final MapCodec<LockedShowcaseBlock> CODEC = simpleCodec(LockedShowcaseBlock::new);

    public LockedShowcaseBlock(Properties properties) {
        super(
                properties,
                VoxelShapeUtil.box(1, 0, 1, 15, 5, 15),
                VoxelShapeUtil.box(2, 5, 2, 14, 15, 14),
                VoxelShapeUtil.box(1, 15, 1, 15, 16, 15)
        );
        this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.LOCKED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.LOCKED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LockedShowcaseBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity showcase) {
            showcase.setOwner(player);
        }
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (state.getValue(ModProperties.LOCKED)
                && level.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity showcase
                && !showcase.isOwner(player)) {
            return 0.0f;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || player.isShiftKeyDown()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity showcase)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (state.getValue(ModProperties.LOCKED) && !showcase.isOwner(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("block.noithat.locked_showcase.locked_by", showcase.getOwnerName())
                        .withStyle(ChatFormatting.RED), true);
            }
            return ItemInteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            ItemStack prev = showcase.getItem(0);
            showcase.setItem(0, stack.split(1));
            showcase.sync();
            if (!prev.isEmpty() && !player.getInventory().add(prev)) player.drop(prev, false);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7f, 1.15f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity showcase)) return InteractionResult.PASS;
        boolean locked = state.getValue(ModProperties.LOCKED);

        if (player.isShiftKeyDown()) {
            if (!showcase.isOwner(player)) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("block.noithat.locked_showcase.locked_by", showcase.getOwnerName())
                            .withStyle(ChatFormatting.RED), true);
                }
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                boolean nextLocked = !locked;
                level.setBlock(pos, state.setValue(ModProperties.LOCKED, nextLocked), 3);
                level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.7f, nextLocked ? 1.0f : 1.3f);
                player.displayClientMessage(Component.translatable(
                                nextLocked ? "block.noithat.locked_showcase.now_locked" : "block.noithat.locked_showcase.now_unlocked")
                        .withStyle(nextLocked ? ChatFormatting.GOLD : ChatFormatting.GREEN), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (locked && !showcase.isOwner(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("block.noithat.locked_showcase.locked_by", showcase.getOwnerName())
                        .withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.FAIL;
        }

        ItemStack stored = showcase.getItem(0);
        if (!stored.isEmpty()) {
            if (!level.isClientSide) {
                showcase.setItem(0, ItemStack.EMPTY);
                showcase.sync();
                if (!player.getInventory().add(stored)) player.drop(stored, false);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.7f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity inv) {
                Containers.dropContents(level, pos, inv);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }
}
