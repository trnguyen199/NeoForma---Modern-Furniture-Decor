package com.noithat.client.render;

import com.noithat.entity.SeatEntity;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class SeatEntityRenderer extends EntityRenderer<SeatEntity, EntityRenderState> {

    public SeatEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public boolean shouldRender(SeatEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return false;
    }
}
