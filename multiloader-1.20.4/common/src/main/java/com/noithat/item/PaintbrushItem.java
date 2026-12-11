package com.noithat.item;

import com.noithat.block.ModProperties;
import com.noithat.util.FurnitureColorUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Cọ đổi màu (Paintbrush) for 1.20.1 (persists color in ItemStack CompoundTag).
 */
public class PaintbrushItem extends Item {

    private static final String TAG_COLOR = "BrushColor";

    public PaintbrushItem(Properties properties) {
        super(properties);
    }

    public static DyeColor getColor(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(TAG_COLOR)) {
            return DyeColor.byId(tag.getInt(TAG_COLOR));
        }
        return DyeColor.RED;
    }

    public static void setColor(ItemStack stack, DyeColor color) {
        stack.getOrCreateTag().putInt(TAG_COLOR, color.getId());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DyeColor next = FurnitureColorUtil.nextColor(getColor(stack));
        if (!level.isClientSide) {
            setColor(stack, next);
            level.playSound(null, player.blockPosition(), SoundEvents.DYE_USE, SoundSource.PLAYERS, 0.7f, 1.25f);
            player.displayClientMessage(
                    Component.translatable("item.noithat.paintbrush.switched",
                                    Component.translatable(FurnitureColorUtil.getTranslationKey(next)))
                            .withStyle(ChatFormatting.GOLD),
                    true
            );
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (!state.hasProperty(ModProperties.COLOR)) {
            if (player != null && !level.isClientSide) {
                DyeColor next = FurnitureColorUtil.nextColor(getColor(stack));
                setColor(stack, next);
                player.displayClientMessage(
                        Component.translatable("item.noithat.paintbrush.switched",
                                        Component.translatable(FurnitureColorUtil.getTranslationKey(next)))
                                .withStyle(ChatFormatting.GOLD),
                        true
                );
            }
            return InteractionResult.SUCCESS;
        }

        if (player != null && player.isShiftKeyDown()) {
            DyeColor picked = state.getValue(ModProperties.COLOR);
            if (!level.isClientSide) {
                setColor(stack, picked);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6f, 1.3f);
                player.displayClientMessage(
                        Component.translatable("item.noithat.paintbrush.picked",
                                        Component.translatable(FurnitureColorUtil.getTranslationKey(picked)))
                                .withStyle(ChatFormatting.AQUA),
                        true
                );
            }
            return InteractionResult.SUCCESS;
        }

        DyeColor brushColor = getColor(stack);
        if (state.getValue(ModProperties.COLOR) != brushColor) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(ModProperties.COLOR, brushColor), 3);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.85f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        DyeColor color = getColor(stack);
        tooltip.add(Component.translatable("item.noithat.paintbrush.tooltip_color",
                        Component.translatable(FurnitureColorUtil.getTranslationKey(color)))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.noithat.paintbrush.tooltip_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
