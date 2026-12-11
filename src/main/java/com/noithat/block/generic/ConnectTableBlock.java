package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.ModProperties;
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
 * Auto-connecting horizontal block (Dining Table, Bar Counter, White Picket Fence).
 * Zero BlockEntity — purely BlockState driven.
 */
public class ConnectTableBlock extends HorizontalFacingBlock {

    public static final MapCodec<ConnectTableBlock> CODEC = createCodec(
            s -> new ConnectTableBlock(s,
                    new double[][]{VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)},
                    new double[][]{VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)},
                    new double[][]{VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)},
                    new double[][]{VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)}));

    private final Map<ModProperties.ConnectShape, Map<Direction, VoxelShape>> shapes = new EnumMap<>(ModProperties.ConnectShape.class);

    public ConnectTableBlock(
            Settings settings,
            double[][] singleBoxes,
            double[][] leftBoxes,
            double[][] middleBoxes,
            double[][] rightBoxes) {
        super(settings);
        shapes.put(ModProperties.ConnectShape.SINGLE, VoxelShapeUtil.buildHorizontalShapes(singleBoxes));
        shapes.put(ModProperties.ConnectShape.LEFT, VoxelShapeUtil.buildHorizontalShapes(leftBoxes));
        shapes.put(ModProperties.ConnectShape.MIDDLE, VoxelShapeUtil.buildHorizontalShapes(middleBoxes));
        shapes.put(ModProperties.ConnectShape.RIGHT, VoxelShapeUtil.buildHorizontalShapes(rightBoxes));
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
        return this.getDefaultState()
                .with(FACING, facing)
                .with(ModProperties.CONNECT_SHAPE, computeShape(ctx.getWorld(), ctx.getBlockPos(), facing));
    }

    @Override
    protected BlockState getStateForNeighborUpdate(
            BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        Direction facing = state.get(FACING);
        if (direction == facing.rotateYCounterclockwise() || direction == facing.rotateYClockwise()) {
            return state.with(ModProperties.CONNECT_SHAPE, computeShape(world, pos, facing));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    private ModProperties.ConnectShape computeShape(BlockView world, BlockPos pos, Direction facing) {
        BlockState left = world.getBlockState(pos.offset(facing.rotateYCounterclockwise()));
        BlockState right = world.getBlockState(pos.offset(facing.rotateYClockwise()));
        boolean hasLeft = left.isOf(this) && left.get(FACING).getAxis() == facing.getAxis();
        boolean hasRight = right.isOf(this) && right.get(FACING).getAxis() == facing.getAxis();
        if (hasLeft && hasRight) return ModProperties.ConnectShape.MIDDLE;
        if (hasLeft) return ModProperties.ConnectShape.RIGHT;
        if (hasRight) return ModProperties.ConnectShape.LEFT;
        return ModProperties.ConnectShape.SINGLE;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return shapes.get(state.get(ModProperties.CONNECT_SHAPE)).get(state.get(FACING));
    }
}
