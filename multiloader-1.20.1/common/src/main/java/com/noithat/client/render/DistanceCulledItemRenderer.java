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
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Shared distance-culled ItemRenderer BlockEntityRenderers (1.20.1 Mojang Mappings):
 * - shouldRenderOffScreen = false
 * - getViewDistance() = 40 blocks (within 32-48 block cap)
 * - Explicit camera squared-distance check inside render()
 */
public abstract class DistanceCulledItemRenderer<T extends DisplayInventoryBlockEntity> implements BlockEntityRenderer<T> {

    public static final int RENDER_RADIUS_BLOCKS = 40;
    private static final double MAX_SQUARED_DISTANCE = RENDER_RADIUS_BLOCKS * RENDER_RADIUS_BLOCKS;

    protected final ItemRenderer itemRenderer;

    protected DistanceCulledItemRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public boolean shouldRenderOffScreen(T blockEntity) {
        return false;
    }

    @Override
    public int getViewDistance() {
        return RENDER_RADIUS_BLOCKS;
    }

    @Override
    public final void render(
            T entity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay) {
        if (entity.isEmpty() || entity.getLevel() == null) {
            return;
        }
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (cameraPos.distanceToSqr(Vec3.atCenterOf(entity.getBlockPos())) > MAX_SQUARED_DISTANCE) {
            return;
        }
        renderWithinDistance(entity, partialTick, poseStack, buffer, packedLight, packedOverlay);
    }

    protected abstract void renderWithinDistance(
            T entity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay);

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
        protected void renderWithinDistance(
                WeaponRackBlockEntity entity, float partialTick, PoseStack poseStack,
                MultiBufferSource buffer, int packedLight, int packedOverlay) {
            BlockState state = entity.getBlockState();
            boolean vertical = state.hasProperty(ModProperties.RACK_ORIENTATION)
                    && state.getValue(ModProperties.RACK_ORIENTATION) == ModProperties.RackOrientation.VERTICAL;

            for (int i = 0; i < entity.getContainerSize(); i++) {
                ItemStack stack = entity.getItem(i);
                if (stack.isEmpty()) continue;
                poseStack.pushPose();
                poseStack.translate(0.5, 0.5, 0.5);
                applyFacingRotation(poseStack, state);
                if (vertical) {
                    float xOffset = (i == 0) ? -0.19f : 0.19f;
                    poseStack.translate(xOffset, 0.0, 0.27);
                    poseStack.mulPose(Axis.ZP.rotationDegrees(225.0f));
                    poseStack.scale(0.55f, 0.55f, 0.55f);
                } else {
                    float yOffset = (i == 0) ? 0.18f : -0.18f;
                    poseStack.translate(0.0, yOffset, 0.27);
                    poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
                    poseStack.scale(0.55f, 0.55f, 0.55f);
                }
                itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, entity.getLevel(), i);
                poseStack.popPose();
            }
        }
    }

    public static class DisplayPedestalRenderer extends DistanceCulledItemRenderer<DisplayPedestalBlockEntity> {
        public DisplayPedestalRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                DisplayPedestalBlockEntity entity, float partialTick, PoseStack poseStack,
                MultiBufferSource buffer, int packedLight, int packedOverlay) {
            ItemStack stack = entity.getItem(0);
            float time = entity.getLevel().getGameTime() + partialTick;
            float bob = (float) Math.sin(time * 0.08f) * 0.04f;
            float angle = time * 2.2f;

            poseStack.pushPose();
            poseStack.translate(0.5, 0.98 + bob, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(angle));
            poseStack.scale(0.52f, 0.52f, 0.52f);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, entity.getLevel(), 0);
            poseStack.popPose();
        }
    }

    public static class LockedShowcaseRenderer extends DistanceCulledItemRenderer<LockedShowcaseBlockEntity> {
        public LockedShowcaseRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                LockedShowcaseBlockEntity entity, float partialTick, PoseStack poseStack,
                MultiBufferSource buffer, int packedLight, int packedOverlay) {
            ItemStack stack = entity.getItem(0);
            poseStack.pushPose();
            poseStack.translate(0.5, 0.58, 0.5);
            applyFacingRotation(poseStack, entity.getBlockState());
            poseStack.scale(0.45f, 0.45f, 0.45f);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, entity.getLevel(), 0);
            poseStack.popPose();
        }
    }

    public static class FoodPlateRenderer extends DistanceCulledItemRenderer<FoodPlateBlockEntity> {
        public FoodPlateRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                FoodPlateBlockEntity entity, float partialTick, PoseStack poseStack,
                MultiBufferSource buffer, int packedLight, int packedOverlay) {
            ItemStack stack = entity.getItem(0);
            poseStack.pushPose();
            poseStack.translate(0.5, 0.09, 0.5);
            applyFacingRotation(poseStack, entity.getBlockState());
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            poseStack.scale(0.45f, 0.45f, 0.45f);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, entity.getLevel(), 0);
            poseStack.popPose();
        }
    }

    public static class SingleDisplayRenderer extends DistanceCulledItemRenderer<SingleDisplayBlockEntity> {
        public SingleDisplayRenderer(BlockEntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                SingleDisplayBlockEntity entity, float partialTick, PoseStack poseStack,
                MultiBufferSource buffer, int packedLight, int packedOverlay) {
            ItemStack stack = entity.getItem(0);
            BlockState state = entity.getBlockState();
            boolean wall = state.getBlock() instanceof SingleDisplayBlock sdb && sdb.isWallMounted();
            poseStack.pushPose();
            if (wall) {
                poseStack.translate(0.5, 0.52, 0.5);
                applyFacingRotation(poseStack, state);
                poseStack.translate(0.0, 0.0, 0.25);
                poseStack.scale(0.7f, 0.7f, 0.7f);
            } else {
                poseStack.translate(0.5, 0.78, 0.5);
                applyFacingRotation(poseStack, state);
                poseStack.scale(0.6f, 0.6f, 0.6f);
            }
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, entity.getLevel(), 0);
            poseStack.popPose();
        }
    }
}
