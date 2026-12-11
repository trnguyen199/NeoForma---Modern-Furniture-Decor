package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.DyeableFurnitureHelper;
import com.noithat.block.ModProperties;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class DyeableToggleOpenBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<DyeableToggleOpenBlock> CODEC = simpleCodec(s -> new DyeableToggleOpenBlock(s, DyeColor.WHITE, VoxelShapeUtil.box(0, 0, 13, 16, 16, 15)));

    public DyeableToggleOpenBlock(Properties properties, DyeColor defaultColor, double[]... northBoxes) {
        super(properties, northBoxes);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(ModProperties.OPEN, false)
                .setValue(ModProperties.COLOR, defaultColor));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.OPEN, ModProperties.COLOR);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean next = !state.getValue(ModProperties.OPEN);
            level.setBlock(pos, state.setValue(ModProperties.OPEN, next), 3);
            level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.BLOCKS, 0.5f, next ? 1.25f : 0.9f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
