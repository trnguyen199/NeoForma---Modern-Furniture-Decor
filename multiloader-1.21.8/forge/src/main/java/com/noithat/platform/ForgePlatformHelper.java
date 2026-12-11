package com.noithat.platform;

import com.noithat.Constants;
import com.noithat.platform.services.IPlatformHelper;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class ForgePlatformHelper implements IPlatformHelper {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Constants.MOD_ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Constants.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Constants.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Constants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);

    public static void registerAll(BusGroup modBusGroup) {
        DATA_COMPONENTS.register(modBusGroup);
        BLOCKS.register(modBusGroup);
        ITEMS.register(modBusGroup);
        BLOCK_ENTITIES.register(modBusGroup);
        ENTITIES.register(modBusGroup);
        MENUS.register(modBusGroup);
        CREATIVE_TABS.register(modBusGroup);
    }

    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public <T> Supplier<DataComponentType<T>> registerDataComponent(
            String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return DATA_COMPONENTS.register(name, () -> builder.apply(DataComponentType.builder()).build());
    }

    @Override
    public Supplier<Block> registerBlock(String name, Function<ResourceKey<Block>, Block> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        RegistryObject<Block> blockObj = BLOCKS.register(name, () -> factory.apply(blockKey));
        ITEMS.register(name, () -> new BlockItem(blockObj.get(), new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));
        return blockObj;
    }

    @Override
    public Supplier<Item> registerItem(String name, Function<ResourceKey<Item>, Item> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        return ITEMS.register(name, () -> factory.apply(itemKey));
    }

    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(
            String name, BlockEntitySupplier<T> factory, Collection<Supplier<Block>> blocks) {
        return BLOCK_ENTITIES.register(name, () -> {
            Block[] resolved = blocks.stream().map(Supplier::get).toArray(Block[]::new);
            return new BlockEntityType<>(factory::create, Set.of(resolved));
        });
    }

    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntity(
            String name, Function<ResourceKey<EntityType<?>>, EntityType<T>> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
        return ENTITIES.register(name, () -> factory.apply(key));
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenu(String name, MenuFactory<T> factory) {
        return MENUS.register(name, () -> new MenuType<>(factory::create, FeatureFlags.VANILLA_SET));
    }

    @Override
    public void registerCreativeTab(
            String name,
            Supplier<ItemStack> icon,
            Component title,
            Collection<Supplier<Block>> blocks,
            Collection<Supplier<Item>> items) {
        CREATIVE_TABS.register(name, () -> CreativeModeTab.builder()
                .icon(icon)
                .title(title)
                .displayItems((params, output) -> {
                    for (Supplier<Item> item : items) output.accept(item.get());
                    for (Supplier<Block> block : blocks) output.accept(block.get());
                })
                .build());
    }
}
