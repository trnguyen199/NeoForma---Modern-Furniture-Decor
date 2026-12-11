package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

import java.util.Map;

/**
 * Rèm cửa (Curtain) - Pack 1.0
 * Pure BlockState (OPEN, SIDE, COLOR, FACING) + static JSON models.
 * Open curtains have an empty collision box so players walk straight through doorways.
 */
public class CurtainBlock extends HorizontalFacingBlock {

    public static final MapCodec<CurtainBlock> CODEC = createCodec(CurtainBlock::new);

    private static final Map<Direction, VoxelShape> CLOSED_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14, 12, 16, 16, 15), // rod
            VoxelShapeUtil.box(0, 0, 13, 16, 14, 15)   // full drape
    );

    private static final Map<Direction, VoxelShape> OPEN_SINGLE_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14, 12, 16, 16, 15), // rod
            VoxelShapeUtil.box(0, 0, 12, 4, 14, 15),   // left gathered fold
            VoxelShapeUtil.box(12, 0, 12, 16, 14, 15)  // right gathered fold
    );

    private static final Map<Direction, VoxelShape> OPEN_LEFT_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14, 12, 16, 16, 15),
            VoxelShapeUtil.box(0, 0, 12, 5, 14, 15)
    );

    private static final Map<Direction, VoxelShape> OPEN_RIGHT_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14, 12, 16, 16, 15),
            VoxelShapeUtil.box(11, 0, 12, 16, 14, 15)
    );

    public CurtainBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(ModProperties.OPEN, false)
                .with(ModProperties.CURTAIN_SIDE, ModProperties.CurtainSide.SINGLE)
                .with(ModProperties.COLOR, DyeColor.WHITE));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ModProperties.OPEN, ModProperties.CURTAIN_SIDE, ModProperties.COLOR);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        Direction facing = ctx.getHorizontalPlayerFacing().getOpposite();
        BlockState state = this.getDefaultState().with(FACING, facing);
        return state.with(ModProperties.CURTAIN_SIDE, computeSide(ctx.getWorld(), ctx.getBlockPos(), facing));
    }

    @Override
    protected BlockState getStateForNeighborUpdate(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            WorldAccess world,
            BlockPos pos,
            BlockPos neighborPos) {
        Direction facing = state.get(FACING);
        if (direction == facing.rotateYCounterclockwise() || direction == facing.rotateYClockwise()) {
            return state.with(ModProperties.CURTAIN_SIDE, computeSide(world, pos, facing));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    private ModProperties.CurtainSide computeSide(BlockView world, BlockPos pos, Direction facing) {
        BlockState left = world.getBlockState(pos.offset(facing.rotateYCounterclockwise()));
        BlockState right = world.getBlockState(pos.offset(facing.rotateYClockwise()));
        boolean hasLeft = left.isOf(this) && left.get(FACING) == facing;
        boolean hasRight = right.isOf(this) && right.get(FACING) == facing;
        if (hasRight && !hasLeft) {
            return ModProperties.CurtainSide.LEFT;
        }
        if (hasLeft && !hasRight) {
            return ModProperties.CurtainSide.RIGHT;
        }
        return ModProperties.CurtainSide.SINGLE;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        Direction facing = state.get(FACING);
        if (!state.get(ModProperties.OPEN)) {
            return CLOSED_SHAPES.get(facing);
        }
        return switch (state.get(ModProperties.CURTAIN_SIDE)) {
            case LEFT -> OPEN_LEFT_SHAPES.get(facing);
            case RIGHT -> OPEN_RIGHT_SHAPES.get(facing);
            case SINGLE -> OPEN_SINGLE_SHAPES.get(facing);
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, world, pos, player, hand);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean nextOpen = !state.get(ModProperties.OPEN);
            world.setBlockState(pos, state.with(ModProperties.OPEN, nextOpen), 3);
            Direction facing = state.get(FACING);
            toggleNeighborIfPaired(world, pos.offset(facing.rotateYCounterclockwise()), facing, nextOpen);
            toggleNeighborIfPaired(world, pos.offset(facing.rotateYClockwise()), facing, nextOpen);
            world.playSound(null, pos, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.BLOCKS, 0.55f, nextOpen ? 1.2f : 0.9f);
        }
        return ActionResult.SUCCESS;
    }

    private void toggleNeighborIfPaired(World world, BlockPos neighborPos, Direction facing, boolean nextOpen) {
        BlockState neighbor = world.getBlockState(neighborPos);
        if (neighbor.isOf(this) && neighbor.get(FACING) == facing && neighbor.get(ModProperties.OPEN) != nextOpen) {
            world.setBlockState(neighborPos, neighbor.with(ModProperties.OPEN, nextOpen), 3);
        }
    }
}
