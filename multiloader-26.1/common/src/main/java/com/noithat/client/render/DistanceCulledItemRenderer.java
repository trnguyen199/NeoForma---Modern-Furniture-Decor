package com.noithat.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.noithat.block.ModProperties;
import com.noithat.block.entity.DisplayInventoryBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.block.generic.SingleDisplayBlock;
import com.noithat.block.generic.SingleDisplayBlock.SingleDisplayBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Shared distance-culled ItemModelResolver BlockEntityRenderers (1.21.9+ / 1.21.10+):
 * - shouldRenderOffScreen = false
 * - getViewDistance() = 40 blocks (within 32-48 block cap)
 * - Explicit camera squared-distance check inside shouldRender & extractRenderState
 */
public abstract class DistanceCulledItemRenderer<T extends DisplayInventoryBlockEntity>
        implements BlockEntityRenderer<T, DistanceCulledItemRenderer.ItemDisplayRenderState> {

    public static final int RENDER_RADIUS_BLOCKS = 40;
    private static final double MAX_SQUARED_DISTANCE = RENDER_RADIUS_BLOCKS * RENDER_RADIUS_BLOCKS;

    protected final ItemModelResolver itemModelResolver;

    protected DistanceCulledItemRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    public static class ItemDisplayRenderState extends BlockEntityRenderState {
        public BlockState displayBlockState = Blocks.AIR.defaultBlockState();
        public final ItemStackRenderState primaryItem = new ItemStackRenderState();
        public final ItemStackRenderState secondaryItem = new ItemStackRenderState();
        public float time;
    }

    @Override
    public ItemDisplayRenderState createRenderState() {
        return new ItemDisplayRenderState();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return false;
    }

    @Override
    public int getViewDistance() {
        return RENDER_RADIUS_BLOCKS;
    }

    @Override
    public boolean shouldRender(T entity, Vec3 cameraPos) {
        return !entity.isEmpty() && cameraPos.distanceToSqr(Vec3.atCenterOf(entity.getBlockPos())) <= MAX_SQUARED_DISTANCE;
    }

    @Override
    public void extractRenderState(
            T entity,
            ItemDisplayRenderState state,
            float partialTick,
            Vec3 cameraPos,
            ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(entity, state, breakProgress);
        state.displayBlockState = entity.getBlockState();
        state.primaryItem.clear();
        state.secondaryItem.clear();
        if (entity.isEmpty() || entity.getLevel() == null
                || cameraPos.distanceToSqr(Vec3.atCenterOf(entity.getBlockPos())) > MAX_SQUARED_DISTANCE) {
            return;
        }
        ItemStack s0 = entity.getItem(0);
        if (!s0.isEmpty()) {
            itemModelResolver.updateForTopItem(state.primaryItem, s0, ItemDisplayContext.FIXED, entity.getLevel(), null, 0);
        }
        if (entity.getContainerSize() > 1) {
            ItemStack s1 = entity.getItem(1);
            if (!s1.isEmpty()) {
                itemModelResolver.updateForTopItem(state.secondaryItem, s1, ItemDisplayContext.FIXED, entity.getLevel(), null, 1);
            }
        }
        state.time = entity.getLevel().getGameTime() + partialTick;
    }

    protected static void applyFacingRotation(PoseStack poseStack, BlockState state) {
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
            float yRot = switch (facing) {
                case NORTH -> 0.0f;
                case EAST -> 270.0f;
                case SOUTH -> 180.0f;
                case WEST -> 90.0f;
                default -> 0.0f;
            };
            poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        }
    }

    public static class WeaponRackRenderer extends DistanceCulledItemRenderer<WeaponRackBlockEntity> {
        public WeaponRackRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void submit(
                ItemDisplayRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            boolean vertical = state.displayBlockState.hasProperty(ModProperties.RACK_ORIENTATION)
                    && state.displayBlockState.getValue(ModProperties.RACK_ORIENTATION) == ModProperties.RackOrientation.VERTICAL;

            submitSlot(state.primaryItem, 0, vertical, state, poseStack, collector);
            submitSlot(state.secondaryItem, 1, vertical, state, poseStack, collector);
        }

        private void submitSlot(
                ItemStackRenderState itemState, int index, boolean vertical,
                ItemDisplayRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
            if (itemState.isEmpty()) return;
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            applyFacingRotation(poseStack, state.displayBlockState);
            if (vertical) {
                float xOffset = (index == 0) ? -0.19f : 0.19f;
                poseStack.translate(xOffset, 0.0, 0.27);
                poseStack.mulPose(Axis.ZP.rotationDegrees(225.0f));
                poseStack.scale(0.55f, 0.55f, 0.55f);
            } else {
                float yOffset = (index == 0) ? 0.18f : -0.18f;
                poseStack.translate(0.0, yOffset, 0.27);
                poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
                poseStack.scale(0.55f, 0.55f, 0.55f);
            }
            itemState.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    public static class DisplayPedestalRenderer extends DistanceCulledItemRenderer<DisplayPedestalBlockEntity> {
        public DisplayPedestalRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void submit(
                ItemDisplayRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.primaryItem.isEmpty()) return;
            float bob = (float) Math.sin(state.time * 0.08f) * 0.04f;
            float angle = state.time * 2.2f;

            poseStack.pushPose();
            poseStack.translate(0.5, 0.98 + bob, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(angle));
            poseStack.scale(0.52f, 0.52f, 0.52f);
            state.primaryItem.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    public static class LockedShowcaseRenderer extends DistanceCulledItemRenderer<LockedShowcaseBlockEntity> {
        public LockedShowcaseRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void submit(
                ItemDisplayRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.primaryItem.isEmpty()) return;
            poseStack.pushPose();
            poseStack.translate(0.5, 0.58, 0.5);
            applyFacingRotation(poseStack, state.displayBlockState);
            poseStack.scale(0.45f, 0.45f, 0.45f);
            state.primaryItem.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    public static class FoodPlateRenderer extends DistanceCulledItemRenderer<FoodPlateBlockEntity> {
        public FoodPlateRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void submit(
                ItemDisplayRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.primaryItem.isEmpty()) return;
            poseStack.pushPose();
            poseStack.translate(0.5, 0.09, 0.5);
            applyFacingRotation(poseStack, state.displayBlockState);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            poseStack.scale(0.45f, 0.45f, 0.45f);
            state.primaryItem.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    public static class SingleDisplayRenderer extends DistanceCulledItemRenderer<SingleDisplayBlockEntity> {
        public SingleDisplayRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void submit(
                ItemDisplayRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.primaryItem.isEmpty()) return;
            boolean wall = state.displayBlockState.getBlock() instanceof SingleDisplayBlock sdb && sdb.isWallMounted();
            poseStack.pushPose();
            if (wall) {
                poseStack.translate(0.5, 0.52, 0.5);
                applyFacingRotation(poseStack, state.displayBlockState);
                poseStack.translate(0.0, 0.0, 0.25);
                poseStack.scale(0.7f, 0.7f, 0.7f);
            } else {
                poseStack.translate(0.5, 0.78, 0.5);
                applyFacingRotation(poseStack, state.displayBlockState);
                poseStack.scale(0.6f, 0.6f, 0.6f);
            }
            state.primaryItem.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }
}
