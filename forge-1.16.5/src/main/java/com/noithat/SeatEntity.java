package com.noithat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.List;

public class SeatEntity extends Entity {
    private BlockPos seatPos = BlockPos.ZERO;

    public SeatEntity(EntityType<? extends SeatEntity> type, World level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static ActionResultType sit(World level, BlockPos pos, PlayerEntity player, double seatY, float yaw) {
        if (player.isShiftKeyDown() || player.isPassenger()) {
            return ActionResultType.PASS;
        }
        if (!level.isClientSide) {
            List<SeatEntity> existing = level.getEntitiesOfClass(SeatEntity.class, new AxisAlignedBB(pos));
            for (SeatEntity s : existing) {
                if (s.getPassengers().isEmpty()) {
                    s.remove();
                } else {
                    return ActionResultType.CONSUME;
                }
            }
            SeatEntity seat = new SeatEntity(NoiThatMod.SEAT_ENTITY.get(), level);
            seat.seatPos = pos;
            seat.setPos(pos.getX() + 0.5, pos.getY() + seatY - 0.25, pos.getZ() + 0.5);
            seat.yRot = yaw;
            level.addFreshEntity(seat);
            player.startRiding(seat);
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide) {
            if (this.getPassengers().isEmpty() || this.level.isEmptyBlock(this.seatPos)) {
                this.remove();
            }
        }
    }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundNBT tag) {
        this.seatPos = new BlockPos(tag.getInt("SX"), tag.getInt("SY"), tag.getInt("SZ"));
    }
    @Override protected void addAdditionalSaveData(CompoundNBT tag) {
        tag.putInt("SX", this.seatPos.getX());
        tag.putInt("SY", this.seatPos.getY());
        tag.putInt("SZ", this.seatPos.getZ());
    }
    @Override public IPacket<?> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
