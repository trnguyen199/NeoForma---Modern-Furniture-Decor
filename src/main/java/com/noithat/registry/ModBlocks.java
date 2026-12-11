package com.noithat.registry;

import com.noithat.NoiThatMod;
import com.noithat.block.*;
import com.noithat.block.generic.*;
import com.noithat.block.generic.WaterFixtureBlock.BathtubBlock;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registers all 101 furniture blocks (plus Paintbrush = 102 items total) across all room themes.
 * Over 87% of blocks are pure BlockState + static JSON models (zero BlockEntity overhead).
 */
public final class ModBlocks {

    private static final List<Block> ALL_BLOCKS = new ArrayList<>();

    // ======================== PACK 1.0: LIVING & BEDROOM (CORE) ========================
    public static final Block COFFEE_TABLE = register("coffee_table", new CoffeeTableBlock(woodSettings().nonOpaque()));
    public static final Block SOFA = register("sofa", new SofaBlock(woodSettings().sounds(BlockSoundGroup.WOOL).nonOpaque()));
    public static final Block ARMCHAIR = register("armchair", new ArmchairBlock(woodSettings().sounds(BlockSoundGroup.WOOL).nonOpaque()));
    public static final Block BOOKSHELF = register("bookshelf", new BookshelfBlock(woodSettings().nonOpaque()));
    public static final Block CURTAIN = register("curtain", new CurtainBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(0.6f).sounds(BlockSoundGroup.WOOL).nonOpaque().noCollision()
    ));
    public static final Block BEDSIDE_LAMP = register("bedside_lamp", new BedsideLampBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.GOLD).strength(0.8f).sounds(BlockSoundGroup.GLASS).nonOpaque()
                    .luminance(state -> state.get(ModProperties.LIT) ? 14 : 0)
    ));
    public static final Block FURNITURE_WORKBENCH = register("furniture_workbench", new FurnitureWorkbenchBlock(woodSettings().nonOpaque()));

    // ======================== PACK 1.1: ARMORY & TREASURY (CORE) ========================
    public static final Block WEAPON_RACK = register("weapon_rack", new WeaponRackBlock(woodSettings().nonOpaque()));
    public static final Block DISPLAY_PEDESTAL = register("display_pedestal", new DisplayPedestalBlock(stoneSettings().nonOpaque()));
    public static final Block LOCKED_SHOWCASE = register("locked_showcase", new LockedShowcaseBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).strength(2.5f, 6.0f).sounds(BlockSoundGroup.GLASS).nonOpaque()
    ));
    public static final Block MAILBOX = register("mailbox", new MailboxBlock(metalSettings().nonOpaque()));

    // ======================== PACK 1.2: KITCHEN & GARDEN (CORE) ========================
    public static final Block KITCHEN_CABINET = register("kitchen_cabinet", new KitchenCabinetBlock(woodSettings().nonOpaque()));
    public static final Block KITCHEN_SINK = register("kitchen_sink", new KitchenSinkBlock(stoneSettings().nonOpaque()));
    public static final Block FOOD_PLATE = register("food_plate", new FoodPlateBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(0.5f).sounds(BlockSoundGroup.DECORATED_POT).nonOpaque()
    ));
    public static final Block GARDEN_SWING = register("garden_swing", new GardenSwingBlock(woodSettings().nonOpaque()));
    public static final Block PARK_BENCH = register("park_bench", new ParkBenchBlock(woodSettings().nonOpaque()));
    public static final Block FIREPLACE = register("fireplace", new FireplaceBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).strength(2.5f).sounds(BlockSoundGroup.STONE).nonOpaque()
                    .luminance(state -> state.get(ModProperties.LIT) ? 15 : 0)
    ));

    // ======================== LIVING ROOM & ENTERTAINMENT (+18) ========================
    public static final Block TV_STAND = register("tv_stand", new ToggleOpenBlock(
            woodSettings().nonOpaque(), SoundEvents.BLOCK_WOODEN_DOOR_OPEN,
            VoxelShapeUtil.box(0, 2, 2, 16, 10, 14), VoxelShapeUtil.box(1, 0, 3, 3, 2, 13), VoxelShapeUtil.box(13, 0, 3, 15, 2, 13)));
    public static final Block FLAT_SCREEN_TV = register("flat_screen_tv", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 8 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, true, false,
            VoxelShapeUtil.box(5, 0, 6, 11, 2, 10), VoxelShapeUtil.box(7, 2, 7, 9, 4, 9), VoxelShapeUtil.box(1, 4, 7, 15, 14, 9)));
    public static final Block FLOOR_SPEAKER = register("floor_speaker", new SimpleDecorBlock(
            woodSettings().nonOpaque(), SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), true,
            VoxelShapeUtil.box(3, 0, 3, 13, 16, 13)));
    public static final Block ROUND_COFFEE_TABLE = register("round_coffee_table", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(1, 6, 1, 15, 8, 15), VoxelShapeUtil.box(6, 0, 6, 10, 6, 10), VoxelShapeUtil.box(4, 0, 4, 12, 1, 12)));
    public static final Block SIDE_TABLE = register("side_table", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(2, 10, 2, 14, 12, 14), VoxelShapeUtil.box(3, 0, 3, 5, 10, 5), VoxelShapeUtil.box(11, 0, 3, 13, 10, 5),
            VoxelShapeUtil.box(3, 0, 11, 5, 10, 13), VoxelShapeUtil.box(11, 0, 11, 13, 10, 13)));
    public static final Block BEAN_BAG = register("bean_bag", new DyeableSeatBlock(
            woodSettings().sounds(BlockSoundGroup.WOOL).nonOpaque(), DyeColor.LIGHT_BLUE, 0.36,
            VoxelShapeUtil.box(2, 0, 2, 14, 7, 14), VoxelShapeUtil.box(3, 7, 9, 13, 11, 14)));
    public static final Block OTTOMAN = register("ottoman", new DyeableSeatBlock(
            woodSettings().sounds(BlockSoundGroup.WOOL).nonOpaque(), DyeColor.ORANGE, 0.38,
            VoxelShapeUtil.box(3, 2, 3, 13, 7, 13), VoxelShapeUtil.box(4, 0, 4, 5, 2, 5), VoxelShapeUtil.box(11, 0, 4, 12, 2, 5),
            VoxelShapeUtil.box(4, 0, 11, 5, 2, 12), VoxelShapeUtil.box(11, 0, 11, 12, 2, 12)));
    public static final Block GRAND_PIANO = register("grand_piano", new SimpleDecorBlock(
            woodSettings().nonOpaque(), SoundEvents.BLOCK_NOTE_BLOCK_HARP.value(), true,
            VoxelShapeUtil.box(1, 7, 1, 15, 14, 15), VoxelShapeUtil.box(1, 5, 0, 15, 8, 5),
            VoxelShapeUtil.box(2, 0, 2, 4, 7, 4), VoxelShapeUtil.box(12, 0, 2, 14, 7, 4), VoxelShapeUtil.box(7, 0, 12, 9, 7, 14)));
    public static final Block GUITAR_STAND = register("guitar_stand", new SimpleDecorBlock(
            woodSettings().nonOpaque(), SoundEvents.BLOCK_NOTE_BLOCK_GUITAR.value(), true,
            VoxelShapeUtil.box(4, 0, 5, 12, 1, 11), VoxelShapeUtil.box(5, 2, 6, 11, 10, 9), VoxelShapeUtil.box(7, 10, 7, 9, 16, 8)));
    public static final Block GRANDFATHER_CLOCK = register("grandfather_clock", new SimpleDecorBlock(
            woodSettings().nonOpaque(), SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), false,
            VoxelShapeUtil.box(3, 0, 3, 13, 4, 13), VoxelShapeUtil.box(4, 4, 4, 12, 18, 12), VoxelShapeUtil.box(3, 18, 3, 13, 24, 13)));
    public static final Block PATTERNED_RUG = register("patterned_rug", new DyeableDecorBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(0.3f).sounds(BlockSoundGroup.WOOL).nonOpaque().noCollision(),
            DyeColor.RED, VoxelShapeUtil.box(0, 0, 0, 16, 1, 16)));
    public static final Block CORNER_SHELF = register("corner_shelf", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(0, 0, 8, 16, 16, 16), VoxelShapeUtil.box(8, 0, 0, 16, 16, 8)));
    public static final Block WALL_PICTURE_FRAME = register("wall_picture_frame", new SimpleDecorBlock(
            woodSettings().nonOpaque().noCollision(), null,
            VoxelShapeUtil.box(2, 3, 14, 14, 13, 16)));
    public static final Block LOUVERED_SHUTTER = register("louvered_shutter", new ToggleOpenBlock(
            woodSettings().nonOpaque(), SoundEvents.BLOCK_WOODEN_TRAPDOOR_OPEN,
            VoxelShapeUtil.box(0, 0, 13, 16, 16, 15)));
    public static final Block MINI_AQUARIUM = register("mini_aquarium", new ToggleLightBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_BLUE).strength(1.0f).sounds(BlockSoundGroup.GLASS).nonOpaque()
                    .luminance(s -> s.get(ModProperties.LIT) ? 10 : 0),
            SoundEvents.BLOCK_WATER_AMBIENT, true, false,
            VoxelShapeUtil.box(1, 0, 2, 15, 2, 14), VoxelShapeUtil.box(2, 2, 3, 14, 12, 13), VoxelShapeUtil.box(1, 12, 2, 15, 14, 14)));
    public static final Block CEILING_FAN = register("ceiling_fan", new ToggleLightBlock(
            metalSettings().nonOpaque().noCollision(), SoundEvents.BLOCK_LEVER_CLICK, false, false,
            VoxelShapeUtil.box(6, 11, 6, 10, 16, 10), VoxelShapeUtil.box(0, 11, 7, 16, 12, 9), VoxelShapeUtil.box(7, 11, 0, 9, 12, 16)));
    public static final Block MODERN_HEATER = register("modern_heater", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 11 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, true, false,
            VoxelShapeUtil.box(2, 0, 5, 14, 12, 11)));
    public static final Block ROLLER_BLIND = register("roller_blind", new DyeableToggleOpenBlock(
            woodSettings().sounds(BlockSoundGroup.WOOL).nonOpaque().noCollision(), DyeColor.WHITE,
            VoxelShapeUtil.box(0, 13, 13, 16, 16, 15), VoxelShapeUtil.box(0, 2, 13.5, 16, 13, 14.5)));

    // ======================== BEDROOM & STUDY (+16) ========================
    public static final Block WARDROBE = register("wardrobe", new GenericStorageBlock(
            woodSettings().nonOpaque(), VoxelShapeUtil.box(1, 0, 1, 15, 24, 15)));
    public static final Block VANITY_TABLE = register("vanity_table", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(0, 9, 2, 16, 12, 15), VoxelShapeUtil.box(1, 0, 3, 4, 9, 14), VoxelShapeUtil.box(12, 0, 3, 15, 9, 14),
            VoxelShapeUtil.box(3, 12, 13, 13, 22, 15)));
    public static final Block NIGHTSTAND = register("nightstand", new GenericStorageBlock(
            woodSettings().nonOpaque(), VoxelShapeUtil.box(2, 2, 2, 14, 12, 14),
            VoxelShapeUtil.box(2, 0, 2, 4, 2, 4), VoxelShapeUtil.box(12, 0, 2, 14, 2, 4),
            VoxelShapeUtil.box(2, 0, 12, 4, 2, 14), VoxelShapeUtil.box(12, 0, 12, 14, 2, 14)));
    public static final Block STUDY_DESK = register("study_desk", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(0, 11, 1, 16, 13, 15), VoxelShapeUtil.box(1, 0, 2, 3, 11, 14), VoxelShapeUtil.box(11, 0, 2, 15, 11, 14)));
    public static final Block OFFICE_CHAIR = register("office_chair", new DyeableSeatBlock(
            metalSettings().nonOpaque(), DyeColor.BLACK, 0.48,
            VoxelShapeUtil.box(3, 0, 3, 13, 2, 13), VoxelShapeUtil.box(7, 2, 7, 9, 6, 9),
            VoxelShapeUtil.box(3, 6, 3, 13, 8, 13), VoxelShapeUtil.box(3, 8, 11, 13, 16, 13)));
    public static final Block WALL_BOOKSHELF = register("wall_bookshelf", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(1, 6, 10, 15, 15, 16)));
    public static final Block DESK_LAMP = register("desk_lamp", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 13 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, true, false,
            VoxelShapeUtil.box(5, 0, 5, 11, 2, 11), VoxelShapeUtil.box(7, 2, 9, 9, 10, 11), VoxelShapeUtil.box(5, 9, 4, 11, 12, 10)));
    public static final Block FLOOR_LAMP = register("floor_lamp", new DyeableLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 15 : 0),
            DyeColor.YELLOW, true,
            VoxelShapeUtil.box(4, 0, 4, 12, 2, 12), VoxelShapeUtil.box(7, 2, 7, 9, 18, 9), VoxelShapeUtil.box(3, 16, 3, 13, 24, 13)));
    public static final Block ALARM_CLOCK = register("alarm_clock", new SimpleDecorBlock(
            metalSettings().nonOpaque(), SoundEvents.BLOCK_BELL_USE, false,
            VoxelShapeUtil.box(5, 0, 6, 11, 6, 10)));
    public static final Block LAPTOP_SETUP = register("laptop_setup", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 6 : 0),
            SoundEvents.UI_BUTTON_CLICK.value(), true, false,
            VoxelShapeUtil.box(3, 0, 3, 13, 1, 12), VoxelShapeUtil.box(3, 1, 11, 13, 8, 12)));
    public static final Block SHOE_RACK = register("shoe_rack", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(1, 0, 3, 15, 10, 13)));
    public static final Block COAT_RACK = register("coat_rack", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(4, 0, 4, 12, 2, 12), VoxelShapeUtil.box(7, 2, 7, 9, 22, 9), VoxelShapeUtil.box(4, 18, 4, 12, 20, 12)));
    public static final Block JEWELRY_BOX = register("jewelry_box", new ToggleOpenBlock(
            woodSettings().nonOpaque(), SoundEvents.BLOCK_WOODEN_TRAPDOOR_OPEN,
            VoxelShapeUtil.box(4, 0, 5, 12, 5, 11)));
    public static final Block BED_CHEST = register("bed_chest", new GenericStorageBlock(
            woodSettings().nonOpaque(), VoxelShapeUtil.box(1, 0, 3, 15, 9, 13)));
    public static final Block THROW_PILLOW = register("throw_pillow", new DyeableDecorBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(0.4f).sounds(BlockSoundGroup.WOOL).nonOpaque(),
            DyeColor.PINK, VoxelShapeUtil.box(4, 0, 4, 12, 5, 12)));
    public static final Block INDOOR_POTTED_PLANT = register("indoor_potted_plant", new SimpleDecorBlock(
            stoneSettings().nonOpaque(), null,
            VoxelShapeUtil.box(4, 0, 4, 12, 7, 12), VoxelShapeUtil.box(3, 7, 3, 13, 15, 13)));

    // ======================== KITCHEN & DINING (+18) ========================
    public static final Block DOUBLE_FRIDGE = register("double_fridge", new GenericStorageBlock(
            metalSettings().nonOpaque(), VoxelShapeUtil.box(1, 0, 1, 15, 24, 15)));
    public static final Block GAS_STOVE = register("gas_stove", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 10 : 0),
            SoundEvents.ITEM_FLINTANDSTEEL_USE, false, false,
            VoxelShapeUtil.box(0, 0, 1, 16, 15, 16), VoxelShapeUtil.box(2, 15, 3, 14, 16, 14)));
    public static final Block RANGE_HOOD = register("range_hood", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 10 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, true, false,
            VoxelShapeUtil.box(0, 4, 2, 16, 9, 16), VoxelShapeUtil.box(5, 9, 9, 11, 16, 16)));
    public static final Block BAKING_OVEN = register("baking_oven", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 11 : 0),
            SoundEvents.BLOCK_IRON_DOOR_OPEN, false, false,
            VoxelShapeUtil.box(1, 0, 2, 15, 14, 15)));
    public static final Block MICROWAVE = register("microwave", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 7 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, false, false,
            VoxelShapeUtil.box(2, 0, 3, 14, 8, 13)));
    public static final Block COFFEE_MAKER = register("coffee_maker", new SimpleDecorBlock(
            metalSettings().nonOpaque(), SoundEvents.BLOCK_BREWING_STAND_BREW, false,
            VoxelShapeUtil.box(4, 0, 4, 12, 11, 12)));
    public static final Block TOASTER = register("toaster", new ToggleOpenBlock(
            metalSettings().nonOpaque(), SoundEvents.BLOCK_PISTON_EXTEND,
            VoxelShapeUtil.box(4, 0, 5, 12, 6, 11)));
    public static final Block DINING_TABLE = register("dining_table", new ConnectTableBlock(
            woodSettings().nonOpaque(),
            new double[][]{VoxelShapeUtil.box(0, 13, 0, 16, 16, 16), VoxelShapeUtil.box(1, 0, 1, 3, 13, 3), VoxelShapeUtil.box(13, 0, 1, 15, 13, 3), VoxelShapeUtil.box(1, 0, 13, 3, 13, 15), VoxelShapeUtil.box(13, 0, 13, 15, 13, 15)},
            new double[][]{VoxelShapeUtil.box(0, 13, 0, 16, 16, 16), VoxelShapeUtil.box(1, 0, 1, 3, 13, 3), VoxelShapeUtil.box(1, 0, 13, 3, 13, 15)},
            new double[][]{VoxelShapeUtil.box(0, 13, 0, 16, 16, 16)},
            new double[][]{VoxelShapeUtil.box(0, 13, 0, 16, 16, 16), VoxelShapeUtil.box(13, 0, 1, 15, 13, 3), VoxelShapeUtil.box(13, 0, 13, 15, 13, 15)}
    ));
    public static final Block DINING_CHAIR = register("dining_chair", new DyeableSeatBlock(
            woodSettings().nonOpaque(), DyeColor.WHITE, 0.45,
            VoxelShapeUtil.box(3, 6, 3, 13, 8, 13), VoxelShapeUtil.box(3, 8, 11, 13, 16, 13),
            VoxelShapeUtil.box(3, 0, 3, 5, 6, 5), VoxelShapeUtil.box(11, 0, 3, 13, 6, 5),
            VoxelShapeUtil.box(3, 0, 11, 5, 6, 13), VoxelShapeUtil.box(11, 0, 11, 13, 6, 13)));
    public static final Block BAR_STOOL = register("bar_stool", new DyeableSeatBlock(
            metalSettings().nonOpaque(), DyeColor.RED, 0.62,
            VoxelShapeUtil.box(4, 10, 4, 12, 12, 12), VoxelShapeUtil.box(7, 1, 7, 9, 10, 9), VoxelShapeUtil.box(4, 0, 4, 12, 1, 12)));
    public static final Block BAR_COUNTER = register("bar_counter", new ConnectTableBlock(
            stoneSettings().nonOpaque(),
            new double[][]{VoxelShapeUtil.box(0, 0, 2, 16, 14, 16), VoxelShapeUtil.box(0, 14, 0, 16, 16, 16)},
            new double[][]{VoxelShapeUtil.box(0, 0, 2, 16, 14, 16), VoxelShapeUtil.box(0, 14, 0, 16, 16, 16)},
            new double[][]{VoxelShapeUtil.box(0, 0, 2, 16, 14, 16), VoxelShapeUtil.box(0, 14, 0, 16, 16, 16)},
            new double[][]{VoxelShapeUtil.box(0, 0, 2, 16, 14, 16), VoxelShapeUtil.box(0, 14, 0, 16, 16, 16)}
    ));
    public static final Block KITCHEN_ISLAND = register("kitchen_island", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(0, 13, 0, 16, 16, 16), VoxelShapeUtil.box(1, 0, 1, 15, 13, 15)));
    public static final Block UPPER_KITCHEN_CABINET = register("upper_kitchen_cabinet", new ToggleOpenBlock(
            woodSettings().nonOpaque(), SoundEvents.BLOCK_BARREL_OPEN,
            VoxelShapeUtil.box(0, 4, 6, 16, 16, 16)));
    public static final Block POT_RACK = register("pot_rack", new SimpleDecorBlock(
            metalSettings().nonOpaque().noCollision(), null,
            VoxelShapeUtil.box(1, 10, 6, 15, 16, 10)));
    public static final Block KNIFE_BLOCK = register("knife_block", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(5, 0, 5, 11, 8, 11)));
    public static final Block CUTTING_BOARD = register("cutting_board", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(3, 0, 4, 13, 1.5, 12)));
    public static final Block TEA_SET = register("tea_set", new SimpleDecorBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(0.5f).sounds(BlockSoundGroup.DECORATED_POT).nonOpaque(),
            null, VoxelShapeUtil.box(3, 0, 3, 13, 6, 13)));
    public static final Block KITCHEN_TRASH_BIN = register("kitchen_trash_bin", new ToggleOpenBlock(
            metalSettings().nonOpaque(), SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN,
            VoxelShapeUtil.box(3, 0, 3, 13, 12, 13)));

    // ======================== BATHROOM (+10) ========================
    public static final Block TOILET = register("toilet", new ToiletBlock(
            stoneSettings().nonOpaque(),
            VoxelShapeUtil.box(4, 0, 3, 12, 7, 13), VoxelShapeUtil.box(3, 7, 10, 13, 15, 15)));
    public static final Block BATHTUB = register("bathtub", new BathtubBlock(
            stoneSettings().nonOpaque(),
            VoxelShapeUtil.box(0, 0, 0, 16, 10, 16)));
    public static final Block SHOWER_UNIT = register("shower_unit", new WaterFixtureBlock(
            metalSettings().nonOpaque(), false,
            VoxelShapeUtil.box(7, 0, 13, 9, 22, 15), VoxelShapeUtil.box(5, 20, 9, 11, 22, 13)));
    public static final Block BATHROOM_VANITY = register("bathroom_vanity", new WaterFixtureBlock(
            stoneSettings().nonOpaque(), true,
            VoxelShapeUtil.box(1, 0, 2, 15, 13, 15), VoxelShapeUtil.box(2, 13, 14, 14, 24, 16)));
    public static final Block MEDICINE_CABINET = register("medicine_cabinet", new ToggleOpenBlock(
            metalSettings().nonOpaque(), SoundEvents.BLOCK_IRON_DOOR_OPEN,
            VoxelShapeUtil.box(2, 3, 11, 14, 15, 16)));
    public static final Block TOWEL_RACK = register("towel_rack", new DyeableDecorBlock(
            metalSettings().nonOpaque(), DyeColor.LIGHT_BLUE,
            VoxelShapeUtil.box(2, 8, 12, 14, 12, 16)));
    public static final Block TOILET_PAPER_HOLDER = register("toilet_paper_holder", new SimpleDecorBlock(
            metalSettings().nonOpaque().noCollision(), null,
            VoxelShapeUtil.box(5, 7, 12, 11, 11, 16)));
    public static final Block WASHING_MACHINE = register("washing_machine", new ToggleLightBlock(
            metalSettings().nonOpaque(), SoundEvents.BLOCK_LEVER_CLICK, false, false,
            VoxelShapeUtil.box(1, 0, 1, 15, 16, 15)));
    public static final Block BATH_MAT = register("bath_mat", new DyeableDecorBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(0.3f).sounds(BlockSoundGroup.WOOL).nonOpaque().noCollision(),
            DyeColor.CYAN, VoxelShapeUtil.box(2, 0, 3, 14, 1, 13)));
    public static final Block MIRROR_LAMP = register("mirror_lamp", new ToggleLightBlock(
            metalSettings().nonOpaque().noCollision().luminance(s -> s.get(ModProperties.LIT) ? 13 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, true, false,
            VoxelShapeUtil.box(2, 11, 12, 14, 14, 16)));

    // ======================== GARDEN, CAFE & TREASURY (+22) ========================
    public static final Block PATIO_UMBRELLA_TABLE = register("patio_umbrella_table", new DyeableDecorBlock(
            woodSettings().nonOpaque(), DyeColor.RED,
            VoxelShapeUtil.box(1, 11, 1, 15, 13, 15), VoxelShapeUtil.box(7, 0, 7, 9, 25, 9), VoxelShapeUtil.box(0, 22, 0, 16, 25, 16)));
    public static final Block POOL_LOUNGER = register("pool_lounger", new DyeableSeatBlock(
            woodSettings().nonOpaque(), DyeColor.LIGHT_BLUE, 0.36,
            VoxelShapeUtil.box(2, 3, 0, 14, 6, 12), VoxelShapeUtil.box(2, 6, 11, 14, 12, 15),
            VoxelShapeUtil.box(2, 0, 1, 4, 3, 3), VoxelShapeUtil.box(12, 0, 1, 14, 3, 3),
            VoxelShapeUtil.box(2, 0, 13, 4, 3, 15), VoxelShapeUtil.box(12, 0, 13, 14, 3, 15)));
    public static final Block BBQ_GRILL = register("bbq_grill", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 12 : 0),
            SoundEvents.ITEM_FLINTANDSTEEL_USE, true, true,
            VoxelShapeUtil.box(2, 10, 2, 14, 15, 14), VoxelShapeUtil.box(3, 0, 3, 5, 10, 5),
            VoxelShapeUtil.box(11, 0, 3, 13, 10, 5), VoxelShapeUtil.box(3, 0, 11, 5, 10, 13), VoxelShapeUtil.box(11, 0, 11, 13, 10, 13)));
    public static final Block GARDEN_FOUNTAIN = register("garden_fountain", new WaterFixtureBlock(
            stoneSettings().nonOpaque(), true,
            VoxelShapeUtil.box(0, 0, 0, 16, 5, 16), VoxelShapeUtil.box(5, 5, 5, 11, 15, 11), VoxelShapeUtil.box(3, 13, 3, 13, 16, 13)));
    public static final Block FLOWER_ARCH = register("flower_arch", new SimpleDecorBlock(
            woodSettings().nonOpaque().noCollision(), null,
            VoxelShapeUtil.box(0, 0, 6, 2, 16, 10), VoxelShapeUtil.box(14, 0, 6, 16, 16, 10), VoxelShapeUtil.box(0, 14, 5, 16, 16, 11)));
    public static final Block WHITE_PICKET_FENCE = register("white_picket_fence", new ConnectTableBlock(
            woodSettings().nonOpaque(),
            new double[][]{VoxelShapeUtil.box(0, 0, 6, 16, 14, 10)},
            new double[][]{VoxelShapeUtil.box(0, 0, 6, 16, 14, 10)},
            new double[][]{VoxelShapeUtil.box(0, 0, 6, 16, 14, 10)},
            new double[][]{VoxelShapeUtil.box(0, 0, 6, 16, 14, 10)}
    ));
    public static final Block GARDEN_LAMP_POST = register("garden_lamp_post", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 15 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, true, false,
            VoxelShapeUtil.box(6, 0, 6, 10, 3, 10), VoxelShapeUtil.box(7, 3, 7, 9, 18, 9), VoxelShapeUtil.box(5, 18, 5, 11, 24, 11)));
    public static final Block HANGING_LANTERN = register("hanging_lantern", new ToggleLightBlock(
            metalSettings().nonOpaque().noCollision().luminance(s -> s.get(ModProperties.LIT) ? 15 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, true, false,
            VoxelShapeUtil.box(5, 3, 5, 11, 11, 11), VoxelShapeUtil.box(7, 11, 7, 9, 16, 9)));
    public static final Block BONSAI_TREE = register("bonsai_tree", new SimpleDecorBlock(
            stoneSettings().nonOpaque(), null,
            VoxelShapeUtil.box(3, 0, 4, 13, 3, 12), VoxelShapeUtil.box(6, 3, 6, 10, 8, 10), VoxelShapeUtil.box(3, 8, 3, 13, 14, 13)));
    public static final Block GARDEN_WHEELBARROW = register("garden_wheelbarrow", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(3, 3, 3, 13, 10, 13), VoxelShapeUtil.box(6, 0, 0, 10, 4, 4)));
    public static final Block BIRDHOUSE = register("birdhouse", new SimpleDecorBlock(
            woodSettings().nonOpaque(), SoundEvents.ENTITY_PARROT_AMBIENT, false,
            VoxelShapeUtil.box(7, 0, 7, 9, 10, 9), VoxelShapeUtil.box(4, 10, 4, 12, 16, 12)));
    public static final Block OUTDOOR_CHESS_TABLE = register("outdoor_chess_table", new SimpleDecorBlock(
            stoneSettings().nonOpaque(), SoundEvents.BLOCK_WOOD_HIT, false,
            VoxelShapeUtil.box(2, 11, 2, 14, 14, 14), VoxelShapeUtil.box(6, 0, 6, 10, 11, 10)));
    public static final Block SHIELD_RACK = register("shield_rack", new SingleDisplayBlock(
            woodSettings().nonOpaque(), true, VoxelShapeUtil.box(3, 2, 13, 13, 14, 16)));
    public static final Block HELMET_STAND = register("helmet_stand", new SingleDisplayBlock(
            woodSettings().nonOpaque(), false,
            VoxelShapeUtil.box(4, 0, 4, 12, 2, 12), VoxelShapeUtil.box(7, 2, 7, 9, 11, 9), VoxelShapeUtil.box(6, 11, 6, 10, 14, 10)));
    public static final Block DECORATIVE_STATUE = register("decorative_statue", new SimpleDecorBlock(
            stoneSettings().nonOpaque(), null,
            VoxelShapeUtil.box(3, 0, 3, 13, 3, 13), VoxelShapeUtil.box(5, 3, 5, 11, 16, 11)));
    public static final Block TREASURE_CHEST = register("treasure_chest", new GenericStorageBlock(
            woodSettings().nonOpaque(), VoxelShapeUtil.box(1, 0, 2, 15, 12, 14)));
    public static final Block CRYSTAL_CHANDELIER = register("crystal_chandelier", new ToggleLightBlock(
            metalSettings().nonOpaque().noCollision().luminance(s -> s.get(ModProperties.LIT) ? 15 : 0),
            SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, true, false,
            VoxelShapeUtil.box(7, 10, 7, 9, 16, 9), VoxelShapeUtil.box(2, 4, 2, 14, 10, 14)));
    public static final Block BRASS_WALL_SCONCE = register("brass_wall_sconce", new ToggleLightBlock(
            metalSettings().nonOpaque().noCollision().luminance(s -> s.get(ModProperties.LIT) ? 14 : 0),
            SoundEvents.BLOCK_LEVER_CLICK, true, false,
            VoxelShapeUtil.box(6, 4, 11, 10, 13, 16)));
    public static final Block CAFE_SIGN = register("cafe_sign", new SimpleDecorBlock(
            woodSettings().nonOpaque().noCollision(), null,
            VoxelShapeUtil.box(2, 4, 12, 14, 14, 16)));
    public static final Block DIRECTION_SIGNPOST = register("direction_signpost", new SimpleDecorBlock(
            woodSettings().nonOpaque(), null,
            VoxelShapeUtil.box(7, 0, 7, 9, 16, 9), VoxelShapeUtil.box(2, 11, 6, 14, 15, 10)));
    public static final Block TABLE_VASE = register("table_vase", new SimpleDecorBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(0.6f).sounds(BlockSoundGroup.DECORATED_POT).nonOpaque(),
            null, VoxelShapeUtil.box(5, 0, 5, 11, 9, 11)));
    public static final Block CANDLE_CANDELABRA = register("candle_candelabra", new ToggleLightBlock(
            metalSettings().nonOpaque().luminance(s -> s.get(ModProperties.LIT) ? 14 : 0),
            SoundEvents.ITEM_FLINTANDSTEEL_USE, true, false,
            VoxelShapeUtil.box(5, 0, 5, 11, 2, 11), VoxelShapeUtil.box(3, 2, 7, 13, 12, 9)));

    private ModBlocks() {}

    private static AbstractBlock.Settings woodSettings() {
        return AbstractBlock.Settings.create()
                .mapColor(MapColor.OAK_TAN)
                .strength(1.6f, 3.0f)
                .sounds(BlockSoundGroup.WOOD)
                .pistonBehavior(PistonBehavior.NORMAL);
    }

    private static AbstractBlock.Settings stoneSettings() {
        return AbstractBlock.Settings.create()
                .mapColor(MapColor.STONE_GRAY)
                .strength(2.0f, 5.0f)
                .sounds(BlockSoundGroup.STONE);
    }

    private static AbstractBlock.Settings metalSettings() {
        return AbstractBlock.Settings.create()
                .mapColor(MapColor.IRON_GRAY)
                .strength(2.5f, 6.0f)
                .sounds(BlockSoundGroup.METAL);
    }

    private static <T extends Block> T register(String name, T block) {
        Identifier id = Identifier.of(NoiThatMod.MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        ALL_BLOCKS.add(block);
        return block;
    }

    public static List<Block> getAllBlocks() {
        return Collections.unmodifiableList(ALL_BLOCKS);
    }

    public static void init() {
        // Class-load triggers registration.
    }
}
