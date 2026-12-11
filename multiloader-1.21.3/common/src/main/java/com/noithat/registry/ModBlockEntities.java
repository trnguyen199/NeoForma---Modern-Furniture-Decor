package com.noithat.registry;

import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.block.entity.GenericStorageBlockEntity;
import com.noithat.block.entity.KitchenCabinetBlockEntity;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.block.entity.MailboxBlockEntity;
import com.noithat.block.generic.SingleDisplayBlock.SingleDisplayBlockEntity;
import com.noithat.platform.Services;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModBlockEntities {

    public static Supplier<BlockEntityType<WeaponRackBlockEntity>> WEAPON_RACK;
    public static Supplier<BlockEntityType<DisplayPedestalBlockEntity>> DISPLAY_PEDESTAL;
    public static Supplier<BlockEntityType<LockedShowcaseBlockEntity>> LOCKED_SHOWCASE;
    public static Supplier<BlockEntityType<MailboxBlockEntity>> MAILBOX;
    public static Supplier<BlockEntityType<KitchenCabinetBlockEntity>> KITCHEN_CABINET;
    public static Supplier<BlockEntityType<FoodPlateBlockEntity>> FOOD_PLATE;
    public static Supplier<BlockEntityType<GenericStorageBlockEntity>> GENERIC_STORAGE;
    public static Supplier<BlockEntityType<SingleDisplayBlockEntity>> SINGLE_DISPLAY;

    private ModBlockEntities() {}

    public static void init() {
        WEAPON_RACK = Services.PLATFORM.registerBlockEntity("weapon_rack", WeaponRackBlockEntity::new, List.of(ModBlocks.WEAPON_RACK));
        DISPLAY_PEDESTAL = Services.PLATFORM.registerBlockEntity("display_pedestal", DisplayPedestalBlockEntity::new, List.of(ModBlocks.DISPLAY_PEDESTAL));
        LOCKED_SHOWCASE = Services.PLATFORM.registerBlockEntity("locked_showcase", LockedShowcaseBlockEntity::new, List.of(ModBlocks.LOCKED_SHOWCASE));
        MAILBOX = Services.PLATFORM.registerBlockEntity("mailbox", MailboxBlockEntity::new, List.of(ModBlocks.MAILBOX));
        KITCHEN_CABINET = Services.PLATFORM.registerBlockEntity("kitchen_cabinet", KitchenCabinetBlockEntity::new, List.of(ModBlocks.KITCHEN_CABINET));
        FOOD_PLATE = Services.PLATFORM.registerBlockEntity("food_plate", FoodPlateBlockEntity::new, List.of(ModBlocks.FOOD_PLATE));

        var storageBlocks = new ArrayList<>(List.of(
                ModBlocks.WARDROBE, ModBlocks.NIGHTSTAND, ModBlocks.BED_CHEST, ModBlocks.DOUBLE_FRIDGE, ModBlocks.TREASURE_CHEST
        ));
        storageBlocks.addAll(ModBlocksPack2.getStorageBlocks());
        GENERIC_STORAGE = Services.PLATFORM.registerBlockEntity("generic_storage", GenericStorageBlockEntity::new, storageBlocks);

        var singleDisplays = new ArrayList<>(List.of(
                ModBlocks.SHIELD_RACK, ModBlocks.HELMET_STAND
        ));
        singleDisplays.addAll(ModBlocksPack2.getSingleDisplayBlocks());
        SINGLE_DISPLAY = Services.PLATFORM.registerBlockEntity("single_display", SingleDisplayBlockEntity::new, singleDisplays);
    }
}
