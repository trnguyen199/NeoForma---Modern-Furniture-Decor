package com.noithat;

import com.noithat.platform.NeoForgePlatformHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class NoiThatNeoForge {

    public NoiThatNeoForge(IEventBus modEventBus) {
        NoiThatCommon.init();
        NeoForgePlatformHelper.registerAll(modEventBus);
    }
}
