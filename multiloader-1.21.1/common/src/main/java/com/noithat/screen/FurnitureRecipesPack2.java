package com.noithat.screen;

import com.noithat.registry.ModBlocksPack2;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Workbench recipes for all 100 Pack 2 furniture blocks.
 */
public final class FurnitureRecipesPack2 {

    private FurnitureRecipesPack2() {}

    private static Predicate<ItemStack> isTag(TagKey<Item> tag) {
        return stack -> stack.is(tag);
    }

    private static Predicate<ItemStack> isItem(Item item) {
        return stack -> stack.is(item);
    }

    private static void addWood(List<FurnitureRecipes.Entry> list, Supplier<Block> out, int count, int planks, Item accent, String accentKey, int accentCount) {
        list.add(new FurnitureRecipes.Entry(() -> out.get().asItem(), count, isTag(ItemTags.PLANKS), "tag.item.minecraft.planks", planks,
                accent == null ? null : isItem(accent), accentKey, accentCount));
    }

    private static void addWoodWool(List<FurnitureRecipes.Entry> list, Supplier<Block> out, int count, int planks, int wool) {
        list.add(new FurnitureRecipes.Entry(() -> out.get().asItem(), count, isTag(ItemTags.PLANKS), "tag.item.minecraft.planks", planks,
                isTag(ItemTags.WOOL), "tag.item.minecraft.wool", wool));
    }

    private static void addIron(List<FurnitureRecipes.Entry> list, Supplier<Block> out, int count, int iron, Item accent, String accentKey, int accentCount) {
        list.add(new FurnitureRecipes.Entry(() -> out.get().asItem(), count, isItem(Items.IRON_INGOT), "item.minecraft.iron_ingot", iron,
                accent == null ? null : isItem(accent), accentKey, accentCount));
    }

    private static void addStone(List<FurnitureRecipes.Entry> list, Supplier<Block> out, int count, Item stoneItem, String stoneKey, int stoneCount, Item accent, String accentKey, int accentCount) {
        list.add(new FurnitureRecipes.Entry(() -> out.get().asItem(), count, isItem(stoneItem), stoneKey, stoneCount,
                accent == null ? null : isItem(accent), accentKey, accentCount));
    }

