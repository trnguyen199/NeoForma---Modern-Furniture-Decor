package com.noithat.entity;

import com.noithat.block.SittableBlock;
import com.noithat.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SeatEntity extends Entity {

    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvisible(true);
        this.setInvulnerable(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith(Entity entity) {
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
        if (level.isClientSide()) return;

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
        if (!this.level().isClientSide() && this.getPassengers().isEmpty()) {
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
            Level level, BlockPos blockPos, Player player,
            double seatX, double seatY, double seatZ, float yaw) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player.isPassenger() || player.isShiftKeyDown()) return InteractionResult.PASS;

        AABB checkBox = new AABB(seatX - 0.35, seatY - 0.5, seatZ - 0.35, seatX + 0.35, seatY + 0.5, seatZ + 0.35);
        List<SeatEntity> existing = level.getEntitiesOfClass(SeatEntity.class, checkBox, Entity::isVehicle);
        if (!existing.isEmpty()) return InteractionResult.CONSUME;

        SeatEntity seat = new SeatEntity(ModEntities.SEAT.get(), level);
        seat.snapTo(seatX, seatY, seatZ, yaw, 0.0f);
        seat.setYBodyRot(yaw);
        seat.setYHeadRot(yaw);
        if (level.addFreshEntity(seat)) {
            player.startRiding(seat);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }
}
