package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

public class WeaponRackBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final MapCodec<WeaponRackBlock> CODEC = simpleCodec(WeaponRackBlock::new);

    private static final Map<Direction, VoxelShape> HORIZONTAL_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(1, 2, 13, 15, 14, 16),
            VoxelShapeUtil.box(2, 4, 10, 4, 6, 13),
            VoxelShapeUtil.box(12, 4, 10, 14, 6, 13),
            VoxelShapeUtil.box(2, 10, 10, 4, 12, 13),
            VoxelShapeUtil.box(12, 10, 10, 14, 12, 13)
    );
    private static final Map<Direction, VoxelShape> VERTICAL_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(2, 1, 13, 14, 15, 16),
            VoxelShapeUtil.box(4, 12, 10, 6, 14, 13),
            VoxelShapeUtil.box(10, 12, 10, 12, 14, 13)
    );

    public WeaponRackBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ModProperties.RACK_ORIENTATION, ModProperties.RackOrientation.HORIZONTAL));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ModProperties.RACK_ORIENTATION);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        ModProperties.RackOrientation orientation = ctx.getPlayer() != null && ctx.getPlayer().isShiftKeyDown()
                ? ModProperties.RackOrientation.VERTICAL
                : ModProperties.RackOrientation.HORIZONTAL;
        return this.defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                .setValue(ModProperties.RACK_ORIENTATION, orientation);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(ModProperties.RACK_ORIENTATION) == ModProperties.RackOrientation.VERTICAL
                ? VERTICAL_SHAPES.get(state.getValue(FACING))
                : HORIZONTAL_SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WeaponRackBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || player.isShiftKeyDown()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.getBlockEntity(pos) instanceof WeaponRackBlockEntity rack) {
            for (int i = 0; i < rack.getContainerSize(); i++) {
                if (rack.getItem(i).isEmpty()) {
                    if (!level.isClientSide) {
                        rack.setItem(i, stack.split(1));
                        rack.sync();
                        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 0.7f, 1.15f);
                    }
                    return ItemInteractionResult.sidedSuccess(level.isClientSide);
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WeaponRackBlockEntity rack)) return InteractionResult.PASS;
        if (player.isShiftKeyDown() || rack.isEmpty()) {
            if (!level.isClientSide) {
                ModProperties.RackOrientation next = state.getValue(ModProperties.RACK_ORIENTATION) == ModProperties.RackOrientation.HORIZONTAL
                        ? ModProperties.RackOrientation.VERTICAL
                        : ModProperties.RackOrientation.HORIZONTAL;
                level.setBlock(pos, state.setValue(ModProperties.RACK_ORIENTATION, next), 3);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.6f, 1.2f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        for (int i = rack.getContainerSize() - 1; i >= 0; i--) {
            ItemStack stored = rack.getItem(i);
            if (!stored.isEmpty()) {
                if (!level.isClientSide) {
                    rack.setItem(i, ItemStack.EMPTY);
                    rack.sync();
                    if (!player.getInventory().add(stored)) player.drop(stored, false);
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.0f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof WeaponRackBlockEntity inv) {
                Containers.dropContents(level, pos, inv);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }
}
