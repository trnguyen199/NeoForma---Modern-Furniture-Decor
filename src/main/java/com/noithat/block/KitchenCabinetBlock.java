package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.KitchenCabinetBlockEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Tủ bếp mở cánh (Kitchen Cabinet) - Pack 1.2
 * 27-slot pantry storage; OPEN BlockState property swaps between closed and open-door static JSON models.
 */
public class KitchenCabinetBlock extends DirectionalFurnitureBlock implements BlockEntityProvider {

    public static final MapCodec<KitchenCabinetBlock> CODEC = createCodec(KitchenCabinetBlock::new);

    public KitchenCabinetBlock(Settings settings) {
        super(
                settings,
                VoxelShapeUtil.box(0, 0, 1, 16, 14, 16), // oak cabinet body
                VoxelShapeUtil.box(0, 14, 0, 16, 16, 16) // overhanging marble countertop
        );
        this.setDefaultState(this.getDefaultState().with(ModProperties.OPEN, false));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.OPEN);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new KitchenCabinetBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        if (world.getBlockEntity(pos) instanceof KitchenCabinetBlockEntity cabinet) {
            player.openHandledScreen(cabinet);
        }
        return ActionResult.CONSUME;
    }

    @Override
    protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (world.getBlockEntity(pos) instanceof Inventory inv) {
                ItemScatterer.spawn(world, pos, inv);
                world.updateComparators(pos, this);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }
}
