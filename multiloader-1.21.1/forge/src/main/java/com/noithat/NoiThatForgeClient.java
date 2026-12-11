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
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NoiThatForgeClient {

    private NoiThatForgeClient() {}

    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.FURNITURE_WORKBENCH.get(), FurnitureWorkbenchScreen::new);
            for (Block block : NoiThatClientCommon.getTranslucentBlocks()) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.translucent());
            }
            for (Block block : NoiThatClientCommon.getCutoutBlocks()) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            }
        });
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SEAT.get(), SeatEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WEAPON_RACK.get(), DistanceCulledItemRenderer.WeaponRackRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DISPLAY_PEDESTAL.get(), DistanceCulledItemRenderer.DisplayPedestalRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.LOCKED_SHOWCASE.get(), DistanceCulledItemRenderer.LockedShowcaseRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FOOD_PLATE.get(), DistanceCulledItemRenderer.FoodPlateRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SINGLE_DISPLAY.get(), DistanceCulledItemRenderer.SingleDisplayRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (state, level, pos, tintIndex) -> {
                    if (tintIndex == 0 && state.hasProperty(ModProperties.COLOR)) {
                        return 0xFF000000 | FurnitureColorUtil.getTintColor(state.getValue(ModProperties.COLOR));
                    }
                    return 0xFFFFFFFF;
                },
                NoiThatClientCommon.getDyeableBlocks()
        );
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, tintIndex) -> tintIndex == 1
                        ? (0xFF000000 | FurnitureColorUtil.getTintColor(PaintbrushItem.getColor(stack)))
                        : 0xFFFFFFFF,
                ModItems.PAINTBRUSH.get()
        );
        for (Block block : NoiThatClientCommon.getDyeableBlocks()) {
            int argb = 0xFF000000 | NoiThatClientCommon.getDefaultBlockTint(block);
            event.register((stack, tintIndex) -> tintIndex == 0 ? argb : 0xFFFFFFFF, block);
        }
    }
}
