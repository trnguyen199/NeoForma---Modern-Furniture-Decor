package com.noithat.screen;

import com.noithat.registry.ModBlocks;
import com.noithat.registry.ModItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class FurnitureRecipes {

    public record Entry(
            Supplier<Item> output,
            int count,
            Predicate<ItemStack> primaryMatcher,
            String primaryLabelKey,
            int primaryCount,
            Predicate<ItemStack> secondaryMatcher,
            String secondaryLabelKey,
            int secondaryCount
    ) {
        public boolean matches(ItemStack primary, ItemStack secondary) {
            if (primary.isEmpty() || primary.getCount() < primaryCount || !primaryMatcher.test(primary)) {
                return false;
            }
            if (secondaryCount <= 0 || secondaryMatcher == null) {
                return true;
            }
            return !secondary.isEmpty() && secondary.getCount() >= secondaryCount && secondaryMatcher.test(secondary);
        }

        public ItemStack createOutput() {
            return new ItemStack(output.get(), count);
        }
    }

    private static List<Entry> cached;

    private FurnitureRecipes() {}

    private static Predicate<ItemStack> isTag(TagKey<Item> tag) {
        return stack -> stack.is(tag);
    }

    private static Predicate<ItemStack> isItem(Item item) {
        return stack -> stack.is(item);
    }

    private static void addWood(List<Entry> list, Supplier<Block> out, int count, int planks, Item accent, String accentKey, int accentCount) {
        list.add(new Entry(() -> out.get().asItem(), count, isTag(ItemTags.PLANKS), "tag.item.minecraft.planks", planks,
                accent == null ? null : isItem(accent), accentKey, accentCount));
    }

    private static void addWoodWool(List<Entry> list, Supplier<Block> out, int count, int planks, int wool) {
        list.add(new Entry(() -> out.get().asItem(), count, isTag(ItemTags.PLANKS), "tag.item.minecraft.planks", planks,
                isTag(ItemTags.WOOL), "tag.item.minecraft.wool", wool));
    }

    private static void addIron(List<Entry> list, Supplier<Block> out, int count, int iron, Item accent, String accentKey, int accentCount) {
        list.add(new Entry(() -> out.get().asItem(), count, isItem(Items.IRON_INGOT), "item.minecraft.iron_ingot", iron,
                accent == null ? null : isItem(accent), accentKey, accentCount));
    }

    private static void addStone(List<Entry> list, Supplier<Block> out, int count, Item stoneItem, String stoneKey, int stoneCount, Item accent, String accentKey, int accentCount) {
        list.add(new Entry(() -> out.get().asItem(), count, isItem(stoneItem), stoneKey, stoneCount,
                accent == null ? null : isItem(accent), accentKey, accentCount));
    }

    public static List<Entry> getAll() {
        if (cached != null) return cached;
        List<Entry> list = new ArrayList<>();

        // Pack 1.0
        addWood(list, ModBlocks.COFFEE_TABLE, 1, 3, null, "", 0);
        addWoodWool(list, ModBlocks.SOFA, 1, 2, 2);
        addWoodWool(list, ModBlocks.ARMCHAIR, 1, 2, 1);
        addWood(list, ModBlocks.BOOKSHELF, 1, 4, Items.BOOK, "item.minecraft.book", 2);
        list.add(new Entry(() -> ModBlocks.CURTAIN.get().asItem(), 2, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 2, isItem(Items.STICK), "item.minecraft.stick", 1));
        list.add(new Entry(() -> ModBlocks.BEDSIDE_LAMP.get().asItem(), 1, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 1, isItem(Items.TORCH), "item.minecraft.torch", 1));
        list.add(new Entry(ModItems.PAINTBRUSH, 1, isItem(Items.STICK), "item.minecraft.stick", 1, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 1));

        // Pack 1.1
        addWood(list, ModBlocks.WEAPON_RACK, 1, 2, Items.IRON_INGOT, "item.minecraft.iron_ingot", 1);
        list.add(new Entry(() -> ModBlocks.DISPLAY_PEDESTAL.get().asItem(), 1, isItem(Items.STONE_BRICKS), "block.minecraft.stone_bricks", 2, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 1));
        addWood(list, ModBlocks.LOCKED_SHOWCASE, 1, 2, Items.GLASS, "block.minecraft.glass", 2);
        addIron(list, ModBlocks.MAILBOX, 1, 3, Items.OAK_PLANKS, "tag.item.minecraft.planks", 1);

        // Pack 1.2
        addWood(list, ModBlocks.KITCHEN_CABINET, 1, 4, Items.IRON_NUGGET, "item.minecraft.iron_nugget", 2);
        addStone(list, ModBlocks.KITCHEN_SINK, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 2, Items.IRON_INGOT, "item.minecraft.iron_ingot", 1);
        addStone(list, ModBlocks.FOOD_PLATE, 2, Items.CLAY_BALL, "item.minecraft.clay_ball", 2, null, "", 0);
        list.add(new Entry(() -> ModBlocks.GARDEN_SWING.get().asItem(), 1, isTag(ItemTags.LOGS), "tag.item.minecraft.logs", 3, isItem(Items.IRON_CHAIN), "block.minecraft.iron_chain", 2));
        addWood(list, ModBlocks.PARK_BENCH, 1, 3, Items.IRON_INGOT, "item.minecraft.iron_ingot", 1);
        addStone(list, ModBlocks.FIREPLACE, 1, Items.BRICKS, "block.minecraft.bricks", 4, Items.COAL, "item.minecraft.coal", 2);

        // Living Room & Entertainment (+18)
        addWood(list, ModBlocks.TV_STAND, 1, 4, null, "", 0);
        addIron(list, ModBlocks.FLAT_SCREEN_TV, 1, 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 2);
        addWood(list, ModBlocks.FLOOR_SPEAKER, 1, 2, Items.NOTE_BLOCK, "block.minecraft.note_block", 1);
        addWood(list, ModBlocks.ROUND_COFFEE_TABLE, 1, 2, null, "", 0);
        addWood(list, ModBlocks.SIDE_TABLE, 1, 2, null, "", 0);
        list.add(new Entry(() -> ModBlocks.BEAN_BAG.get().asItem(), 1, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 3, null, "", 0));
        addWoodWool(list, ModBlocks.OTTOMAN, 1, 1, 1);
        addWood(list, ModBlocks.GRAND_PIANO, 1, 6, Items.NOTE_BLOCK, "block.minecraft.note_block", 2);
        addWood(list, ModBlocks.GUITAR_STAND, 1, 2, Items.STRING, "item.minecraft.string", 2);
        addWood(list, ModBlocks.GRANDFATHER_CLOCK, 1, 4, Items.CLOCK, "item.minecraft.clock", 1);
        list.add(new Entry(() -> ModBlocks.PATTERNED_RUG.get().asItem(), 2, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 2, null, "", 0));
        addWood(list, ModBlocks.CORNER_SHELF, 1, 3, null, "", 0);
        addWood(list, ModBlocks.WALL_PICTURE_FRAME, 1, 2, Items.PAINTING, "item.minecraft.painting", 1);
        addWood(list, ModBlocks.LOUVERED_SHUTTER, 2, 2, null, "", 0);
        addStone(list, ModBlocks.MINI_AQUARIUM, 1, Items.GLASS, "block.minecraft.glass", 4, Items.KELP, "item.minecraft.kelp", 1);
        addIron(list, ModBlocks.CEILING_FAN, 1, 2, Items.STICK, "item.minecraft.stick", 4);
        addIron(list, ModBlocks.MODERN_HEATER, 1, 3, Items.REDSTONE, "item.minecraft.redstone", 1);
        list.add(new Entry(() -> ModBlocks.ROLLER_BLIND.get().asItem(), 2, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 2, null, "", 0));

        // Bedroom & Study (+16)
        addWood(list, ModBlocks.WARDROBE, 1, 6, null, "", 0);
        addWood(list, ModBlocks.VANITY_TABLE, 1, 4, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        addWood(list, ModBlocks.NIGHTSTAND, 1, 3, null, "", 0);
        addWood(list, ModBlocks.STUDY_DESK, 1, 4, null, "", 0);
        list.add(new Entry(() -> ModBlocks.OFFICE_CHAIR.get().asItem(), 1, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 2, isItem(Items.IRON_INGOT), "item.minecraft.iron_ingot", 1));
        addWood(list, ModBlocks.WALL_BOOKSHELF, 1, 2, Items.BOOK, "item.minecraft.book", 1);
        addIron(list, ModBlocks.DESK_LAMP, 1, 1, Items.TORCH, "item.minecraft.torch", 1);
        addIron(list, ModBlocks.FLOOR_LAMP, 1, 2, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 1);
        addIron(list, ModBlocks.ALARM_CLOCK, 1, 1, Items.CLOCK, "item.minecraft.clock", 1);
        addIron(list, ModBlocks.LAPTOP_SETUP, 1, 2, Items.REDSTONE, "item.minecraft.redstone", 1);
        addWood(list, ModBlocks.SHOE_RACK, 1, 3, null, "", 0);
        addWood(list, ModBlocks.COAT_RACK, 1, 2, Items.STICK, "item.minecraft.stick", 2);
        addWood(list, ModBlocks.JEWELRY_BOX, 1, 2, Items.GOLD_NUGGET, "item.minecraft.gold_nugget", 2);
        addWood(list, ModBlocks.BED_CHEST, 1, 5, null, "", 0);
        list.add(new Entry(() -> ModBlocks.THROW_PILLOW.get().asItem(), 2, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 1, null, "", 0));
        addStone(list, ModBlocks.INDOOR_POTTED_PLANT, 1, Items.FLOWER_POT, "item.minecraft.flower_pot", 1, Items.OAK_LEAVES, "block.minecraft.oak_leaves", 1);

        // Kitchen & Dining (+18)
        addIron(list, ModBlocks.DOUBLE_FRIDGE, 1, 5, Items.ICE, "block.minecraft.ice", 1);
        addIron(list, ModBlocks.GAS_STOVE, 1, 4, Items.COAL, "item.minecraft.coal", 1);
        addIron(list, ModBlocks.RANGE_HOOD, 1, 3, Items.TORCH, "item.minecraft.torch", 1);
        addIron(list, ModBlocks.BAKING_OVEN, 1, 4, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        addIron(list, ModBlocks.MICROWAVE, 1, 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        addIron(list, ModBlocks.COFFEE_MAKER, 1, 2, Items.COCOA_BEANS, "item.minecraft.cocoa_beans", 1);
        addIron(list, ModBlocks.TOASTER, 1, 2, Items.BREAD, "item.minecraft.bread", 1);
        addWood(list, ModBlocks.DINING_TABLE, 1, 4, null, "", 0);
        addWoodWool(list, ModBlocks.DINING_CHAIR, 1, 2, 1);
        list.add(new Entry(() -> ModBlocks.BAR_STOOL.get().asItem(), 1, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 1, isItem(Items.IRON_INGOT), "item.minecraft.iron_ingot", 1));
        addStone(list, ModBlocks.BAR_COUNTER, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 2, Items.OAK_PLANKS, "tag.item.minecraft.planks", 2);
        addWood(list, ModBlocks.KITCHEN_ISLAND, 1, 5, null, "", 0);
        addWood(list, ModBlocks.UPPER_KITCHEN_CABINET, 1, 3, null, "", 0);
        addIron(list, ModBlocks.POT_RACK, 1, 2, Items.COPPER_INGOT, "item.minecraft.copper_ingot", 2);
        addWood(list, ModBlocks.KNIFE_BLOCK, 1, 1, Items.IRON_INGOT, "item.minecraft.iron_ingot", 1);
        addWood(list, ModBlocks.CUTTING_BOARD, 1, 1, null, "", 0);
        addStone(list, ModBlocks.TEA_SET, 1, Items.CLAY_BALL, "item.minecraft.clay_ball", 3, null, "", 0);
        addIron(list, ModBlocks.KITCHEN_TRASH_BIN, 1, 2, null, "", 0);

        // Bathroom (+10)
        addStone(list, ModBlocks.TOILET, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 2, null, "", 0);
        addStone(list, ModBlocks.BATHTUB, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 4, null, "", 0);
        addIron(list, ModBlocks.SHOWER_UNIT, 1, 3, Items.WATER_BUCKET, "item.minecraft.water_bucket", 1);
        addStone(list, ModBlocks.BATHROOM_VANITY, 1, Items.QUARTZ_BLOCK, "block.minecraft.quartz_block", 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        addIron(list, ModBlocks.MEDICINE_CABINET, 1, 2, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        addIron(list, ModBlocks.TOWEL_RACK, 1, 1, Items.WHITE_WOOL, "tag.item.minecraft.wool", 1);
        addIron(list, ModBlocks.TOILET_PAPER_HOLDER, 1, 1, Items.PAPER, "item.minecraft.paper", 2);
        addIron(list, ModBlocks.WASHING_MACHINE, 1, 4, Items.GLASS_PANE, "block.minecraft.glass_pane", 1);
        list.add(new Entry(() -> ModBlocks.BATH_MAT.get().asItem(), 2, isTag(ItemTags.WOOL), "tag.item.minecraft.wool", 1, null, "", 0));
        addIron(list, ModBlocks.MIRROR_LAMP, 1, 1, Items.GLOWSTONE_DUST, "item.minecraft.glowstone_dust", 1);

        // Garden, Cafe & Treasury (+22)
        addWoodWool(list, ModBlocks.PATIO_UMBRELLA_TABLE, 1, 3, 2);
        addWoodWool(list, ModBlocks.POOL_LOUNGER, 1, 2, 2);
        addIron(list, ModBlocks.BBQ_GRILL, 1, 4, Items.COAL, "item.minecraft.coal", 2);
        addStone(list, ModBlocks.GARDEN_FOUNTAIN, 1, Items.STONE_BRICKS, "block.minecraft.stone_bricks", 4, Items.WATER_BUCKET, "item.minecraft.water_bucket", 1);
        addWood(list, ModBlocks.FLOWER_ARCH, 1, 4, Items.POPPY, "block.minecraft.poppy", 1);
        addWood(list, ModBlocks.WHITE_PICKET_FENCE, 4, 3, null, "", 0);
        addIron(list, ModBlocks.GARDEN_LAMP_POST, 1, 3, Items.LANTERN, "block.minecraft.lantern", 1);
        addIron(list, ModBlocks.HANGING_LANTERN, 1, 1, Items.TORCH, "item.minecraft.torch", 1);
        addStone(list, ModBlocks.BONSAI_TREE, 1, Items.FLOWER_POT, "item.minecraft.flower_pot", 1, Items.OAK_SAPLING, "block.minecraft.oak_sapling", 1);
        addWood(list, ModBlocks.GARDEN_WHEELBARROW, 1, 3, Items.IRON_INGOT, "item.minecraft.iron_ingot", 1);
        addWood(list, ModBlocks.BIRDHOUSE, 1, 2, Items.WHEAT_SEEDS, "item.minecraft.wheat_seeds", 1);
        addStone(list, ModBlocks.OUTDOOR_CHESS_TABLE, 1, Items.STONE_BRICKS, "block.minecraft.stone_bricks", 3, null, "", 0);
        addWood(list, ModBlocks.SHIELD_RACK, 1, 2, Items.IRON_INGOT, "item.minecraft.iron_ingot", 1);
        addWood(list, ModBlocks.HELMET_STAND, 1, 2, Items.STICK, "item.minecraft.stick", 1);
        addStone(list, ModBlocks.DECORATIVE_STATUE, 1, Items.STONE_BRICKS, "block.minecraft.stone_bricks", 4, null, "", 0);
        addWood(list, ModBlocks.TREASURE_CHEST, 1, 4, Items.GOLD_INGOT, "item.minecraft.gold_ingot", 2);
        addIron(list, ModBlocks.CRYSTAL_CHANDELIER, 1, 2, Items.AMETHYST_SHARD, "item.minecraft.amethyst_shard", 3);
        addIron(list, ModBlocks.BRASS_WALL_SCONCE, 2, 1, Items.TORCH, "item.minecraft.torch", 1);
        addWood(list, ModBlocks.CAFE_SIGN, 1, 2, Items.COCOA_BEANS, "item.minecraft.cocoa_beans", 1);
        addWood(list, ModBlocks.DIRECTION_SIGNPOST, 1, 2, Items.STICK, "item.minecraft.stick", 2);
        addStone(list, ModBlocks.TABLE_VASE, 1, Items.CLAY_BALL, "item.minecraft.clay_ball", 2, Items.POPPY, "block.minecraft.poppy", 1);
        list.add(new Entry(() -> ModBlocks.CANDLE_CANDELABRA.get().asItem(), 1, isItem(Items.GOLD_INGOT), "item.minecraft.gold_ingot", 2, isItem(Items.CANDLE), "block.minecraft.candle", 2));

        FurnitureRecipesPack2.addAll(list);

        cached = Collections.unmodifiableList(list);
        return cached;
    }
}
