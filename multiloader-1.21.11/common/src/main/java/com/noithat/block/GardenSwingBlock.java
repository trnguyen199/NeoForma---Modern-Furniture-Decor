package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * Tall (2+ blocks) auto-connecting Garden Swing Bench (SINGLE / LEFT / MIDDLE / RIGHT)
 * with overhead pergola crossbeam well above sightlines and open-front seating.
 */
public class GardenSwingBlock extends HorizontalDirectionalBlock implements SittableBlock {

    public static final MapCodec<GardenSwingBlock> CODEC = simpleCodec(GardenSwingBlock::new);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final EnumProperty<ModProperties.ConnectShape> SHAPE = ModProperties.CONNECT_SHAPE;

    private static final Map<Direction, VoxelShape> LOWER_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 5.5, 4.0, 16, 10.0, 12.0)
    );
    private static final Map<Direction, VoxelShape> UPPER_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14.0, 6.0, 16, 18.0, 10.0)
    );

    public GardenSwingBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(SHAPE, ModProperties.ConnectShape.SINGLE)
                .setValue(ModProperties.COLOR, DyeColor.GREEN));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, SHAPE, ModProperties.COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        Level level = ctx.getLevel();
        BlockPos above = pos.above();
        if (!level.isInWorldBounds(above) || !level.getBlockState(above).canBeReplaced(ctx)) {
            return null;
        }
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(SHAPE, computeShape(level, pos, facing, DoubleBlockHalf.LOWER));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            Direction facing = state.getValue(FACING);
            ModProperties.ConnectShape shape = computeShape(level, pos, facing, DoubleBlockHalf.LOWER);
            level.setBlock(pos, state.setValue(SHAPE, shape), 3);
            level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER).setValue(SHAPE, shape), 3);
        }
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess scheduledTick,
            BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (half == DoubleBlockHalf.LOWER && dir == Direction.UP && (!neighborState.is(this) || neighborState.getValue(HALF) != DoubleBlockHalf.UPPER)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (half == DoubleBlockHalf.UPPER && dir == Direction.DOWN && (!neighborState.is(this) || neighborState.getValue(HALF) != DoubleBlockHalf.LOWER)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (dir.getAxis().isHorizontal()) {
            return state.setValue(SHAPE, computeShape(level, pos, state.getValue(FACING), half));
        }
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            DoubleBlockHalf half = state.getValue(HALF);
            BlockPos otherPos = (half == DoubleBlockHalf.LOWER) ? pos.above() : pos.below();
            BlockState otherState = level.getBlockState(otherPos);
            if (otherState.is(this) && otherState.getValue(HALF) != half) {
                if (!player.isCreative() && half == DoubleBlockHalf.UPPER) {
                    Block.dropResources(otherState, level, otherPos, null, player, player.getMainHandItem());
                }
                level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, otherPos, Block.getId(otherState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    private ModProperties.ConnectShape computeShape(BlockGetter level, BlockPos pos, Direction facing, DoubleBlockHalf half) {
        boolean left = isSameSwing(level.getBlockState(pos.relative(facing.getCounterClockWise())), facing, half);
        boolean right = isSameSwing(level.getBlockState(pos.relative(facing.getClockWise())), facing, half);
        if (left && right) return ModProperties.ConnectShape.MIDDLE;
        if (left) return ModProperties.ConnectShape.RIGHT;
        if (right) return ModProperties.ConnectShape.LEFT;
        return ModProperties.ConnectShape.SINGLE;
    }

    private boolean isSameSwing(BlockState other, Direction facing, DoubleBlockHalf half) {
        return other.is(this) && other.getValue(FACING) == facing && other.getValue(HALF) == half;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPES : LOWER_SHAPES).get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult res = DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
        if (res.consumesAction() && !level.isClientSide()) {
            BlockState updated = level.getBlockState(pos);
            if (updated.is(this)) {
                DoubleBlockHalf half = updated.getValue(HALF);
                BlockPos otherPos = (half == DoubleBlockHalf.LOWER) ? pos.above() : pos.below();
                BlockState other = level.getBlockState(otherPos);
                if (other.is(this) && other.getValue(HALF) != half) {
                    level.setBlock(otherPos, other.setValue(ModProperties.COLOR, updated.getValue(ModProperties.COLOR)), 3);
                }
            }
        }
        return res;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return InteractionResult.PASS;
        }
        return SeatEntity.sit(level, pos, player, getSeatHeight(state), state.getValue(FACING).toYRot());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.44;
    }
}
