package com.noithat.registry;

import com.noithat.block.ModProperties;
import com.noithat.block.generic.*;
import com.noithat.util.VoxelShapeUtil;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.List;
import java.util.function.Supplier;

/**
 * Registers Pack 2 (+100 detailed furniture items, bringing NeoForma to 202 total items).
 */
public final class ModBlocksPack2 {

    public static Supplier<Block> CHESTERFIELD_SOFA;
    public static Supplier<Block> HANGING_EGG_CHAIR;
    public static Supplier<Block> ROCKING_CHAIR;
    public static Supplier<Block> BAY_WINDOW_BENCH;
    public static Supplier<Block> VELVET_CHAISE_LOUNGE;
    public static Supplier<Block> ROUND_TUFTED_POUF;
    public static Supplier<Block> ACCENT_CONSOLE_TABLE;
    public static Supplier<Block> NESTING_SIDE_TABLES;
    public static Supplier<Block> LUXURY_BAR_CART;
    public static Supplier<Block> INDOOR_ELECTRIC_FIREPLACE;
    public static Supplier<Block> GAMING_CHAIR;
    public static Supplier<Block> L_SHAPED_GAMING_DESK;
    public static Supplier<Block> ARCADE_CABINET;
    public static Supplier<Block> PINBALL_MACHINE;
    public static Supplier<Block> VINYL_TURNTABLE;
    public static Supplier<Block> JUKEBOX_RETRO;
    public static Supplier<Block> STUDIO_SYNTHESIZER;
    public static Supplier<Block> DRUM_KIT;
    public static Supplier<Block> RECORDING_MIC_STAND;
    public static Supplier<Block> NEON_WALL_SIGN;
    public static Supplier<Block> KOTATSU_TABLE;
    public static Supplier<Block> SHOJI_SLIDING_SCREEN;
    public static Supplier<Block> ZABUTON_FLOOR_CUSHION;
    public static Supplier<Block> TATAMI_MAT;
    public static Supplier<Block> TOKONOMA_ALCOVE_SHELF;
    public static Supplier<Block> PAPER_FLOOR_LANTERN;
    public static Supplier<Block> STONE_TSUKUBAI_BASIN;
    public static Supplier<Block> KOI_MINI_POND;
    public static Supplier<Block> KIMONO_DISPLAY_STAND;
    public static Supplier<Block> LUCKY_MANEKI_SHRINE;
    public static Supplier<Block> CANOPY_FOUR_POSTER_BED;
    public static Supplier<Block> HOLLYWOOD_VANITY_MIRROR;
    public static Supplier<Block> CHEVAL_STANDING_MIRROR;
    public static Supplier<Block> WALK_IN_CLOSET_RACK;
    public static Supplier<Block> APOTHECARY_DRAWER_CHEST;
    public static Supplier<Block> SEWING_MACHINE_TABLE;
    public static Supplier<Block> ARTISTS_EASEL;
    public static Supplier<Block> ARCHITECT_DRAFTING_DESK;
    public static Supplier<Block> GLOBE_BAR_STAND;
    public static Supplier<Block> VINTAGE_TYPEWRITER;
    public static Supplier<Block> ESPRESSO_MACHINE;
    public static Supplier<Block> STAND_MIXER;
    public static Supplier<Block> GLASS_BAKERY_DISPLAY;
    public static Supplier<Block> WINE_CELLAR_RACK;
    public static Supplier<Block> ROLLING_KITCHEN_TROLLEY;
    public static Supplier<Block> BRICK_PIZZA_OVEN;
    public static Supplier<Block> CAFE_BOOTH_SEAT;
    public static Supplier<Block> PEDESTAL_CAFE_TABLE;
    public static Supplier<Block> HANGING_MENU_BOARD;
    public static Supplier<Block> TIERED_CAKE_STAND;
    public static Supplier<Block> EXECUTIVE_MAHOGANY_DESK;
    public static Supplier<Block> LADDER_LIBRARY_SHELF;
    public static Supplier<Block> ENCYCLOPEDIA_LECTERN;
    public static Supplier<Block> STAINED_GLASS_BANKER_LAMP;
    public static Supplier<Block> VINTAGE_SAFE_VAULT;
    public static Supplier<Block> WOODEN_WALL_CLOCK;
    public static Supplier<Block> BRASS_TELESCOPE;
    public static Supplier<Block> TROPHY_DISPLAY_SHELF;
    public static Supplier<Block> WALL_BULLETIN_BOARD;
    public static Supplier<Block> DOCUMENT_FILING_CABINET;
    public static Supplier<Block> CEDAR_SAUNA_BENCH;
    public static Supplier<Block> OUTDOOR_HOT_TUB;
    public static Supplier<Block> VESSEL_STONE_SINK;
    public static Supplier<Block> HEATED_TOWEL_WARMER;
    public static Supplier<Block> BAMBOO_LAUNDRY_HAMPER;
    public static Supplier<Block> WALL_ROUND_LED_MIRROR;
    public static Supplier<Block> SPA_ESSENTIAL_OIL_DIFFUSER;
    public static Supplier<Block> YOGA_MAT_ROLLED;
    public static Supplier<Block> INDOOR_DUMBBELL_RACK;
    public static Supplier<Block> STONE_FOOTBATH_TUB;
    public static Supplier<Block> PERGOLA_GAZEBO_BEAM;
    public static Supplier<Block> STONE_GARDEN_BALUSTRADE;
    public static Supplier<Block> CAST_IRON_GARDEN_BENCH;
    public static Supplier<Block> TERRARIUM_GLASS_DOME;
    public static Supplier<Block> BEEHIVE_GARDEN_BOX;
    public static Supplier<Block> POTTING_WORKBENCH_TABLE;
    public static Supplier<Block> TIERED_HERB_PLANTER;
    public static Supplier<Block> OUTDOOR_FIRE_PIT;
    public static Supplier<Block> HAMMOCK_LOUNGER;
    public static Supplier<Block> STONE_BIRDBATH;
    public static Supplier<Block> TIFFANY_STAINED_LAMP;
    public static Supplier<Block> SPUTNIK_CHANDELIER;
    public static Supplier<Block> FLOATING_CRYSTAL_ORB;
    public static Supplier<Block> INDUSTRIAL_CAGE_PENDANT;
    public static Supplier<Block> PLASMA_NOVA_LAMP;
    public static Supplier<Block> WALL_LED_HEX_PANELS;
    public static Supplier<Block> STAINED_GLASS_WINDOW_PANEL;
    public static Supplier<Block> CLASSICAL_MARBLE_BUST;
    public static Supplier<Block> CERAMIC_AMPHORA_VASE;
    public static Supplier<Block> NEON_STRIP_PILLAR;
    public static Supplier<Block> BILLIARDS_POOL_TABLE;
    public static Supplier<Block> FOOSBALL_GAME_TABLE;
    public static Supplier<Block> WALL_DARTBOARD_CABINET;
    public static Supplier<Block> CASH_REGISTER_VINTAGE;
    public static Supplier<Block> CANDY_GUMBALL_MACHINE;
    public static Supplier<Block> ENCHANTING_ASTROLABE;
    public static Supplier<Block> ALCHEMIST_POTION_RACK;
    public static Supplier<Block> GLASS_CURIO_DISPLAY_TOWER;
    public static Supplier<Block> STEAMPUNK_GEAR_CLOCK;
    public static Supplier<Block> GOLDEN_CROWN_PEDESTAL;

