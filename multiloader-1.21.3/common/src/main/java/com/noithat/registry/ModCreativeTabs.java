package com.noithat.registry;

import com.noithat.Constants;
import com.noithat.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Organizes all 202 NeoForma items across 8 thematic Creative Mode tabs
 * for both Fabric and NeoForge platforms.
 */
public final class ModCreativeTabs {

    private ModCreativeTabs() {}

    public static void init() {
        Set<Supplier<Block>> assigned = new LinkedHashSet<>();

        List<Supplier<Block>> living = track(assigned, List.of(
                ModBlocks.FURNITURE_WORKBENCH,
                ModBlocks.SOFA,
                ModBlocks.ARMCHAIR,
                ModBlocks.COFFEE_TABLE,
                ModBlocks.ROUND_COFFEE_TABLE,
                ModBlocks.SIDE_TABLE,
                ModBlocks.BEAN_BAG,
                ModBlocks.OTTOMAN,
                ModBlocks.CURTAIN,
                ModBlocks.ROLLER_BLIND,
                ModBlocks.LOUVERED_SHUTTER,
                ModBlocks.PATTERNED_RUG,
                ModBlocks.FIREPLACE,
                ModBlocks.MODERN_HEATER,
                ModBlocks.CEILING_FAN,
                ModBlocks.WALL_PICTURE_FRAME,
                ModBlocksPack2.CHESTERFIELD_SOFA,
                ModBlocksPack2.HANGING_EGG_CHAIR,
                ModBlocksPack2.ROCKING_CHAIR,
                ModBlocksPack2.BAY_WINDOW_BENCH,
                ModBlocksPack2.VELVET_CHAISE_LOUNGE,
                ModBlocksPack2.ROUND_TUFTED_POUF,
                ModBlocksPack2.ACCENT_CONSOLE_TABLE,
                ModBlocksPack2.NESTING_SIDE_TABLES,
                ModBlocksPack2.LUXURY_BAR_CART,
                ModBlocksPack2.INDOOR_ELECTRIC_FIREPLACE
        ));

        List<Supplier<Block>> bedroomStudy = track(assigned, List.of(
                ModBlocksPack2.CANOPY_FOUR_POSTER_BED,
                ModBlocks.WARDROBE,
                ModBlocks.VANITY_TABLE,
                ModBlocksPack2.HOLLYWOOD_VANITY_MIRROR,
                ModBlocksPack2.CHEVAL_STANDING_MIRROR,
                ModBlocksPack2.WALK_IN_CLOSET_RACK,
                ModBlocks.NIGHTSTAND,
                ModBlocks.BED_CHEST,
                ModBlocks.THROW_PILLOW,
                ModBlocks.COAT_RACK,
                ModBlocks.SHOE_RACK,
                ModBlocks.JEWELRY_BOX,
                ModBlocks.BOOKSHELF,
                ModBlocks.WALL_BOOKSHELF,
                ModBlocksPack2.LADDER_LIBRARY_SHELF,
                ModBlocks.STUDY_DESK,
                ModBlocksPack2.EXECUTIVE_MAHOGANY_DESK,
                ModBlocksPack2.ARCHITECT_DRAFTING_DESK,
                ModBlocks.OFFICE_CHAIR,
                ModBlocks.LAPTOP_SETUP,
                ModBlocks.ALARM_CLOCK,
                ModBlocksPack2.VINTAGE_TYPEWRITER,
                ModBlocksPack2.SEWING_MACHINE_TABLE,
                ModBlocksPack2.ARTISTS_EASEL,
                ModBlocksPack2.ENCYCLOPEDIA_LECTERN,
                ModBlocksPack2.APOTHECARY_DRAWER_CHEST,
                ModBlocksPack2.DOCUMENT_FILING_CABINET,
                ModBlocksPack2.WALL_BULLETIN_BOARD,
                ModBlocksPack2.VINTAGE_SAFE_VAULT
        ));

        List<Supplier<Block>> kitchenCafe = track(assigned, List.of(
                ModBlocks.KITCHEN_CABINET,
                ModBlocks.UPPER_KITCHEN_CABINET,
                ModBlocks.KITCHEN_SINK,
                ModBlocks.KITCHEN_ISLAND,
                ModBlocks.DOUBLE_FRIDGE,
                ModBlocks.GAS_STOVE,
                ModBlocks.RANGE_HOOD,
                ModBlocks.BAKING_OVEN,
                ModBlocks.MICROWAVE,
                ModBlocks.COFFEE_MAKER,
                ModBlocks.TOASTER,
                ModBlocks.DINING_TABLE,
                ModBlocks.DINING_CHAIR,
                ModBlocks.BAR_COUNTER,
                ModBlocks.BAR_STOOL,
                ModBlocks.FOOD_PLATE,
                ModBlocks.TEA_SET,
                ModBlocks.POT_RACK,
                ModBlocks.KNIFE_BLOCK,
                ModBlocks.CUTTING_BOARD,
                ModBlocks.KITCHEN_TRASH_BIN,
                ModBlocks.CAFE_SIGN,
                ModBlocksPack2.ESPRESSO_MACHINE,
                ModBlocksPack2.STAND_MIXER,
                ModBlocksPack2.GLASS_BAKERY_DISPLAY,
                ModBlocksPack2.WINE_CELLAR_RACK,
                ModBlocksPack2.ROLLING_KITCHEN_TROLLEY,
                ModBlocksPack2.BRICK_PIZZA_OVEN,
                ModBlocksPack2.CAFE_BOOTH_SEAT,
                ModBlocksPack2.PEDESTAL_CAFE_TABLE,
                ModBlocksPack2.HANGING_MENU_BOARD,
                ModBlocksPack2.TIERED_CAKE_STAND,
                ModBlocksPack2.CASH_REGISTER_VINTAGE,
                ModBlocksPack2.CANDY_GUMBALL_MACHINE
        ));

        List<Supplier<Block>> bathroomSpa = track(assigned, List.of(
                ModBlocks.TOILET,
                ModBlocks.BATHTUB,
                ModBlocks.SHOWER_UNIT,
                ModBlocks.BATHROOM_VANITY,
                ModBlocks.MEDICINE_CABINET,
                ModBlocks.TOWEL_RACK,
                ModBlocks.TOILET_PAPER_HOLDER,
                ModBlocks.WASHING_MACHINE,
                ModBlocks.BATH_MAT,
                ModBlocks.MIRROR_LAMP,
                ModBlocksPack2.OUTDOOR_HOT_TUB,
                ModBlocksPack2.STONE_FOOTBATH_TUB,
                ModBlocksPack2.VESSEL_STONE_SINK,
                ModBlocksPack2.CEDAR_SAUNA_BENCH,
                ModBlocksPack2.HEATED_TOWEL_WARMER,
                ModBlocksPack2.BAMBOO_LAUNDRY_HAMPER,
                ModBlocksPack2.WALL_ROUND_LED_MIRROR,
                ModBlocksPack2.SPA_ESSENTIAL_OIL_DIFFUSER,
                ModBlocksPack2.YOGA_MAT_ROLLED,
                ModBlocksPack2.INDOOR_DUMBBELL_RACK
        ));

        List<Supplier<Block>> gardenZen = track(assigned, List.of(
                ModBlocks.GARDEN_SWING,
                ModBlocks.PARK_BENCH,
                ModBlocks.PATIO_UMBRELLA_TABLE,
                ModBlocks.POOL_LOUNGER,
                ModBlocks.BBQ_GRILL,
                ModBlocks.GARDEN_FOUNTAIN,
                ModBlocks.FLOWER_ARCH,
                ModBlocks.WHITE_PICKET_FENCE,
                ModBlocks.MAILBOX,
                ModBlocks.DIRECTION_SIGNPOST,
                ModBlocks.INDOOR_POTTED_PLANT,
                ModBlocks.BONSAI_TREE,
                ModBlocks.GARDEN_WHEELBARROW,
                ModBlocks.BIRDHOUSE,
                ModBlocks.OUTDOOR_CHESS_TABLE,
                ModBlocksPack2.PERGOLA_GAZEBO_BEAM,
                ModBlocksPack2.STONE_GARDEN_BALUSTRADE,
                ModBlocksPack2.CAST_IRON_GARDEN_BENCH,
                ModBlocksPack2.HAMMOCK_LOUNGER,
                ModBlocksPack2.OUTDOOR_FIRE_PIT,
                ModBlocksPack2.STONE_BIRDBATH,
                ModBlocksPack2.TERRARIUM_GLASS_DOME,
                ModBlocksPack2.BEEHIVE_GARDEN_BOX,
                ModBlocksPack2.POTTING_WORKBENCH_TABLE,
                ModBlocksPack2.TIERED_HERB_PLANTER,
                ModBlocksPack2.KOTATSU_TABLE,
                ModBlocksPack2.SHOJI_SLIDING_SCREEN,
                ModBlocksPack2.ZABUTON_FLOOR_CUSHION,
                ModBlocksPack2.TATAMI_MAT,
                ModBlocksPack2.TOKONOMA_ALCOVE_SHELF,
                ModBlocksPack2.STONE_TSUKUBAI_BASIN,
                ModBlocksPack2.KOI_MINI_POND,
                ModBlocksPack2.KIMONO_DISPLAY_STAND,
                ModBlocksPack2.LUCKY_MANEKI_SHRINE
        ));

        List<Supplier<Block>> lighting = track(assigned, List.of(
                ModBlocks.BEDSIDE_LAMP,
                ModBlocks.DESK_LAMP,
                ModBlocks.FLOOR_LAMP,
                ModBlocks.CRYSTAL_CHANDELIER,
                ModBlocks.BRASS_WALL_SCONCE,
                ModBlocks.CANDLE_CANDELABRA,
                ModBlocks.GARDEN_LAMP_POST,
                ModBlocks.HANGING_LANTERN,
                ModBlocksPack2.PAPER_FLOOR_LANTERN,
                ModBlocksPack2.STAINED_GLASS_BANKER_LAMP,
                ModBlocksPack2.TIFFANY_STAINED_LAMP,
                ModBlocksPack2.SPUTNIK_CHANDELIER,
                ModBlocksPack2.FLOATING_CRYSTAL_ORB,
                ModBlocksPack2.INDUSTRIAL_CAGE_PENDANT,
                ModBlocksPack2.PLASMA_NOVA_LAMP,
                ModBlocksPack2.WALL_LED_HEX_PANELS,
                ModBlocksPack2.NEON_STRIP_PILLAR,
                ModBlocksPack2.NEON_WALL_SIGN
        ));

        List<Supplier<Block>> entertainment = track(assigned, List.of(
                ModBlocks.TV_STAND,
                ModBlocks.FLAT_SCREEN_TV,
                ModBlocks.FLOOR_SPEAKER,
                ModBlocks.GRAND_PIANO,
                ModBlocks.GUITAR_STAND,
                ModBlocks.MINI_AQUARIUM,
                ModBlocksPack2.GAMING_CHAIR,
                ModBlocksPack2.L_SHAPED_GAMING_DESK,
                ModBlocksPack2.ARCADE_CABINET,
                ModBlocksPack2.PINBALL_MACHINE,
                ModBlocksPack2.VINYL_TURNTABLE,
                ModBlocksPack2.JUKEBOX_RETRO,
                ModBlocksPack2.STUDIO_SYNTHESIZER,
                ModBlocksPack2.DRUM_KIT,
                ModBlocksPack2.RECORDING_MIC_STAND,
                ModBlocksPack2.BILLIARDS_POOL_TABLE,
                ModBlocksPack2.FOOSBALL_GAME_TABLE,
                ModBlocksPack2.WALL_DARTBOARD_CABINET
        ));

        List<Supplier<Block>> gallery = new ArrayList<>(track(assigned, List.of(
                ModBlocks.DISPLAY_PEDESTAL,
                ModBlocks.LOCKED_SHOWCASE,
                ModBlocks.WEAPON_RACK,
                ModBlocks.SHIELD_RACK,
                ModBlocks.HELMET_STAND,
                ModBlocks.DECORATIVE_STATUE,
                ModBlocks.TREASURE_CHEST,
                ModBlocks.CORNER_SHELF,
                ModBlocks.GRANDFATHER_CLOCK,
                ModBlocks.TABLE_VASE,
                ModBlocksPack2.GLASS_CURIO_DISPLAY_TOWER,
                ModBlocksPack2.GOLDEN_CROWN_PEDESTAL,
                ModBlocksPack2.TROPHY_DISPLAY_SHELF,
                ModBlocksPack2.CLASSICAL_MARBLE_BUST,
                ModBlocksPack2.CERAMIC_AMPHORA_VASE,
                ModBlocksPack2.STAINED_GLASS_WINDOW_PANEL,
                ModBlocksPack2.GLOBE_BAR_STAND,
                ModBlocksPack2.BRASS_TELESCOPE,
                ModBlocksPack2.ENCHANTING_ASTROLABE,
                ModBlocksPack2.ALCHEMIST_POTION_RACK,
                ModBlocksPack2.WOODEN_WALL_CLOCK,
                ModBlocksPack2.STEAMPUNK_GEAR_CLOCK
        )));

        // Safeguard: guarantee zero unregistered or omitted blocks ever fall out of Creative Mode
        for (Supplier<Block> block : ModBlocks.getAllBlocks()) {
            if (!assigned.contains(block)) {
                Constants.LOG.warn("Block missing from explicit Creative tab assignment; placing in Gallery fallback tab.");
                gallery.add(block);
            }
        }

        List<Supplier<Item>> noItems = List.of();
        Services.PLATFORM.registerCreativeTab(
                "living",
                () -> new ItemStack(ModBlocksPack2.CHESTERFIELD_SOFA.get()),
                Component.translatable("itemGroup.noithat.living"),
                living,
                List.of(ModItems.PAINTBRUSH)
        );
        Services.PLATFORM.registerCreativeTab(
                "bedroom_study",
                () -> new ItemStack(ModBlocksPack2.CANOPY_FOUR_POSTER_BED.get()),
                Component.translatable("itemGroup.noithat.bedroom_study"),
                bedroomStudy,
                noItems
        );
        Services.PLATFORM.registerCreativeTab(
                "kitchen_cafe",
                () -> new ItemStack(ModBlocksPack2.ESPRESSO_MACHINE.get()),
                Component.translatable("itemGroup.noithat.kitchen_cafe"),
                kitchenCafe,
                noItems
        );
        Services.PLATFORM.registerCreativeTab(
                "bathroom_spa",
                () -> new ItemStack(ModBlocksPack2.OUTDOOR_HOT_TUB.get()),
                Component.translatable("itemGroup.noithat.bathroom_spa"),
                bathroomSpa,
                noItems
        );
        Services.PLATFORM.registerCreativeTab(
                "garden_zen",
                () -> new ItemStack(ModBlocksPack2.KOI_MINI_POND.get()),
                Component.translatable("itemGroup.noithat.garden_zen"),
                gardenZen,
                noItems
        );
        Services.PLATFORM.registerCreativeTab(
                "lighting",
                () -> new ItemStack(ModBlocksPack2.TIFFANY_STAINED_LAMP.get()),
                Component.translatable("itemGroup.noithat.lighting"),
                lighting,
                noItems
        );
        Services.PLATFORM.registerCreativeTab(
                "entertainment",
                () -> new ItemStack(ModBlocksPack2.ARCADE_CABINET.get()),
                Component.translatable("itemGroup.noithat.entertainment"),
                entertainment,
                noItems
        );
        Services.PLATFORM.registerCreativeTab(
                "gallery",
                () -> new ItemStack(ModBlocksPack2.GLASS_CURIO_DISPLAY_TOWER.get()),
                Component.translatable("itemGroup.noithat.gallery"),
                gallery,
                noItems
        );
    }

    private static List<Supplier<Block>> track(Set<Supplier<Block>> assigned, List<Supplier<Block>> tabBlocks) {
        List<Supplier<Block>> out = new ArrayList<>(tabBlocks.size());
        for (Supplier<Block> block : tabBlocks) {
            if (assigned.add(block)) {
                out.add(block);
            } else {
                Constants.LOG.warn("Duplicate Creative tab block entry ignored.");
            }
        }
        return out;
    }
}
