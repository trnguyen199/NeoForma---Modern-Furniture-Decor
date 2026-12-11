package com.noithat;

import com.noithat.registry.*;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NoiThatMod implements ModInitializer {

    public static final String MOD_ID = "noithat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModDataComponents.init();
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModEntities.init();
        ModScreenHandlers.init();
        LOGGER.info("Noi That Studio initialized (Packs 1.0, 1.1, 1.2 ready)");
    }
}
