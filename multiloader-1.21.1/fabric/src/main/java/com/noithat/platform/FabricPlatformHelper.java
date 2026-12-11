package com.noithat.platform;

import com.noithat.Constants;
import com.noithat.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Collection;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public <T> Supplier<DataComponentType<T>> registerDataComponent(
            String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        DataComponentType<T> type = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE, id, builder.apply(DataComponentType.builder()).build());
        return () -> type;
    }

    @Override
    public Supplier<Block> registerBlock(String name, Supplier<Block> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        Block block = Registry.register(BuiltInRegistries.BLOCK, id, factory.get());
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()));
        return () -> block;
    }

    @Override
    public Supplier<Item> registerItem(String name, Supplier<Item> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        Item item = Registry.register(BuiltInRegistries.ITEM, id, factory.get());
        return () -> item;
    }

    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(
            String name, BlockEntitySupplier<T> factory, Collection<Supplier<Block>> blocks) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        Block[] resolved = blocks.stream().map(Supplier::get).toArray(Block[]::new);
        BlockEntityType<T> type = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE, id, BlockEntityType.Builder.of(factory::create, resolved).build());
        return () -> type;
    }

    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, Supplier<EntityType<T>> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, id, factory.get());
        return () -> type;
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenu(String name, MenuFactory<T> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        MenuType<T> type = Registry.register(
                BuiltInRegistries.MENU, id, new MenuType<>(factory::create, FeatureFlags.VANILLA_SET));
        return () -> type;
    }

    @Override
    public void registerCreativeTab(
            String name, Supplier<ItemStack> icon, Component title,
            Collection<Supplier<Block>> blocks, Collection<Supplier<Item>> items) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                id,
                FabricItemGroup.builder()
                        .icon(icon)
                        .title(title)
                        .displayItems((params, output) -> {
                            for (Supplier<Item> item : items) output.accept(item.get());
                            for (Supplier<Block> block : blocks) output.accept(block.get());
                        })
                        .build()
        );
    }
}
