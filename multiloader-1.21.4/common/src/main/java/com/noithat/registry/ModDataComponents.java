package com.noithat.registry;

import com.noithat.platform.Services;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;

import java.util.function.Supplier;

public final class ModDataComponents {

    public static final StreamCodec<RegistryFriendlyByteBuf, DyeColor> DYE_COLOR_STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(DyeColor::byId, DyeColor::getId).cast();

    public static Supplier<DataComponentType<DyeColor>> PAINTBRUSH_COLOR;

    private ModDataComponents() {}

    public static void init() {
        PAINTBRUSH_COLOR = Services.PLATFORM.registerDataComponent(
                "paintbrush_color",
                builder -> builder.persistent(DyeColor.CODEC).networkSynchronized(DYE_COLOR_STREAM_CODEC)
        );
    }
}
