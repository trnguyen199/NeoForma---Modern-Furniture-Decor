package com.noithat.entity;

import com.noithat.block.SittableBlock;
import com.noithat.registry.ModEntities;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * Lightweight invisible seat entity:
 * - Zero collision hitbox (noClip = true, isCollidable = false, canHit = false)
 * - Zero gravity (setNoGravity(true))
 * - Zero client rendering overhead (shouldRender = false)
 * - Automatically calls discard() when the rider presses Shift to dismount OR when the block underneath is broken.
 */
public class SeatEntity extends Entity {

    public SeatEntity(EntityType<? extends SeatEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.setInvisible(true);
        this.setInvulnerable(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        // No synced data needed — keeps network packet overhead at zero.
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        // Transient mount entity: no custom persistence required.
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        // Transient mount entity: no custom persistence required.
    }

    @Override
    public boolean hasNoGravity() {
        return true;
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRender(double distance) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        World world = this.getWorld();
        if (world.isClient) {
            return;
        }

        if (!this.hasPassengers()) {
            this.discard();
            return;
        }

        BlockPos seatPos = this.getBlockPos();
        BlockState state = world.getBlockState(seatPos);
        if (!(state.getBlock() instanceof SittableBlock sittable) || !sittable.canSit(world, seatPos, state)) {
            this.removeAllPassengers();
            this.discard();
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.getWorld().isClient && !this.hasPassengers()) {
            this.discard();
        }
    }

    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        BlockPos pos = this.getBlockPos();
        BlockState state = this.getWorld().getBlockState(pos);
        Direction facing = state.contains(net.minecraft.state.property.Properties.HORIZONTAL_FACING)
                ? state.get(net.minecraft.state.property.Properties.HORIZONTAL_FACING)
                : passenger.getHorizontalFacing().getOpposite();

        BlockPos front = pos.offset(facing);
        if (this.getWorld().getBlockState(front).getCollisionShape(this.getWorld(), front).isEmpty()) {
            return Vec3d.ofBottomCenter(front).add(0, 0.1, 0);
        }
        return Vec3d.ofBottomCenter(pos).add(0, 1.0, 0);
    }

    /**
     * Sits a player onto a furniture block at the exact center or sub-position (e.g., wide bench/swing).
     */
    public static ActionResult sit(World world, BlockPos pos, PlayerEntity player, double yOffset, float yaw) {
        return sitAt(world, pos, player, pos.getX() + 0.5, pos.getY() + yOffset, pos.getZ() + 0.5, yaw);
    }

    public static ActionResult sitAt(
            World world,
            BlockPos blockPos,
            PlayerEntity player,
            double seatX,
            double seatY,
            double seatZ,
            float yaw) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        if (player.hasVehicle() || player.isSneaking()) {
            return ActionResult.PASS;
        }

        Box checkBox = new Box(
                seatX - 0.35, seatY - 0.5, seatZ - 0.35,
                seatX + 0.35, seatY + 0.5, seatZ + 0.35
        );
        List<SeatEntity> existing = world.getEntitiesByClass(SeatEntity.class, checkBox, Entity::hasPassengers);
        if (!existing.isEmpty()) {
            return ActionResult.CONSUME;
        }

        SeatEntity seat = new SeatEntity(ModEntities.SEAT, world);
        seat.refreshPositionAndAngles(seatX, seatY, seatZ, yaw, 0.0f);
        seat.setBodyYaw(yaw);
        seat.setHeadYaw(yaw);
        if (world.spawnEntity(seat)) {
            player.startRiding(seat);
            return ActionResult.CONSUME;
        }
        return ActionResult.FAIL;
    }
}
