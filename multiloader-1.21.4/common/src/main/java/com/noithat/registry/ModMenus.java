package com.noithat.registry;

import com.noithat.platform.Services;
import com.noithat.screen.FurnitureWorkbenchMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Supplier;

public final class ModMenus {

    public static Supplier<MenuType<FurnitureWorkbenchMenu>> FURNITURE_WORKBENCH;

    private ModMenus() {}

    public static void init() {
        FURNITURE_WORKBENCH = Services.PLATFORM.registerMenu("furniture_workbench", FurnitureWorkbenchMenu::new);
    }
}
