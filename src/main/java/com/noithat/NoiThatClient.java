package com.noithat;

import com.noithat.block.ModProperties;
import com.noithat.client.gui.FurnitureWorkbenchScreen;
import com.noithat.client.render.DistanceCulledItemRenderer;
import com.noithat.client.render.SeatEntityRenderer;
import com.noithat.item.PaintbrushItem;
import com.noithat.registry.ModBlockEntities;
import com.noithat.registry.ModBlocks;
import com.noithat.registry.ModEntities;
import com.noithat.registry.ModItems;
import com.noithat.registry.ModScreenHandlers;
import com.noithat.util.FurnitureColorUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.util.DyeColor;

public class NoiThatClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Lightweight invisible SeatEntity renderer
        EntityRendererRegistry.register(ModEntities.SEAT, SeatEntityRenderer::new);

        // Distance-culled ItemRenderer BERs (only for item-display blocks)
        BlockEntityRendererFactories.register(ModBlockEntities.WEAPON_RACK, DistanceCulledItemRenderer.WeaponRackRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.DISPLAY_PEDESTAL, DistanceCulledItemRenderer.DisplayPedestalRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.LOCKED_SHOWCASE, DistanceCulledItemRenderer.LockedShowcaseRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.FOOD_PLATE, DistanceCulledItemRenderer.FoodPlateRenderer::new);
        BlockEntityRendererFactories.register(ModBlockEntities.SINGLE_DISPLAY, DistanceCulledItemRenderer.SingleDisplayRenderer::new);

        // Screens
        HandledScreens.register(ModScreenHandlers.FURNITURE_WORKBENCH, FurnitureWorkbenchScreen::new);

        // Translucent / Cutout layers
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.LOCKED_SHOWCASE, RenderLayer.getTranslucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MINI_AQUARIUM, RenderLayer.getTranslucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BATHTUB, RenderLayer.getTranslucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.GARDEN_FOUNTAIN, RenderLayer.getTranslucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CRYSTAL_CHANDELIER, RenderLayer.getTranslucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.KITCHEN_SINK, RenderLayer.getTranslucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BATHROOM_VANITY, RenderLayer.getTranslucent());

        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderLayer.getCutout(),
                ModBlocks.GARDEN_SWING,
                ModBlocks.CURTAIN,
                ModBlocks.FIREPLACE,
                ModBlocks.INDOOR_POTTED_PLANT,
                ModBlocks.BONSAI_TREE,
                ModBlocks.FLOWER_ARCH,
                ModBlocks.TABLE_VASE,
                ModBlocks.GARDEN_WHEELBARROW,
                ModBlocks.POT_RACK,
                ModBlocks.HANGING_LANTERN,
                ModBlocks.SHOWER_UNIT
        );

        // Block tinting via BlockState COLOR (zero BlockEntity needed for 16 colors)
        Block[] dyeableBlocks = {
                ModBlocks.SOFA, ModBlocks.ARMCHAIR, ModBlocks.CURTAIN, ModBlocks.BEDSIDE_LAMP, ModBlocks.GARDEN_SWING,
                ModBlocks.BEAN_BAG, ModBlocks.OTTOMAN, ModBlocks.PATTERNED_RUG, ModBlocks.ROLLER_BLIND,
                ModBlocks.OFFICE_CHAIR, ModBlocks.FLOOR_LAMP, ModBlocks.THROW_PILLOW,
                ModBlocks.DINING_CHAIR, ModBlocks.BAR_STOOL,
                ModBlocks.TOWEL_RACK, ModBlocks.BATH_MAT,
                ModBlocks.PATIO_UMBRELLA_TABLE, ModBlocks.POOL_LOUNGER
        };
        ColorProviderRegistry.BLOCK.register(
                (state, world, pos, tintIndex) -> {
                    if (tintIndex == 0 && state.contains(ModProperties.COLOR)) {
                        return FurnitureColorUtil.getTintColor(state.get(ModProperties.COLOR));
                    }
                    return 0xFFFFFF;
                },
                dyeableBlocks
        );

        // Item tinting (ARGB with full alpha 0xFF000000 required in 1.21.1)
        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> tintIndex == 1
                        ? (0xFF000000 | FurnitureColorUtil.getTintColor(PaintbrushItem.getColor(stack)))
                        : 0xFFFFFFFF,
                ModItems.PAINTBRUSH
        );
        for (Block block : dyeableBlocks) {
            DyeColor def = block.getDefaultState().get(ModProperties.COLOR);
            registerDefaultBlockItemTint(block, def);
        }
    }

    private static void registerDefaultBlockItemTint(Block block, DyeColor defaultColor) {
        int argb = 0xFF000000 | FurnitureColorUtil.getTintColor(defaultColor);
        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> tintIndex == 0 ? argb : 0xFFFFFFFF,
                block
        );
    }
}
