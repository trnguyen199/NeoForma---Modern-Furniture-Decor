package com.noithat.registry;

import com.noithat.block.*;
import com.noithat.block.generic.*;
import com.noithat.block.generic.WaterFixtureBlock.BathtubBlock;
import com.noithat.platform.Services;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Registers all 101 furniture blocks (plus Paintbrush = 102 items total) in common/ via Services.PLATFORM.
 */
public final class ModBlocks {

    private static final List<Supplier<Block>> ALL_BLOCKS = new ArrayList<>();

    // ======================== PACK 1.0: LIVING & BEDROOM (CORE) ========================
    public static Supplier<Block> COFFEE_TABLE;
    public static Supplier<Block> SOFA;
    public static Supplier<Block> ARMCHAIR;
    public static Supplier<Block> BOOKSHELF;
    public static Supplier<Block> CURTAIN;
    public static Supplier<Block> BEDSIDE_LAMP;
    public static Supplier<Block> FURNITURE_WORKBENCH;

    // ======================== PACK 1.1: ARMORY & TREASURY (CORE) ========================
    public static Supplier<Block> WEAPON_RACK;
    public static Supplier<Block> DISPLAY_PEDESTAL;
    public static Supplier<Block> LOCKED_SHOWCASE;
    public static Supplier<Block> MAILBOX;

    // ======================== PACK 1.2: KITCHEN & GARDEN (CORE) ========================
    public static Supplier<Block> KITCHEN_CABINET;
    public static Supplier<Block> KITCHEN_SINK;
    public static Supplier<Block> FOOD_PLATE;
    public static Supplier<Block> GARDEN_SWING;
    public static Supplier<Block> PARK_BENCH;
    public static Supplier<Block> FIREPLACE;

    // ======================== LIVING ROOM & ENTERTAINMENT (+18) ========================
    public static Supplier<Block> TV_STAND;
    public static Supplier<Block> FLAT_SCREEN_TV;
    public static Supplier<Block> FLOOR_SPEAKER;
    public static Supplier<Block> ROUND_COFFEE_TABLE;
    public static Supplier<Block> SIDE_TABLE;
    public static Supplier<Block> BEAN_BAG;
    public static Supplier<Block> OTTOMAN;
    public static Supplier<Block> GRAND_PIANO;
    public static Supplier<Block> GUITAR_STAND;
    public static Supplier<Block> GRANDFATHER_CLOCK;
    public static Supplier<Block> PATTERNED_RUG;
    public static Supplier<Block> CORNER_SHELF;
    public static Supplier<Block> WALL_PICTURE_FRAME;
    public static Supplier<Block> LOUVERED_SHUTTER;
    public static Supplier<Block> MINI_AQUARIUM;
    public static Supplier<Block> CEILING_FAN;
    public static Supplier<Block> MODERN_HEATER;
    public static Supplier<Block> ROLLER_BLIND;

    // ======================== BEDROOM & STUDY (+16) ========================
    public static Supplier<Block> WARDROBE;
    public static Supplier<Block> VANITY_TABLE;
    public static Supplier<Block> NIGHTSTAND;
    public static Supplier<Block> STUDY_DESK;
    public static Supplier<Block> OFFICE_CHAIR;
    public static Supplier<Block> WALL_BOOKSHELF;
    public static Supplier<Block> DESK_LAMP;
    public static Supplier<Block> FLOOR_LAMP;
    public static Supplier<Block> ALARM_CLOCK;
    public static Supplier<Block> LAPTOP_SETUP;
    public static Supplier<Block> SHOE_RACK;
    public static Supplier<Block> COAT_RACK;
    public static Supplier<Block> JEWELRY_BOX;
    public static Supplier<Block> BED_CHEST;
    public static Supplier<Block> THROW_PILLOW;
    public static Supplier<Block> INDOOR_POTTED_PLANT;

    // ======================== KITCHEN & DINING (+18) ========================
    public static Supplier<Block> DOUBLE_FRIDGE;
    public static Supplier<Block> GAS_STOVE;
    public static Supplier<Block> RANGE_HOOD;
    public static Supplier<Block> BAKING_OVEN;
    public static Supplier<Block> MICROWAVE;
    public static Supplier<Block> COFFEE_MAKER;
    public static Supplier<Block> TOASTER;
    public static Supplier<Block> DINING_TABLE;
    public static Supplier<Block> DINING_CHAIR;
    public static Supplier<Block> BAR_STOOL;
    public static Supplier<Block> BAR_COUNTER;
    public static Supplier<Block> KITCHEN_ISLAND;
    public static Supplier<Block> UPPER_KITCHEN_CABINET;
    public static Supplier<Block> POT_RACK;
    public static Supplier<Block> KNIFE_BLOCK;
    public static Supplier<Block> CUTTING_BOARD;
    public static Supplier<Block> TEA_SET;
    public static Supplier<Block> KITCHEN_TRASH_BIN;

