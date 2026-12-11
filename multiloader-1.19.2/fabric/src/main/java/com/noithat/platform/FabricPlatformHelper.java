package com.noithat.platform;

import com.noithat.Constants;
import com.noithat.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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

    @SuppressWarnings("deprecation")
    @Override
    public Supplier<Block> registerBlock(String name, Supplier<Block> factory) {
        ResourceLocation id = new ResourceLocation(Constants.MOD_ID, name);
        Block block = Registry.register(Registry.BLOCK, id, factory.get());
        Registry.register(Registry.ITEM, id, new BlockItem(block, new Item.Properties()));
        return () -> block;
    }

    @SuppressWarnings("deprecation")
    @Override
    public Supplier<Item> registerItem(String name, Supplier<Item> factory) {
        ResourceLocation id = new ResourceLocation(Constants.MOD_ID, name);
        Item item = Registry.register(Registry.ITEM, id, factory.get());
        return () -> item;
    }

    @SuppressWarnings("deprecation")
    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(
            String name, BlockEntitySupplier<T> factory, Collection<Supplier<Block>> blocks) {
        ResourceLocation id = new ResourceLocation(Constants.MOD_ID, name);
        Block[] resolved = blocks.stream().map(Supplier::get).toArray(Block[]::new);
        BlockEntityType<T> type = Registry.register(
                Registry.BLOCK_ENTITY_TYPE,
                id,
                BlockEntityType.Builder.of(factory::create, resolved).build(null)
        );
        return () -> type;
    }

    @SuppressWarnings("deprecation")
    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, Supplier<EntityType<T>> factory) {
        ResourceLocation id = new ResourceLocation(Constants.MOD_ID, name);
        EntityType<T> type = Registry.register(Registry.ENTITY_TYPE, id, factory.get());
        return () -> type;
    }

    @SuppressWarnings("deprecation")
    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenu(String name, MenuFactory<T> factory) {
        ResourceLocation id = new ResourceLocation(Constants.MOD_ID, name);
        MenuType<T> type = Registry.register(
                Registry.MENU,
                id,
                new MenuType<>(factory::create)
        );
        return () -> type;
    }

    @Override
    public void registerCreativeTab(
            String name,
            Supplier<ItemStack> icon,
            Component title,
            Collection<Supplier<Block>> blocks,
            Collection<Supplier<Item>> items) {
        ResourceLocation id = new ResourceLocation(Constants.MOD_ID, name);
        FabricItemGroupBuilder.create(id)
                .icon(icon)
                .appendItems(stacks -> {
                    for (Supplier<Item> item : items) stacks.add(new ItemStack(item.get()));
                    for (Supplier<Block> block : blocks) stacks.add(new ItemStack(block.get()));
                })
                .build();
    }
}
