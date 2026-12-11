package com.noithat;

import com.noithat.platform.ForgePlatformHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public class NoiThatForge {

    public NoiThatForge() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        NoiThatCommon.init();
        ForgePlatformHelper.registerAll(modEventBus);
    }
}
