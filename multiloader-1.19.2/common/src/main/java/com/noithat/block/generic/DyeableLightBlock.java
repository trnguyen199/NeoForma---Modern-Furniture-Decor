package com.noithat.block.generic;

import com.noithat.block.DirectionalFurnitureBlock;
import com.noithat.block.DyeableFurnitureHelper;
import com.noithat.block.ModProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class DyeableLightBlock extends DirectionalFurnitureBlock {

    public DyeableLightBlock(Properties properties, DyeColor defaultColor, boolean defaultLit, double[]... northBoxes) {
        super(properties, northBoxes);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(ModProperties.LIT, defaultLit)
                .setValue(ModProperties.COLOR, defaultColor));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.LIT, ModProperties.COLOR);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult dyed = DyeableFurnitureHelper.tryDyeWithItem(player.getItemInHand(hand), state, level, pos, player);
        if (dyed != InteractionResult.PASS) return dyed;
        if (!level.isClientSide) {
            boolean next = !state.getValue(ModProperties.LIT);
            level.setBlock(pos, state.setValue(ModProperties.LIT, next), 3);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, next ? 1.3f : 0.85f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