    public static void addAll(List<FurnitureRecipes.Entry> list) {
        addWoodWool(list, ModBlocksPack2.CHESTERFIELD_SOFA, 1, 3, 3);
        addWoodWool(list, ModBlocksPack2.HANGING_EGG_CHAIR, 1, 3, 2);
        addWoodWool(list, ModBlocksPack2.ROCKING_CHAIR, 1, 3, 1);
        addWoodWool(list, ModBlocksPack2.BAY_WINDOW_BENCH, 1, 4, 2);
        addWoodWool(list, ModBlocksPack2.VELVET_CHAISE_LOUNGE, 1, 3, 3);
        addWoodWool(list, ModBlocksPack2.ROUND_TUFTED_POUF, 1, 1, 2);
        addStone(list, ModBlocksPack2.ACCENT_CONSOLE_TABLE, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 3, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2);
        addWood(list, ModBlocksPack2.NESTING_SIDE_TABLES, 1, 3, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 2);
        addStone(list, ModBlocksPack2.LUXURY_BAR_CART, 1, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addStone(list, ModBlocksPack2.INDOOR_ELECTRIC_FIREPLACE, 1, Items.STONE_BRICKS, "block.minecraft.stone_bricks", 4, Items.COAL, "item.minecraft.coal", 2);
        addIron(list, ModBlocksPack2.GAMING_CHAIR, 1, 3, Items.WHITE_WOOL, "tag.item.minecraft.wool", 2);
        addIron(list, ModBlocksPack2.L_SHAPED_GAMING_DESK, 1, 4, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addIron(list, ModBlocksPack2.ARCADE_CABINET, 1, 4, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addIron(list, ModBlocksPack2.PINBALL_MACHINE, 1, 4, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addWood(list, ModBlocksPack2.VINYL_TURNTABLE, 1, 2, Items.IRON_INGOT, "item.minecraft.iron_ingot", 1);
        addWood(list, ModBlocksPack2.JUKEBOX_RETRO, 1, 4, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2);
        addIron(list, ModBlocksPack2.STUDIO_SYNTHESIZER, 1, 3, Items.QUARTZ, "item.minecraft.quartz", 1);
        addIron(list, ModBlocksPack2.DRUM_KIT, 1, 3, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2);
        addIron(list, ModBlocksPack2.RECORDING_MIC_STAND, 1, 2, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addIron(list, ModBlocksPack2.NEON_WALL_SIGN, 1, 1, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 2);
        addWoodWool(list, ModBlocksPack2.KOTATSU_TABLE, 1, 3, 3);
        addWood(list, ModBlocksPack2.SHOJI_SLIDING_SCREEN, 1, 3, Items.PAPER, "item.minecraft.paper", 3);
        addStone(list, ModBlocksPack2.ZABUTON_FLOOR_CUSHION, 1, Items.WHITE_WOOL, "tag.item.minecraft.wool", 2, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addStone(list, ModBlocksPack2.TATAMI_MAT, 2, Items.BAMBOO, "item.minecraft.bamboo", 3, null, "", 0);
        addWood(list, ModBlocksPack2.TOKONOMA_ALCOVE_SHELF, 1, 3, Items.PAPER, "item.minecraft.paper", 2);
        addWood(list, ModBlocksPack2.PAPER_FLOOR_LANTERN, 1, 2, Items.PAPER, "item.minecraft.paper", 2);
        addStone(list, ModBlocksPack2.STONE_TSUKUBAI_BASIN, 1, Items.STONE_BRICKS, "block.minecraft.stone_bricks", 3, Items.BAMBOO, "item.minecraft.bamboo", 2);
        addStone(list, ModBlocksPack2.KOI_MINI_POND, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 4, Items.WATER_BUCKET, "item.minecraft.water_bucket", 1);
        addWoodWool(list, ModBlocksPack2.KIMONO_DISPLAY_STAND, 1, 3, 3);
        addWood(list, ModBlocksPack2.LUCKY_MANEKI_SHRINE, 1, 2, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addWoodWool(list, ModBlocksPack2.CANOPY_FOUR_POSTER_BED, 1, 6, 4);
        addStone(list, ModBlocksPack2.HOLLYWOOD_VANITY_MIRROR, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 2, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 2);
        addWood(list, ModBlocksPack2.CHEVAL_STANDING_MIRROR, 1, 3, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addIron(list, ModBlocksPack2.WALK_IN_CLOSET_RACK, 1, 3, Items.WHITE_WOOL, "tag.item.minecraft.wool", 3);
        addWood(list, ModBlocksPack2.APOTHECARY_DRAWER_CHEST, 1, 5, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2);
        addWood(list, ModBlocksPack2.SEWING_MACHINE_TABLE, 1, 3, Items.IRON_INGOT, "item.minecraft.iron_ingot", 2);
        addWoodWool(list, ModBlocksPack2.ARTISTS_EASEL, 1, 3, 1);
        addWood(list, ModBlocksPack2.ARCHITECT_DRAFTING_DESK, 1, 3, Items.PAPER, "item.minecraft.paper", 2);
        addWood(list, ModBlocksPack2.GLOBE_BAR_STAND, 1, 2, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addIron(list, ModBlocksPack2.VINTAGE_TYPEWRITER, 1, 2, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addIron(list, ModBlocksPack2.ESPRESSO_MACHINE, 1, 3, Items.COPPER_INGOT, "item.minecraft.copper_ingot", 1);
        addIron(list, ModBlocksPack2.STAND_MIXER, 1, 2, Items.WHITE_WOOL, "tag.item.minecraft.wool", 1);
        addWood(list, ModBlocksPack2.GLASS_BAKERY_DISPLAY, 1, 3, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addWood(list, ModBlocksPack2.WINE_CELLAR_RACK, 1, 4, Items.GLASS_PANE, "block.minecraft.glass_pane", 3);
        addWood(list, ModBlocksPack2.ROLLING_KITCHEN_TROLLEY, 1, 4, Items.IRON_INGOT, "item.minecraft.iron_ingot", 2);
        addStone(list, ModBlocksPack2.BRICK_PIZZA_OVEN, 1, Items.STONE_BRICKS, "block.minecraft.stone_bricks", 5, Items.COAL, "item.minecraft.coal", 2);
        addWoodWool(list, ModBlocksPack2.CAFE_BOOTH_SEAT, 1, 3, 3);
        addStone(list, ModBlocksPack2.PEDESTAL_CAFE_TABLE, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 2, Items.IRON_INGOT, "item.minecraft.iron_ingot", 2);
        addWood(list, ModBlocksPack2.HANGING_MENU_BOARD, 1, 2, Items.PAPER, "item.minecraft.paper", 1);
        addStone(list, ModBlocksPack2.TIERED_CAKE_STAND, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        addWood(list, ModBlocksPack2.EXECUTIVE_MAHOGANY_DESK, 1, 6, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2);
        addWood(list, ModBlocksPack2.LADDER_LIBRARY_SHELF, 1, 5, Items.BOOK, "item.minecraft.book", 3);
        addWood(list, ModBlocksPack2.ENCYCLOPEDIA_LECTERN, 1, 3, Items.BOOK, "item.minecraft.book", 1);
        addStone(list, ModBlocksPack2.STAINED_GLASS_BANKER_LAMP, 1, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        addIron(list, ModBlocksPack2.VINTAGE_SAFE_VAULT, 1, 5, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2);
        addWood(list, ModBlocksPack2.WOODEN_WALL_CLOCK, 1, 3, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addStone(list, ModBlocksPack2.BRASS_TELESCOPE, 1, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 3, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        addStone(list, ModBlocksPack2.TROPHY_DISPLAY_SHELF, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 3, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addWood(list, ModBlocksPack2.WALL_BULLETIN_BOARD, 1, 2, Items.PAPER, "item.minecraft.paper", 2);
        addIron(list, ModBlocksPack2.DOCUMENT_FILING_CABINET, 1, 4, null, "", 0);
        addWoodWool(list, ModBlocksPack2.CEDAR_SAUNA_BENCH, 1, 4, 1);
        addWood(list, ModBlocksPack2.OUTDOOR_HOT_TUB, 1, 5, Items.WATER_BUCKET, "item.minecraft.water_bucket", 1);
        addStone(list, ModBlocksPack2.VESSEL_STONE_SINK, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 3, Items.WATER_BUCKET, "item.minecraft.water_bucket", 1);
        addIron(list, ModBlocksPack2.HEATED_TOWEL_WARMER, 1, 2, Items.WHITE_WOOL, "tag.item.minecraft.wool", 2);
        addStone(list, ModBlocksPack2.BAMBOO_LAUNDRY_HAMPER, 2, Items.BAMBOO, "item.minecraft.bamboo", 3, null, "", 0);
        addStone(list, ModBlocksPack2.WALL_ROUND_LED_MIRROR, 1, Items.GLASS_PANE, "block.minecraft.glass_pane", 2, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 2);
        addStone(list, ModBlocksPack2.SPA_ESSENTIAL_OIL_DIFFUSER, 1, Items.CLAY_BALL, "item.minecraft.clay_ball", 2, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 1);
        addWoodWool(list, ModBlocksPack2.YOGA_MAT_ROLLED, 1, 1, 2);
        addIron(list, ModBlocksPack2.INDOOR_DUMBBELL_RACK, 1, 6, null, "", 0);
        addWood(list, ModBlocksPack2.STONE_FOOTBATH_TUB, 1, 3, Items.WATER_BUCKET, "item.minecraft.water_bucket", 1);
        addWood(list, ModBlocksPack2.PERGOLA_GAZEBO_BEAM, 2, 4, null, "", 0);
        addStone(list, ModBlocksPack2.STONE_GARDEN_BALUSTRADE, 2, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 4, null, "", 0);
        addIron(list, ModBlocksPack2.CAST_IRON_GARDEN_BENCH, 1, 3, Items.OAK_PLANKS, "tag.item.minecraft.planks", 2);
        addStone(list, ModBlocksPack2.TERRARIUM_GLASS_DOME, 1, Items.GLASS_PANE, "block.minecraft.glass_pane", 2, Items.OAK_SAPLING, "block.minecraft.oak_sapling", 1);
        addWood(list, ModBlocksPack2.BEEHIVE_GARDEN_BOX, 1, 4, Items.COPPER_INGOT, "item.minecraft.copper_ingot", 2);
        addWood(list, ModBlocksPack2.POTTING_WORKBENCH_TABLE, 1, 4, Items.FLOWER_POT, "item.minecraft.flower_pot", 2);
        addWood(list, ModBlocksPack2.TIERED_HERB_PLANTER, 1, 3, Items.OAK_SAPLING, "block.minecraft.oak_sapling", 2);
        addStone(list, ModBlocksPack2.OUTDOOR_FIRE_PIT, 1, Items.STONE_BRICKS, "block.minecraft.stone_bricks", 4, Items.COAL, "item.minecraft.coal", 2);
        addWoodWool(list, ModBlocksPack2.HAMMOCK_LOUNGER, 1, 4, 3);
        addStone(list, ModBlocksPack2.STONE_BIRDBATH, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 3, Items.WATER_BUCKET, "item.minecraft.water_bucket", 1);
        addStone(list, ModBlocksPack2.TIFFANY_STAINED_LAMP, 1, Items.GLASS_PANE, "block.minecraft.glass_pane", 2, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 1);
        addStone(list, ModBlocksPack2.SPUTNIK_CHANDELIER, 1, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 3, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 2);
        addStone(list, ModBlocksPack2.FLOATING_CRYSTAL_ORB, 1, Items.GLASS_PANE, "block.minecraft.glass_pane", 2, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 2);
        addIron(list, ModBlocksPack2.INDUSTRIAL_CAGE_PENDANT, 1, 2, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 1);
        addStone(list, ModBlocksPack2.PLASMA_NOVA_LAMP, 1, Items.GLASS_PANE, "block.minecraft.glass_pane", 2, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 2);
        addIron(list, ModBlocksPack2.WALL_LED_HEX_PANELS, 1, 1, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 2);
        addWood(list, ModBlocksPack2.STAINED_GLASS_WINDOW_PANEL, 1, 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 3);
        addStone(list, ModBlocksPack2.CLASSICAL_MARBLE_BUST, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 5, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addStone(list, ModBlocksPack2.CERAMIC_AMPHORA_VASE, 1, Items.CLAY_BALL, "item.minecraft.clay_ball", 4, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 1);
        addIron(list, ModBlocksPack2.NEON_STRIP_PILLAR, 1, 3, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 2);
        addWoodWool(list, ModBlocksPack2.BILLIARDS_POOL_TABLE, 1, 5, 3);
        addWood(list, ModBlocksPack2.FOOSBALL_GAME_TABLE, 1, 4, Items.IRON_INGOT, "item.minecraft.iron_ingot", 2);
        addWoodWool(list, ModBlocksPack2.WALL_DARTBOARD_CABINET, 1, 3, 1);
        addStone(list, ModBlocksPack2.CASH_REGISTER_VINTAGE, 1, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 3, Items.IRON_INGOT, "item.minecraft.iron_ingot", 1);
        addIron(list, ModBlocksPack2.CANDY_GUMBALL_MACHINE, 1, 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addStone(list, ModBlocksPack2.ENCHANTING_ASTROLABE, 1, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 3, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 1);
        addWood(list, ModBlocksPack2.ALCHEMIST_POTION_RACK, 1, 3, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addWood(list, ModBlocksPack2.GLASS_CURIO_DISPLAY_TOWER, 1, 3, Items.GLASS_PANE, "block.minecraft.glass_pane", 4);
        addStone(list, ModBlocksPack2.STEAMPUNK_GEAR_CLOCK, 1, Items.COPPER_INGOT, "item.minecraft.copper_ingot", 2, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2);
        addStone(list, ModBlocksPack2.GOLDEN_CROWN_PEDESTAL, 1, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 3, Items.RED_WOOL, "tag.item.minecraft.wool", 1);
    }
}
