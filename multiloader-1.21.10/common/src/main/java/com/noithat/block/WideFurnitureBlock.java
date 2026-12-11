package com.noithat.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.noithat.entity.SeatEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * 2-block-wide horizontal furniture (Billiards Pool Table, Foosball Table, Hammock Lounger)
 * that spans LEFT (anchor) + RIGHT (clockwise neighbor) seamlessly.
 */
public class WideFurnitureBlock extends HorizontalDirectionalBlock implements SittableBlock {

    public enum SidePart implements StringRepresentable {
        LEFT("left"),
        RIGHT("right");
        private final String name;
        SidePart(String name) { this.name = name; }
        @Override public String getSerializedName() { return name; }
    }

    public static final EnumProperty<SidePart> SIDE = EnumProperty.create("side_part", SidePart.class);

    public static final MapCodec<WideFurnitureBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    propertiesCodec(),
                    Codec.BOOL.fieldOf("dyeable").forGetter(b -> b.dyeable),
                    DyeColor.CODEC.fieldOf("default_color").forGetter(b -> b.defaultColor),
                    Codec.BOOL.fieldOf("sittable").forGetter(b -> b.sittable),
                    Codec.DOUBLE.fieldOf("seat_height").forGetter(b -> b.seatHeight),
                    Codec.DOUBLE.fieldOf("height_px").forGetter(b -> b.heightPx)
            ).apply(instance, WideFurnitureBlock::new));

    private final boolean dyeable;
    private final DyeColor defaultColor;
    private final boolean sittable;
    private final double seatHeight;
    private final double heightPx;
    private final Map<Direction, VoxelShape> leftShapes;
    private final Map<Direction, VoxelShape> rightShapes;

    public WideFurnitureBlock(Properties properties, boolean dyeable, DyeColor defaultColor,
                              boolean sittable, double seatHeight, double heightPx) {
        super(properties);
        this.dyeable = dyeable;
        this.defaultColor = defaultColor;
        this.sittable = sittable;
        this.seatHeight = seatHeight;
        this.heightPx = heightPx;
        this.leftShapes = VoxelShapeUtil.buildHorizontalShapes(VoxelShapeUtil.box(0.5, 0, 1, 16, heightPx, 15));
        this.rightShapes = VoxelShapeUtil.buildHorizontalShapes(VoxelShapeUtil.box(0, 0, 1, 15.5, heightPx, 15));
        BlockState base = this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SIDE, SidePart.LEFT);
        if (dyeable) {
            base = base.setValue(ModProperties.COLOR, defaultColor);
        }
        this.registerDefaultState(base);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SIDE, ModProperties.COLOR);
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
        BlockState state = this.defaultBlockState().setValue(FACING, facing).setValue(SIDE, SidePart.LEFT);
        return dyeable ? state.setValue(ModProperties.COLOR, defaultColor) : state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            BlockPos rightPos = pos.relative(state.getValue(FACING).getClockWise());
            level.setBlock(rightPos, state.setValue(SIDE, SidePart.RIGHT), 3);
        }
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess scheduledTick,
            BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        Direction facing = state.getValue(FACING);
        SidePart side = state.getValue(SIDE);
        Direction partnerDir = (side == SidePart.LEFT) ? facing.getClockWise() : facing.getCounterClockWise();
        if (dir == partnerDir && (!neighborState.is(this) || neighborState.getValue(SIDE) == side)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTick, pos, dir, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            Direction facing = state.getValue(FACING);
            SidePart side = state.getValue(SIDE);
            BlockPos partnerPos = pos.relative(side == SidePart.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
            BlockState partnerState = level.getBlockState(partnerPos);
            if (partnerState.is(this) && partnerState.getValue(SIDE) != side) {
                if (!player.isCreative() && side == SidePart.RIGHT) {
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
        return (state.getValue(SIDE) == SidePart.RIGHT ? rightShapes : leftShapes).get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!dyeable) return InteractionResult.PASS;
        InteractionResult res = DyeableFurnitureHelper.tryDyeWithItem(stack, state, level, pos, player);
        if (res.consumesAction() && !level.isClientSide()) {
            BlockState updated = level.getBlockState(pos);
            if (updated.is(this)) {
                Direction facing = updated.getValue(FACING);
                SidePart side = updated.getValue(SIDE);
                BlockPos partnerPos = pos.relative(side == SidePart.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
                BlockState partner = level.getBlockState(partnerPos);
                if (partner.is(this) && partner.getValue(SIDE) != side) {
                    level.setBlock(partnerPos, partner.setValue(ModProperties.COLOR, updated.getValue(ModProperties.COLOR)), 3);
                }
            }
        }
        return res;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (sittable) {
            return SeatEntity.sit(level, pos, player, seatHeight, state.getValue(FACING).toYRot());
        }
        return InteractionResult.PASS;
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return seatHeight;
    }
}
