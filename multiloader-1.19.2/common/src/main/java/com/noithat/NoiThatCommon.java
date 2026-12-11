package com.noithat;

import com.noithat.platform.Services;
import com.noithat.registry.*;

public final class NoiThatCommon {

    private NoiThatCommon() {}

    public static void init() {
        Constants.LOG.info("Initializing {} on platform: {}", Constants.MOD_NAME, Services.PLATFORM.getPlatformName());
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModEntities.init();
        ModMenus.init();
        ModItems.initCreativeTab();
    }
}
