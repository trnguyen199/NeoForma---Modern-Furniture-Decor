package com.noithat.entity;

import com.noithat.block.SittableBlock;
import com.noithat.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Lightweight invisible seat entity for 1.20.1:
 * - Zero collision hitbox (noPhysics = true, canBeCollidedWith = false, isPickable = false)
 * - Zero gravity (setNoGravity(true))
 * - Zero client rendering overhead (shouldRenderAtSqrDistance = false)
 * - Automatically calls discard() when the rider dismounts or when the block below is broken.
 */
public class SeatEntity extends Entity {

    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvisible(true);
        this.setInvulnerable(true);
    }

    @Override
    protected void defineSynchedData() {
        // No synced data needed.
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        // Transient mount entity.
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        // Transient mount entity.
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        Level level = this.level();
        if (level.isClientSide) {
            return;
        }

        if (!this.isVehicle()) {
            this.discard();
            return;
        }

        BlockPos seatPos = this.blockPosition();
        BlockState state = level.getBlockState(seatPos);
        if (!(state.getBlock() instanceof SittableBlock sittable) || !sittable.canSit(level, seatPos, state)) {
            this.ejectPassengers();
            this.discard();
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide && this.getPassengers().isEmpty()) {
            this.discard();
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        BlockPos pos = this.blockPosition();
        BlockState state = this.level().getBlockState(pos);
        Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(BlockStateProperties.HORIZONTAL_FACING)
                : passenger.getDirection().getOpposite();

        BlockPos front = pos.relative(facing);
        if (this.level().getBlockState(front).getCollisionShape(this.level(), front).isEmpty()) {
            return Vec3.atBottomCenterOf(front).add(0, 0.1, 0);
        }
        return Vec3.atBottomCenterOf(pos).add(0, 1.0, 0);
    }

    public static InteractionResult sit(Level level, BlockPos pos, Player player, double yOffset, float yaw) {
        return sitAt(level, pos, player, pos.getX() + 0.5, pos.getY() + yOffset, pos.getZ() + 0.5, yaw);
    }

    public static InteractionResult sitAt(
            Level level,
            BlockPos blockPos,
            Player player,
            double seatX,
            double seatY,
            double seatZ,
            float yaw) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isPassenger() || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        AABB checkBox = new AABB(
                seatX - 0.35, seatY - 0.5, seatZ - 0.35,
                seatX + 0.35, seatY + 0.5, seatZ + 0.35
        );
        List<SeatEntity> existing = level.getEntitiesOfClass(SeatEntity.class, checkBox, Entity::isVehicle);
        if (!existing.isEmpty()) {
            return InteractionResult.CONSUME;
        }

        SeatEntity seat = new SeatEntity(ModEntities.SEAT.get(), level);
        seat.moveTo(seatX, seatY, seatZ, yaw, 0.0f);
        seat.setYBodyRot(yaw);
        seat.setYHeadRot(yaw);
        if (level.addFreshEntity(seat)) {
            player.startRiding(seat);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }
}
