package com.noithat.item;

import com.noithat.block.ModProperties;
import com.noithat.registry.ModDataComponents;
import com.noithat.util.FurnitureColorUtil;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/**
 * Cọ đổi màu (Paintbrush):
 * - Right-click a dyeable furniture block to repaint its BlockState COLOR (zero BlockEntity needed).
 * - Sneak + Right-click a dyeable furniture block to copy (eyedrop) its color onto the brush.
 * - Right-click in the air to cycle between the 16 interior colors.
 */
public class PaintbrushItem extends Item {

    public PaintbrushItem(Settings settings) {
        super(settings);
    }

    public static DyeColor getColor(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PAINTBRUSH_COLOR, DyeColor.RED);
    }

    public static void setColor(ItemStack stack, DyeColor color) {
        stack.set(ModDataComponents.PAINTBRUSH_COLOR, color);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        DyeColor next = FurnitureColorUtil.nextColor(getColor(stack));
        if (!world.isClient) {
            setColor(stack, next);
            world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_DYE_USE, SoundCategory.PLAYERS, 0.7f, 1.25f);
            user.sendMessage(
                    Text.translatable("item.noithat.paintbrush.switched",
                            Text.translatable(FurnitureColorUtil.getTranslationKey(next)))
                            .formatted(Formatting.GOLD),
                    true
            );
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        BlockState state = world.getBlockState(pos);
        PlayerEntity player = context.getPlayer();
        ItemStack stack = context.getStack();

        if (!state.contains(ModProperties.COLOR)) {
            if (player != null && !world.isClient) {
                DyeColor next = FurnitureColorUtil.nextColor(getColor(stack));
                setColor(stack, next);
                player.sendMessage(
                        Text.translatable("item.noithat.paintbrush.switched",
                                Text.translatable(FurnitureColorUtil.getTranslationKey(next)))
                                .formatted(Formatting.GOLD),
                        true
                );
            }
            return ActionResult.SUCCESS;
        }

        if (player != null && player.isSneaking()) {
            DyeColor picked = state.get(ModProperties.COLOR);
            if (!world.isClient) {
                setColor(stack, picked);
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.6f, 1.3f);
                player.sendMessage(
                        Text.translatable("item.noithat.paintbrush.picked",
                                Text.translatable(FurnitureColorUtil.getTranslationKey(picked)))
                                .formatted(Formatting.AQUA),
                        true
                );
            }
            return ActionResult.SUCCESS;
        }

        DyeColor brushColor = getColor(stack);
        if (state.get(ModProperties.COLOR) != brushColor) {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(ModProperties.COLOR, brushColor), 3);
                world.playSound(null, pos, SoundEvents.ITEM_DYE_USE, SoundCategory.BLOCKS, 0.85f, 1.0f);
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.CONSUME;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        DyeColor color = getColor(stack);
        tooltip.add(Text.translatable("item.noithat.paintbrush.tooltip_color",
                        Text.translatable(FurnitureColorUtil.getTranslationKey(color)))
                .formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("item.noithat.paintbrush.tooltip_hint").formatted(Formatting.DARK_GRAY));
    }
}
