package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

import java.util.EnumMap;
import java.util.Map;

/**
 * Bàn trà (Coffee Table) - Pack 1.0
 * Pure BlockState + static JSON models (zero BlockEntity).
 * Automatically merges horizontally with adjacent coffee tables into 1-wide, 2-wide, or N-wide tables.
 */
public class CoffeeTableBlock extends HorizontalFacingBlock {

    public static final MapCodec<CoffeeTableBlock> CODEC = createCodec(CoffeeTableBlock::new);

    private static final Map<ModProperties.ConnectShape, Map<Direction, VoxelShape>> SHAPES = new EnumMap<>(ModProperties.ConnectShape.class);

    static {
        // Tabletop: y=6..8, full depth z=2..14; lower magazine shelf: y=2..3.
        double[] top = VoxelShapeUtil.box(0, 6, 2, 16, 8, 14);
        double[] shelf = VoxelShapeUtil.box(1, 2, 3, 15, 3, 13);
        double[] legFL = VoxelShapeUtil.box(1, 0, 2, 3, 6, 4);
        double[] legBL = VoxelShapeUtil.box(1, 0, 12, 3, 6, 14);
        double[] legFR = VoxelShapeUtil.box(13, 0, 2, 15, 6, 4);
        double[] legBR = VoxelShapeUtil.box(13, 0, 12, 15, 6, 14);

        SHAPES.put(ModProperties.ConnectShape.SINGLE, VoxelShapeUtil.buildHorizontalShapes(top, shelf, legFL, legBL, legFR, legBR));
        SHAPES.put(ModProperties.ConnectShape.LEFT, VoxelShapeUtil.buildHorizontalShapes(top, VoxelShapeUtil.box(1, 2, 3, 16, 3, 13), legFL, legBL));
        SHAPES.put(ModProperties.ConnectShape.RIGHT, VoxelShapeUtil.buildHorizontalShapes(top, VoxelShapeUtil.box(0, 2, 3, 15, 3, 13), legFR, legBR));
        SHAPES.put(ModProperties.ConnectShape.MIDDLE, VoxelShapeUtil.buildHorizontalShapes(top, VoxelShapeUtil.box(0, 2, 3, 16, 3, 13)));
    }

    public CoffeeTableBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(ModProperties.CONNECT_SHAPE, ModProperties.ConnectShape.SINGLE));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ModProperties.CONNECT_SHAPE);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        Direction facing = ctx.getHorizontalPlayerFacing().getOpposite();
        BlockState base = this.getDefaultState().with(FACING, facing);
        return base.with(ModProperties.CONNECT_SHAPE, computeShape(ctx.getWorld(), ctx.getBlockPos(), facing));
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
            return state.with(ModProperties.CONNECT_SHAPE, computeShape(world, pos, facing));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    private ModProperties.ConnectShape computeShape(BlockView world, BlockPos pos, Direction facing) {
        Direction leftDir = facing.rotateYCounterclockwise();
        Direction rightDir = facing.rotateYClockwise();
        boolean hasLeft = isSameOrientation(world.getBlockState(pos.offset(leftDir)), facing);
        boolean hasRight = isSameOrientation(world.getBlockState(pos.offset(rightDir)), facing);
        if (hasLeft && hasRight) {
            return ModProperties.ConnectShape.MIDDLE;
        }
        if (hasLeft) {
            return ModProperties.ConnectShape.RIGHT;
        }
        if (hasRight) {
            return ModProperties.ConnectShape.LEFT;
        }
        return ModProperties.ConnectShape.SINGLE;
    }

    private boolean isSameOrientation(BlockState neighbor, Direction facing) {
        return neighbor.isOf(this) && neighbor.get(FACING).getAxis() == facing.getAxis();
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES.get(state.get(ModProperties.CONNECT_SHAPE)).get(state.get(FACING));
    }
}
