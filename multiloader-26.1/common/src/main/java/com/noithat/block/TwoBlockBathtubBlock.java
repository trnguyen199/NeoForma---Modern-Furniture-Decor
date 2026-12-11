package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * Full 2-block-long Porcelain Bathtub (LEFT + RIGHT) with synchronized water fill & soaking seat.
 */
public class TwoBlockBathtubBlock extends HorizontalDirectionalBlock implements SittableBlock {

    public static final MapCodec<TwoBlockBathtubBlock> CODEC = simpleCodec(TwoBlockBathtubBlock::new);

    private static final Map<Direction, VoxelShape> LEFT_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0.5, 0, 1.5, 16, 12, 14.5)
    );
    private static final Map<Direction, VoxelShape> RIGHT_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(0, 0, 1.5, 15.5, 12, 14.5)
    );

    public TwoBlockBathtubBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WideFurnitureBlock.SIDE, WideFurnitureBlock.SidePart.LEFT)
                .setValue(ModProperties.WATER_FILLED, true));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WideFurnitureBlock.SIDE, ModProperties.WATER_FILLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        BlockPos leftPos = ctx.getClickedPos();
        BlockPos rightPos = leftPos.relative(facing.getClockWise());
        Level level = ctx.getLevel();
        if (!level.getWorldBorder().isWithinBounds(rightPos) || !level.isInWorldBounds(rightPos)
                || !level.getBlockState(rightPos).canBeReplaced(ctx)) {
            return null;
        }
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(WideFurnitureBlock.SIDE, WideFurnitureBlock.SidePart.LEFT)
                .setValue(ModProperties.WATER_FILLED, true);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            BlockPos rightPos = pos.relative(state.getValue(FACING).getClockWise());
            level.setBlock(rightPos, state.setValue(WideFurnitureBlock.SIDE, WideFurnitureBlock.SidePart.RIGHT), 3);
        }
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess scheduledTick,
            BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        Direction facing = state.getValue(FACING);
        WideFurnitureBlock.SidePart side = state.getValue(WideFurnitureBlock.SIDE);
        Direction partnerDir = (side == WideFurnitureBlock.SidePart.LEFT) ? facing.getClockWise() : facing.getCounterClockWise();
        if (dir == partnerDir && (!neighborState.is(this) || neighborState.getValue(WideFurnitureBlock.SIDE) == side)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            Direction facing = state.getValue(FACING);
            WideFurnitureBlock.SidePart side = state.getValue(WideFurnitureBlock.SIDE);
            BlockPos partnerPos = pos.relative(side == WideFurnitureBlock.SidePart.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
            BlockState partnerState = level.getBlockState(partnerPos);
            if (partnerState.is(this) && partnerState.getValue(WideFurnitureBlock.SIDE) != side) {
                if (!player.isCreative() && side == WideFurnitureBlock.SidePart.RIGHT) {
                    Block.dropResources(partnerState, level, partnerPos, null, player, player.getMainHandItem());
                }
                level.setBlock(partnerPos, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, partnerPos, Block.getId(partnerState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(WideFurnitureBlock.SIDE) == WideFurnitureBlock.SidePart.RIGHT ? RIGHT_SHAPES : LEFT_SHAPES)
                .get(state.getValue(FACING));
    }

    private void setWaterBoth(Level level, BlockPos pos, BlockState state, boolean filled) {
        level.setBlock(pos, state.setValue(ModProperties.WATER_FILLED, filled), 3);
        Direction facing = state.getValue(FACING);
        WideFurnitureBlock.SidePart side = state.getValue(WideFurnitureBlock.SIDE);
        BlockPos partnerPos = pos.relative(side == WideFurnitureBlock.SidePart.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
        BlockState partner = level.getBlockState(partnerPos);
        if (partner.is(this) && partner.getValue(WideFurnitureBlock.SIDE) != side) {
            level.setBlock(partnerPos, partner.setValue(ModProperties.WATER_FILLED, filled), 3);
        }
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean filled = state.getValue(ModProperties.WATER_FILLED);
        if (stack.is(Items.BUCKET) && filled) {
            if (!level.isClientSide()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
                setWaterBoth(level, pos, state, false);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.WATER_BUCKET) && !filled) {
            if (!level.isClientSide()) {
                if (!player.isCreative()) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                }
                setWaterBoth(level, pos, state, true);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.GLASS_BOTTLE) && filled) {
            if (!level.isClientSide()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(
                        stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.1f);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                boolean next = !state.getValue(ModProperties.WATER_FILLED);
                setWaterBoth(level, pos, state, next);
                level.playSound(null, pos, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.65f, next ? 1.2f : 0.85f);
            }
            return InteractionResult.SUCCESS;
        }
        return SeatEntity.sit(level, pos, player, getSeatHeight(state), state.getValue(FACING).toYRot());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.28;
    }
}