    // ======================== BATHROOM (+10) ========================
    public static Supplier<Block> TOILET;
    public static Supplier<Block> BATHTUB;
    public static Supplier<Block> SHOWER_UNIT;
    public static Supplier<Block> BATHROOM_VANITY;
    public static Supplier<Block> MEDICINE_CABINET;
    public static Supplier<Block> TOWEL_RACK;
    public static Supplier<Block> TOILET_PAPER_HOLDER;
    public static Supplier<Block> WASHING_MACHINE;
    public static Supplier<Block> BATH_MAT;
    public static Supplier<Block> MIRROR_LAMP;

    // ======================== GARDEN, CAFE & TREASURY (+22) ========================
    public static Supplier<Block> PATIO_UMBRELLA_TABLE;
    public static Supplier<Block> POOL_LOUNGER;
    public static Supplier<Block> BBQ_GRILL;
    public static Supplier<Block> GARDEN_FOUNTAIN;
    public static Supplier<Block> FLOWER_ARCH;
    public static Supplier<Block> WHITE_PICKET_FENCE;
    public static Supplier<Block> GARDEN_LAMP_POST;
    public static Supplier<Block> HANGING_LANTERN;
    public static Supplier<Block> BONSAI_TREE;
    public static Supplier<Block> GARDEN_WHEELBARROW;
    public static Supplier<Block> BIRDHOUSE;
    public static Supplier<Block> OUTDOOR_CHESS_TABLE;
    public static Supplier<Block> SHIELD_RACK;
    public static Supplier<Block> HELMET_STAND;
    public static Supplier<Block> DECORATIVE_STATUE;
    public static Supplier<Block> TREASURE_CHEST;
    public static Supplier<Block> CRYSTAL_CHANDELIER;
    public static Supplier<Block> BRASS_WALL_SCONCE;
    public static Supplier<Block> CAFE_SIGN;
    public static Supplier<Block> DIRECTION_SIGNPOST;
    public static Supplier<Block> TABLE_VASE;
    public static Supplier<Block> CANDLE_CANDELABRA;

    private ModBlocks() {}

