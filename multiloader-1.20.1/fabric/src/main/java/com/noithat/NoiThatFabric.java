package com.noithat;

import net.fabricmc.api.ModInitializer;

public class NoiThatFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NoiThatCommon.init();
    }
}
