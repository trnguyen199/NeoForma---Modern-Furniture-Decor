package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

public class CurtainBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<CurtainBlock> CODEC = simpleCodec(CurtainBlock::new);

    private static final Map<Direction, VoxelShape> CLOSED_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14, 12, 16, 16, 15),
            VoxelShapeUtil.box(0, 0, 13, 16, 14, 15)
    );
    private static final Map<Direction, VoxelShape> OPEN_SINGLE_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14, 12, 16, 16, 15),
            VoxelShapeUtil.box(0, 0, 12, 4, 14, 15),
            VoxelShapeUtil.box(12, 0, 12, 16, 14, 15)
    );
    private static final Map<Direction, VoxelShape> OPEN_LEFT_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14, 12, 16, 16, 15),
            VoxelShapeUtil.box(0, 0, 12, 5, 14, 15)
    );
    private static final Map<Direction, VoxelShape> OPEN_RIGHT_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 14, 12, 16, 16, 15),
            VoxelShapeUtil.box(11, 0, 12, 16, 14, 15)
    );

    public CurtainBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ModProperties.OPEN, false)
                .setValue(ModProperties.CURTAIN_SIDE, ModProperties.CurtainSide.SINGLE)
                .setValue(ModProperties.COLOR, DyeColor.WHITE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ModProperties.OPEN, ModProperties.CURTAIN_SIDE, ModProperties.COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(ModProperties.CURTAIN_SIDE, computeSide(ctx.getLevel(), ctx.getClickedPos(), facing));
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess scheduledTick, BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        Direction facing = state.getValue(FACING);
        if (dir == facing.getCounterClockWise() || dir == facing.getClockWise()) {
            return state.setValue(ModProperties.CURTAIN_SIDE, computeSide(level, pos, facing));
        }
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    private ModProperties.CurtainSide computeSide(BlockGetter level, BlockPos pos, Direction facing) {
        BlockState left = level.getBlockState(pos.relative(facing.getCounterClockWise()));
        BlockState right = level.getBlockState(pos.relative(facing.getClockWise()));
        boolean hasLeft = left.is(this) && left.getValue(FACING) == facing;
        boolean hasRight = right.is(this) && right.getValue(FACING) == facing;
        if (hasRight && !hasLeft) return ModProperties.CurtainSide.LEFT;
        if (hasLeft && !hasRight) return ModProperties.CurtainSide.RIGHT;
        return ModProperties.CurtainSide.SINGLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (!state.getValue(ModProperties.OPEN)) return CLOSED_SHAPES.get(facing);
        return switch (state.getValue(ModProperties.CURTAIN_SIDE)) {
            case LEFT -> OPEN_LEFT_SHAPES.get(facing);
            case RIGHT -> OPEN_RIGHT_SHAPES.get(facing);
            case SINGLE -> OPEN_SINGLE_SHAPES.get(facing);
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            boolean nextOpen = !state.getValue(ModProperties.OPEN);
            level.setBlock(pos, state.setValue(ModProperties.OPEN, nextOpen), 3);
            Direction facing = state.getValue(FACING);
            toggleNeighborIfPaired(level, pos.relative(facing.getCounterClockWise()), facing, nextOpen);
            toggleNeighborIfPaired(level, pos.relative(facing.getClockWise()), facing, nextOpen);
            level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.BLOCKS, 0.55f, nextOpen ? 1.2f : 0.9f);
        }
        return InteractionResult.SUCCESS;
    }

    private void toggleNeighborIfPaired(Level level, BlockPos neighborPos, Direction facing, boolean nextOpen) {
        BlockState neighbor = level.getBlockState(neighborPos);
        if (neighbor.is(this) && neighbor.getValue(FACING) == facing && neighbor.getValue(ModProperties.OPEN) != nextOpen) {
            level.setBlock(neighborPos, neighbor.setValue(ModProperties.OPEN, nextOpen), 3);
        }
    }
}
