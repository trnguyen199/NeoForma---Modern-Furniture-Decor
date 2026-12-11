package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

import java.util.EnumMap;
import java.util.Map;

/**
 * Sofa tự nối (Auto-Connecting Sofa) - Pack 1.0
 * Pure BlockState + static JSON models + SeatEntity + 16 dyeable colors.
 */
public class SofaBlock extends HorizontalFacingBlock implements SittableBlock {

    public static final MapCodec<SofaBlock> CODEC = createCodec(SofaBlock::new);

    private static final Map<ModProperties.SofaShape, Map<Direction, VoxelShape>> SHAPES = new EnumMap<>(ModProperties.SofaShape.class);

    static {
        double[] baseSeat = VoxelShapeUtil.box(0, 2, 1, 16, 7, 15);
        double[] backNorth = VoxelShapeUtil.box(0, 7, 12, 16, 15, 16);
        double[] armLeft = VoxelShapeUtil.box(0, 2, 1, 3, 11, 15);
        double[] armRight = VoxelShapeUtil.box(13, 2, 1, 16, 11, 15);
        double[] legsSingle = VoxelShapeUtil.box(1, 0, 2, 3, 2, 4);
        double[] legsSingle2 = VoxelShapeUtil.box(13, 0, 2, 15, 2, 4);
        double[] legsBack1 = VoxelShapeUtil.box(1, 0, 13, 3, 2, 15);
        double[] legsBack2 = VoxelShapeUtil.box(13, 0, 13, 15, 2, 15);

        SHAPES.put(ModProperties.SofaShape.SINGLE, VoxelShapeUtil.buildHorizontalShapes(
                baseSeat, backNorth, armLeft, armRight, legsSingle, legsSingle2, legsBack1, legsBack2));
        SHAPES.put(ModProperties.SofaShape.LEFT, VoxelShapeUtil.buildHorizontalShapes(
                baseSeat, backNorth, armLeft, legsSingle, legsBack1));
        SHAPES.put(ModProperties.SofaShape.RIGHT, VoxelShapeUtil.buildHorizontalShapes(
                baseSeat, backNorth, armRight, legsSingle2, legsBack2));
        SHAPES.put(ModProperties.SofaShape.MIDDLE, VoxelShapeUtil.buildHorizontalShapes(
                baseSeat, backNorth));
        SHAPES.put(ModProperties.SofaShape.CORNER_LEFT, VoxelShapeUtil.buildHorizontalShapes(
                baseSeat, backNorth, VoxelShapeUtil.box(0, 7, 1, 4, 15, 16), legsSingle, legsBack1));
        SHAPES.put(ModProperties.SofaShape.CORNER_RIGHT, VoxelShapeUtil.buildHorizontalShapes(
                baseSeat, backNorth, VoxelShapeUtil.box(12, 7, 1, 16, 15, 16), legsSingle2, legsBack2));
    }

    public SofaBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(ModProperties.SOFA_SHAPE, ModProperties.SofaShape.SINGLE)
                .with(ModProperties.COLOR, DyeColor.RED));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ModProperties.SOFA_SHAPE, ModProperties.COLOR);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        Direction facing = ctx.getHorizontalPlayerFacing().getOpposite();
        BlockState state = this.getDefaultState().with(FACING, facing);
        return state.with(ModProperties.SOFA_SHAPE, computeShape(ctx.getWorld(), ctx.getBlockPos(), facing));
    }

    @Override
    protected BlockState getStateForNeighborUpdate(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            WorldAccess world,
            BlockPos pos,
            BlockPos neighborPos) {
        if (direction.getAxis().isHorizontal()) {
            return state.with(ModProperties.SOFA_SHAPE, computeShape(world, pos, state.get(FACING)));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    private ModProperties.SofaShape computeShape(BlockView world, BlockPos pos, Direction facing) {
        // Check L-corner formation with perpendicular sofa in front/back
        BlockState backNeighbor = world.getBlockState(pos.offset(facing.getOpposite()));
        if (backNeighbor.isOf(this)) {
            Direction backFacing = backNeighbor.get(FACING);
            if (backFacing == facing.rotateYClockwise()) {
                return ModProperties.SofaShape.CORNER_LEFT;
            }
            if (backFacing == facing.rotateYCounterclockwise()) {
                return ModProperties.SofaShape.CORNER_RIGHT;
            }
        }

        BlockState leftNeighbor = world.getBlockState(pos.offset(facing.rotateYCounterclockwise()));
        BlockState rightNeighbor = world.getBlockState(pos.offset(facing.rotateYClockwise()));
        boolean connectsLeft = isConnectingSofa(leftNeighbor, facing);
        boolean connectsRight = isConnectingSofa(rightNeighbor, facing);

        if (connectsLeft && connectsRight) {
            return ModProperties.SofaShape.MIDDLE;
        }
        if (connectsLeft) {
            return ModProperties.SofaShape.RIGHT;
        }
        if (connectsRight) {
            return ModProperties.SofaShape.LEFT;
        }
        return ModProperties.SofaShape.SINGLE;
    }

    private boolean isConnectingSofa(BlockState state, Direction facing) {
        if (!state.isOf(this)) {
            return false;
        }
        Direction other = state.get(FACING);
        return other == facing || other.getAxis() != facing.getAxis();
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES.get(state.get(ModProperties.SOFA_SHAPE)).get(state.get(FACING));
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, world, pos, player, hand);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        float yaw = state.get(FACING).asRotation();
        return SeatEntity.sit(world, pos, player, getSeatHeight(state), yaw);
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.44;
    }
}
