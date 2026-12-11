package com.noithat;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

@Mod("noithat")
public class NoiThatMod {
    public static final String MOD_ID = "noithat";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<TileEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITIES, MOD_ID);

    public static final Map<String, RegistryObject<Block>> BLOCK_MAP = new LinkedHashMap<>();

    public static final ItemGroup TAB_0 = new ItemGroup("noithat.living") {
        @Override public ItemStack makeIcon() { return new ItemStack(BLOCK_MAP.get("sofa").get()); }
    };
    public static final ItemGroup TAB_1 = new ItemGroup("noithat.bedroom") {
        @Override public ItemStack makeIcon() { return new ItemStack(BLOCK_MAP.get("canopy_four_poster_bed").get()); }
    };
    public static final ItemGroup TAB_2 = new ItemGroup("noithat.kitchen") {
        @Override public ItemStack makeIcon() { return new ItemStack(BLOCK_MAP.get("kitchen_cabinet").get()); }
    };
    public static final ItemGroup TAB_3 = new ItemGroup("noithat.bathroom") {
        @Override public ItemStack makeIcon() { return new ItemStack(BLOCK_MAP.get("bathtub").get()); }
    };
    public static final ItemGroup TAB_4 = new ItemGroup("noithat.garden") {
        @Override public ItemStack makeIcon() { return new ItemStack(BLOCK_MAP.get("patio_umbrella_table").get()); }
    };
    public static final ItemGroup TAB_5 = new ItemGroup("noithat.tech") {
        @Override public ItemStack makeIcon() { return new ItemStack(BLOCK_MAP.get("arcade_cabinet").get()); }
    };
    public static final ItemGroup TAB_6 = new ItemGroup("noithat.lighting") {
        @Override public ItemStack makeIcon() { return new ItemStack(BLOCK_MAP.get("crystal_chandelier").get()); }
    };
    public static final ItemGroup TAB_7 = new ItemGroup("noithat.decor") {
        @Override public ItemStack makeIcon() { return new ItemStack(BLOCK_MAP.get("grand_piano").get()); }
    };

    public static final RegistryObject<Item> PAINTBRUSH = ITEMS.register("paintbrush",
            () -> new PaintbrushItem(new Item.Properties().stacksTo(1).tab(TAB_0)));

    public static final RegistryObject<EntityType<SeatEntity>> SEAT_ENTITY = ENTITIES.register("seat",
            () -> EntityType.Builder.<SeatEntity>of(SeatEntity::new, EntityClassification.MISC)
                    .sized(0.01f, 0.01f).noSummon().fireImmune().build("seat"));

    public static final RegistryObject<TileEntityType<StorageTileEntity>> STORAGE_TILE = TILES.register("generic_storage",
            () -> TileEntityType.Builder.of(StorageTileEntity::new, BLOCK_MAP.get("bed_chest").get(), BLOCK_MAP.get("double_fridge").get(), BLOCK_MAP.get("kitchen_cabinet").get(), BLOCK_MAP.get("nightstand").get(), BLOCK_MAP.get("treasure_chest").get(), BLOCK_MAP.get("wardrobe").get()).build(null));

    private static final String[] DYEABLE_IDS = new String[]{"armchair", "bar_stool", "bath_mat", "bay_window_bench", "bean_bag", "bedside_lamp", "billiards_pool_table", "cafe_booth_seat", "candy_gumball_machine", "canopy_four_poster_bed", "cast_iron_garden_bench", "cedar_sauna_bench", "chesterfield_sofa", "curtain", "dining_chair", "floating_crystal_orb", "floor_lamp", "gaming_chair", "garden_swing", "hammock_lounger", "hanging_egg_chair", "heated_towel_warmer", "kimono_display_stand", "kotatsu_table", "neon_strip_pillar", "neon_wall_sign", "office_chair", "ottoman", "patio_umbrella_table", "patterned_rug", "plasma_nova_lamp", "pool_lounger", "rocking_chair", "roller_blind", "round_tufted_pouf", "sofa", "stained_glass_banker_lamp", "stand_mixer", "throw_pillow", "towel_rack", "velvet_chaise_lounge", "walk_in_closet_rack", "wall_led_hex_panels", "yoga_mat_rolled", "zabuton_floor_cushion"};
    private static final String[] TRANSLUCENT_IDS = new String[]{"bathroom_vanity", "bathtub", "candy_gumball_machine", "crystal_chandelier", "floating_crystal_orb", "garden_fountain", "glass_bakery_display", "glass_curio_display_tower", "kitchen_sink", "koi_mini_pond", "locked_showcase", "mini_aquarium", "outdoor_hot_tub", "plasma_nova_lamp", "stained_glass_window_panel", "stone_birdbath", "stone_footbath_tub", "stone_tsukubai_basin", "terrarium_glass_dome", "tiffany_stained_lamp", "vessel_stone_sink"};
    private static final String[] CUTOUT_IDS = new String[]{"accent_console_table", "bonsai_tree", "curtain", "fireplace", "flower_arch", "garden_swing", "garden_wheelbarrow", "hanging_lantern", "indoor_potted_plant", "pot_rack", "potting_workbench_table", "shower_unit", "table_vase", "tiered_herb_planter", "tokonoma_alcove_shelf"};

    static {
        reg("accent_console_table", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_0);
        reg("alarm_clock", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("alchemist_potion_rack", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(13)), TAB_6);
        reg("apothecary_drawer_chest", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_1);
        reg("arcade_cabinet", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(13)), TAB_6);
        reg("architect_drafting_desk", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("armchair", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.WHITE, true, 0.45), TAB_0);
        reg("artists_easel", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("baking_oven", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(11)), TAB_2);
        reg("bamboo_laundry_hamper", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_3);
        reg("bar_counter", () -> new FurnitureBlocks.ConnectFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("bar_stool", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.RED, true, 0.62), TAB_2);
        reg("bath_mat", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.WHITE, false, 0.45), TAB_3);
        reg("bathroom_vanity", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_3);
        reg("bathtub", () -> new FurnitureBlocks.TwoBlockBathtubBlock(baseProps(0)), TAB_3);
        reg("bay_window_bench", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.CYAN, true, 0.61), TAB_0);
        reg("bbq_grill", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(12)), TAB_4);
        reg("bean_bag", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.LIGHT_BLUE, true, 0.36), TAB_0);
        reg("bed_chest", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), true), TAB_1);
        reg("bedside_lamp", () -> new FurnitureBlocks.BedsideLampBlock(baseProps(14)), TAB_5);
        reg("beehive_garden_box", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("billiards_pool_table", () -> new FurnitureBlocks.WideFurnitureBlock(baseProps(0), true, DyeColor.GREEN, false, 0.45), TAB_6);
        reg("birdhouse", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("bonsai_tree", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("bookshelf", () -> new FurnitureBlocks.BookshelfBlock(baseProps(0)), TAB_1);
        reg("brass_telescope", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("brass_wall_sconce", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(14)), TAB_5);
        reg("brick_pizza_oven", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_2);
        reg("cafe_booth_seat", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.RED, true, 0.52), TAB_2);
        reg("cafe_sign", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("candle_candelabra", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(14)), TAB_5);
        reg("candy_gumball_machine", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.RED, false, 0.45), TAB_2);
        reg("canopy_four_poster_bed", () -> new FurnitureBlocks.CanopyBedBlock(baseProps(0)), TAB_1);
        reg("cash_register_vintage", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("cast_iron_garden_bench", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.GREEN, true, 0.49), TAB_4);
        reg("cedar_sauna_bench", () -> new FurnitureBlocks.DyeableConnectBenchBlock(baseProps(0), DyeColor.WHITE), TAB_3);
        reg("ceiling_fan", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(14)), TAB_0);
        reg("ceramic_amphora_vase", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("chesterfield_sofa", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.BROWN, true, 0.52), TAB_0);
        reg("cheval_standing_mirror", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("classical_marble_bust", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("coat_rack", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("coffee_maker", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("coffee_table", () -> new FurnitureBlocks.ConnectFacingBlock(baseProps(0), false, 0.45), TAB_0);
        reg("corner_shelf", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("crystal_chandelier", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_5);
        reg("curtain", () -> new FurnitureBlocks.CurtainBlock(baseProps(0)), TAB_0);
        reg("cutting_board", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("decorative_statue", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("desk_lamp", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(13)), TAB_5);
        reg("dining_chair", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.WHITE, true, 0.45), TAB_2);
        reg("dining_table", () -> new FurnitureBlocks.ConnectFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("direction_signpost", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("display_pedestal", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("document_filing_cabinet", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_1);
        reg("double_fridge", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), true), TAB_2);
        reg("drum_kit", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("enchanting_astrolabe", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("encyclopedia_lectern", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("espresso_machine", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(8)), TAB_2);
        reg("executive_mahogany_desk", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_1);
        reg("fireplace", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_0);
        reg("flat_screen_tv", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(8)), TAB_6);
        reg("floating_crystal_orb", () -> new FurnitureBlocks.DyeableLightFacingBlock(baseProps(15), DyeColor.MAGENTA), TAB_5);
        reg("floor_lamp", () -> new FurnitureBlocks.DyeableLightFacingBlock(baseProps(15), DyeColor.YELLOW), TAB_5);
        reg("floor_speaker", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("flower_arch", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("food_plate", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("foosball_game_table", () -> new FurnitureBlocks.WideFurnitureBlock(baseProps(0), false, DyeColor.RED, false, 0.45), TAB_6);
        reg("furniture_workbench", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_0);
        reg("gaming_chair", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.CYAN, true, 0.49), TAB_6);
        reg("garden_fountain", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_4);
        reg("garden_lamp_post", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_5);
        reg("garden_swing", () -> new FurnitureBlocks.GardenSwingBlock(baseProps(0)), TAB_4);
        reg("garden_wheelbarrow", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("gas_stove", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(10)), TAB_2);
        reg("glass_bakery_display", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(13)), TAB_2);
        reg("glass_curio_display_tower", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("globe_bar_stand", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("golden_crown_pedestal", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("grand_piano", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("grandfather_clock", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("guitar_stand", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("hammock_lounger", () -> new FurnitureBlocks.WideFurnitureBlock(baseProps(0), true, DyeColor.CYAN, true, 0.45), TAB_4);
        reg("hanging_egg_chair", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.WHITE, true, 0.49), TAB_0);
        reg("hanging_lantern", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_5);
        reg("hanging_menu_board", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("heated_towel_warmer", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.CYAN, false, 0.45), TAB_3);
        reg("helmet_stand", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("hollywood_vanity_mirror", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(14)), TAB_1);
        reg("indoor_dumbbell_rack", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_3);
        reg("indoor_electric_fireplace", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_0);
        reg("indoor_potted_plant", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("industrial_cage_pendant", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_5);
        reg("jewelry_box", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_1);
        reg("jukebox_retro", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(14)), TAB_6);
        reg("kimono_display_stand", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.PINK, false, 0.45), TAB_4);
        reg("kitchen_cabinet", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), true), TAB_2);
        reg("kitchen_island", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("kitchen_sink", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_2);
        reg("kitchen_trash_bin", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_2);
        reg("knife_block", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("koi_mini_pond", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_4);
        reg("kotatsu_table", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.RED, true, 0.58), TAB_4);
        reg("l_shaped_gaming_desk", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(12)), TAB_6);
        reg("ladder_library_shelf", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("laptop_setup", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(6)), TAB_1);
        reg("locked_showcase", () -> new FurnitureBlocks.LockedShowcaseBlock(baseProps(0)), TAB_6);
        reg("louvered_shutter", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_0);
        reg("lucky_maneki_shrine", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("luxury_bar_cart", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_0);
        reg("mailbox", () -> new FurnitureBlocks.MailboxBlock(baseProps(0)), TAB_4);
        reg("medicine_cabinet", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_3);
        reg("microwave", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(7)), TAB_2);
        reg("mini_aquarium", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(10)), TAB_6);
        reg("mirror_lamp", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(13)), TAB_3);
        reg("modern_heater", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(11)), TAB_0);
        reg("neon_strip_pillar", () -> new FurnitureBlocks.DyeableLightFacingBlock(baseProps(15), DyeColor.CYAN), TAB_5);
        reg("neon_wall_sign", () -> new FurnitureBlocks.DyeableLightFacingBlock(baseProps(15), DyeColor.MAGENTA), TAB_5);
        reg("nesting_side_tables", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_0);
        reg("nightstand", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), true), TAB_1);
        reg("office_chair", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.BLACK, true, 0.48), TAB_1);
        reg("ottoman", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.ORANGE, true, 0.38), TAB_0);
        reg("outdoor_chess_table", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("outdoor_fire_pit", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_4);
        reg("outdoor_hot_tub", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_3);
        reg("paper_floor_lantern", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_5);
        reg("park_bench", () -> new FurnitureBlocks.ConnectFacingBlock(baseProps(0), true, 0.45), TAB_4);
        reg("patio_umbrella_table", () -> new FurnitureBlocks.PatioUmbrellaBlock(baseProps(0)), TAB_4);
        reg("patterned_rug", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.WHITE, false, 0.45), TAB_0);
        reg("pedestal_cafe_table", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("pergola_gazebo_beam", () -> new FurnitureBlocks.ConnectFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("pinball_machine", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(12)), TAB_6);
        reg("plasma_nova_lamp", () -> new FurnitureBlocks.DyeableLightFacingBlock(baseProps(14), DyeColor.ORANGE), TAB_5);
        reg("pool_lounger", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.LIGHT_BLUE, true, 0.36), TAB_4);
        reg("pot_rack", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("potting_workbench_table", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("range_hood", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(10)), TAB_2);
        reg("recording_mic_stand", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("rocking_chair", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.RED, true, 0.5), TAB_0);
        reg("roller_blind", () -> new FurnitureBlocks.DyeableOpenFacingBlock(baseProps(0), DyeColor.WHITE), TAB_0);
        reg("rolling_kitchen_trolley", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_2);
        reg("round_coffee_table", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_0);
        reg("round_tufted_pouf", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.LIME, true, 0.52), TAB_0);
        reg("sewing_machine_table", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("shield_rack", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("shoe_rack", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("shoji_sliding_screen", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_4);
        reg("shower_unit", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_3);
        reg("side_table", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_0);
        reg("sofa", () -> new FurnitureBlocks.SofaBlock(baseProps(0)), TAB_0);
        reg("spa_essential_oil_diffuser", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(8)), TAB_3);
        reg("sputnik_chandelier", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_5);
        reg("stained_glass_banker_lamp", () -> new FurnitureBlocks.DyeableLightFacingBlock(baseProps(15), DyeColor.GREEN), TAB_5);
        reg("stained_glass_window_panel", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("stand_mixer", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.LIGHT_BLUE, false, 0.45), TAB_2);
        reg("steampunk_gear_clock", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("stone_birdbath", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_4);
        reg("stone_footbath_tub", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_3);
        reg("stone_garden_balustrade", () -> new FurnitureBlocks.ConnectFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("stone_tsukubai_basin", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_4);
        reg("studio_synthesizer", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("study_desk", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("table_vase", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("tatami_mat", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("tea_set", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("terrarium_glass_dome", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(12)), TAB_4);
        reg("throw_pillow", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.WHITE, false, 0.45), TAB_1);
        reg("tiered_cake_stand", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_2);
        reg("tiered_herb_planter", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("tiffany_stained_lamp", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(15)), TAB_5);
        reg("toaster", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_2);
        reg("toilet", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_3);
        reg("toilet_paper_holder", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_3);
        reg("tokonoma_alcove_shelf", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("towel_rack", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.LIGHT_BLUE, false, 0.45), TAB_3);
        reg("treasure_chest", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), true), TAB_6);
        reg("trophy_display_shelf", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("tv_stand", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_6);
        reg("upper_kitchen_cabinet", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_2);
        reg("vanity_table", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("velvet_chaise_lounge", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.PURPLE, true, 0.46), TAB_0);
        reg("vessel_stone_sink", () -> new FurnitureBlocks.WaterFacingBlock(baseProps(0), true), TAB_3);
        reg("vintage_safe_vault", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_1);
        reg("vintage_typewriter", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("vinyl_turntable", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(6)), TAB_6);
        reg("walk_in_closet_rack", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.LIGHT_BLUE, false, 0.45), TAB_1);
        reg("wall_bookshelf", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("wall_bulletin_board", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_1);
        reg("wall_dartboard_cabinet", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_6);
        reg("wall_led_hex_panels", () -> new FurnitureBlocks.DyeableLightFacingBlock(baseProps(15), DyeColor.LIGHT_BLUE), TAB_5);
        reg("wall_picture_frame", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_0);
        reg("wall_round_led_mirror", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(14)), TAB_3);
        reg("wardrobe", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), true), TAB_1);
        reg("washing_machine", () -> new FurnitureBlocks.ToggleLightFacingBlock(baseProps(14)), TAB_3);
        reg("weapon_rack", () -> new FurnitureBlocks.WeaponRackBlock(baseProps(0)), TAB_6);
        reg("white_picket_fence", () -> new FurnitureBlocks.ConnectFacingBlock(baseProps(0), false, 0.45), TAB_4);
        reg("wine_cellar_rack", () -> new FurnitureBlocks.OpenableFacingBlock(baseProps(0), false), TAB_2);
        reg("wooden_wall_clock", () -> new FurnitureBlocks.BasicFacingBlock(baseProps(0), false, 0.45), TAB_6);
        reg("yoga_mat_rolled", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.PURPLE, false, 0.45), TAB_3);
        reg("zabuton_floor_cushion", () -> new FurnitureBlocks.DyeableFacingBlock(baseProps(0), DyeColor.ORANGE, true, 0.22), TAB_4);
    }

    private static AbstractBlock.Properties baseProps(int light) {
        AbstractBlock.Properties p = AbstractBlock.Properties.of(Material.WOOD, MaterialColor.WOOD)
                .strength(1.5f).sound(SoundType.WOOD).noOcclusion();
        if (light > 0) {
            final int lvl = light;
            p = p.lightLevel(s -> s.hasProperty(ModProperties.LIT) && s.getValue(ModProperties.LIT) ? lvl : 0);
        }
        return p;
    }

    private static void reg(String id, Supplier<Block> sup, ItemGroup tab) {
        RegistryObject<Block> b = BLOCKS.register(id, sup);
        BLOCK_MAP.put(id, b);
        ITEMS.register(id, () -> new BlockItem(b.get(), new Item.Properties().tab(tab)));
    }

    public NoiThatMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
        ENTITIES.register(bus);
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ClientSetup {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            RenderingRegistry.registerEntityRenderingHandler(SEAT_ENTITY.get(), SeatRenderer::new);
            event.enqueueWork(() -> {
                for (String id : TRANSLUCENT_IDS) {
                    RegistryObject<Block> b = BLOCK_MAP.get(id);
                    if (b != null) RenderTypeLookup.setRenderLayer(b.get(), RenderType.translucent());
                }
                for (String id : CUTOUT_IDS) {
                    RegistryObject<Block> b = BLOCK_MAP.get(id);
                    if (b != null) RenderTypeLookup.setRenderLayer(b.get(), RenderType.cutout());
                }
            });
        }

        @SubscribeEvent
        public static void onBlockColors(ColorHandlerEvent.Block event) {
            Block[] arr = new Block[DYEABLE_IDS.length];
            for (int i = 0; i < DYEABLE_IDS.length; i++) arr[i] = BLOCK_MAP.get(DYEABLE_IDS[i]).get();
            event.getBlockColors().register((state, level, pos, tint) ->
                    (tint == 0 && state.hasProperty(ModProperties.COLOR)) ? ModProperties.getTintColor(state.getValue(ModProperties.COLOR)) : 0xFFFFFF, arr);
        }

        @SubscribeEvent
        public static void onItemColors(ColorHandlerEvent.Item event) {
            event.getItemColors().register((stack, tint) -> tint == 1 ? ModProperties.getTintColor(PaintbrushItem.getColor(stack)) : 0xFFFFFF, PAINTBRUSH.get());
            for (String id : DYEABLE_IDS) {
                Block b = BLOCK_MAP.get(id).get();
                int rgb = ModProperties.getTintColor(b.defaultBlockState().getValue(ModProperties.COLOR));
                event.getItemColors().register((stack, tint) -> tint == 0 ? rgb : 0xFFFFFF, b.asItem());
            }
        }

        public static final class SeatRenderer extends EntityRenderer<SeatEntity> {
            public SeatRenderer(EntityRendererManager mgr) { super(mgr); }
            @Override public ResourceLocation getTextureLocation(SeatEntity e) { return null; }
        }
    }
}
