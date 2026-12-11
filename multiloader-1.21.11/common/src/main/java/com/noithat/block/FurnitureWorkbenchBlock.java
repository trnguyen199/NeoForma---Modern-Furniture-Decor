package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.screen.FurnitureWorkbenchMenu;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FurnitureWorkbenchBlock extends DirectionalFurnitureBlock {

    public static final MapCodec<FurnitureWorkbenchBlock> CODEC = simpleCodec(FurnitureWorkbenchBlock::new);
    private static final Component TITLE = Component.translatable("container.noithat.furniture_workbench");

    public FurnitureWorkbenchBlock(Properties properties) {
        super(
                properties,
                VoxelShapeUtil.box(0, 12, 0, 16, 16, 16),
                VoxelShapeUtil.box(1, 0, 1, 4, 12, 4),
                VoxelShapeUtil.box(12, 0, 1, 15, 12, 4),
                VoxelShapeUtil.box(1, 0, 12, 4, 12, 15),
                VoxelShapeUtil.box(12, 0, 12, 15, 12, 15),
                VoxelShapeUtil.box(2, 4, 2, 14, 5, 14)
        );
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider(
                (syncId, inventory, player) ->
                        new FurnitureWorkbenchMenu(syncId, inventory, ContainerLevelAccess.create(level, pos)),
                TITLE
        );
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        player.openMenu(state.getMenuProvider(level, pos));
        return InteractionResult.CONSUME;
    }
}
