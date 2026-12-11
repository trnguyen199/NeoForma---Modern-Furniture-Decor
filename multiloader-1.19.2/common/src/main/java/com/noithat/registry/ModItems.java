package com.noithat.registry;

import com.noithat.item.PaintbrushItem;
import com.noithat.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

public final class ModItems {

    public static Supplier<Item> PAINTBRUSH;

    private ModItems() {}

    public static void init() {
        PAINTBRUSH = Services.PLATFORM.registerItem("paintbrush", () -> new PaintbrushItem(new Item.Properties().stacksTo(1)));
    }

    public static void initCreativeTab() {
        Services.PLATFORM.registerCreativeTab(
                "furniture_group",
                () -> new ItemStack(ModBlocks.SOFA.get()),
                Component.translatable("itemGroup.noithat.furniture"),
                ModBlocks.getAllBlocks(),
                List.of(PAINTBRUSH)
        );
    }
}
