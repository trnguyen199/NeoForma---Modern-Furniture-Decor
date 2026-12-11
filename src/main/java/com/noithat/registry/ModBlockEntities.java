package com.noithat.registry;

import com.noithat.NoiThatMod;
import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.block.entity.GenericStorageBlockEntity;
import com.noithat.block.entity.KitchenCabinetBlockEntity;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.block.entity.MailboxBlockEntity;
import com.noithat.block.generic.SingleDisplayBlock.SingleDisplayBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registers BlockEntities strictly for blocks that store inventory or render dynamic items inside.
 * All remaining ~89 furniture blocks are pure BlockState + static JSON models (zero BlockEntity lag).
 */
public final class ModBlockEntities {

    public static final BlockEntityType<WeaponRackBlockEntity> WEAPON_RACK = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "weapon_rack"),
            BlockEntityType.Builder.create(WeaponRackBlockEntity::new, ModBlocks.WEAPON_RACK).build()
    );

    public static final BlockEntityType<DisplayPedestalBlockEntity> DISPLAY_PEDESTAL = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "display_pedestal"),
            BlockEntityType.Builder.create(DisplayPedestalBlockEntity::new, ModBlocks.DISPLAY_PEDESTAL).build()
    );

    public static final BlockEntityType<LockedShowcaseBlockEntity> LOCKED_SHOWCASE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "locked_showcase"),
            BlockEntityType.Builder.create(LockedShowcaseBlockEntity::new, ModBlocks.LOCKED_SHOWCASE).build()
    );

    public static final BlockEntityType<MailboxBlockEntity> MAILBOX = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "mailbox"),
            BlockEntityType.Builder.create(MailboxBlockEntity::new, ModBlocks.MAILBOX).build()
    );

    public static final BlockEntityType<KitchenCabinetBlockEntity> KITCHEN_CABINET = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "kitchen_cabinet"),
            BlockEntityType.Builder.create(KitchenCabinetBlockEntity::new, ModBlocks.KITCHEN_CABINET).build()
    );

    public static final BlockEntityType<FoodPlateBlockEntity> FOOD_PLATE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "food_plate"),
            BlockEntityType.Builder.create(FoodPlateBlockEntity::new, ModBlocks.FOOD_PLATE).build()
    );

    public static final BlockEntityType<GenericStorageBlockEntity> GENERIC_STORAGE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "generic_storage"),
            BlockEntityType.Builder.create(
                    GenericStorageBlockEntity::new,
                    ModBlocks.WARDROBE,
                    ModBlocks.NIGHTSTAND,
                    ModBlocks.BED_CHEST,
                    ModBlocks.DOUBLE_FRIDGE,
                    ModBlocks.TREASURE_CHEST
            ).build()
    );

    public static final BlockEntityType<SingleDisplayBlockEntity> SINGLE_DISPLAY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(NoiThatMod.MOD_ID, "single_display"),
            BlockEntityType.Builder.create(
                    SingleDisplayBlockEntity::new,
                    ModBlocks.SHIELD_RACK,
                    ModBlocks.HELMET_STAND
            ).build()
    );

    private ModBlockEntities() {}

    public static void init() {
        // Class-load triggers registration.
    }
}
