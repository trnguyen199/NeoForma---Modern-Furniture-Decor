package com.noithat;

import com.noithat.platform.ForgePlatformHelper;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public class NoiThatForge {

    public NoiThatForge(FMLJavaModLoadingContext context) {
        BusGroup modBusGroup = context.getModBusGroup();
        NoiThatCommon.init();
        ForgePlatformHelper.registerAll(modBusGroup);
    }
}
