package com.noithat.gametest.client;

import com.noithat.block.ModProperties;
import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.block.generic.SingleDisplayBlock.SingleDisplayBlockEntity;
import com.noithat.registry.ModBlocks;
import com.noithat.registry.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Automated showcase runner (-Dnoithat.visual_test=true):
 * Places ALL 101 furniture blocks in themed rooms + a full 101-block catalog terrace
 * and captures 6 clean 1600x900 promotional screenshots.
 */
public class NoiThatVisualTest implements ClientModInitializer {

    private boolean started;
    private boolean prepared;
    private int ticks;
    private int lastCaptureTick = -1;

    @Override
    public void onInitializeClient() {
        if (System.getProperty("noithat.visual_test") == null) {
            return;
        }
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        WorldRenderEvents.END.register(ctx -> onWorldRenderEnd(MinecraftClient.getInstance()));
    }

    private void tick(MinecraftClient client) {
        if (!started && client.getOverlay() == null && client.currentScreen != null) {
            started = true;
            client.options.onboardAccessibility = false;
            client.options.pauseOnLostFocus = false;
            client.options.hudHidden = true;
            client.options.getViewDistance().setValue(10);
            client.options.getMaxFps().setValue(60);
            client.options.getFov().setValue(62);
            client.createIntegratedServerLoader().createAndStart(
                    "noithat-showcase-" + System.currentTimeMillis(),
                    new LevelInfo("Noi That Showcase", GameMode.CREATIVE, false, Difficulty.PEACEFUL,
                            true, new GameRules(), DataConfiguration.SAFE_MODE),
                    new GeneratorOptions(1, false, false),
                    registries -> registries.get(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                            .createDimensionsRegistryHolder(),
                    new TitleScreen()
            );
        }
        if (!started || client.world == null || client.player == null || client.getServer() == null) {
            return;
        }
        if (!prepared) {
            prepared = true;
            client.setScreen(null);
            client.getServer().execute(() -> buildShowroom(client.getServer()));
        }

        ticks++;

        if (ticks == 75) {
            teleport(client, -8.5, -56.2, -4.5, 10.0f, 16.0f); // Living room
        } else if (ticks == 110) {
            teleport(client, 4.5, -56.4, -3.5, 0.0f, 14.0f); // Bedroom & Study
        } else if (ticks == 145) {
            teleport(client, 17.5, -56.0, -4.2, -12.0f, 16.0f); // Kitchen, Dining & Bathroom
        } else if (ticks == 180) {
            teleport(client, -8.5, -56.2, 10.5, 18.0f, 15.0f); // Armory & Treasury
        } else if (ticks == 215) {
            client.getServer().execute(() -> client.getServer().getOverworld().setTimeOfDay(12900)); // Golden sunset glow
            teleport(client, 10.5, -55.2, 9.5, -28.0f, 18.0f); // Garden & Cafe courtyard
        } else if (ticks >= 250) {
            System.out.println("NOITHAT SHOWCASE COMPLETE: All 6 screenshots captured!");
            client.scheduleStop();
        }
    }

    private void teleport(MinecraftClient client, double x, double y, double z, float yaw, float pitch) {
        client.getServer().execute(() -> {
            ServerWorld world = client.getServer().getOverworld();
            ServerPlayerEntity player = client.getServer().getPlayerManager().getPlayerList().get(0);
            player.changeGameMode(GameMode.SPECTATOR);
            player.teleport(world, x, y, z, yaw, pitch);
        });
    }

    private void onWorldRenderEnd(MinecraftClient client) {
        if (!prepared || client.world == null || ticks == lastCaptureTick) {
            return;
        }
        String file = switch (ticks) {
            case 50 -> "1_all_101_blocks_overview.png";
            case 95 -> "2_living_room_cozy.png";
            case 130 -> "3_bedroom_and_study.png";
            case 165 -> "4_kitchen_dining_bathroom.png";
            case 200 -> "5_armory_and_treasury.png";
            case 238 -> "6_garden_cafe_sunset.png";
            default -> null;
        };
        if (file == null) return;
        lastCaptureTick = ticks;
        Path out = client.runDirectory.toPath().resolve("captures").resolve(file);
        try {
            Files.createDirectories(out.getParent());
            try (NativeImage img = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
                img.writeTo(out);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed saving screenshot " + file, e);
        }
    }

    private void buildShowroom(IntegratedServer server) {
        ServerWorld world = server.getOverworld();
        world.setTimeOfDay(5500);
        world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
        world.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        world.setWeather(0, 100000, false, false);

        int floorY = -61; // Superflat surface grass is at y = -61, entities/blocks sit at y = -60

        // 1) Complete 101-Block Gallery Plaza at z = -22..-8, x = -14..18
        for (int x = -15; x <= 19; x++) {
            for (int z = -23; z <= -7; z++) {
                world.setBlockState(new BlockPos(x, floorY, z),
                        ((x + z) & 1) == 0 ? Blocks.SMOOTH_QUARTZ.getDefaultState() : Blocks.OAK_PLANKS.getDefaultState());
            }
        }
        List<Block> all = ModBlocks.getAllBlocks();
        for (int i = 0; i < all.size(); i++) {
            int col = i % 17;
            int row = i / 17;
            int bx = -13 + col * 2;
            int bz = -21 + row * 2;
            Block block = all.get(i);
            world.setBlockState(new BlockPos(bx, floorY + 1, bz), withFacing(block, Direction.NORTH));
            populateIfDisplay(world, new BlockPos(bx, floorY + 1, bz), block, i);
        }

        // 2) Villa Floors & Architectural Back Walls (z = -2..24, x = -15..24)
        fillFloor(world, -15, -2, -3, 9, floorY, Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS);       // Living
        fillFloor(world, -2, -2, 9, 9, floorY, Blocks.BIRCH_PLANKS, Blocks.OAK_PLANKS);          // Bedroom
        fillFloor(world, 10, -2, 24, 9, floorY, Blocks.QUARTZ_BLOCK, Blocks.SMOOTH_QUARTZ);      // Kitchen + Bath
        fillFloor(world, -15, 11, -3, 21, floorY, Blocks.DEEPSLATE_TILES, Blocks.POLISHED_DEEPSLATE); // Armory
        fillFloor(world, -2, 11, 24, 22, floorY, Blocks.GRASS_BLOCK, Blocks.MOSS_BLOCK);        // Garden courtyard

        // Back walls with windows
        buildWall(world, -15, 24, 9, floorY + 1, floorY + 4, Blocks.WHITE_CONCRETE, Blocks.STRIPPED_OAK_LOG);
        buildWall(world, -15, -3, 21, floorY + 1, floorY + 4, Blocks.STONE_BRICKS, Blocks.DARK_OAK_LOG);

        // --- ROOM 1: LIVING ROOM (x = -14..-4, z = 0..8) ---
        place(world, -9, floorY + 1, 7, ModBlocks.FIREPLACE, Direction.NORTH);
        place(world, -9, floorY + 3, 8, ModBlocks.WALL_PICTURE_FRAME, Direction.NORTH);
        place(world, -11, floorY + 1, 8, ModBlocks.BOOKSHELF, Direction.NORTH);
        place(world, -7, floorY + 1, 8, ModBlocks.BOOKSHELF, Direction.NORTH);
        place(world, -13, floorY + 1, 7, ModBlocks.GRAND_PIANO, Direction.NORTH);
        place(world, -5, floorY + 1, 7, ModBlocks.GUITAR_STAND, Direction.NORTH);
        place(world, -12, floorY + 1, 8, ModBlocks.CURTAIN, Direction.NORTH, DyeColor.RED);
        place(world, -6, floorY + 1, 8, ModBlocks.CURTAIN, Direction.NORTH, DyeColor.RED);
        place(world, -14, floorY + 2, 8, ModBlocks.LOUVERED_SHUTTER, Direction.NORTH);
        place(world, -4, floorY + 2, 8, ModBlocks.ROLLER_BLIND, Direction.NORTH, DyeColor.YELLOW);

        // Cozy Sofa cluster facing South towards TV or North towards Fireplace
        for (int x = -11; x <= -7; x++) {
            for (int z = 2; z <= 4; z++) {
                place(world, x, floorY + 1, z, ModBlocks.PATTERNED_RUG, Direction.NORTH, DyeColor.RED);
            }
        }
        place(world, -10, floorY + 1, 1, ModBlocks.SOFA, Direction.SOUTH, DyeColor.CYAN);
        place(world, -9, floorY + 1, 1, ModBlocks.SOFA, Direction.SOUTH, DyeColor.CYAN);
        place(world, -8, floorY + 1, 1, ModBlocks.SOFA, Direction.SOUTH, DyeColor.CYAN);
        place(world, -12, floorY + 1, 3, ModBlocks.ARMCHAIR, Direction.EAST, DyeColor.ORANGE);
        place(world, -6, floorY + 1, 3, ModBlocks.BEAN_BAG, Direction.WEST, DyeColor.YELLOW);
        place(world, -10, floorY + 1, 3, ModBlocks.COFFEE_TABLE, Direction.NORTH);
        place(world, -9, floorY + 1, 3, ModBlocks.COFFEE_TABLE, Direction.NORTH);
        place(world, -8, floorY + 1, 3, ModBlocks.ROUND_COFFEE_TABLE, Direction.NORTH);
        place(world, -12, floorY + 1, 1, ModBlocks.SIDE_TABLE, Direction.NORTH);
        place(world, -12, floorY + 2, 1, ModBlocks.BEDSIDE_LAMP, Direction.NORTH, DyeColor.YELLOW);
        place(world, -6, floorY + 1, 1, ModBlocks.OTTOMAN, Direction.NORTH, DyeColor.LIME);
        place(world, -14, floorY + 1, 1, ModBlocks.TV_STAND, Direction.EAST);
        place(world, -14, floorY + 2, 1, ModBlocks.FLAT_SCREEN_TV, Direction.EAST);
        place(world, -14, floorY + 1, 0, ModBlocks.FLOOR_SPEAKER, Direction.EAST);
        place(world, -14, floorY + 1, 2, ModBlocks.FLOOR_SPEAKER, Direction.EAST);
        place(world, -4, floorY + 1, 6, ModBlocks.MINI_AQUARIUM, Direction.NORTH);
        place(world, -4, floorY + 1, 4, ModBlocks.MODERN_HEATER, Direction.WEST);
        place(world, -9, floorY + 4, 4, ModBlocks.CEILING_FAN, Direction.NORTH);

        // --- ROOM 2: BEDROOM & STUDY (x = -1..8, z = 0..8) ---
        place(world, 0, floorY + 1, 8, ModBlocks.WARDROBE, Direction.NORTH);
        place(world, 2, floorY + 1, 8, ModBlocks.VANITY_TABLE, Direction.NORTH);
        place(world, 4, floorY + 1, 8, ModBlocks.NIGHTSTAND, Direction.NORTH);
        place(world, 4, floorY + 2, 8, ModBlocks.BEDSIDE_LAMP, Direction.NORTH, DyeColor.PINK);
        place(world, 6, floorY + 1, 8, ModBlocks.STUDY_DESK, Direction.NORTH);
        place(world, 6, floorY + 2, 8, ModBlocks.LAPTOP_SETUP, Direction.NORTH);
        place(world, 7, floorY + 2, 8, ModBlocks.DESK_LAMP, Direction.NORTH);
        place(world, 6, floorY + 1, 6, ModBlocks.OFFICE_CHAIR, Direction.NORTH, DyeColor.BLUE);
        place(world, 8, floorY + 1, 8, ModBlocks.FLOOR_LAMP, Direction.NORTH, DyeColor.YELLOW);
        place(world, 5, floorY + 3, 8, ModBlocks.WALL_BOOKSHELF, Direction.NORTH);
        place(world, 1, floorY + 1, 5, ModBlocks.BED_CHEST, Direction.NORTH);
        place(world, 2, floorY + 1, 5, ModBlocks.THROW_PILLOW, Direction.NORTH, DyeColor.PINK);
        place(world, 3, floorY + 1, 5, ModBlocks.THROW_PILLOW, Direction.NORTH, DyeColor.LIGHT_BLUE);
        place(world, 4, floorY + 2, 7, ModBlocks.JEWELRY_BOX, Direction.NORTH);
        place(world, 0, floorY + 1, 4, ModBlocks.SHOE_RACK, Direction.EAST);
        place(world, 0, floorY + 1, 2, ModBlocks.COAT_RACK, Direction.EAST);
        place(world, 8, floorY + 1, 3, ModBlocks.INDOOR_POTTED_PLANT, Direction.NORTH);
        place(world, 8, floorY + 1, 1, ModBlocks.FURNITURE_WORKBENCH, Direction.NORTH);
        place(world, 4, floorY + 1, 2, ModBlocks.ALARM_CLOCK, Direction.NORTH);

        // --- ROOM 3: KITCHEN, DINING & BATHROOM (x = 11..23, z = 0..8) ---
        place(world, 11, floorY + 1, 8, ModBlocks.DOUBLE_FRIDGE, Direction.NORTH);
        place(world, 12, floorY + 1, 8, ModBlocks.KITCHEN_CABINET, Direction.NORTH);
        place(world, 13, floorY + 1, 8, ModBlocks.KITCHEN_SINK, Direction.NORTH);
        place(world, 14, floorY + 1, 8, ModBlocks.GAS_STOVE, Direction.NORTH);
        place(world, 14, floorY + 3, 8, ModBlocks.RANGE_HOOD, Direction.NORTH);
        place(world, 15, floorY + 1, 8, ModBlocks.BAKING_OVEN, Direction.NORTH);
        place(world, 16, floorY + 1, 8, ModBlocks.KITCHEN_CABINET, Direction.NORTH);
        place(world, 16, floorY + 2, 8, ModBlocks.MICROWAVE, Direction.NORTH);
        place(world, 12, floorY + 2, 8, ModBlocks.COFFEE_MAKER, Direction.NORTH);
        place(world, 17, floorY + 1, 8, ModBlocks.KITCHEN_TRASH_BIN, Direction.NORTH);
        place(world, 12, floorY + 3, 8, ModBlocks.UPPER_KITCHEN_CABINET, Direction.NORTH);
        place(world, 16, floorY + 3, 8, ModBlocks.POT_RACK, Direction.NORTH);
        place(world, 13, floorY + 1, 4, ModBlocks.DINING_TABLE, Direction.NORTH);
        place(world, 14, floorY + 1, 4, ModBlocks.DINING_TABLE, Direction.NORTH);
        place(world, 15, floorY + 1, 4, ModBlocks.DINING_TABLE, Direction.NORTH);
        place(world, 13, floorY + 2, 4, ModBlocks.FOOD_PLATE, Direction.NORTH);
        setFood(world, 13, floorY + 2, 4, Items.COOKED_BEEF);
        place(world, 14, floorY + 2, 4, ModBlocks.TEA_SET, Direction.NORTH);
        place(world, 15, floorY + 2, 4, ModBlocks.FOOD_PLATE, Direction.NORTH);
        setFood(world, 15, floorY + 2, 4, Items.CAKE);
        place(world, 13, floorY + 1, 3, ModBlocks.DINING_CHAIR, Direction.SOUTH, DyeColor.WHITE);
        place(world, 15, floorY + 1, 3, ModBlocks.DINING_CHAIR, Direction.SOUTH, DyeColor.WHITE);
        place(world, 14, floorY + 1, 1, ModBlocks.BAR_COUNTER, Direction.NORTH);
        place(world, 15, floorY + 1, 1, ModBlocks.BAR_COUNTER, Direction.NORTH);
        place(world, 14, floorY + 1, 0, ModBlocks.BAR_STOOL, Direction.NORTH, DyeColor.RED);
        place(world, 15, floorY + 1, 0, ModBlocks.BAR_STOOL, Direction.NORTH, DyeColor.RED);
        place(world, 11, floorY + 1, 2, ModBlocks.KITCHEN_ISLAND, Direction.NORTH);
        place(world, 11, floorY + 2, 2, ModBlocks.CUTTING_BOARD, Direction.NORTH);

        // Bathroom sub-zone (x = 19..23, z = 1..8)
        place(world, 20, floorY + 1, 8, ModBlocks.BATHTUB, Direction.NORTH);
        place(world, 22, floorY + 1, 8, ModBlocks.SHOWER_UNIT, Direction.NORTH);
        place(world, 20, floorY + 1, 5, ModBlocks.BATHROOM_VANITY, Direction.NORTH);
        place(world, 20, floorY + 3, 5, ModBlocks.MIRROR_LAMP, Direction.NORTH);
        place(world, 22, floorY + 1, 5, ModBlocks.TOILET, Direction.NORTH);
        place(world, 23, floorY + 1, 3, ModBlocks.WASHING_MACHINE, Direction.WEST);
        place(world, 20, floorY + 1, 3, ModBlocks.BATH_MAT, Direction.NORTH, DyeColor.CYAN);
        place(world, 21, floorY + 2, 8, ModBlocks.TOWEL_RACK, Direction.NORTH, DyeColor.LIGHT_BLUE);

        // --- ROOM 4: ARMORY & TREASURY (x = -14..-4, z = 12..20) ---
        place(world, -12, floorY + 2, 20, ModBlocks.WEAPON_RACK, Direction.NORTH);
        setWeaponRack(world, -12, floorY + 2, 20, Items.DIAMOND_SWORD, Items.NETHERITE_AXE);
        place(world, -10, floorY + 2, 20, ModBlocks.SHIELD_RACK, Direction.NORTH);
        setSingleDisplay(world, -10, floorY + 2, 20, Items.SHIELD);
        place(world, -8, floorY + 1, 20, ModBlocks.HELMET_STAND, Direction.NORTH);
        setSingleDisplay(world, -8, floorY + 1, 20, Items.NETHERITE_HELMET);
        place(world, -9, floorY + 1, 16, ModBlocks.DISPLAY_PEDESTAL, Direction.NORTH);
        setPedestal(world, -9, floorY + 1, 16, Items.NETHER_STAR);
        place(world, -11, floorY + 1, 16, ModBlocks.LOCKED_SHOWCASE, Direction.NORTH);
        setShowcase(world, -11, floorY + 1, 16, Items.ENCHANTED_GOLDEN_APPLE);
        place(world, -7, floorY + 1, 16, ModBlocks.LOCKED_SHOWCASE, Direction.NORTH);
        setShowcase(world, -7, floorY + 1, 16, Items.DRAGON_EGG);
        place(world, -6, floorY + 1, 20, ModBlocks.TREASURE_CHEST, Direction.NORTH);
        place(world, -14, floorY + 1, 20, ModBlocks.GRANDFATHER_CLOCK, Direction.NORTH);
        place(world, -4, floorY + 1, 20, ModBlocks.DECORATIVE_STATUE, Direction.NORTH);
        place(world, -9, floorY + 4, 16, ModBlocks.CRYSTAL_CHANDELIER, Direction.NORTH);
        place(world, -13, floorY + 3, 20, ModBlocks.BRASS_WALL_SCONCE, Direction.NORTH);
        place(world, -5, floorY + 3, 20, ModBlocks.BRASS_WALL_SCONCE, Direction.NORTH);
        place(world, -12, floorY + 1, 14, ModBlocks.CANDLE_CANDELABRA, Direction.NORTH);

        // --- OUTDOOR COURTYARD: GARDEN & CAFE (x = -1..23, z = 12..21) ---
        for (int x = 0; x <= 20; x++) {
            place(world, x, floorY + 1, 21, ModBlocks.WHITE_PICKET_FENCE, Direction.NORTH);
        }
        place(world, 10, floorY + 1, 21, ModBlocks.FLOWER_ARCH, Direction.NORTH);
        place(world, 2, floorY + 1, 20, ModBlocks.MAILBOX, Direction.NORTH);
        place(world, 4, floorY + 1, 17, ModBlocks.GARDEN_SWING, Direction.NORTH, DyeColor.GREEN);
        place(world, 7, floorY + 1, 17, ModBlocks.PARK_BENCH, Direction.NORTH);
        place(world, 8, floorY + 1, 17, ModBlocks.PARK_BENCH, Direction.NORTH);
        place(world, 12, floorY + 1, 16, ModBlocks.GARDEN_FOUNTAIN, Direction.NORTH);
        place(world, 16, floorY + 1, 16, ModBlocks.PATIO_UMBRELLA_TABLE, Direction.NORTH, DyeColor.RED);
        place(world, 19, floorY + 1, 16, ModBlocks.POOL_LOUNGER, Direction.NORTH, DyeColor.LIGHT_BLUE);
        place(world, 16, floorY + 1, 19, ModBlocks.BBQ_GRILL, Direction.NORTH);
        place(world, 6, floorY + 1, 13, ModBlocks.GARDEN_LAMP_POST, Direction.NORTH);
        place(world, 14, floorY + 1, 13, ModBlocks.GARDEN_LAMP_POST, Direction.NORTH);
        place(world, 10, floorY + 1, 14, ModBlocks.OUTDOOR_CHESS_TABLE, Direction.NORTH);
        place(world, 2, floorY + 1, 14, ModBlocks.BONSAI_TREE, Direction.NORTH);
        place(world, 21, floorY + 1, 19, ModBlocks.GARDEN_WHEELBARROW, Direction.NORTH);
        place(world, 22, floorY + 1, 15, ModBlocks.BIRDHOUSE, Direction.NORTH);
        place(world, 1, floorY + 1, 18, ModBlocks.DIRECTION_SIGNPOST, Direction.NORTH);

        // Initial camera position: elevated panoramic view covering BOTH the 101-block terrace & the villa!
        ServerPlayerEntity player = server.getPlayerManager().getPlayerList().get(0);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.PAINTBRUSH));
        player.changeGameMode(GameMode.SPECTATOR);
        player.teleport(world, 2.0, -49.5, -31.0, 0.0f, 24.0f);
    }

