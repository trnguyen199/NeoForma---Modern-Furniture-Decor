package com.noithat.registry;

import com.noithat.NoiThatMod;
import net.minecraft.component.ComponentType;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

/**
 * Custom ItemStack DataComponents for Fabric 1.21.1.
 */
public final class ModDataComponents {

    private ModDataComponents() {}

    public static final PacketCodec<RegistryByteBuf, DyeColor> DYE_COLOR_PACKET_CODEC =
            PacketCodecs.VAR_INT.xmap(DyeColor::byId, DyeColor::getId).cast();

    public static final ComponentType<DyeColor> PAINTBRUSH_COLOR = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "paintbrush_color"),
            ComponentType.<DyeColor>builder()
                    .codec(DyeColor.CODEC)
                    .packetCodec(DYE_COLOR_PACKET_CODEC)
                    .build()
    );

    public static void init() {
        // Class-load triggers registration.
    }
}
