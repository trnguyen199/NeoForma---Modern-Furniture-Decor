package com.noithat.registry;

import com.noithat.entity.SeatEntity;
import com.noithat.platform.Services;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Supplier;

public final class ModEntities {

    public static Supplier<EntityType<SeatEntity>> SEAT;

    private ModEntities() {}

    public static void init() {
        SEAT = Services.PLATFORM.registerEntity("seat", () ->
                EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                        .sized(0.0f, 0.0f)
                        .clientTrackingRange(8)
                        .updateInterval(20)
                        .build("seat"));
    }
}
