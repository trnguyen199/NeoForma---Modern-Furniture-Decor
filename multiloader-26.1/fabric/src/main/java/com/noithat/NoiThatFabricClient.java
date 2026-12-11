package com.noithat;

import com.noithat.client.NoiThatClientCommon;
import com.noithat.client.gui.FurnitureWorkbenchScreen;
import com.noithat.client.render.DistanceCulledItemRenderer;
import com.noithat.client.render.SeatEntityRenderer;
import com.noithat.registry.ModBlockEntities;
import com.noithat.registry.ModEntities;
import com.noithat.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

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

        BlockColorRegistry.register(
                NoiThatClientCommon.createDyeableTintSources(),
                NoiThatClientCommon.getDyeableBlocks()
        );
    }
}
