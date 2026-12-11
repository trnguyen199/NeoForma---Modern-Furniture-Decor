package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BedsideLampBlock extends Block {

    public static final MapCodec<BedsideLampBlock> CODEC = simpleCodec(BedsideLampBlock::new);

    private static final VoxelShape SHAPE = VoxelShapeUtil.combineRotated(
            Direction.NORTH,
            VoxelShapeUtil.box(4, 0, 4, 12, 2, 12),
            VoxelShapeUtil.box(7, 2, 7, 9, 6, 9),
            VoxelShapeUtil.box(3, 6, 3, 13, 13, 13)
    );

    public BedsideLampBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ModProperties.LIT, true)
                .setValue(ModProperties.COLOR, DyeColor.YELLOW));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ModProperties.LIT, ModProperties.COLOR);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean nextLit = !state.getValue(ModProperties.LIT);
            level.setBlock(pos, state.setValue(ModProperties.LIT, nextLit), 3);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, nextLit ? 1.3f : 0.85f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
