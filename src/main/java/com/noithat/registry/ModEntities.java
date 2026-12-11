package com.noithat.registry;

import com.noithat.NoiThatMod;
import com.noithat.entity.SeatEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registers the lightweight invisible SeatEntity.
 */
public final class ModEntities {

    public static final EntityType<SeatEntity> SEAT = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "seat"),
            EntityType.Builder.create(SeatEntity::new, SpawnGroup.MISC)
                    .dimensions(0.0f, 0.0f)
                    .maxTrackingRange(8)
                    .trackingTickInterval(20)
                    .build()
    );

    private ModEntities() {}

    public static void init() {
        // Class-load triggers registration.
    }
}