    private static void fillFloor(ServerWorld world, int x1, int z1, int x2, int z2, int y, Block a, Block b) {
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                world.setBlockState(new BlockPos(x, y, z), ((x + z) & 1) == 0 ? a.getDefaultState() : b.getDefaultState());
            }
        }
    }

    private static void buildWall(ServerWorld world, int x1, int x2, int z, int y1, int y2, Block wall, Block pillar) {
        for (int x = x1; x <= x2; x++) {
            boolean isPillar = (x == x1 || x == x2 || (x - x1) % 6 == 0);
            for (int y = y1; y <= y2; y++) {
                boolean window = !isPillar && y >= y1 + 1 && y <= y1 + 2 && Math.abs(x) % 4 == 2;
                world.setBlockState(new BlockPos(x, y, z),
                        isPillar ? pillar.getDefaultState() : (window ? Blocks.GLASS_PANE.getDefaultState() : wall.getDefaultState()));
            }
        }
    }

    private static BlockState withFacing(Block block, Direction dir) {
        BlockState state = block.getDefaultState();
        if (state.contains(HorizontalFacingBlock.FACING)) {
            state = state.with(HorizontalFacingBlock.FACING, dir);
        }
        return state;
    }

    private static void place(ServerWorld world, int x, int y, int z, Block block, Direction facing) {
        world.setBlockState(new BlockPos(x, y, z), withFacing(block, facing), 3);
    }

    private static void place(ServerWorld world, int x, int y, int z, Block block, Direction facing, DyeColor color) {
        BlockState state = withFacing(block, facing);
        if (state.contains(ModProperties.COLOR)) {
            state = state.with(ModProperties.COLOR, color);
        }
        world.setBlockState(new BlockPos(x, y, z), state, 3);
    }

    private static void populateIfDisplay(ServerWorld world, BlockPos pos, Block block, int idx) {
        if (block == ModBlocks.WEAPON_RACK) {
            setWeaponRack(world, pos.getX(), pos.getY(), pos.getZ(), Items.IRON_SWORD, Items.GOLDEN_AXE);
        } else if (block == ModBlocks.DISPLAY_PEDESTAL) {
            setPedestal(world, pos.getX(), pos.getY(), pos.getZ(), Items.DIAMOND);
        } else if (block == ModBlocks.LOCKED_SHOWCASE) {
            setShowcase(world, pos.getX(), pos.getY(), pos.getZ(), Items.EMERALD);
        } else if (block == ModBlocks.FOOD_PLATE) {
            setFood(world, pos.getX(), pos.getY(), pos.getZ(), Items.APPLE);
        } else if (block == ModBlocks.SHIELD_RACK) {
            setSingleDisplay(world, pos.getX(), pos.getY(), pos.getZ(), Items.SHIELD);
        } else if (block == ModBlocks.HELMET_STAND) {
            setSingleDisplay(world, pos.getX(), pos.getY(), pos.getZ(), Items.DIAMOND_HELMET);
        }
    }

    private static void setWeaponRack(ServerWorld world, int x, int y, int z, Item a, Item b) {
        if (world.getBlockEntity(new BlockPos(x, y, z)) instanceof WeaponRackBlockEntity be) {
            be.setStack(0, new ItemStack(a));
            be.setStack(1, new ItemStack(b));
            be.sync();
        }
    }

    private static void setPedestal(ServerWorld world, int x, int y, int z, Item item) {
        if (world.getBlockEntity(new BlockPos(x, y, z)) instanceof DisplayPedestalBlockEntity be) {
            be.setStack(0, new ItemStack(item));
            be.sync();
        }
    }

    private static void setShowcase(ServerWorld world, int x, int y, int z, Item item) {
        if (world.getBlockEntity(new BlockPos(x, y, z)) instanceof LockedShowcaseBlockEntity be) {
            be.setStack(0, new ItemStack(item));
            be.sync();
        }
    }

    private static void setFood(ServerWorld world, int x, int y, int z, Item item) {
        if (world.getBlockEntity(new BlockPos(x, y, z)) instanceof FoodPlateBlockEntity be) {
            be.setStack(0, new ItemStack(item));
            be.sync();
        }
    }

    private static void setSingleDisplay(ServerWorld world, int x, int y, int z, Item item) {
        if (world.getBlockEntity(new BlockPos(x, y, z)) instanceof SingleDisplayBlockEntity be) {
            be.setStack(0, new ItemStack(item));
            be.sync();
        }
    }
}
