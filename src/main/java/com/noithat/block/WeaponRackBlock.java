package com.noithat.block;

import com.mojang.serialization.MapCodec;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.Map;

/**
 * Giá treo vũ khí ngang/dọc (Weapon Rack) - Pack 1.1
 * Holds up to 2 weapons/tools rendered by distance-culled ItemRenderer BER.
 * Right-click empty rack with empty hand (or sneak-click) to switch HORIZONTAL <-> VERTICAL.
 */
public class WeaponRackBlock extends HorizontalFacingBlock implements BlockEntityProvider {

    public static final MapCodec<WeaponRackBlock> CODEC = createCodec(WeaponRackBlock::new);

    private static final Map<Direction, VoxelShape> HORIZONTAL_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(1, 2, 13, 15, 14, 16), // wall backplate
            VoxelShapeUtil.box(2, 4, 10, 4, 6, 13),   // lower-left peg
            VoxelShapeUtil.box(12, 4, 10, 14, 6, 13), // lower-right peg
            VoxelShapeUtil.box(2, 10, 10, 4, 12, 13), // upper-left peg
            VoxelShapeUtil.box(12, 10, 10, 14, 12, 13)// upper-right peg
    );

    private static final Map<Direction, VoxelShape> VERTICAL_SHAPES = VoxelShapeUtil.buildHorizontalShapes(
            VoxelShapeUtil.box(2, 1, 13, 14, 15, 16), // vertical board
            VoxelShapeUtil.box(4, 12, 10, 6, 14, 13), // left-slot peg
            VoxelShapeUtil.box(10, 12, 10, 12, 14, 13)// right-slot peg
    );

    public WeaponRackBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(ModProperties.RACK_ORIENTATION, ModProperties.RackOrientation.HORIZONTAL));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ModProperties.RACK_ORIENTATION);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        ModProperties.RackOrientation orientation = ctx.getPlayer() != null && ctx.getPlayer().isSneaking()
                ? ModProperties.RackOrientation.VERTICAL
                : ModProperties.RackOrientation.HORIZONTAL;
        return this.getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
                .with(ModProperties.RACK_ORIENTATION, orientation);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(ModProperties.RACK_ORIENTATION) == ModProperties.RackOrientation.VERTICAL
                ? VERTICAL_SHAPES.get(state.get(FACING))
                : HORIZONTAL_SHAPES.get(state.get(FACING));
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new WeaponRackBlockEntity(pos, state);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (stack.isEmpty() || player.isSneaking()) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world.getBlockEntity(pos) instanceof WeaponRackBlockEntity rack) {
            for (int i = 0; i < rack.size(); i++) {
                if (rack.getStack(i).isEmpty()) {
                    if (!world.isClient) {
                        ItemStack single = stack.split(1);
                        rack.setStack(i, single);
                        rack.sync();
                        world.playSound(null, pos, SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), SoundCategory.BLOCKS, 0.7f, 1.15f);
                    }
                    return ItemActionResult.success(world.isClient);
                }
            }
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof WeaponRackBlockEntity rack)) {
            return ActionResult.PASS;
        }
        if (player.isSneaking() || rack.isEmpty()) {
            if (!world.isClient) {
                ModProperties.RackOrientation next = state.get(ModProperties.RACK_ORIENTATION) == ModProperties.RackOrientation.HORIZONTAL
                        ? ModProperties.RackOrientation.VERTICAL
                        : ModProperties.RackOrientation.HORIZONTAL;
                world.setBlockState(pos, state.with(ModProperties.RACK_ORIENTATION, next), 3);
                world.playSound(null, pos, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 0.6f, 1.2f);
            }
            return ActionResult.SUCCESS;
        }
        for (int i = rack.size() - 1; i >= 0; i--) {
            ItemStack stored = rack.getStack(i);
            if (!stored.isEmpty()) {
                if (!world.isClient) {
                    rack.setStack(i, ItemStack.EMPTY);
                    rack.sync();
                    if (!player.getInventory().insertStack(stored)) {
                        player.dropItem(stored, false);
                    }
                    world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.6f, 1.0f);
                }
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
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
