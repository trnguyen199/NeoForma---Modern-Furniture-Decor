package com.noithat.block;

import com.mojang.serialization.MapCodec;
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

public class CoffeeTableBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<CoffeeTableBlock> CODEC = simpleCodec(CoffeeTableBlock::new);
    private static final Map<ModProperties.ConnectShape, Map<Direction, VoxelShape>> SHAPES = new EnumMap<>(ModProperties.ConnectShape.class);

    static {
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

    public CoffeeTableBlock(Properties properties) {
        super(properties);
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
        boolean hasLeft = isSameOrientation(level.getBlockState(pos.relative(facing.getCounterClockWise())), facing);
        boolean hasRight = isSameOrientation(level.getBlockState(pos.relative(facing.getClockWise())), facing);
        if (hasLeft && hasRight) return ModProperties.ConnectShape.MIDDLE;
        if (hasLeft) return ModProperties.ConnectShape.RIGHT;
        if (hasRight) return ModProperties.ConnectShape.LEFT;
        return ModProperties.ConnectShape.SINGLE;
    }

    private boolean isSameOrientation(BlockState neighbor, Direction facing) {
        return neighbor.is(this) && neighbor.getValue(FACING).getAxis() == facing.getAxis();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(ModProperties.CONNECT_SHAPE)).get(state.getValue(FACING));
    }
}
