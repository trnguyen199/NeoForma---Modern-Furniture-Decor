package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * Tủ kính khóa (Locked Showcase) - Pack 1.1
 * Protects exhibited treasures. Owner can Sneak + Empty Hand to lock/unlock.
 */
public class LockedShowcaseBlock extends DirectionalFurnitureBlock implements BlockEntityProvider {

    public static final MapCodec<LockedShowcaseBlock> CODEC = createCodec(LockedShowcaseBlock::new);

    public LockedShowcaseBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(1, 0, 1, 15, 5, 15),   // dark wood cabinet base
                VoxelShapeUtil.box(2, 5, 2, 14, 15, 14),  // glass display dome
                VoxelShapeUtil.box(1, 15, 1, 15, 16, 15)  // brass-trimmed cap
        );
        this.setDefaultState(this.getDefaultState().with(ModProperties.LOCKED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.LOCKED);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new LockedShowcaseBlockEntity(pos, state);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
        if (!world.isClient && placer instanceof PlayerEntity player
                && world.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity showcase) {
            showcase.setOwner(player);
        }
    }

    @Override
    protected float calcBlockBreakingDelta(BlockState state, PlayerEntity player, BlockView world, BlockPos pos) {
        if (state.get(ModProperties.LOCKED)
                && world.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity showcase
                && !showcase.isOwner(player)) {
            return 0.0f;
        }
        return super.calcBlockBreakingDelta(state, player, world, pos);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (stack.isEmpty() || player.isSneaking()) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(world.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity showcase)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (state.get(ModProperties.LOCKED) && !showcase.isOwner(player)) {
            if (!world.isClient) {
                player.sendMessage(Text.translatable("block.noithat.locked_showcase.locked_by", showcase.getOwnerName())
                        .formatted(Formatting.RED), true);
            }
            return ItemActionResult.FAIL;
        }
        if (!world.isClient) {
            ItemStack prev = showcase.getStack(0);
            showcase.setStack(0, stack.split(1));
            showcase.sync();
            if (!prev.isEmpty() && !player.getInventory().insertStack(prev)) {
                player.dropItem(prev, false);
            }
            world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, SoundCategory.BLOCKS, 0.7f, 1.15f);
        }
        return ItemActionResult.success(world.isClient);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof LockedShowcaseBlockEntity showcase)) {
            return ActionResult.PASS;
        }
        boolean locked = state.get(ModProperties.LOCKED);

        if (player.isSneaking()) {
            if (!showcase.isOwner(player)) {
                if (!world.isClient) {
                    player.sendMessage(Text.translatable("block.noithat.locked_showcase.locked_by", showcase.getOwnerName())
                            .formatted(Formatting.RED), true);
                }
                return ActionResult.FAIL;
            }
            if (!world.isClient) {
                boolean nextLocked = !locked;
                world.setBlockState(pos, state.with(ModProperties.LOCKED, nextLocked), 3);
                world.playSound(null, pos, SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 0.7f, nextLocked ? 1.0f : 1.3f);
                player.sendMessage(Text.translatable(
                        nextLocked ? "block.noithat.locked_showcase.now_locked" : "block.noithat.locked_showcase.now_unlocked")
                        .formatted(nextLocked ? Formatting.GOLD : Formatting.GREEN), true);
            }
            return ActionResult.SUCCESS;
        }

        if (locked && !showcase.isOwner(player)) {
            if (!world.isClient) {
                player.sendMessage(Text.translatable("block.noithat.locked_showcase.locked_by", showcase.getOwnerName())
                        .formatted(Formatting.RED), true);
            }
            return ActionResult.FAIL;
        }

        ItemStack stored = showcase.getStack(0);
        if (!stored.isEmpty()) {
            if (!world.isClient) {
                showcase.setStack(0, ItemStack.EMPTY);
                showcase.sync();
                if (!player.getInventory().insertStack(stored)) {
                    player.dropItem(stored, false);
                }
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_REMOVE_ITEM, SoundCategory.BLOCKS, 0.7f, 1.0f);
            }
            return ActionResult.SUCCESS;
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
}
