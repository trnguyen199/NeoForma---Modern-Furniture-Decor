package com.noithat.block;

import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.Map;

/**
 * Base class for 4-way directional static furniture blocks with precomputed rotated VoxelShapes.
 */
public abstract class DirectionalFurnitureBlock extends HorizontalFacingBlock {

    protected final Map<Direction, VoxelShape> shapes;

    protected DirectionalFurnitureBlock(Settings settings, double[]... northBoxes) {
        super(settings);
        this.shapes = VoxelShapeUtil.buildHorizontalShapes(northBoxes);
        this.setDefaultState(this.getStateManager().getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return shapes.getOrDefault(state.get(FACING), shapes.get(Direction.NORTH));
    }
}
