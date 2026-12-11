package com.noithat.block.generic;

import com.mojang.serialization.MapCodec;
import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.DyeableFurnitureHelper;
import com.noithat.block.ModProperties;
import com.noithat.block.SittableBlock;
import com.noithat.entity.SeatEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Pure static 4-way directional dyeable seat block (uses SeatEntity, zero BlockEntity).
 */
public class DyeableSeatBlock extends DirectionalFurnitureBlock implements SittableBlock {

    public static final MapCodec<DyeableSeatBlock> CODEC = createCodec(
            s -> new DyeableSeatBlock(s, DyeColor.RED, 0.42, new double[]{0, 0, 0, 16, 8, 16}));

    private final double seatHeight;

    public DyeableSeatBlock(Settings settings, DyeColor defaultColor, double seatHeight, double[]... northBoxes) {
        super(settings, northBoxes);
        this.seatHeight = seatHeight;
        this.setDefaultState(this.getDefaultState().with(ModProperties.COLOR, defaultColor));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ModProperties.COLOR);
    }

    @Override
    protected ItemActionResult onUseWithItem(
            ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        return DyeableFurnitureHelper.tryDyeWithItem(stack, state, world, pos, player, hand);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        return SeatEntity.sit(world, pos, player, getSeatHeight(state), state.get(FACING).asRotation());
    }

    @Override
    public double getSeatHeight(BlockState state) {
        return seatHeight;
    }
}
