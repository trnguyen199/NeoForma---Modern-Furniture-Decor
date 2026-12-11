package com.noithat.block;

import com.mojang.serialization.MapCodec;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 2-block-tall Patio Umbrella Table with wide overhanging dyeable canopy above headroom.
 */
public class PatioUmbrellaBlock extends Block {

    public static final MapCodec<PatioUmbrellaBlock> CODEC = simpleCodec(PatioUmbrellaBlock::new);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private static final VoxelShape LOWER_SHAPE = VoxelShapeUtil.combineRotated(
            Direction.NORTH,
            VoxelShapeUtil.box(6.5, 0, 6.5, 9.5, 16, 9.5),
            VoxelShapeUtil.box(0, 11.5, 0, 16, 13.5, 16)
    );
    private static final VoxelShape UPPER_SHAPE = VoxelShapeUtil.combineRotated(
            Direction.NORTH,
            VoxelShapeUtil.box(6.8, 0, 6.8, 9.2, 24, 9.2)
    );

    public PatioUmbrellaBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(ModProperties.COLOR, DyeColor.RED));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, ModProperties.COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        Level level = ctx.getLevel();
        BlockPos above = pos.above();
        if (!level.isInWorldBounds(above) || !level.getBlockState(above).canBeReplaced(ctx)) {
            return null;
        }
        return this.defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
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
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            DoubleBlockHalf half = state.getValue(HALF);
            BlockPos otherPos = half == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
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

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPE : LOWER_SHAPE;
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult res = DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
        if (res.consumesAction() && !level.isClientSide()) {
            BlockState updated = level.getBlockState(pos);
            if (updated.is(this)) {
                DoubleBlockHalf half = updated.getValue(HALF);
                BlockPos otherPos = half == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
                BlockState other = level.getBlockState(otherPos);
                if (other.is(this) && other.getValue(HALF) != half) {
                    level.setBlock(otherPos, other.setValue(ModProperties.COLOR, updated.getValue(ModProperties.COLOR)), 3);
                }
            }
        }
        return res;
    }
}
