package com.noithat;

import com.noithat.platform.Services;
import com.noithat.registry.*;

public final class NoiThatCommon {

    private NoiThatCommon() {}

    public static void init() {
        Constants.LOG.info("Initializing {} (1.21-1.21.1) on platform: {}", Constants.MOD_NAME, Services.PLATFORM.getPlatformName());
        ModDataComponents.init();
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModEntities.init();
        ModMenus.init();
        ModItems.initCreativeTab();
    }
}
