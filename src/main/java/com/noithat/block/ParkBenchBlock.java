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
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

import java.util.EnumMap;
import java.util.Map;

/**
 * Ghế dài công viên (Park Bench) - Pack 1.2
 * Pure BlockState auto-connecting bench (SINGLE, LEFT, MIDDLE, RIGHT) + SeatEntity.
 * Allows up to 2 players to sit side-by-side depending on which half of the bench is clicked.
 */
public class ParkBenchBlock extends HorizontalFacingBlock implements SittableBlock {

    public static final MapCodec<ParkBenchBlock> CODEC = createCodec(ParkBenchBlock::new);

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

    public ParkBenchBlock(Settings settings) {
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
        return this.getDefaultState()
                .with(FACING, facing)
                .with(ModProperties.CONNECT_SHAPE, computeShape(ctx.getWorld(), ctx.getBlockPos(), facing));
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
        BlockState left = world.getBlockState(pos.offset(facing.rotateYCounterclockwise()));
        BlockState right = world.getBlockState(pos.offset(facing.rotateYClockwise()));
        boolean hasLeft = left.isOf(this) && left.get(FACING) == facing;
        boolean hasRight = right.isOf(this) && right.get(FACING) == facing;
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

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES.get(state.get(ModProperties.CONNECT_SHAPE)).get(state.get(FACING));
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        Direction facing = state.get(FACING);
        Vec3d local = hit.getPos().subtract(pos.getX(), pos.getY(), pos.getZ());
        Direction rightDir = facing.rotateYClockwise();
        double lateral = (local.x - 0.5) * rightDir.getOffsetX() + (local.z - 0.5) * rightDir.getOffsetZ();
        double snapOffset = lateral >= 0 ? 0.22 : -0.22;
        double seatX = pos.getX() + 0.5 + rightDir.getOffsetX() * snapOffset;
        double seatZ = pos.getZ() + 0.5 + rightDir.getOffsetZ() * snapOffset;
        return SeatEntity.sitAt(world, pos, player, seatX, pos.getY() + getSeatHeight(state), seatZ, facing.asRotation());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.42;
    }
}
