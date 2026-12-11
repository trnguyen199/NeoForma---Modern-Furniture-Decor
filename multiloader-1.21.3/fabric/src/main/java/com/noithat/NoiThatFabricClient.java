package com.noithat;

import com.noithat.block.ModProperties;
import com.noithat.client.NoiThatClientCommon;
import com.noithat.client.gui.FurnitureWorkbenchScreen;
import com.noithat.client.render.DistanceCulledItemRenderer;
import com.noithat.client.render.SeatEntityRenderer;
import com.noithat.item.PaintbrushItem;
import com.noithat.registry.ModBlockEntities;
import com.noithat.registry.ModEntities;
import com.noithat.registry.ModItems;
import com.noithat.registry.ModMenus;
import com.noithat.util.FurnitureColorUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.Block;

public class NoiThatFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.SEAT.get(), SeatEntityRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.WEAPON_RACK.get(), DistanceCulledItemRenderer.WeaponRackRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.DISPLAY_PEDESTAL.get(), DistanceCulledItemRenderer.DisplayPedestalRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.LOCKED_SHOWCASE.get(), DistanceCulledItemRenderer.LockedShowcaseRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.FOOD_PLATE.get(), DistanceCulledItemRenderer.FoodPlateRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SINGLE_DISPLAY.get(), DistanceCulledItemRenderer.SingleDisplayRenderer::new);

        MenuScreens.register(ModMenus.FURNITURE_WORKBENCH.get(), FurnitureWorkbenchScreen::new);

        for (Block block : NoiThatClientCommon.getTranslucentBlocks()) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.translucent());
        }
        for (Block block : NoiThatClientCommon.getCutoutBlocks()) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
        }

        Block[] dyeable = NoiThatClientCommon.getDyeableBlocks();
        ColorProviderRegistry.BLOCK.register(
                (state, level, pos, tintIndex) -> {
                    if (tintIndex == 0 && state.hasProperty(ModProperties.COLOR)) {
                        return FurnitureColorUtil.getTintColor(state.getValue(ModProperties.COLOR));
                    }
                    return 0xFFFFFF;
                },
                dyeable
        );

        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> tintIndex == 1
                        ? (0xFF000000 | FurnitureColorUtil.getTintColor(PaintbrushItem.getColor(stack)))
                        : 0xFFFFFFFF,
                ModItems.PAINTBRUSH.get()
        );
        for (Block block : dyeable) {
            int argb = 0xFF000000 | NoiThatClientCommon.getDefaultBlockTint(block);
            ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? argb : 0xFFFFFFFF, block);
        }
    }
}
