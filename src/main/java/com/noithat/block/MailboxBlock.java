package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.MailboxBlockEntity;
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
import net.minecraft.world.World;

/**
 * Hòm thư (Mailbox) - Pack 1.1
 * Anyone can deposit mail/packages (raising the red flag via HAS_MAIL BlockState);
 * owner opens the 9-slot inbox GUI.
 */
public class MailboxBlock extends DirectionalFurnitureBlock implements BlockEntityProvider {

    public static final MapCodec<MailboxBlock> CODEC = createCodec(MailboxBlock::new);

    public MailboxBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(6, 0, 6, 10, 9, 10),  // wooden post
                VoxelShapeUtil.box(3, 9, 2, 13, 15, 14)  // iron mailbox housing
        );
        this.setDefaultState(this.getDefaultState().with(ModProperties.HAS_MAIL, false));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.HAS_MAIL);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new MailboxBlockEntity(pos, state);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
        if (!world.isClient && placer instanceof PlayerEntity player
                && world.getBlockEntity(pos) instanceof MailboxBlockEntity mailbox) {
            mailbox.setOwner(player);
        }
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world.getBlockEntity(pos) instanceof MailboxBlockEntity mailbox && !mailbox.isOwner(player)) {
            if (!world.isClient) {
                if (mailbox.depositMail(stack)) {
                    world.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 0.7f, 1.3f);
                    player.sendMessage(Text.translatable("block.noithat.mailbox.sent", mailbox.getOwnerName())
                            .formatted(Formatting.GREEN), true);
                } else {
                    player.sendMessage(Text.translatable("block.noithat.mailbox.full")
                            .formatted(Formatting.RED), true);
                }
            }
            return ItemActionResult.success(world.isClient);
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof MailboxBlockEntity mailbox)) {
            return ActionResult.PASS;
        }
        if (!mailbox.isOwner(player)) {
            if (!world.isClient) {
                player.sendMessage(Text.translatable("block.noithat.mailbox.owner_only", mailbox.getOwnerName())
                        .formatted(Formatting.YELLOW), true);
            }
            return ActionResult.FAIL;
        }
        if (!world.isClient) {
            player.openHandledScreen(mailbox);
        }
        return ActionResult.SUCCESS;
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