    private ModBlocksPack2() {}

    public static void init() {
        CHESTERFIELD_SOFA = ModBlocks.reg("chesterfield_sofa", key -> new DyeableSeatBlock(ModBlocks.woodProps().setId(key), DyeColor.BROWN, 0.52, VoxelShapeUtil.box(0.5, 0, 2, 15.5, 14, 14.5)));
        HANGING_EGG_CHAIR = ModBlocks.reg("hanging_egg_chair", key -> new DyeableSeatBlock(ModBlocks.woodProps().setId(key), DyeColor.WHITE, 0.49, VoxelShapeUtil.box(2.5, 0, 3.5, 13.5, 21.5, 14.2)));
        ROCKING_CHAIR = ModBlocks.reg("rocking_chair", key -> new DyeableSeatBlock(ModBlocks.woodProps().setId(key), DyeColor.RED, 0.5, VoxelShapeUtil.box(2.4, 0, 0.5, 13.6, 17.5, 15.5)));
        BAY_WINDOW_BENCH = ModBlocks.reg("bay_window_bench", key -> new DyeableSeatBlock(ModBlocks.woodProps().setId(key), DyeColor.CYAN, 0.61, VoxelShapeUtil.box(0, 0, 1, 16, 10, 15.5)));
        VELVET_CHAISE_LOUNGE = ModBlocks.reg("velvet_chaise_lounge", key -> new DyeableSeatBlock(ModBlocks.woodProps().setId(key), DyeColor.PURPLE, 0.46, VoxelShapeUtil.box(1, 0, 0.8, 15, 13, 15.2)));
        ROUND_TUFTED_POUF = ModBlocks.reg("round_tufted_pouf", key -> new DyeableSeatBlock(ModBlocks.woodProps().setId(key), DyeColor.LIME, 0.52, VoxelShapeUtil.box(2.5, 0, 2.5, 13.5, 8.5, 13.5)));
        ACCENT_CONSOLE_TABLE = ModBlocks.reg("accent_console_table", key -> new SimpleDecorBlock(ModBlocks.stoneProps().setId(key), null, false, VoxelShapeUtil.box(0.5, 0, 3.5, 15.5, 14.5, 13)));
        NESTING_SIDE_TABLES = ModBlocks.reg("nesting_side_tables", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(0.4, 0, 0.8, 12.4, 11.6, 14.4)));
        LUXURY_BAR_CART = ModBlocks.reg("luxury_bar_cart", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), null, false, VoxelShapeUtil.box(1.5, 0, 2.5, 14.5, 15, 13.5)));
        INDOOR_ELECTRIC_FIREPLACE = ModBlocks.reg("indoor_electric_fireplace", key -> new ToggleLightBlock(ModBlocks.stoneProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), SoundEvents.FLINTANDSTEEL_USE, true, false, VoxelShapeUtil.box(0, 0, 2.5, 16, 14.5, 14.5)));
        GAMING_CHAIR = ModBlocks.reg("gaming_chair", key -> new DyeableSeatBlock(ModBlocks.metalProps().setId(key), DyeColor.CYAN, 0.49, VoxelShapeUtil.box(2.2, 0, 2.8, 13.8, 20.5, 13.2)));
        L_SHAPED_GAMING_DESK = ModBlocks.reg("l_shaped_gaming_desk", key -> new ToggleLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 12 : 0).setId(key), SoundEvents.UI_BUTTON_CLICK.value(), true, false, VoxelShapeUtil.box(0, 0, 1, 16, 19.2, 15)));
        ARCADE_CABINET = ModBlocks.reg("arcade_cabinet", key -> new ToggleLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 13 : 0).setId(key), SoundEvents.UI_BUTTON_CLICK.value(), true, false, VoxelShapeUtil.box(1.8, 0, 1.8, 14.2, 23, 14.5)));
        PINBALL_MACHINE = ModBlocks.reg("pinball_machine", key -> new ToggleLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 12 : 0).setId(key), SoundEvents.NOTE_BLOCK_BELL.value(), true, false, VoxelShapeUtil.box(1.2, 0, 0.8, 14.8, 21.5, 15.6)));
        VINYL_TURNTABLE = ModBlocks.reg("vinyl_turntable", key -> new ToggleLightBlock(ModBlocks.woodProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 6 : 0).setId(key), SoundEvents.NOTE_BLOCK_CHIME.value(), true, false, VoxelShapeUtil.box(1.5, 0, 2.5, 14.5, 4.6, 13.5)));
        JUKEBOX_RETRO = ModBlocks.reg("jukebox_retro", key -> new ToggleLightBlock(ModBlocks.woodProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 14 : 0).setId(key), SoundEvents.NOTE_BLOCK_BELL.value(), true, false, VoxelShapeUtil.box(1.8, 0, 3.2, 14.2, 23.5, 13.5)));
        STUDIO_SYNTHESIZER = ModBlocks.reg("studio_synthesizer", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), SoundEvents.NOTE_BLOCK_PLING.value(), true, VoxelShapeUtil.box(0.5, 0, 3.5, 15.5, 13.3, 12.5)));
        DRUM_KIT = ModBlocks.reg("drum_kit", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), true, VoxelShapeUtil.box(0.2, 0, 1.2, 15.8, 13.3, 14.3)));
        RECORDING_MIC_STAND = ModBlocks.reg("recording_mic_stand", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), SoundEvents.NOTE_BLOCK_BIT.value(), false, VoxelShapeUtil.box(5, 0, 1.3, 11, 16.5, 11.4)));
        NEON_WALL_SIGN = ModBlocks.reg("neon_wall_sign", key -> new DyeableLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), DyeColor.MAGENTA, true, VoxelShapeUtil.box(1.5, 3.5, 13.8, 14.5, 13.5, 16)));
        KOTATSU_TABLE = ModBlocks.reg("kotatsu_table", key -> new DyeableSeatBlock(ModBlocks.woodProps().setId(key), DyeColor.RED, 0.58, VoxelShapeUtil.box(0.2, 0, 0.2, 15.8, 8.8, 15.8)));
        SHOJI_SLIDING_SCREEN = ModBlocks.reg("shoji_sliding_screen", key -> new ToggleOpenBlock(ModBlocks.woodProps().setId(key), SoundEvents.WOODEN_DOOR_OPEN, VoxelShapeUtil.box(0, 0, 7, 16, 16, 9)));
        ZABUTON_FLOOR_CUSHION = ModBlocks.reg("zabuton_floor_cushion", key -> new DyeableSeatBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.5f).sound(SoundType.WOOL).noOcclusion().setId(key), DyeColor.ORANGE, 0.22, VoxelShapeUtil.box(2, 0, 2, 14, 3.2, 14)));
        TATAMI_MAT = ModBlocks.reg("tatami_mat", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(0, 0, 0, 16, 2.1, 16)));
        TOKONOMA_ALCOVE_SHELF = ModBlocks.reg("tokonoma_alcove_shelf", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(1, 0, 4, 15, 16, 16)));
        PAPER_FLOOR_LANTERN = ModBlocks.reg("paper_floor_lantern", key -> new ToggleLightBlock(ModBlocks.woodProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(4, 0, 4, 12, 18.5, 12)));
        STONE_TSUKUBAI_BASIN = ModBlocks.reg("stone_tsukubai_basin", key -> new WaterFixtureBlock(ModBlocks.stoneProps().setId(key), false, VoxelShapeUtil.box(2, 0, 2, 14, 13.5, 14)));
        KOI_MINI_POND = ModBlocks.reg("koi_mini_pond", key -> new WaterFixtureBlock(ModBlocks.stoneProps().setId(key), false, VoxelShapeUtil.box(0, 0, 0, 16, 4.5, 16)));
        KIMONO_DISPLAY_STAND = ModBlocks.reg("kimono_display_stand", key -> new DyeableDecorBlock(ModBlocks.woodProps().setId(key), DyeColor.PINK, VoxelShapeUtil.box(1, 0, 5, 15, 21, 11)));
        LUCKY_MANEKI_SHRINE = ModBlocks.reg("lucky_maneki_shrine", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), SoundEvents.EXPERIENCE_ORB_PICKUP, false, VoxelShapeUtil.box(2, 0, 4, 14, 12.8, 12)));
        CANOPY_FOUR_POSTER_BED = ModBlocks.reg("canopy_four_poster_bed", key -> new com.noithat.block.CanopyBedBlock(ModBlocks.woodProps().setId(key)));
        HOLLYWOOD_VANITY_MIRROR = ModBlocks.reg("hollywood_vanity_mirror", key -> new ToggleLightBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 14 : 0).setId(key), SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(2, 0, 9.5, 14, 15.5, 14.5)));
        CHEVAL_STANDING_MIRROR = ModBlocks.reg("cheval_standing_mirror", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(2.2, 0, 4.2, 13.8, 23.4, 11.8)));
        WALK_IN_CLOSET_RACK = ModBlocks.reg("walk_in_closet_rack", key -> new DyeableDecorBlock(ModBlocks.metalProps().setId(key), DyeColor.LIGHT_BLUE, VoxelShapeUtil.box(1, 0, 4, 15, 23, 12)));
        APOTHECARY_DRAWER_CHEST = ModBlocks.reg("apothecary_drawer_chest", key -> new GenericStorageBlock(ModBlocks.woodProps().setId(key), VoxelShapeUtil.box(0.5, 0, 1.5, 15.5, 16.2, 15.5)));
        SEWING_MACHINE_TABLE = ModBlocks.reg("sewing_machine_table", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), null, false, VoxelShapeUtil.box(0.5, 0, 2, 15.5, 17.6, 14)));
        ARTISTS_EASEL = ModBlocks.reg("artists_easel", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(1.8, 0, 1.5, 14.2, 20, 15.5)));
        ARCHITECT_DRAFTING_DESK = ModBlocks.reg("architect_drafting_desk", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(0.5, 0, 1.6, 15.5, 15.5, 14.4)));
        GLOBE_BAR_STAND = ModBlocks.reg("globe_bar_stand", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), SoundEvents.WOOD_HIT, false, VoxelShapeUtil.box(4.5, 0, 4.5, 11.5, 18.2, 13.5)));
        VINTAGE_TYPEWRITER = ModBlocks.reg("vintage_typewriter", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), SoundEvents.UI_BUTTON_CLICK.value(), false, VoxelShapeUtil.box(2.5, 0, 3.8, 13.5, 10.5, 12.5)));
        ESPRESSO_MACHINE = ModBlocks.reg("espresso_machine", key -> new ToggleLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 8 : 0).setId(key), SoundEvents.BREWING_STAND_BREW, true, false, VoxelShapeUtil.box(2.5, 0, 2, 13.5, 12, 13.5)));
        STAND_MIXER = ModBlocks.reg("stand_mixer", key -> new DyeableDecorBlock(ModBlocks.metalProps().setId(key), DyeColor.LIGHT_BLUE, VoxelShapeUtil.box(4.2, 0, 3.5, 11.8, 10.2, 13)));
        GLASS_BAKERY_DISPLAY = ModBlocks.reg("glass_bakery_display", key -> new ToggleLightBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 13 : 0).setId(key), SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(0.5, 0, 1.5, 15.5, 14.5, 14.5)));
        WINE_CELLAR_RACK = ModBlocks.reg("wine_cellar_rack", key -> new GenericStorageBlock(ModBlocks.woodProps().setId(key), VoxelShapeUtil.box(0.5, 0, 2, 15.5, 16, 15)));
        ROLLING_KITCHEN_TROLLEY = ModBlocks.reg("rolling_kitchen_trolley", key -> new GenericStorageBlock(ModBlocks.woodProps().setId(key), VoxelShapeUtil.box(0.0, 0, 1.5, 15.2, 15.5, 14.5)));
        BRICK_PIZZA_OVEN = ModBlocks.reg("brick_pizza_oven", key -> new ToggleLightBlock(ModBlocks.stoneProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), SoundEvents.FLINTANDSTEEL_USE, true, true, VoxelShapeUtil.box(0, 0, 0.5, 16, 22, 15.5)));
        CAFE_BOOTH_SEAT = ModBlocks.reg("cafe_booth_seat", key -> new DyeableSeatBlock(ModBlocks.woodProps().setId(key), DyeColor.RED, 0.52, VoxelShapeUtil.box(0, 0, 2, 16, 16.2, 15.4)));
        PEDESTAL_CAFE_TABLE = ModBlocks.reg("pedestal_cafe_table", key -> new SimpleDecorBlock(ModBlocks.stoneProps().setId(key), null, false, VoxelShapeUtil.box(1, 0, 1, 15, 14.6, 15)));
        HANGING_MENU_BOARD = ModBlocks.reg("hanging_menu_board", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(1, 2, 6.6, 15, 16, 9.4)));
        TIERED_CAKE_STAND = ModBlocks.reg("tiered_cake_stand", key -> new SingleDisplayBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().setId(key), false, VoxelShapeUtil.box(3, 0, 3, 13, 13.5, 13)));
        EXECUTIVE_MAHOGANY_DESK = ModBlocks.reg("executive_mahogany_desk", key -> new GenericStorageBlock(ModBlocks.woodProps().setId(key), VoxelShapeUtil.box(0, 0, 1.5, 16, 13.3, 14.8)));
        LADDER_LIBRARY_SHELF = ModBlocks.reg("ladder_library_shelf", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(0.5, 0, 1.5, 15.5, 23.6, 15.6)));
        ENCYCLOPEDIA_LECTERN = ModBlocks.reg("encyclopedia_lectern", key -> new SingleDisplayBlock(ModBlocks.woodProps().setId(key), false, VoxelShapeUtil.box(2, 0, 3, 14, 13.5, 13)));
        STAINED_GLASS_BANKER_LAMP = ModBlocks.reg("stained_glass_banker_lamp", key -> new DyeableLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), DyeColor.GREEN, true, VoxelShapeUtil.box(3.5, 0, 4, 12.5, 11.2, 11)));
        VINTAGE_SAFE_VAULT = ModBlocks.reg("vintage_safe_vault", key -> new ToggleOpenBlock(ModBlocks.metalProps().setId(key), SoundEvents.IRON_DOOR_OPEN, VoxelShapeUtil.box(1.5, 0, 1, 14.5, 15, 14.5)));
        WOODEN_WALL_CLOCK = ModBlocks.reg("wooden_wall_clock", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), SoundEvents.NOTE_BLOCK_BELL.value(), false, VoxelShapeUtil.box(3.5, 2, 10.8, 12.5, 15, 16)));
        BRASS_TELESCOPE = ModBlocks.reg("brass_telescope", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), null, false, VoxelShapeUtil.box(3.5, 0, 1.5, 12.5, 17, 14)));
        TROPHY_DISPLAY_SHELF = ModBlocks.reg("trophy_display_shelf", key -> new SingleDisplayBlock(ModBlocks.stoneProps().setId(key), false, VoxelShapeUtil.box(3.5, 0, 3.5, 12.5, 12.4, 12.5)));
        WALL_BULLETIN_BOARD = ModBlocks.reg("wall_bulletin_board", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(0.5, 2, 13.9, 15.5, 14, 16)));
        DOCUMENT_FILING_CABINET = ModBlocks.reg("document_filing_cabinet", key -> new GenericStorageBlock(ModBlocks.metalProps().setId(key), VoxelShapeUtil.box(2, 0, 1.5, 14, 16, 14.5)));
        CEDAR_SAUNA_BENCH = ModBlocks.reg("cedar_sauna_bench", key -> new com.noithat.block.ConnectingBenchBlock(ModBlocks.woodProps().setId(key)));
        OUTDOOR_HOT_TUB = ModBlocks.reg("outdoor_hot_tub", key -> new WaterFixtureBlock(ModBlocks.woodProps().setId(key), false, VoxelShapeUtil.box(0, 0, 0, 16, 12.5, 16)));
        VESSEL_STONE_SINK = ModBlocks.reg("vessel_stone_sink", key -> new WaterFixtureBlock(ModBlocks.stoneProps().setId(key), false, VoxelShapeUtil.box(0, 4.5, 1.5, 16, 17.5, 16)));
        HEATED_TOWEL_WARMER = ModBlocks.reg("heated_towel_warmer", key -> new DyeableDecorBlock(ModBlocks.metalProps().setId(key), DyeColor.CYAN, VoxelShapeUtil.box(2.5, 2, 12.8, 13.5, 22, 15.5)));
        BAMBOO_LAUNDRY_HAMPER = ModBlocks.reg("bamboo_laundry_hamper", key -> new ToggleOpenBlock(ModBlocks.woodProps().setId(key), SoundEvents.WOODEN_TRAPDOOR_OPEN, VoxelShapeUtil.box(2.2, 0, 2.2, 13.8, 15.2, 13.8)));
        WALL_ROUND_LED_MIRROR = ModBlocks.reg("wall_round_led_mirror", key -> new ToggleLightBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 14 : 0).setId(key), SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(2, 2, 13.8, 14, 14, 15.6)));
        SPA_ESSENTIAL_OIL_DIFFUSER = ModBlocks.reg("spa_essential_oil_diffuser", key -> new ToggleLightBlock(ModBlocks.stoneProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 8 : 0).setId(key), SoundEvents.BREWING_STAND_BREW, true, false, VoxelShapeUtil.box(4.8, 0, 4.8, 11.2, 11, 11.2)));
        YOGA_MAT_ROLLED = ModBlocks.reg("yoga_mat_rolled", key -> new DyeableDecorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.5f).sound(SoundType.WOOL).noOcclusion().setId(key), DyeColor.PURPLE, VoxelShapeUtil.box(0.4, 0, 0.5, 15.6, 3.2, 15.5)));
        INDOOR_DUMBBELL_RACK = ModBlocks.reg("indoor_dumbbell_rack", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), null, false, VoxelShapeUtil.box(2.5, 0, 4, 13.5, 14, 12)));
        STONE_FOOTBATH_TUB = ModBlocks.reg("stone_footbath_tub", key -> new WaterFixtureBlock(ModBlocks.woodProps().setId(key), false, VoxelShapeUtil.box(2, 0, 2, 14, 6.5, 14)));
        PERGOLA_GAZEBO_BEAM = ModBlocks.reg("pergola_gazebo_beam", key -> new ConnectTableBlock(ModBlocks.woodProps().setId(key), new double[][]{VoxelShapeUtil.box(0, 12.5, 1, 16, 16, 15)}, new double[][]{VoxelShapeUtil.box(0, 12.5, 1, 16, 16, 15)}, new double[][]{VoxelShapeUtil.box(0, 12.5, 1, 16, 16, 15)}, new double[][]{VoxelShapeUtil.box(0, 12.5, 1, 16, 16, 15)}));
        STONE_GARDEN_BALUSTRADE = ModBlocks.reg("stone_garden_balustrade", key -> new ConnectTableBlock(ModBlocks.stoneProps().setId(key), new double[][]{VoxelShapeUtil.box(0, 0, 4.5, 16, 14, 11.5)}, new double[][]{VoxelShapeUtil.box(0, 0, 4.5, 16, 14, 11.5)}, new double[][]{VoxelShapeUtil.box(0, 0, 4.5, 16, 14, 11.5)}, new double[][]{VoxelShapeUtil.box(0, 0, 4.5, 16, 14, 11.5)}));
        CAST_IRON_GARDEN_BENCH = ModBlocks.reg("cast_iron_garden_bench", key -> new DyeableSeatBlock(ModBlocks.metalProps().setId(key), DyeColor.GREEN, 0.49, VoxelShapeUtil.box(0.3, 0, 2.8, 15.7, 14.5, 13.5)));
        TERRARIUM_GLASS_DOME = ModBlocks.reg("terrarium_glass_dome", key -> new ToggleLightBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 12 : 0).setId(key), SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(3.5, 0, 3.5, 12.5, 14.5, 12.5)));
        BEEHIVE_GARDEN_BOX = ModBlocks.reg("beehive_garden_box", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), SoundEvents.BEEHIVE_WORK, false, VoxelShapeUtil.box(2, 0, 2, 14, 15.5, 13.5)));
        POTTING_WORKBENCH_TABLE = ModBlocks.reg("potting_workbench_table", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(0.5, 0, 1.5, 15.5, 16.5, 14.5)));
        TIERED_HERB_PLANTER = ModBlocks.reg("tiered_herb_planter", key -> new SimpleDecorBlock(ModBlocks.woodProps().setId(key), null, false, VoxelShapeUtil.box(1, 0, 1.5, 15, 15, 15)));
        OUTDOOR_FIRE_PIT = ModBlocks.reg("outdoor_fire_pit", key -> new ToggleLightBlock(ModBlocks.stoneProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), SoundEvents.FLINTANDSTEEL_USE, true, true, VoxelShapeUtil.box(1, 0, 1, 15, 5.5, 15)));
        HAMMOCK_LOUNGER = ModBlocks.reg("hammock_lounger", key -> new com.noithat.block.WideFurnitureBlock(ModBlocks.woodProps().setId(key), true, DyeColor.CYAN, true, 0.45, 13.0));
        STONE_BIRDBATH = ModBlocks.reg("stone_birdbath", key -> new WaterFixtureBlock(ModBlocks.stoneProps().setId(key), false, VoxelShapeUtil.box(2, 0, 2, 14, 15.5, 14)));
        TIFFANY_STAINED_LAMP = ModBlocks.reg("tiffany_stained_lamp", key -> new ToggleLightBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(3.5, 0, 3.5, 12.5, 15.2, 12.5)));
        SPUTNIK_CHANDELIER = ModBlocks.reg("sputnik_chandelier", key -> new ToggleLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(1, 1, 1, 15, 16, 15)));
        FLOATING_CRYSTAL_ORB = ModBlocks.reg("floating_crystal_orb", key -> new DyeableLightBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), DyeColor.MAGENTA, true, VoxelShapeUtil.box(4.5, 0, 4.5, 11.5, 13, 11.5)));
        INDUSTRIAL_CAGE_PENDANT = ModBlocks.reg("industrial_cage_pendant", key -> new ToggleLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), SoundEvents.LEVER_CLICK, true, false, VoxelShapeUtil.box(4.5, 3.2, 4.5, 11.5, 16, 11.5)));
        PLASMA_NOVA_LAMP = ModBlocks.reg("plasma_nova_lamp", key -> new DyeableLightBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(ModProperties.LIT) ? 14 : 0).setId(key), DyeColor.ORANGE, true, VoxelShapeUtil.box(4.8, 0, 4.8, 11.2, 14.5, 11.2)));
        WALL_LED_HEX_PANELS = ModBlocks.reg("wall_led_hex_panels", key -> new DyeableLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), DyeColor.LIGHT_BLUE, true, VoxelShapeUtil.box(1.5, 2, 14.5, 14.5, 14.5, 16)));
        STAINED_GLASS_WINDOW_PANEL = ModBlocks.reg("stained_glass_window_panel", key -> new SimpleDecorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().setId(key), null, false, VoxelShapeUtil.box(0, 0, 7, 16, 16, 9)));
        CLASSICAL_MARBLE_BUST = ModBlocks.reg("classical_marble_bust", key -> new SimpleDecorBlock(ModBlocks.stoneProps().setId(key), null, false, VoxelShapeUtil.box(4, 0, 4, 12, 22.2, 12)));
        CERAMIC_AMPHORA_VASE = ModBlocks.reg("ceramic_amphora_vase", key -> new SimpleDecorBlock(ModBlocks.stoneProps().setId(key), null, false, VoxelShapeUtil.box(2.8, 0, 4, 13.2, 14.5, 12)));
        NEON_STRIP_PILLAR = ModBlocks.reg("neon_strip_pillar", key -> new DyeableLightBlock(ModBlocks.metalProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 15 : 0).setId(key), DyeColor.CYAN, true, VoxelShapeUtil.box(4.5, 0, 4.5, 11.5, 24, 11.5)));
        BILLIARDS_POOL_TABLE = ModBlocks.reg("billiards_pool_table", key -> new com.noithat.block.WideFurnitureBlock(ModBlocks.woodProps().setId(key), true, DyeColor.GREEN, false, 0.45, 11.6));
        FOOSBALL_GAME_TABLE = ModBlocks.reg("foosball_game_table", key -> new com.noithat.block.WideFurnitureBlock(ModBlocks.woodProps().setId(key), false, DyeColor.RED, false, 0.45, 13.8));
        WALL_DARTBOARD_CABINET = ModBlocks.reg("wall_dartboard_cabinet", key -> new ToggleOpenBlock(ModBlocks.woodProps().setId(key), SoundEvents.WOODEN_DOOR_OPEN, VoxelShapeUtil.box(2, 2, 11.6, 14, 14, 16)));
        CASH_REGISTER_VINTAGE = ModBlocks.reg("cash_register_vintage", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), SoundEvents.EXPERIENCE_ORB_PICKUP, false, VoxelShapeUtil.box(2.5, 0, 3.5, 13.5, 14.2, 13.5)));
        CANDY_GUMBALL_MACHINE = ModBlocks.reg("candy_gumball_machine", key -> new DyeableDecorBlock(ModBlocks.metalProps().setId(key), DyeColor.RED, VoxelShapeUtil.box(4.2, 0, 4.2, 11.8, 17.3, 11.8)));
        ENCHANTING_ASTROLABE = ModBlocks.reg("enchanting_astrolabe", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), SoundEvents.AMETHYST_BLOCK_CHIME, false, VoxelShapeUtil.box(3.5, 0, 3.5, 12.5, 14.5, 12.5)));
        ALCHEMIST_POTION_RACK = ModBlocks.reg("alchemist_potion_rack", key -> new ToggleLightBlock(ModBlocks.woodProps().lightLevel(s -> s.getValue(ModProperties.LIT) ? 13 : 0).setId(key), SoundEvents.BREWING_STAND_BREW, true, false, VoxelShapeUtil.box(1.5, 0, 4, 14.5, 15, 13)));
        GLASS_CURIO_DISPLAY_TOWER = ModBlocks.reg("glass_curio_display_tower", key -> new SingleDisplayBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0f).sound(SoundType.GLASS).noOcclusion().setId(key), false, VoxelShapeUtil.box(2.5, 0, 2.5, 13.5, 24, 13.5)));
        STEAMPUNK_GEAR_CLOCK = ModBlocks.reg("steampunk_gear_clock", key -> new SimpleDecorBlock(ModBlocks.metalProps().setId(key), SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value(), false, VoxelShapeUtil.box(2.5, 2.5, 11.7, 13.5, 13.5, 16)));
        GOLDEN_CROWN_PEDESTAL = ModBlocks.reg("golden_crown_pedestal", key -> new SingleDisplayBlock(ModBlocks.woodProps().setId(key), false, VoxelShapeUtil.box(3, 0, 3, 13, 12.5, 13)));
    }

    public static List<Supplier<Block>> getStorageBlocks() {
        return List.of(
                APOTHECARY_DRAWER_CHEST, WINE_CELLAR_RACK, ROLLING_KITCHEN_TROLLEY, EXECUTIVE_MAHOGANY_DESK, DOCUMENT_FILING_CABINET
        );
    }

    public static List<Supplier<Block>> getSingleDisplayBlocks() {
        return List.of(
                TIERED_CAKE_STAND, ENCYCLOPEDIA_LECTERN, TROPHY_DISPLAY_SHELF, GLASS_CURIO_DISPLAY_TOWER, GOLDEN_CROWN_PEDESTAL
        );
    }

    public static List<Supplier<Block>> getDyeableBlocks() {
        return List.of(
                CHESTERFIELD_SOFA, HANGING_EGG_CHAIR, ROCKING_CHAIR, BAY_WINDOW_BENCH, VELVET_CHAISE_LOUNGE, ROUND_TUFTED_POUF, GAMING_CHAIR, NEON_WALL_SIGN, KOTATSU_TABLE, ZABUTON_FLOOR_CUSHION, KIMONO_DISPLAY_STAND, CANOPY_FOUR_POSTER_BED, WALK_IN_CLOSET_RACK, STAND_MIXER, CAFE_BOOTH_SEAT, STAINED_GLASS_BANKER_LAMP, CEDAR_SAUNA_BENCH, HEATED_TOWEL_WARMER, YOGA_MAT_ROLLED, CAST_IRON_GARDEN_BENCH, HAMMOCK_LOUNGER, FLOATING_CRYSTAL_ORB, PLASMA_NOVA_LAMP, WALL_LED_HEX_PANELS, NEON_STRIP_PILLAR, BILLIARDS_POOL_TABLE, CANDY_GUMBALL_MACHINE
        );
    }
}
