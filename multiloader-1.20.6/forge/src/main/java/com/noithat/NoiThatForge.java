package com.noithat;

import com.noithat.platform.ForgePlatformHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public class NoiThatForge {

    public NoiThatForge(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        NoiThatCommon.init();
        ForgePlatformHelper.registerAll(modEventBus);
    }
}