    public static void init() {
        // Pack 1.0
        COFFEE_TABLE = reg("coffee_table", key -> new CoffeeTableBlock(woodProps().setId(key)));
        SOFA = reg("sofa", key -> new SofaBlock(woodProps().sound(SoundType.WOOL).setId(key)));
        ARMCHAIR = reg("armchair", key -> new ArmchairBlock(woodProps().sound(SoundType.WOOL).setId(key)));
        BOOKSHELF = reg("bookshelf", key -> new BookshelfBlock(woodProps().setId(key)));
        CURTAIN = reg("curtain", key -> new CurtainBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.6f).sound(SoundType.WOOL).noOcclusion().noCollission().setId(key)));
        BEDSIDE_LAMP = reg("bedside_lamp", key -> new BedsideLampBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.8f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 14 : 0).setId(key)));
        FURNITURE_WORKBENCH = reg("furniture_workbench", key -> new FurnitureWorkbenchBlock(woodProps().setId(key)));

        // Pack 1.1
        WEAPON_RACK = reg("weapon_rack", key -> new WeaponRackBlock(woodProps().setId(key)));
        DISPLAY_PEDESTAL = reg("display_pedestal", key -> new DisplayPedestalBlock(stoneProps().setId(key)));
        LOCKED_SHOWCASE = reg("locked_showcase", key -> new LockedShowcaseBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f, 6.0f).sound(SoundType.GLASS).noOcclusion().setId(key)));
        MAILBOX = reg("mailbox", key -> new MailboxBlock(metalProps().setId(key)));

        // Pack 1.2
        KITCHEN_CABINET = reg("kitchen_cabinet", key -> new KitchenCabinetBlock(woodProps().setId(key)));
        KITCHEN_SINK = reg("kitchen_sink", key -> new KitchenSinkBlock(stoneProps().setId(key)));
        FOOD_PLATE = reg("food_plate", key -> new FoodPlateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.5f).sound(SoundType.DECORATED_POT).noOcclusion().setId(key)));
        GARDEN_SWING = reg("garden_swing", key -> new GardenSwingBlock(woodProps().setId(key)));
        PARK_BENCH = reg("park_bench", key -> new ParkBenchBlock(woodProps().setId(key)));
        FIREPLACE = reg("fireplace", key -> new FireplaceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).strength(2.5f).sound(SoundType.STONE).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key)));

        // Living Room & Entertainment (+18)
        TV_STAND = reg("tv_stand", key -> new ToggleOpenBlock(woodProps().setId(key), SoundEvents.WOODEN_DOOR_OPEN,
                VoxelShapeUtil.box(0, 2, 2, 16, 10, 14), VoxelShapeUtil.box(1, 0, 3, 3, 2, 13), VoxelShapeUtil.box(13, 0, 3, 15, 2, 13)));
        FLAT_SCREEN_TV = reg("flat_screen_tv", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 8 : 0).setId(key),
                SoundEvents.LEVER_CLICK, true, false,
                VoxelShapeUtil.box(5, 0, 6, 11, 2, 10), VoxelShapeUtil.box(7, 2, 7, 9, 4, 9), VoxelShapeUtil.box(1, 4, 7, 15, 14, 9)));
        FLOOR_SPEAKER = reg("floor_speaker", key -> new SimpleDecorBlock(woodProps().setId(key), SoundEvents.NOTE_BLOCK_BASS.value(), true,
                VoxelShapeUtil.box(3, 0, 3, 13, 16, 13)));
        ROUND_COFFEE_TABLE = reg("round_coffee_table", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(1, 6, 1, 15, 8, 15), VoxelShapeUtil.box(6, 0, 6, 10, 6, 10), VoxelShapeUtil.box(4, 0, 4, 12, 1, 12)));
        SIDE_TABLE = reg("side_table", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(2, 10, 2, 14, 12, 14), VoxelShapeUtil.box(3, 0, 3, 5, 10, 5), VoxelShapeUtil.box(11, 0, 3, 13, 10, 5),
                VoxelShapeUtil.box(3, 0, 11, 5, 10, 13), VoxelShapeUtil.box(11, 0, 11, 13, 10, 13)));
        BEAN_BAG = reg("bean_bag", key -> new DyeableSeatBlock(woodProps().sound(SoundType.WOOL).setId(key), DyeColor.LIGHT_BLUE, 0.36,
                VoxelShapeUtil.box(2, 0, 2, 14, 7, 14), VoxelShapeUtil.box(3, 7, 9, 13, 11, 14)));
        OTTOMAN = reg("ottoman", key -> new DyeableSeatBlock(woodProps().sound(SoundType.WOOL).setId(key), DyeColor.ORANGE, 0.38,
                VoxelShapeUtil.box(3, 2, 3, 13, 7, 13), VoxelShapeUtil.box(4, 0, 4, 5, 2, 5), VoxelShapeUtil.box(11, 0, 4, 12, 2, 5),
                VoxelShapeUtil.box(4, 0, 11, 5, 2, 12), VoxelShapeUtil.box(11, 0, 11, 12, 2, 12)));
        GRAND_PIANO = reg("grand_piano", key -> new SimpleDecorBlock(woodProps().setId(key), SoundEvents.NOTE_BLOCK_HARP.value(), true,
                VoxelShapeUtil.box(1, 7, 1, 15, 14, 15), VoxelShapeUtil.box(1, 5, 0, 15, 8, 5),
                VoxelShapeUtil.box(2, 0, 2, 4, 7, 4), VoxelShapeUtil.box(12, 0, 2, 14, 7, 4), VoxelShapeUtil.box(7, 0, 12, 9, 7, 14)));
        GUITAR_STAND = reg("guitar_stand", key -> new SimpleDecorBlock(woodProps().setId(key), SoundEvents.NOTE_BLOCK_GUITAR.value(), true,
                VoxelShapeUtil.box(4, 0, 5, 12, 1, 11), VoxelShapeUtil.box(5, 2, 6, 11, 10, 9), VoxelShapeUtil.box(7, 10, 7, 9, 16, 8)));
        GRANDFATHER_CLOCK = reg("grandfather_clock", key -> new SimpleDecorBlock(woodProps().setId(key), SoundEvents.NOTE_BLOCK_BELL.value(), false,
                VoxelShapeUtil.box(3, 0, 3, 13, 4, 13), VoxelShapeUtil.box(4, 4, 4, 12, 18, 12), VoxelShapeUtil.box(3, 18, 3, 13, 24, 13)));
        PATTERNED_RUG = reg("patterned_rug", key -> new DyeableDecorBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.3f).sound(SoundType.WOOL).noOcclusion().noCollission().setId(key),
                DyeColor.RED, VoxelShapeUtil.box(0, 0, 0, 16, 1, 16)));
        CORNER_SHELF = reg("corner_shelf", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(0, 0, 8, 16, 16, 16), VoxelShapeUtil.box(8, 0, 0, 16, 16, 8)));
        WALL_PICTURE_FRAME = reg("wall_picture_frame", key -> new SimpleDecorBlock(woodProps().noCollission().setId(key), null,
                VoxelShapeUtil.box(2, 3, 14, 14, 13, 16)));
        LOUVERED_SHUTTER = reg("louvered_shutter", key -> new ToggleOpenBlock(woodProps().setId(key), SoundEvents.WOODEN_TRAPDOOR_OPEN,
                VoxelShapeUtil.box(0, 0, 13, 16, 16, 15)));
        MINI_AQUARIUM = reg("mini_aquarium", key -> new ToggleLightBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 10 : 0).setId(key),
                SoundEvents.WATER_AMBIENT, true, false,
                VoxelShapeUtil.box(1, 0, 2, 15, 2, 14), VoxelShapeUtil.box(2, 2, 3, 14, 12, 13), VoxelShapeUtil.box(1, 12, 2, 15, 14, 14)));
        CEILING_FAN = reg("ceiling_fan", key -> new ToggleLightBlock(metalProps().noCollission().setId(key), SoundEvents.LEVER_CLICK, false, false,
                VoxelShapeUtil.box(6, 11, 6, 10, 16, 10), VoxelShapeUtil.box(0, 11, 7, 16, 12, 9), VoxelShapeUtil.box(7, 11, 0, 9, 12, 16)));
        MODERN_HEATER = reg("modern_heater", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 11 : 0).setId(key),
                SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(2, 0, 5, 14, 12, 11)));
        ROLLER_BLIND = reg("roller_blind", key -> new DyeableToggleOpenBlock(woodProps().sound(SoundType.WOOL).noCollission().setId(key), DyeColor.WHITE,
                VoxelShapeUtil.box(0, 13, 13, 16, 16, 15), VoxelShapeUtil.box(0, 2, 13.5, 16, 13, 14.5)));

        // Bedroom & Study (+16)
        WARDROBE = reg("wardrobe", key -> new GenericStorageBlock(woodProps().setId(key), VoxelShapeUtil.box(1, 0, 1, 15, 24, 15)));
        VANITY_TABLE = reg("vanity_table", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(0, 9, 2, 16, 12, 15), VoxelShapeUtil.box(1, 0, 3, 4, 9, 14), VoxelShapeUtil.box(12, 0, 3, 15, 9, 14),
                VoxelShapeUtil.box(3, 12, 13, 13, 22, 15)));
        NIGHTSTAND = reg("nightstand", key -> new GenericStorageBlock(woodProps().setId(key),
                VoxelShapeUtil.box(2, 2, 2, 14, 12, 14), VoxelShapeUtil.box(2, 0, 2, 4, 2, 4), VoxelShapeUtil.box(12, 0, 2, 14, 2, 4),
                VoxelShapeUtil.box(2, 0, 12, 4, 2, 14), VoxelShapeUtil.box(12, 0, 12, 14, 2, 14)));
        STUDY_DESK = reg("study_desk", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(0, 11, 1, 16, 13, 15), VoxelShapeUtil.box(1, 0, 2, 3, 11, 14), VoxelShapeUtil.box(11, 0, 2, 15, 11, 14)));
        OFFICE_CHAIR = reg("office_chair", key -> new DyeableSeatBlock(metalProps().setId(key), DyeColor.BLACK, 0.48,
                VoxelShapeUtil.box(3, 0, 3, 13, 2, 13), VoxelShapeUtil.box(7, 2, 7, 9, 6, 9),
                VoxelShapeUtil.box(3, 6, 3, 13, 8, 13), VoxelShapeUtil.box(3, 8, 11, 13, 16, 13)));
        WALL_BOOKSHELF = reg("wall_bookshelf", key -> new SimpleDecorBlock(woodProps().setId(key), null, VoxelShapeUtil.box(1, 6, 10, 15, 15, 16)));
        DESK_LAMP = reg("desk_lamp", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 13 : 0).setId(key),
                SoundEvents.LEVER_CLICK, true, false,
                VoxelShapeUtil.box(5, 0, 5, 11, 2, 11), VoxelShapeUtil.box(7, 2, 9, 9, 10, 11), VoxelShapeUtil.box(5, 9, 4, 11, 12, 10)));
        FLOOR_LAMP = reg("floor_lamp", key -> new DyeableLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key),
                DyeColor.YELLOW, true,
                VoxelShapeUtil.box(4, 0, 4, 12, 2, 12), VoxelShapeUtil.box(7, 2, 7, 9, 18, 9), VoxelShapeUtil.box(3, 16, 3, 13, 24, 13)));
        ALARM_CLOCK = reg("alarm_clock", key -> new SimpleDecorBlock(metalProps().setId(key), SoundEvents.BELL_BLOCK, false, VoxelShapeUtil.box(5, 0, 6, 11, 6, 10)));
        LAPTOP_SETUP = reg("laptop_setup", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 6 : 0).setId(key),
                SoundEvents.UI_BUTTON_CLICK.value(), true, false,
                VoxelShapeUtil.box(3, 0, 3, 13, 1, 12), VoxelShapeUtil.box(3, 1, 11, 13, 8, 12)));
        SHOE_RACK = reg("shoe_rack", key -> new SimpleDecorBlock(woodProps().setId(key), null, VoxelShapeUtil.box(1, 0, 3, 15, 10, 13)));
        COAT_RACK = reg("coat_rack", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(4, 0, 4, 12, 2, 12), VoxelShapeUtil.box(7, 2, 7, 9, 22, 9), VoxelShapeUtil.box(4, 18, 4, 12, 20, 12)));
        JEWELRY_BOX = reg("jewelry_box", key -> new ToggleOpenBlock(woodProps().setId(key), SoundEvents.WOODEN_TRAPDOOR_OPEN, VoxelShapeUtil.box(4, 0, 5, 12, 5, 11)));
        BED_CHEST = reg("bed_chest", key -> new GenericStorageBlock(woodProps().setId(key), VoxelShapeUtil.box(1, 0, 3, 15, 9, 13)));
        THROW_PILLOW = reg("throw_pillow", key -> new DyeableDecorBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.4f).sound(SoundType.WOOL).noOcclusion().setId(key),
                DyeColor.PINK, VoxelShapeUtil.box(4, 0, 4, 12, 5, 12)));
        INDOOR_POTTED_PLANT = reg("indoor_potted_plant", key -> new SimpleDecorBlock(stoneProps().setId(key), null,
                VoxelShapeUtil.box(4, 0, 4, 12, 7, 12), VoxelShapeUtil.box(3, 7, 3, 13, 15, 13)));

        // Kitchen & Dining (+18)
        DOUBLE_FRIDGE = reg("double_fridge", key -> new GenericStorageBlock(metalProps().setId(key), VoxelShapeUtil.box(1, 0, 1, 15, 24, 15)));
        GAS_STOVE = reg("gas_stove", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 10 : 0).setId(key),
                SoundEvents.FLINTANDSTEEL_USE, false, false,
                VoxelShapeUtil.box(0, 0, 1, 16, 15, 16), VoxelShapeUtil.box(2, 15, 3, 14, 16, 14)));
        RANGE_HOOD = reg("range_hood", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 10 : 0).setId(key),
                SoundEvents.LEVER_CLICK, true, false,
                VoxelShapeUtil.box(0, 4, 2, 16, 9, 16), VoxelShapeUtil.box(5, 9, 9, 11, 16, 16)));
        BAKING_OVEN = reg("baking_oven", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 11 : 0).setId(key),
                SoundEvents.IRON_DOOR_OPEN, false, false, VoxelShapeUtil.box(1, 0, 2, 15, 14, 15)));
        MICROWAVE = reg("microwave", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 7 : 0).setId(key),
                SoundEvents.LEVER_CLICK, false, false, VoxelShapeUtil.box(2, 0, 3, 14, 8, 13)));
        COFFEE_MAKER = reg("coffee_maker", key -> new SimpleDecorBlock(metalProps().setId(key), SoundEvents.BREWING_STAND_BREW, false, VoxelShapeUtil.box(4, 0, 4, 12, 11, 12)));
        TOASTER = reg("toaster", key -> new ToggleOpenBlock(metalProps().setId(key), SoundEvents.PISTON_EXTEND, VoxelShapeUtil.box(4, 0, 5, 12, 6, 11)));
        DINING_TABLE = reg("dining_table", key -> new ConnectTableBlock(woodProps().setId(key),
                new double[][]{VoxelShapeUtil.box(0, 13, 0, 16, 16, 16), VoxelShapeUtil.box(1, 0, 1, 3, 13, 3), VoxelShapeUtil.box(13, 0, 1, 15, 13, 3), VoxelShapeUtil.box(1, 0, 13, 3, 13, 15), VoxelShapeUtil.box(13, 0, 13, 15, 13, 15)},
                new double[][]{VoxelShapeUtil.box(0, 13, 0, 16, 16, 16), VoxelShapeUtil.box(1, 0, 1, 3, 13, 3), VoxelShapeUtil.box(1, 0, 13, 3, 13, 15)},
                new double[][]{VoxelShapeUtil.box(0, 13, 0, 16, 16, 16)},
                new double[][]{VoxelShapeUtil.box(0, 13, 0, 16, 16, 16), VoxelShapeUtil.box(13, 0, 1, 15, 13, 3), VoxelShapeUtil.box(13, 0, 13, 15, 13, 15)}));
        DINING_CHAIR = reg("dining_chair", key -> new DyeableSeatBlock(woodProps().setId(key), DyeColor.WHITE, 0.45,
                VoxelShapeUtil.box(3, 6, 3, 13, 8, 13), VoxelShapeUtil.box(3, 8, 11, 13, 16, 13),
                VoxelShapeUtil.box(3, 0, 3, 5, 6, 5), VoxelShapeUtil.box(11, 0, 3, 13, 6, 5),
                VoxelShapeUtil.box(3, 0, 11, 5, 6, 13), VoxelShapeUtil.box(11, 0, 11, 13, 6, 13)));
        BAR_STOOL = reg("bar_stool", key -> new DyeableSeatBlock(metalProps().setId(key), DyeColor.RED, 0.62,
                VoxelShapeUtil.box(4, 10, 4, 12, 12, 12), VoxelShapeUtil.box(7, 1, 7, 9, 10, 9), VoxelShapeUtil.box(4, 0, 4, 12, 1, 12)));
        BAR_COUNTER = reg("bar_counter", key -> new ConnectTableBlock(stoneProps().setId(key),
                new double[][]{VoxelShapeUtil.box(0, 0, 2, 16, 14, 16), VoxelShapeUtil.box(0, 14, 0, 16, 16, 16)},
                new double[][]{VoxelShapeUtil.box(0, 0, 2, 16, 14, 16), VoxelShapeUtil.box(0, 14, 0, 16, 16, 16)},
                new double[][]{VoxelShapeUtil.box(0, 0, 2, 16, 14, 16), VoxelShapeUtil.box(0, 14, 0, 16, 16, 16)},
                new double[][]{VoxelShapeUtil.box(0, 0, 2, 16, 14, 16), VoxelShapeUtil.box(0, 14, 0, 16, 16, 16)}));
        KITCHEN_ISLAND = reg("kitchen_island", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(0, 13, 0, 16, 16, 16), VoxelShapeUtil.box(1, 0, 1, 15, 13, 15)));
        UPPER_KITCHEN_CABINET = reg("upper_kitchen_cabinet", key -> new ToggleOpenBlock(woodProps().setId(key), SoundEvents.BARREL_OPEN, VoxelShapeUtil.box(0, 4, 6, 16, 16, 16)));
        POT_RACK = reg("pot_rack", key -> new SimpleDecorBlock(metalProps().noCollission().setId(key), null, VoxelShapeUtil.box(1, 10, 6, 15, 16, 10)));
        KNIFE_BLOCK = reg("knife_block", key -> new SimpleDecorBlock(woodProps().setId(key), null, VoxelShapeUtil.box(5, 0, 5, 11, 8, 11)));
        CUTTING_BOARD = reg("cutting_board", key -> new SimpleDecorBlock(woodProps().setId(key), null, VoxelShapeUtil.box(3, 0, 4, 13, 1.5, 12)));
        TEA_SET = reg("tea_set", key -> new SimpleDecorBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.5f).sound(SoundType.DECORATED_POT).noOcclusion().setId(key),
                null, VoxelShapeUtil.box(3, 0, 3, 13, 6, 13)));
        KITCHEN_TRASH_BIN = reg("kitchen_trash_bin", key -> new ToggleOpenBlock(metalProps().setId(key), SoundEvents.IRON_TRAPDOOR_OPEN, VoxelShapeUtil.box(3, 0, 3, 13, 12, 13)));

        // Bathroom (+10)
        TOILET = reg("toilet", key -> new ToiletBlock(stoneProps().setId(key),
                VoxelShapeUtil.box(4, 0, 3, 12, 7, 13), VoxelShapeUtil.box(3, 7, 10, 13, 15, 15)));
        BATHTUB = reg("bathtub", key -> new com.noithat.block.TwoBlockBathtubBlock(stoneProps().setId(key)));
        SHOWER_UNIT = reg("shower_unit", key -> new WaterFixtureBlock(metalProps().setId(key), false,
                VoxelShapeUtil.box(7, 0, 13, 9, 22, 15), VoxelShapeUtil.box(5, 20, 9, 11, 22, 13)));
        BATHROOM_VANITY = reg("bathroom_vanity", key -> new WaterFixtureBlock(stoneProps().setId(key), true,
                VoxelShapeUtil.box(1, 0, 2, 15, 13, 15), VoxelShapeUtil.box(1.5, 13, 14, 14.5, 25, 16)));
        MEDICINE_CABINET = reg("medicine_cabinet", key -> new ToggleOpenBlock(metalProps().setId(key), SoundEvents.IRON_DOOR_OPEN, VoxelShapeUtil.box(2, 3, 11, 14, 15, 16)));
        TOWEL_RACK = reg("towel_rack", key -> new DyeableDecorBlock(metalProps().setId(key), DyeColor.LIGHT_BLUE, VoxelShapeUtil.box(2, 8, 12, 14, 12, 16)));
        TOILET_PAPER_HOLDER = reg("toilet_paper_holder", key -> new SimpleDecorBlock(metalProps().noCollission().setId(key), null, VoxelShapeUtil.box(5, 7, 12, 11, 11, 16)));
        WASHING_MACHINE = reg("washing_machine", key -> new ToggleLightBlock(metalProps().setId(key), SoundEvents.LEVER_CLICK, false, false, VoxelShapeUtil.box(1, 0, 1, 15, 16, 15)));
        BATH_MAT = reg("bath_mat", key -> new DyeableDecorBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.3f).sound(SoundType.WOOL).noOcclusion().noCollission().setId(key),
                DyeColor.CYAN, VoxelShapeUtil.box(2, 0, 3, 14, 1, 13)));
        MIRROR_LAMP = reg("mirror_lamp", key -> new ToggleLightBlock(metalProps().noCollission().lightLevel(s -> s.getValue(ModProperties.LIT) ? 13 : 0).setId(key),
                SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(2, 11, 12, 14, 14, 16)));

        // Garden, Cafe & Treasury (+22)
        PATIO_UMBRELLA_TABLE = reg("patio_umbrella_table", key -> new PatioUmbrellaBlock(woodProps().setId(key)));
        POOL_LOUNGER = reg("pool_lounger", key -> new DyeableSeatBlock(woodProps().setId(key), DyeColor.LIGHT_BLUE, 0.36,
                VoxelShapeUtil.box(2, 3, 0, 14, 6, 12), VoxelShapeUtil.box(2, 6, 11, 14, 12, 15),
                VoxelShapeUtil.box(2, 0, 1, 4, 3, 3), VoxelShapeUtil.box(12, 0, 1, 14, 3, 3),
                VoxelShapeUtil.box(2, 0, 13, 4, 3, 15), VoxelShapeUtil.box(12, 0, 13, 14, 3, 15)));
        BBQ_GRILL = reg("bbq_grill", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 12 : 0).setId(key),
                SoundEvents.FLINTANDSTEEL_USE, true, true,
                VoxelShapeUtil.box(2, 10, 2, 14, 15, 14), VoxelShapeUtil.box(3, 0, 3, 5, 10, 5),
                VoxelShapeUtil.box(11, 0, 3, 13, 10, 5), VoxelShapeUtil.box(3, 0, 11, 5, 10, 13), VoxelShapeUtil.box(11, 0, 11, 13, 10, 13)));
        GARDEN_FOUNTAIN = reg("garden_fountain", key -> new WaterFixtureBlock(stoneProps().setId(key), true,
                VoxelShapeUtil.box(0, 0, 0, 16, 5, 16), VoxelShapeUtil.box(5, 5, 5, 11, 15, 11), VoxelShapeUtil.box(3, 13, 3, 13, 16, 13)));
        FLOWER_ARCH = reg("flower_arch", key -> new SimpleDecorBlock(woodProps().noCollission().setId(key), null,
                VoxelShapeUtil.box(0, 0, 6, 2, 16, 10), VoxelShapeUtil.box(14, 0, 6, 16, 16, 10), VoxelShapeUtil.box(0, 14, 5, 16, 16, 11)));
        WHITE_PICKET_FENCE = reg("white_picket_fence", key -> new ConnectTableBlock(woodProps().setId(key),
                new double[][]{VoxelShapeUtil.box(0, 0, 6, 16, 14, 10)},
                new double[][]{VoxelShapeUtil.box(0, 0, 6, 16, 14, 10)},
                new double[][]{VoxelShapeUtil.box(0, 0, 6, 16, 14, 10)},
                new double[][]{VoxelShapeUtil.box(0, 0, 6, 16, 14, 10)}));
        GARDEN_LAMP_POST = reg("garden_lamp_post", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key),
                SoundEvents.LEVER_CLICK, true, false,
                VoxelShapeUtil.box(6, 0, 6, 10, 3, 10), VoxelShapeUtil.box(7, 3, 7, 9, 18, 9), VoxelShapeUtil.box(5, 18, 5, 11, 24, 11)));
        HANGING_LANTERN = reg("hanging_lantern", key -> new ToggleLightBlock(metalProps().noCollission().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key),
                SoundEvents.LEVER_CLICK, true, false,
                VoxelShapeUtil.box(5, 3, 5, 11, 11, 11), VoxelShapeUtil.box(7, 11, 7, 9, 16, 9)));
        BONSAI_TREE = reg("bonsai_tree", key -> new SimpleDecorBlock(stoneProps().setId(key), null,
                VoxelShapeUtil.box(3, 0, 4, 13, 3, 12), VoxelShapeUtil.box(6, 3, 6, 10, 8, 10), VoxelShapeUtil.box(3, 8, 3, 13, 14, 13)));
        GARDEN_WHEELBARROW = reg("garden_wheelbarrow", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(3, 3, 3, 13, 10, 13), VoxelShapeUtil.box(6, 0, 0, 10, 4, 4)));
        BIRDHOUSE = reg("birdhouse", key -> new SimpleDecorBlock(woodProps().setId(key), SoundEvents.PARROT_AMBIENT, false,
                VoxelShapeUtil.box(7, 0, 7, 9, 10, 9), VoxelShapeUtil.box(4, 10, 4, 12, 16, 12)));
        OUTDOOR_CHESS_TABLE = reg("outdoor_chess_table", key -> new SimpleDecorBlock(stoneProps().setId(key), SoundEvents.WOOD_HIT, false,
                VoxelShapeUtil.box(2, 11, 2, 14, 14, 14), VoxelShapeUtil.box(6, 0, 6, 10, 11, 10)));
        SHIELD_RACK = reg("shield_rack", key -> new SingleDisplayBlock(woodProps().setId(key), true, VoxelShapeUtil.box(3, 2, 13, 13, 14, 16)));
        HELMET_STAND = reg("helmet_stand", key -> new SingleDisplayBlock(woodProps().setId(key), false,
                VoxelShapeUtil.box(4, 0, 4, 12, 2, 12), VoxelShapeUtil.box(7, 2, 7, 9, 11, 9), VoxelShapeUtil.box(6, 11, 6, 10, 14, 10)));
        DECORATIVE_STATUE = reg("decorative_statue", key -> new SimpleDecorBlock(stoneProps().setId(key), null,
                VoxelShapeUtil.box(3, 0, 3, 13, 3, 13), VoxelShapeUtil.box(5, 3, 5, 11, 16, 11)));
        TREASURE_CHEST = reg("treasure_chest", key -> new GenericStorageBlock(woodProps().setId(key), VoxelShapeUtil.box(1, 0, 2, 15, 12, 14)));
        CRYSTAL_CHANDELIER = reg("crystal_chandelier", key -> new ToggleLightBlock(metalProps().noCollission().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key),
                SoundEvents.AMETHYST_BLOCK_CHIME, true, false,
                VoxelShapeUtil.box(7, 10, 7, 9, 16, 9), VoxelShapeUtil.box(2, 4, 2, 14, 10, 14)));
        BRASS_WALL_SCONCE = reg("brass_wall_sconce", key -> new ToggleLightBlock(metalProps().noCollission().lightLevel(s -> s.getValue(ModProperties.LIT) ? 14 : 0).setId(key),
                SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(6, 4, 11, 10, 13, 16)));
        CAFE_SIGN = reg("cafe_sign", key -> new SimpleDecorBlock(woodProps().noCollission().setId(key), null, VoxelShapeUtil.box(2, 4, 12, 14, 14, 16)));
        DIRECTION_SIGNPOST = reg("direction_signpost", key -> new SimpleDecorBlock(woodProps().setId(key), null,
                VoxelShapeUtil.box(7, 0, 7, 9, 16, 9), VoxelShapeUtil.box(2, 11, 6, 14, 15, 10)));
        TABLE_VASE = reg("table_vase", key -> new SimpleDecorBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.6f).sound(SoundType.DECORATED_POT).noOcclusion().setId(key),
                null, VoxelShapeUtil.box(5, 0, 5, 11, 9, 11)));
        CANDLE_CANDELABRA = reg("candle_candelabra", key -> new ToggleLightBlock(metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 14 : 0).setId(key),
                SoundEvents.FLINTANDSTEEL_USE, true, false,
                VoxelShapeUtil.box(5, 0, 5, 11, 2, 11), VoxelShapeUtil.box(3, 2, 7, 13, 12, 9)));

        ModBlocksPack2.init();
    }

    public static BlockBehaviour.Properties woodProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.6f, 3.0f).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.NORMAL);
    }

    public static BlockBehaviour.Properties stoneProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f, 5.0f).sound(SoundType.STONE).noOcclusion();
    }

    public static BlockBehaviour.Properties metalProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f, 6.0f).sound(SoundType.METAL).noOcclusion();
    }

    public static Supplier<Block> reg(String name, Function<ResourceKey<Block>, Block> factory) {
        Supplier<Block> registered = Services.PLATFORM.registerBlock(name, factory);
        ALL_BLOCKS.add(registered);
        return registered;
    }

    public static List<Supplier<Block>> getAllBlocks() {
        return Collections.unmodifiableList(ALL_BLOCKS);
    }
}
