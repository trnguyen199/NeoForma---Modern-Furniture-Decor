package com.noithat.registry;

import com.noithat.item.PaintbrushItem;
import com.noithat.platform.Services;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public final class ModItems {

    public static Supplier<Item> PAINTBRUSH;

    private ModItems() {}

    public static void init() {
        PAINTBRUSH = Services.PLATFORM.registerItem("paintbrush", () ->
                new PaintbrushItem(new Item.Properties()
                        .stacksTo(1)
                        .component(ModDataComponents.PAINTBRUSH_COLOR.get(), DyeColor.RED)));
    }

    public static void initCreativeTab() {
        ModCreativeTabs.init();
    }
}
