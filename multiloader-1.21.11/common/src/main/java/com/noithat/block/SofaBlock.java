package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class SofaBlock extends HorizontalDirectionalBlock implements SittableBlock {

    public static final MapCodec<SofaBlock> CODEC = simpleCodec(SofaBlock::new);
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

    public SofaBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ModProperties.SOFA_SHAPE, ModProperties.SofaShape.SINGLE)
                .setValue(ModProperties.COLOR, DyeColor.RED));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ModProperties.SOFA_SHAPE, ModProperties.COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(ModProperties.SOFA_SHAPE, computeShape(ctx.getLevel(), ctx.getClickedPos(), facing));
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess scheduledTick, BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (dir.getAxis().isHorizontal()) {
            return state.setValue(ModProperties.SOFA_SHAPE, computeShape(level, pos, state.getValue(FACING)));
        }
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    private ModProperties.SofaShape computeShape(BlockGetter level, BlockPos pos, Direction facing) {
        BlockState backNeighbor = level.getBlockState(pos.relative(facing.getOpposite()));
        if (backNeighbor.is(this)) {
            Direction backFacing = backNeighbor.getValue(FACING);
            if (backFacing == facing.getClockWise()) return ModProperties.SofaShape.CORNER_LEFT;
            if (backFacing == facing.getCounterClockWise()) return ModProperties.SofaShape.CORNER_RIGHT;
        }
        boolean connectsLeft = isConnectingSofa(level.getBlockState(pos.relative(facing.getCounterClockWise())), facing);
        boolean connectsRight = isConnectingSofa(level.getBlockState(pos.relative(facing.getClockWise())), facing);
        if (connectsLeft && connectsRight) return ModProperties.SofaShape.MIDDLE;
        if (connectsLeft) return ModProperties.SofaShape.RIGHT;
        if (connectsRight) return ModProperties.SofaShape.LEFT;
        return ModProperties.SofaShape.SINGLE;
    }

    private boolean isConnectingSofa(BlockState state, Direction facing) {
        if (!state.is(this)) return false;
        Direction other = state.getValue(FACING);
        return other == facing || other.getAxis() != facing.getAxis();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(ModProperties.SOFA_SHAPE)).get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return SeatEntity.sit(level, pos, player, getSeatHeight(state), state.getValue(FACING).toYRot());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.44;
    }
}
