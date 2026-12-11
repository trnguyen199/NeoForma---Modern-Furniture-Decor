package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.ModProperties;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class ConnectTableBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<ConnectTableBlock> CODEC = simpleCodec(s -> new ConnectTableBlock(s,
            new double[][]{VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)},
            new double[][]{VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)},
            new double[][]{VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)},
            new double[][]{VoxelShapeUtil.box(0, 0, 0, 16, 16, 16)}));

    private final Map<ModProperties.ConnectShape, Map<Direction, VoxelShape>> shapes = new EnumMap<>(ModProperties.ConnectShape.class);

    public ConnectTableBlock(
            Properties properties,
            double[][] singleBoxes,
            double[][] leftBoxes,
            double[][] middleBoxes,
            double[][] rightBoxes) {
        super(properties);
        shapes.put(ModProperties.ConnectShape.SINGLE, VoxelShapeUtil.buildHorizontalShapes(singleBoxes));
        shapes.put(ModProperties.ConnectShape.LEFT, VoxelShapeUtil.buildHorizontalShapes(leftBoxes));
        shapes.put(ModProperties.ConnectShape.MIDDLE, VoxelShapeUtil.buildHorizontalShapes(middleBoxes));
        shapes.put(ModProperties.ConnectShape.RIGHT, VoxelShapeUtil.buildHorizontalShapes(rightBoxes));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ModProperties.CONNECT_SHAPE, ModProperties.ConnectShape.SINGLE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ModProperties.CONNECT_SHAPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(ModProperties.CONNECT_SHAPE, computeShape(ctx.getLevel(), ctx.getClickedPos(), facing));
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess scheduledTick, BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        Direction facing = state.getValue(FACING);
        if (dir == facing.getCounterClockWise() || dir == facing.getClockWise()) {
            return state.setValue(ModProperties.CONNECT_SHAPE, computeShape(level, pos, facing));
        }
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    private ModProperties.ConnectShape computeShape(BlockGetter level, BlockPos pos, Direction facing) {
        BlockState left = level.getBlockState(pos.relative(facing.getCounterClockWise()));
        BlockState right = level.getBlockState(pos.relative(facing.getClockWise()));
        boolean hasLeft = left.is(this) && left.getValue(FACING).getAxis() == facing.getAxis();
        boolean hasRight = right.is(this) && right.getValue(FACING).getAxis() == facing.getAxis();
        if (hasLeft && hasRight) return ModProperties.ConnectShape.MIDDLE;
        if (hasLeft) return ModProperties.ConnectShape.RIGHT;
        if (hasRight) return ModProperties.ConnectShape.LEFT;
        return ModProperties.ConnectShape.SINGLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(ModProperties.CONNECT_SHAPE)).get(state.getValue(FACING));
    }
}
