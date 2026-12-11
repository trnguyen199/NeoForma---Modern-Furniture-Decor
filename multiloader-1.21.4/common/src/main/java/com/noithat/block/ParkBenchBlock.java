package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class ParkBenchBlock extends HorizontalDirectionalBlock implements SittableBlock {

    public static final MapCodec<ParkBenchBlock> CODEC = simpleCodec(ParkBenchBlock::new);
    private static final Map<ModProperties.ConnectShape, Map<Direction, VoxelShape>> SHAPES = new EnumMap<>(ModProperties.ConnectShape.class);

    static {
        double[] seat = VoxelShapeUtil.box(0, 5, 2, 16, 7, 13);
        double[] back = VoxelShapeUtil.box(0, 7, 12, 16, 15, 14);
        double[] leftLeg = VoxelShapeUtil.box(0, 0, 2, 2, 11, 14);
        double[] rightLeg = VoxelShapeUtil.box(14, 0, 2, 16, 11, 14);

        SHAPES.put(ModProperties.ConnectShape.SINGLE, VoxelShapeUtil.buildHorizontalShapes(seat, back, leftLeg, rightLeg));
        SHAPES.put(ModProperties.ConnectShape.LEFT, VoxelShapeUtil.buildHorizontalShapes(seat, back, leftLeg));
        SHAPES.put(ModProperties.ConnectShape.RIGHT, VoxelShapeUtil.buildHorizontalShapes(seat, back, rightLeg));
        SHAPES.put(ModProperties.ConnectShape.MIDDLE, VoxelShapeUtil.buildHorizontalShapes(seat, back));
    }

    public ParkBenchBlock(Properties properties) {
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
        BlockState left = level.getBlockState(pos.relative(facing.getCounterClockWise()));
        BlockState right = level.getBlockState(pos.relative(facing.getClockWise()));
        boolean hasLeft = left.is(this) && left.getValue(FACING) == facing;
        boolean hasRight = right.is(this) && right.getValue(FACING) == facing;
        if (hasLeft && hasRight) return ModProperties.ConnectShape.MIDDLE;
        if (hasLeft) return ModProperties.ConnectShape.RIGHT;
        if (hasRight) return ModProperties.ConnectShape.LEFT;
        return ModProperties.ConnectShape.SINGLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(ModProperties.CONNECT_SHAPE)).get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Direction facing = state.getValue(FACING);
        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        Direction rightDir = facing.getClockWise();
        double lateral = (local.x - 0.5) * rightDir.getStepX() + (local.z - 0.5) * rightDir.getStepZ();
        double snapOffset = lateral >= 0 ? 0.22 : -0.22;
        double seatX = pos.getX() + 0.5 + rightDir.getStepX() * snapOffset;
        double seatZ = pos.getZ() + 0.5 + rightDir.getStepZ() * snapOffset;
        return SeatEntity.sitAt(level, pos, player, seatX, pos.getY() + getSeatHeight(state), seatZ, facing.toYRot());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.42;
    }
}
