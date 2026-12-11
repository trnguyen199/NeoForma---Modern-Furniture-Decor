package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.screen.FurnitureWorkbenchScreenHandler;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Bàn chế tác nội thất (Furniture Workbench) - Pack 1.0
 * Opens the custom Furniture Workbench ScreenHandler without needing a BlockEntity.
 */
public class FurnitureWorkbenchBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<FurnitureWorkbenchBlock> CODEC = createCodec(FurnitureWorkbenchBlock::new);
    private static final Text TITLE = Text.translatable("container.noithat.furniture_workbench");

    public FurnitureWorkbenchBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(0, 12, 0, 16, 16, 16), // sturdy carpenter tabletop
                VoxelShapeUtil.box(1, 0, 1, 4, 12, 4),    // front-left leg
                VoxelShapeUtil.box(12, 0, 1, 15, 12, 4),  // front-right leg
                VoxelShapeUtil.box(1, 0, 12, 4, 12, 15),  // back-left leg
                VoxelShapeUtil.box(12, 0, 12, 15, 12, 15),// back-right leg
                VoxelShapeUtil.box(2, 4, 2, 14, 5, 14)    // lower tool shelf
        );
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState state, World world, BlockPos pos) {
        return new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, player) ->
                        new FurnitureWorkbenchScreenHandler(syncId, inventory, ScreenHandlerContext.create(world, pos)),
                TITLE
        );
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        player.openHandledScreen(state.createScreenHandlerFactory(world, pos));
        return ActionResult.CONSUME;
    }
}
