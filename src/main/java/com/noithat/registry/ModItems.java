package com.noithat.registry;

import com.noithat.NoiThatMod;
import com.noithat.item.PaintbrushItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

/**
 * Registers non-block items (Paintbrush) and the Noi That Studio Creative Tab.
 */
public final class ModItems {

    public static final Item PAINTBRUSH = Registry.register(
            Registries.ITEM,
            Identifier.of(NoiThatMod.MOD_ID, "paintbrush"),
            new PaintbrushItem(new Item.Settings()
                    .maxCount(1)
                    .component(ModDataComponents.PAINTBRUSH_COLOR, DyeColor.RED))
    );

    public static final ItemGroup NOITHAT_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(NoiThatMod.MOD_ID, "furniture_group"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ModBlocks.SOFA))
                    .displayName(Text.translatable("itemGroup.noithat.furniture"))
                    .entries((context, entries) -> {
                        entries.add(PAINTBRUSH);
                        for (Block block : ModBlocks.getAllBlocks()) {
                            entries.add(block);
                        }
                    })
                    .build()
    );

    private ModItems() {}

    public static void init() {
        // Class-load triggers registration.
    }
}
