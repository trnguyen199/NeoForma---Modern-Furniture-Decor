package com.noithat.registry;

import com.noithat.NoiThatMod;
import com.noithat.screen.FurnitureWorkbenchScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

/**
 * Registers custom ScreenHandlers.
 */
public final class ModScreenHandlers {

    public static final ScreenHandlerType<FurnitureWorkbenchScreenHandler> FURNITURE_WORKBENCH = Registry.register(
            Registries.SCREEN_HANDLER,
            Identifier.of(NoiThatMod.MOD_ID, "furniture_workbench"),
            new ScreenHandlerType<>(FurnitureWorkbenchScreenHandler::new, FeatureFlags.VANILLA_FEATURES)
    );

    private ModScreenHandlers() {}

    public static void init() {
        // Class-load triggers registration.
    }
}
