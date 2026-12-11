package com.noithat.client.render;

import com.noithat.block.ModProperties;
import com.noithat.block.entity.DisplayInventoryBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.block.generic.SingleDisplayBlock;
import com.noithat.block.generic.SingleDisplayBlock.SingleDisplayBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/**
 * Shared distance-culled ItemRenderer BlockEntityRenderers (BER):
 * - shouldRenderOffScreen = false
 * - getRenderDistance() = 40 blocks (within the optimal 32-48 block cap)
 * - Explicit camera squared-distance check inside render() to protect FPS in heavily decorated builds.
 */
public abstract class DistanceCulledItemRenderer<T extends DisplayInventoryBlockEntity> implements BlockEntityRenderer<T> {

    public static final int RENDER_RADIUS_BLOCKS = 40;
    private static final double MAX_SQUARED_DISTANCE = RENDER_RADIUS_BLOCKS * RENDER_RADIUS_BLOCKS;

    protected final ItemRenderer itemRenderer;

    protected DistanceCulledItemRenderer(BlockEntityRendererFactory.Context ctx) {
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public boolean rendersOutsideBoundingBox(T blockEntity) {
        return false;
    }

    @Override
    public int getRenderDistance() {
        return RENDER_RADIUS_BLOCKS;
    }

    @Override
    public final void render(
            T entity,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            int overlay) {
        if (entity.isEmpty() || entity.getWorld() == null) {
            return;
        }
        Vec3d cameraPos = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
        if (cameraPos.squaredDistanceTo(Vec3d.ofCenter(entity.getPos())) > MAX_SQUARED_DISTANCE) {
            return;
        }
        renderWithinDistance(entity, tickDelta, matrices, vertexConsumers, light, overlay);
    }

    protected abstract void renderWithinDistance(
            T entity,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            int overlay);

    protected static void applyFacingRotation(MatrixStack matrices, BlockState state) {
        if (state.contains(HorizontalFacingBlock.FACING)) {
            Direction facing = state.get(HorizontalFacingBlock.FACING);
            float yRot = switch (facing) {
                case NORTH -> 0.0f;
                case EAST -> 270.0f;
                case SOUTH -> 180.0f;
                case WEST -> 90.0f;
                default -> 0.0f;
            };
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yRot));
        }
    }

    /**
     * Renders weapons horizontally or vertically on the Weapon Rack.
     */
    public static class WeaponRackRenderer extends DistanceCulledItemRenderer<WeaponRackBlockEntity> {
        public WeaponRackRenderer(BlockEntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                WeaponRackBlockEntity entity, float tickDelta, MatrixStack matrices,
                VertexConsumerProvider vertexConsumers, int light, int overlay) {
            BlockState state = entity.getCachedState();
            boolean vertical = state.contains(ModProperties.RACK_ORIENTATION)
                    && state.get(ModProperties.RACK_ORIENTATION) == ModProperties.RackOrientation.VERTICAL;

            for (int i = 0; i < entity.size(); i++) {
                ItemStack stack = entity.getStack(i);
                if (stack.isEmpty()) {
                    continue;
                }
                matrices.push();
                matrices.translate(0.5, 0.5, 0.5);
                applyFacingRotation(matrices, state);
                if (vertical) {
                    float xOffset = (i == 0) ? -0.19f : 0.19f;
                    matrices.translate(xOffset, 0.0, 0.27);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(225.0f));
                    matrices.scale(0.55f, 0.55f, 0.55f);
                } else {
                    float yOffset = (i == 0) ? 0.18f : -0.18f;
                    matrices.translate(0.0, yOffset, 0.27);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-45.0f));
                    matrices.scale(0.55f, 0.55f, 0.55f);
                }
                itemRenderer.renderItem(stack, ModelTransformationMode.FIXED, light, overlay, matrices, vertexConsumers, entity.getWorld(), i);
                matrices.pop();
            }
        }
    }

    /**
     * Renders a floating, smoothly rotating item above the Display Pedestal (pure client-side time math).
     */
    public static class DisplayPedestalRenderer extends DistanceCulledItemRenderer<DisplayPedestalBlockEntity> {
        public DisplayPedestalRenderer(BlockEntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                DisplayPedestalBlockEntity entity, float tickDelta, MatrixStack matrices,
                VertexConsumerProvider vertexConsumers, int light, int overlay) {
            ItemStack stack = entity.getStack(0);
            float time = (entity.getWorld().getTime() + tickDelta);
            float bob = (float) Math.sin(time * 0.08f) * 0.04f;
            float angle = time * 2.2f;

            matrices.push();
            matrices.translate(0.5, 0.98 + bob, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle));
            matrices.scale(0.52f, 0.52f, 0.52f);
            itemRenderer.renderItem(stack, ModelTransformationMode.FIXED, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
            matrices.pop();
        }
    }

    /**
     * Renders the treasure safely inside the Locked Showcase glass dome.
     */
    public static class LockedShowcaseRenderer extends DistanceCulledItemRenderer<LockedShowcaseBlockEntity> {
        public LockedShowcaseRenderer(BlockEntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                LockedShowcaseBlockEntity entity, float tickDelta, MatrixStack matrices,
                VertexConsumerProvider vertexConsumers, int light, int overlay) {
            ItemStack stack = entity.getStack(0);
            matrices.push();
            matrices.translate(0.5, 0.58, 0.5);
            applyFacingRotation(matrices, entity.getCachedState());
            matrices.scale(0.45f, 0.45f, 0.45f);
            itemRenderer.renderItem(stack, ModelTransformationMode.FIXED, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
            matrices.pop();
        }
    }

    /**
     * Renders plated food flat on the ceramic Food Plate.
     */
    public static class FoodPlateRenderer extends DistanceCulledItemRenderer<FoodPlateBlockEntity> {
        public FoodPlateRenderer(BlockEntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                FoodPlateBlockEntity entity, float tickDelta, MatrixStack matrices,
                VertexConsumerProvider vertexConsumers, int light, int overlay) {
            ItemStack stack = entity.getStack(0);
            matrices.push();
            matrices.translate(0.5, 0.09, 0.5);
            applyFacingRotation(matrices, entity.getCachedState());
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
            matrices.scale(0.45f, 0.45f, 0.45f);
            itemRenderer.renderItem(stack, ModelTransformationMode.FIXED, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
            matrices.pop();
        }
    }

    /**
     * Renders shield on wall Shield Rack or helmet/item on Helmet Stand within 40-block radius.
     */
    public static class SingleDisplayRenderer extends DistanceCulledItemRenderer<SingleDisplayBlockEntity> {
        public SingleDisplayRenderer(BlockEntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        protected void renderWithinDistance(
                SingleDisplayBlockEntity entity, float tickDelta, MatrixStack matrices,
                VertexConsumerProvider vertexConsumers, int light, int overlay) {
            ItemStack stack = entity.getStack(0);
            BlockState state = entity.getCachedState();
            boolean wall = state.getBlock() instanceof SingleDisplayBlock sdb && sdb.isWallMounted();
            matrices.push();
            if (wall) {
                matrices.translate(0.5, 0.52, 0.5);
                applyFacingRotation(matrices, state);
                matrices.translate(0.0, 0.0, 0.25);
                matrices.scale(0.7f, 0.7f, 0.7f);
            } else {
                matrices.translate(0.5, 0.78, 0.5);
                applyFacingRotation(matrices, state);
                matrices.scale(0.6f, 0.6f, 0.6f);
            }
            itemRenderer.renderItem(stack, ModelTransformationMode.FIXED, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
            matrices.pop();
        }
    }
}
