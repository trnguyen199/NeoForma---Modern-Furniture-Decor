package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * Dyeable Cedar Sauna Bench that auto-connects side-by-side (SINGLE / LEFT / MIDDLE / RIGHT).
 */
public class ConnectingBenchBlock extends HorizontalDirectionalBlock implements SittableBlock {

    public static final MapCodec<ConnectingBenchBlock> CODEC = simpleCodec(ConnectingBenchBlock::new);
    public static final EnumProperty<ModProperties.ConnectShape> SHAPE = ModProperties.CONNECT_SHAPE;

    private static final Map<Direction, VoxelShape> SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 0, 1.5, 16, 8.5, 15.0),
            VoxelShapeUtil.box(0, 8.5, 12.2, 16, 18.5, 15.0)
    );

    public ConnectingBenchBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SHAPE, ModProperties.ConnectShape.SINGLE)
                .setValue(ModProperties.COLOR, DyeColor.WHITE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHAPE, ModProperties.COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(SHAPE, computeShape(ctx.getLevel(), ctx.getClickedPos(), facing));
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess scheduledTick,
            BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (dir.getAxis().isHorizontal()) {
            return state.setValue(SHAPE, computeShape(level, pos, state.getValue(FACING)));
        }
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    private ModProperties.ConnectShape computeShape(BlockGetter level, BlockPos pos, Direction facing) {
        boolean left = isSameBench(level.getBlockState(pos.relative(facing.getCounterClockWise())), facing);
        boolean right = isSameBench(level.getBlockState(pos.relative(facing.getClockWise())), facing);
        if (left && right) return ModProperties.ConnectShape.MIDDLE;
        if (left) return ModProperties.ConnectShape.RIGHT;
        if (right) return ModProperties.ConnectShape.LEFT;
        return ModProperties.ConnectShape.SINGLE;
    }

    private boolean isSameBench(BlockState other, Direction facing) {
        return other.is(this) && other.getValue(FACING) == facing;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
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
        return 0.50;
    }
}
