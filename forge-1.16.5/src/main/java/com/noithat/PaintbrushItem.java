package com.noithat;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

public class PaintbrushItem extends Item {
    public PaintbrushItem(Properties props) {
        super(props);
    }

    public static DyeColor getColor(ItemStack stack) {
        if (stack.hasTag() && stack.getTag().contains("Color")) {
            return DyeColor.byId(stack.getTag().getInt("Color"));
        }
        return DyeColor.RED;
    }

    public static void setColor(ItemStack stack, DyeColor color) {
        stack.getOrCreateTag().putInt("Color", color.getId());
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            DyeColor next = DyeColor.byId((getColor(stack).getId() + 1) % 16);
            setColor(stack, next);
            if (!level.isClientSide) {
                player.displayClientMessage(new TranslationTextComponent("color.minecraft." + next.getName()), true);
                level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK, SoundCategory.PLAYERS, 0.5f, 1.2f);
            }
            return ActionResult.sidedSuccess(stack, level.isClientSide);
        }
        return ActionResult.pass(stack);
    }

    @Override
    public ActionResultType useOn(ItemUseContext ctx) {
        World level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.hasProperty(ModProperties.COLOR)) {
            DyeColor target = getColor(ctx.getItemInHand());
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(ModProperties.COLOR, target), 3);
                level.playSound(null, pos, SoundEvents.SLIME_SQUISH_SMALL, SoundCategory.BLOCKS, 0.7f, 1.2f);
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }
        return ActionResultType.PASS;
    }
}
