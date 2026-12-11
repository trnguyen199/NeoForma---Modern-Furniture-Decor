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
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Full 2-block-long Four-Poster Canopy Bed (HEAD + FOOT) that auto-connects side-by-side
 * into seamless double or multi-wide beds while remaining under 2 blocks tall.
 */
public class CanopyBedBlock extends HorizontalDirectionalBlock implements SittableBlock {

    public static final MapCodec<CanopyBedBlock> CODEC = simpleCodec(CanopyBedBlock::new);
    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    public static final EnumProperty<ModProperties.ConnectShape> SHAPE = ModProperties.CONNECT_SHAPE;

    private static final Map<ModProperties.ConnectShape, Map<Direction, VoxelShape>> FOOT_SHAPES =
            new EnumMap<>(ModProperties.ConnectShape.class);
    private static final Map<ModProperties.ConnectShape, Map<Direction, VoxelShape>> HEAD_SHAPES =
            new EnumMap<>(ModProperties.ConnectShape.class);

    static {
        double[] mattressFoot = VoxelShapeUtil.box(0, 0, 0, 16, 8.5, 16);
        double[] mattressHead = VoxelShapeUtil.box(0, 0, 0, 16, 8.5, 15.5);
        double[] headboard = VoxelShapeUtil.box(0, 8.5, 13.5, 16, 18.5, 15.5);
        double[] postFL = VoxelShapeUtil.box(0.5, 0, 0.5, 2.5, 31, 2.5);
        double[] postFR = VoxelShapeUtil.box(13.5, 0, 0.5, 15.5, 31, 2.5);
        double[] postHL = VoxelShapeUtil.box(0.5, 0, 13.5, 2.5, 31, 15.5);
        double[] postHR = VoxelShapeUtil.box(13.5, 0, 13.5, 15.5, 31, 15.5);

        FOOT_SHAPES.put(ModProperties.ConnectShape.SINGLE, VoxelShapeUtil.buildHorizontalShapes(mattressFoot, postFL, postFR));
        FOOT_SHAPES.put(ModProperties.ConnectShape.LEFT, VoxelShapeUtil.buildHorizontalShapes(mattressFoot, postFL));
        FOOT_SHAPES.put(ModProperties.ConnectShape.RIGHT, VoxelShapeUtil.buildHorizontalShapes(mattressFoot, postFR));
        FOOT_SHAPES.put(ModProperties.ConnectShape.MIDDLE, VoxelShapeUtil.buildHorizontalShapes(mattressFoot));

        HEAD_SHAPES.put(ModProperties.ConnectShape.SINGLE, VoxelShapeUtil.buildHorizontalShapes(mattressHead, headboard, postHL, postHR));
        HEAD_SHAPES.put(ModProperties.ConnectShape.LEFT, VoxelShapeUtil.buildHorizontalShapes(mattressHead, headboard, postHL));
        HEAD_SHAPES.put(ModProperties.ConnectShape.RIGHT, VoxelShapeUtil.buildHorizontalShapes(mattressHead, headboard, postHR));
        HEAD_SHAPES.put(ModProperties.ConnectShape.MIDDLE, VoxelShapeUtil.buildHorizontalShapes(mattressHead, headboard));
    }

    public CanopyBedBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, BedPart.FOOT)
                .setValue(SHAPE, ModProperties.ConnectShape.SINGLE)
                .setValue(ModProperties.COLOR, DyeColor.WHITE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, SHAPE, ModProperties.COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        BlockPos footPos = ctx.getClickedPos();
        BlockPos headPos = footPos.relative(facing.getOpposite());
        Level level = ctx.getLevel();
        if (!level.getWorldBorder().isWithinBounds(headPos) || !level.isInWorldBounds(headPos)
                || !level.getBlockState(headPos).canBeReplaced(ctx)) {
            return null;
        }
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(PART, BedPart.FOOT)
                .setValue(SHAPE, computeShape(level, footPos, facing, BedPart.FOOT));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            Direction facing = state.getValue(FACING);
            BlockPos headPos = pos.relative(facing.getOpposite());
            BlockState headState = state
                    .setValue(PART, BedPart.HEAD)
                    .setValue(SHAPE, computeShape(level, headPos, facing, BedPart.HEAD));
            level.setBlock(headPos, headState, 3);
            BlockState updatedFoot = state.setValue(SHAPE, computeShape(level, pos, facing, BedPart.FOOT));
            level.setBlock(pos, updatedFoot, 3);
        }
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess scheduledTick,
            BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        Direction facing = state.getValue(FACING);
        BedPart part = state.getValue(PART);
        Direction partnerDir = (part == BedPart.FOOT) ? facing.getOpposite() : facing;
        if (dir == partnerDir && (!neighborState.is(this) || neighborState.getValue(PART) == part)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (dir.getAxis().isHorizontal()) {
            return state.setValue(SHAPE, computeShape(level, pos, facing, part));
        }
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BedPart part = state.getValue(PART);
            Direction facing = state.getValue(FACING);
            BlockPos partnerPos = pos.relative(part == BedPart.FOOT ? facing.getOpposite() : facing);
            BlockState partnerState = level.getBlockState(partnerPos);
            if (partnerState.is(this) && partnerState.getValue(PART) != part) {
                if (!player.isCreative() && part == BedPart.HEAD) {
                    Block.dropResources(partnerState, level, partnerPos, null, player, player.getMainHandItem());
                }
                level.setBlock(partnerPos, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, partnerPos, Block.getId(partnerState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    private ModProperties.ConnectShape computeShape(BlockGetter level, BlockPos pos, Direction facing, BedPart part) {
        boolean left = isSameSideBed(level.getBlockState(pos.relative(facing.getCounterClockWise())), facing, part);
        boolean right = isSameSideBed(level.getBlockState(pos.relative(facing.getClockWise())), facing, part);
        if (left && right) return ModProperties.ConnectShape.MIDDLE;
        if (left) return ModProperties.ConnectShape.RIGHT;
        if (right) return ModProperties.ConnectShape.LEFT;
        return ModProperties.ConnectShape.SINGLE;
    }

    private boolean isSameSideBed(BlockState other, Direction facing, BedPart part) {
        return other.is(this) && other.getValue(FACING) == facing && other.getValue(PART) == part;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Map<ModProperties.ConnectShape, Map<Direction, VoxelShape>> map =
                state.getValue(PART) == BedPart.HEAD ? HEAD_SHAPES : FOOT_SHAPES;
        return map.get(state.getValue(SHAPE)).get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult res = DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
        if (res.consumesAction() && !level.isClientSide()) {
            BlockState updated = level.getBlockState(pos);
            if (updated.is(this)) {
                Direction facing = updated.getValue(FACING);
                BedPart part = updated.getValue(PART);
                BlockPos partnerPos = pos.relative(part == BedPart.FOOT ? facing.getOpposite() : facing);
                BlockState partner = level.getBlockState(partnerPos);
                if (partner.is(this) && partner.getValue(PART) != part) {
                    level.setBlock(partnerPos, partner.setValue(ModProperties.COLOR, updated.getValue(ModProperties.COLOR)), 3);
                }
            }
        }
        return res;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return SeatEntity.sit(level, pos, player, getSeatHeight(state), state.getValue(FACING).toYRot());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return 0.56;
    }
}
