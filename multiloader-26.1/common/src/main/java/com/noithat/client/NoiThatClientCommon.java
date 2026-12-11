package com.noithat.client;

import com.noithat.block.ModProperties;
import com.noithat.registry.ModBlocks;
import com.noithat.registry.ModBlocksPack2;
import com.noithat.util.FurnitureColorUtil;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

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
                ModBlocks.SHOWER_UNIT.get(),
                ModBlocksPack2.TIERED_HERB_PLANTER.get(),
                ModBlocksPack2.POTTING_WORKBENCH_TABLE.get(),
                ModBlocksPack2.ACCENT_CONSOLE_TABLE.get(),
                ModBlocksPack2.TOKONOMA_ALCOVE_SHELF.get()
        );
    }

    public static Block[] getDyeableBlocks() {
        List<Block> dyeable = new ArrayList<>(List.of(
                ModBlocks.SOFA.get(), ModBlocks.ARMCHAIR.get(), ModBlocks.CURTAIN.get(), ModBlocks.BEDSIDE_LAMP.get(), ModBlocks.GARDEN_SWING.get(),
                ModBlocks.BEAN_BAG.get(), ModBlocks.OTTOMAN.get(), ModBlocks.PATTERNED_RUG.get(), ModBlocks.ROLLER_BLIND.get(),
                ModBlocks.OFFICE_CHAIR.get(), ModBlocks.FLOOR_LAMP.get(), ModBlocks.THROW_PILLOW.get(),
                ModBlocks.DINING_CHAIR.get(), ModBlocks.BAR_STOOL.get(),
                ModBlocks.TOWEL_RACK.get(), ModBlocks.BATH_MAT.get(),
                ModBlocks.PATIO_UMBRELLA_TABLE.get(), ModBlocks.POOL_LOUNGER.get()
        ));
        for (Supplier<Block> sup : ModBlocksPack2.getDyeableBlocks()) {
            dyeable.add(sup.get());
        }
        return dyeable.toArray(Block[]::new);
    }

    public static int getDefaultBlockTint(Block block) {
        return FurnitureColorUtil.getTintColor(block.defaultBlockState().getValue(ModProperties.COLOR));
    }

    /** Shared 26.1 dyeable furniture BlockTintSource for both Fabric and NeoForge clients. */
    public static List<BlockTintSource> createDyeableTintSources() {
        return List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                if (state.hasProperty(ModProperties.COLOR)) {
                    return 0xFF000000 | FurnitureColorUtil.getTintColor(state.getValue(ModProperties.COLOR));
                }
                return 0xFFFFFFFF;
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(ModProperties.COLOR);
            }
        });
    }
}
