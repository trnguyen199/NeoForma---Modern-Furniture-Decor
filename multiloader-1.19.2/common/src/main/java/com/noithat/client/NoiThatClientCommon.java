package com.noithat.client;

import com.noithat.block.ModProperties;
import com.noithat.registry.ModBlocks;
import net.minecraft.world.level.block.Block;

import java.util.List;

public final class NoiThatClientCommon {

    private NoiThatClientCommon() {}

    public static List<Block> getTranslucentBlocks() {
        return List.of(
                ModBlocks.LOCKED_SHOWCASE.get(),
                ModBlocks.MINI_AQUARIUM.get(),
                ModBlocks.BATHTUB.get(),
                ModBlocks.GARDEN_FOUNTAIN.get(),
                ModBlocks.CRYSTAL_CHANDELIER.get(),
                ModBlocks.KITCHEN_SINK.get(),
                ModBlocks.BATHROOM_VANITY.get()
        );
    }

    public static List<Block> getCutoutBlocks() {
        return List.of(
                ModBlocks.GARDEN_SWING.get(),
                ModBlocks.CURTAIN.get(),
                ModBlocks.FIREPLACE.get(),
                ModBlocks.INDOOR_POTTED_PLANT.get(),
                ModBlocks.BONSAI_TREE.get(),
                ModBlocks.FLOWER_ARCH.get(),
                ModBlocks.TABLE_VASE.get(),
                ModBlocks.GARDEN_WHEELBARROW.get(),
                ModBlocks.POT_RACK.get(),
                ModBlocks.HANGING_LANTERN.get(),
                ModBlocks.SHOWER_UNIT.get()
        );
    }

    public static Block[] getDyeableBlocks() {
        return new Block[]{
                ModBlocks.SOFA.get(), ModBlocks.ARMCHAIR.get(), ModBlocks.CURTAIN.get(), ModBlocks.BEDSIDE_LAMP.get(), ModBlocks.GARDEN_SWING.get(),
                ModBlocks.BEAN_BAG.get(), ModBlocks.OTTOMAN.get(), ModBlocks.PATTERNED_RUG.get(), ModBlocks.ROLLER_BLIND.get(),
                ModBlocks.OFFICE_CHAIR.get(), ModBlocks.FLOOR_LAMP.get(), ModBlocks.THROW_PILLOW.get(),
                ModBlocks.DINING_CHAIR.get(), ModBlocks.BAR_STOOL.get(),
                ModBlocks.TOWEL_RACK.get(), ModBlocks.BATH_MAT.get(),
                ModBlocks.PATIO_UMBRELLA_TABLE.get(), ModBlocks.POOL_LOUNGER.get()
        };
    }

    public static int getDefaultBlockTint(Block block) {
        return com.noithat.util.FurnitureColorUtil.getTintColor(block.defaultBlockState().getValue(ModProperties.COLOR));
    }
}
