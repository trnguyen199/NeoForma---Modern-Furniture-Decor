package com.noithat.gametest.client;

import com.noithat.block.ModProperties;
import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.block.entity.GenericStorageBlockEntity;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.block.entity.MailboxBlockEntity;
import com.noithat.block.generic.SingleDisplayBlock.SingleDisplayBlockEntity;
import com.noithat.registry.ModBlocks;
import com.noithat.registry.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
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
import java.util.HashSet;
import java.util.Set;

/**
 * Generates a complete, playable 2-story NeoForma Villa & Garden Estate map for Minecraft 1.21.1
 * using all 101 furniture blocks from the mod, captures verification screenshots, and saves the world.
 * Run via: ./gradlew runBuildHouseMap (-Dnoithat.build_house_map=true)
 */
public class NeoFormaHouseMapBuilder implements ClientModInitializer {

    private static final String WORLD_FOLDER = "NeoForma-Villa-1.21.1";

    private boolean started;
    private boolean prepared;
    private int ticks;
    private int lastCaptureTick = -1;
    private final Set<Block> usedModBlocks = new HashSet<>();
    private final Set<BlockPos> placedPositions = new HashSet<>();

    @Override
    public void onInitializeClient() {
        if (System.getProperty("noithat.build_house_map") == null) {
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
            client.options.getViewDistance().setValue(12);
            client.options.getMaxFps().setValue(60);
            client.options.getFov().setValue(68);

            Path existingSave = client.runDirectory.toPath().resolve("saves").resolve(WORLD_FOLDER);
            deleteRecursively(existingSave);

            client.createIntegratedServerLoader().createAndStart(
                    WORLD_FOLDER,
                    new LevelInfo("NeoForma Villa (1.21.1)", GameMode.CREATIVE, false, Difficulty.PEACEFUL,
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
            client.getServer().execute(() -> buildVillaWorld(client.getServer()));
        }

        ticks++;

        if (ticks == 65) {
            teleport(client, -18.5, -51.5, -24.5, -36.0f, 17.0f); // Exterior front diagonal
        } else if (ticks == 100) {
            teleport(client, -10.5, -56.5, -4.5, -35.0f, 15.0f); // Living room
        } else if (ticks == 135) {
            teleport(client, 3.8, -56.5, -5.5, -38.0f, 16.0f); // Dining & Kitchen
        } else if (ticks == 170) {
            teleport(client, 12.6, -56.4, -2.5, 145.0f, 18.0f); // Bathroom (facing NW toward vanity/tub/shower)
        } else if (ticks == 205) {
            teleport(client, -5.2, -50.8, -5.2, 42.0f, 18.0f); // 2nd Floor Master Bedroom
        } else if (ticks == 240) {
            teleport(client, 2.8, -51.0, -0.8, 162.0f, 16.0f); // 2nd Floor Study (facing North toward desks)
        } else if (ticks == 275) {
            teleport(client, 7.2, -50.8, -5.0, -35.0f, 15.0f); // 2nd Floor Armory & Treasury
        } else if (ticks == 310) {
            client.getServer().execute(() -> client.getServer().getOverworld().setTimeOfDay(12850)); // Sunset lighting
            teleport(client, -18.0, -51.0, 25.0, -142.0f, 19.0f); // Backyard Pool & Cafe sunset
        } else if (ticks >= 345) {
            // Restore player to spawn at front gate in Creative mode with Paintbrush & clear daylight before saving!
            client.getServer().execute(() -> {
                IntegratedServer srv = client.getServer();
                ServerWorld world = srv.getOverworld();
                world.setTimeOfDay(2500);
                ServerPlayerEntity player = srv.getPlayerManager().getPlayerList().get(0);
                player.changeGameMode(GameMode.CREATIVE);
                player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.PAINTBRUSH));
                player.teleport(world, 0.5, -60.0, -21.5, 0.0f, 6.0f);
                world.setSpawnPos(new BlockPos(0, -60, -21), 0.0f);
                srv.saveAll(true, true, true);
            });
            System.out.println("NEOFORMA_MAP_COMPLETE: World saved as " + WORLD_FOLDER);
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
            case 85 -> "house_1_front_exterior.png";
            case 120 -> "house_2_living_room.png";
            case 155 -> "house_3_kitchen_dining.png";
            case 190 -> "house_4_bathroom.png";
            case 225 -> "house_5_master_bedroom.png";
            case 260 -> "house_6_study_workshop.png";
            case 295 -> "house_7_armory_treasury.png";
            case 332 -> "house_8_backyard_pool_sunset.png";
            default -> null;
        };
        if (file == null) return;
        lastCaptureTick = ticks;
        Path out = client.runDirectory.toPath().resolve("house_captures").resolve(file);
        try {
            Files.createDirectories(out.getParent());
            try (NativeImage img = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
                img.writeTo(out);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed saving screenshot " + file, e);
        }
    }

    private void buildVillaWorld(IntegratedServer server) {
        ServerWorld world = server.getOverworld();
        world.setTimeOfDay(2500);
        world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(true, server);
        world.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        world.setWeather(0, 100000, false, false);

        int grassY = -61;
        int floor1 = -60;
        int floor2 = -54;
        int ceiling2 = -49;

        // ==================== 1) GROUNDS, PATHS, FENCE & LANDSCAPING ====================
        // Clear build box first
        fill(world, -22, -60, -22, 22, -36, 22, Blocks.AIR);

        // Front & back walkways
        for (int z = -22; z <= -11; z++) {
            for (int x = -1; x <= 1; x++) {
                set(world, x, grassY, z, ((x + z) & 1) == 0 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS);
            }
        }
        for (int z = 16; z <= 21; z++) {
            for (int x = -6; x <= -4; x++) {
                set(world, x, grassY, z, ((x + z) & 1) == 0 ? Blocks.STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS);
            }
        }

        // Perimeter White Picket Fence (x = -18..18, z = -18..20)
        for (int x = -18; x <= 18; x++) {
            if (x != 0) {
                placeMod(world, x, floor1, -18, ModBlocks.WHITE_PICKET_FENCE, Direction.NORTH);
            }
            if (x != -5) {
                placeMod(world, x, floor1, 20, ModBlocks.WHITE_PICKET_FENCE, Direction.SOUTH);
            }
        }
        for (int z = -17; z <= 19; z++) {
            placeMod(world, -18, floor1, z, ModBlocks.WHITE_PICKET_FENCE, Direction.WEST);
            placeMod(world, 18, floor1, z, ModBlocks.WHITE_PICKET_FENCE, Direction.EAST);
        }
        // Corner stone pillars for picket fence
        int[][] fenceCorners = {{-18, -18}, {18, -18}, {-18, 20}, {18, 20}, {-1, -18}, {1, -18}, {-6, 20}, {-4, 20}};
        for (int[] c : fenceCorners) {
            set(world, c[0], floor1, c[1], Blocks.QUARTZ_PILLAR);
            set(world, c[0], floor1 + 1, c[1], Blocks.SMOOTH_QUARTZ_SLAB);
        }

        // Front & Back Flower Arches
        placeMod(world, 0, floor1, -18, ModBlocks.FLOWER_ARCH, Direction.NORTH);
        placeMod(world, -5, floor1, 20, ModBlocks.FLOWER_ARCH, Direction.SOUTH);

        // Front yard decor: Mailbox, Signpost, Lamp Posts, Birdhouse, Trees & Flowers
        placeMod(world, 2, floor1, -16, ModBlocks.MAILBOX, Direction.NORTH);
        setMailbox(world, 2, floor1, -16);
        placeMod(world, -2, floor1, -16, ModBlocks.DIRECTION_SIGNPOST, Direction.NORTH);
        placeMod(world, -3, floor1, -17, ModBlocks.GARDEN_LAMP_POST, Direction.NORTH);
        placeMod(world, 3, floor1, -17, ModBlocks.GARDEN_LAMP_POST, Direction.NORTH);
        placeMod(world, -16, floor1, -16, ModBlocks.GARDEN_LAMP_POST, Direction.NORTH);
        placeMod(world, 16, floor1, -16, ModBlocks.GARDEN_LAMP_POST, Direction.NORTH);
        placeMod(world, -16, floor1, 18, ModBlocks.GARDEN_LAMP_POST, Direction.SOUTH);
        placeMod(world, 16, floor1, 18, ModBlocks.GARDEN_LAMP_POST, Direction.SOUTH);

        // Trees and flower beds
        buildTree(world, -15, floor1, -13, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
        buildTree(world, 15, floor1, -13, Blocks.BIRCH_LOG, Blocks.AZALEA_LEAVES);
        buildTree(world, -16, floor1, 2, Blocks.OAK_LOG, Blocks.FLOWERING_AZALEA_LEAVES);
        buildTree(world, 16, floor1, 3, Blocks.BIRCH_LOG, Blocks.OAK_LEAVES);
        buildFlowerStrip(world, -12, floor1, -15, -4, floor1, -14);
        buildFlowerStrip(world, 4, floor1, -15, 12, floor1, -14);

        // ==================== 2) HOUSE FOUNDATION, FLOOR 1 & SHELL ====================
        // Plinth & floor slabs (x = -14..14, z = -8..8)
        fill(world, -14, floor1, -8, 14, floor1, 8, Blocks.STONE_BRICKS);
        fillFloor(world, -13, -7, -2, 7, floor1, Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS);   // Living & Foyer
        fillFloor(world, -1, -7, 1, 7, floor1, Blocks.BIRCH_PLANKS, Blocks.OAK_PLANKS);      // Foyer Hall
        fillFloor(world, 2, -7, 13, 7, floor1, Blocks.QUARTZ_BLOCK, Blocks.SMOOTH_QUARTZ);   // Dining & Kitchen
        fillFloor(world, 9, -7, 13, -2, floor1, Blocks.WHITE_CONCRETE, Blocks.CALCITE);      // Bathroom

        // Front Porch (x = -4..4, z = -11..-9)
        fill(world, -4, floor1, -11, 4, floor1, -9, Blocks.SMOOTH_QUARTZ);
        for (int x = -1; x <= 1; x++) {
            set(world, x, floor1, -12, Blocks.SMOOTH_QUARTZ_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH));
        }
        // Porch pillars & roof
        for (int y = floor1 + 1; y <= floor1 + 4; y++) {
            set(world, -4, y, -11, Blocks.STRIPPED_OAK_LOG);
            set(world, 4, y, -11, Blocks.STRIPPED_OAK_LOG);
        }
        fill(world, -4, floor1 + 5, -11, 4, floor1 + 5, -9, Blocks.DARK_OAK_SLAB);
        fill(world, -4, floor1 + 5, -9, 4, floor1 + 5, -9, Blocks.DARK_OAK_PLANKS);

        // Ground Floor Outer Walls (y = -59..-55)
        buildOuterWallZ(world, -14, 14, -8, floor1 + 1, floor1 + 5);
        buildOuterWallZ(world, -14, 14, 8, floor1 + 1, floor1 + 5);
        buildOuterWallX(world, -8, 8, -14, floor1 + 1, floor1 + 5);
        buildOuterWallX(world, -8, 8, 14, floor1 + 1, floor1 + 5);

        // Ground floor windows (North z=-8, South z=8, West x=-14, East x=14)
        carveWindowZ(world, -11, -9, -8, floor1 + 2, floor1 + 3);
        carveWindowZ(world, -6, -4, -8, floor1 + 2, floor1 + 3);
        carveWindowZ(world, 4, 6, -8, floor1 + 2, floor1 + 3);

        carveWindowZ(world, -11, -9, 8, floor1 + 2, floor1 + 3);
        carveWindowZ(world, -6, -4, 8, floor1 + 2, floor1 + 3);
        carveWindowZ(world, 4, 6, 8, floor1 + 2, floor1 + 3);

        carveWindowX(world, -5, -4, -14, floor1 + 2, floor1 + 3);
        carveWindowX(world, 4, 5, -14, floor1 + 2, floor1 + 3);
        carveWindowX(world, -5, -4, 14, floor1 + 2, floor1 + 2); // bathroom east window
        carveWindowX(world, 2, 4, 14, floor1 + 2, floor1 + 3);

        // Front Double Oak Door at (-1..0, floor1+1, -8) & Back Door at (-1..0, floor1+1, 8)
        placeDoubleDoor(world, -1, floor1 + 1, -8, Direction.SOUTH, Blocks.OAK_DOOR);
        placeDoubleDoor(world, -1, floor1 + 1, 8, Direction.NORTH, Blocks.OAK_DOOR);

        // Partition Wall between Living & Foyer at x = -2 (archway at z = -4..0)
        fill(world, -2, floor1 + 1, -7, -2, floor1 + 5, 7, Blocks.WHITE_CONCRETE);
        fill(world, -2, floor1 + 1, -4, -2, floor1 + 4, 1, Blocks.AIR);
        set(world, -2, floor1 + 4, -4, Blocks.OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH));
        set(world, -2, floor1 + 4, 1, Blocks.OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.NORTH));

        // Bathroom Partition Walls (x = 8, z = -7..-1 and z = -1, x = 8..13)
        fill(world, 8, floor1 + 1, -7, 8, floor1 + 5, -1, Blocks.WHITE_CONCRETE);
        fill(world, 9, floor1 + 1, -1, 13, floor1 + 5, -1, Blocks.WHITE_CONCRETE);
        placeSingleDoor(world, 8, floor1 + 1, -4, Direction.EAST, Blocks.BIRCH_DOOR);

        // Ceiling / Floor 2 slab (y = -54)
        fill(world, -14, floor2, -8, 14, floor2, 8, Blocks.STONE_BRICKS);
        fillFloor(world, -13, -7, -2, 7, floor2, Blocks.BIRCH_PLANKS, Blocks.OAK_PLANKS);      // Master Bedroom
        fillFloor(world, -1, -7, 6, 7, floor2, Blocks.OAK_PLANKS, Blocks.STRIPPED_BIRCH_LOG); // Study & Hall
        fillFloor(world, 7, -7, 13, 7, floor2, Blocks.DEEPSLATE_TILES, Blocks.POLISHED_DEEPSLATE); // Armory

        // Staircase (x = 1..2, z = 1..6) leading from Floor 1 up to Floor 2
        fill(world, 1, floor2, 1, 2, floor2, 5, Blocks.AIR); // stairwell opening
        for (int i = 0; i < 5; i++) {
            int sy = floor1 + 1 + i;
            int sz = 1 + i;
            set(world, 1, sy, sz, Blocks.OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH));
            set(world, 2, sy, sz, Blocks.OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH));
            if (i > 0) {
                fill(world, 1, floor1 + 1, sz, 2, sy - 1, sz, Blocks.OAK_PLANKS);
            }
        }
        // Floor 2 stairwell railings
        for (int z = 1; z <= 5; z++) {
            set(world, 0, floor2 + 1, z, Blocks.OAK_FENCE);
        }
        set(world, 0, floor2 + 1, 0, Blocks.OAK_FENCE);
        set(world, 1, floor2 + 1, 0, Blocks.OAK_FENCE);
        set(world, 2, floor2 + 1, 0, Blocks.OAK_FENCE);
        set(world, 3, floor2 + 1, 0, Blocks.OAK_FENCE);
        for (int z = 1; z <= 5; z++) {
            set(world, 3, floor2 + 1, z, Blocks.OAK_FENCE);
        }

        // ==================== 3) FLOOR 2 WALLS, CEILING & ROOF ====================
        buildOuterWallZ(world, -14, 14, -8, floor2 + 1, floor2 + 4);
        buildOuterWallZ(world, -14, 14, 8, floor2 + 1, floor2 + 4);
        buildOuterWallX(world, -8, 8, -14, floor2 + 1, floor2 + 4);
        buildOuterWallX(world, -8, 8, 14, floor2 + 1, floor2 + 4);

        // Floor 2 Windows
        carveWindowZ(world, -11, -9, -8, floor2 + 2, floor2 + 3);
        carveWindowZ(world, -6, -4, -8, floor2 + 2, floor2 + 3);
        carveWindowZ(world, 0, 1, -8, floor2 + 2, floor2 + 3);
        carveWindowZ(world, 9, 11, -8, floor2 + 2, floor2 + 3);
        carveWindowZ(world, -11, -9, 8, floor2 + 2, floor2 + 3);
        carveWindowZ(world, -6, -4, 8, floor2 + 2, floor2 + 3);
        carveWindowZ(world, 9, 11, 8, floor2 + 2, floor2 + 3);
        carveWindowX(world, -5, -4, -14, floor2 + 2, floor2 + 3);
        carveWindowX(world, 4, 5, -14, floor2 + 2, floor2 + 3);
        carveWindowX(world, 4, 5, 14, floor2 + 2, floor2 + 3); // Keep Armory weapon wall solid at z=-6..-1

        // Floor 2 Partitions: Master Bedroom wall at x = -2 (door at z = -2), Armory wall at x = 6 (door at z = 4)
        fill(world, -2, floor2 + 1, -7, -2, floor2 + 4, 7, Blocks.WHITE_CONCRETE);
        placeSingleDoor(world, -2, floor2 + 1, -2, Direction.WEST, Blocks.OAK_DOOR);
        fill(world, 6, floor2 + 1, -7, 6, floor2 + 4, 7, Blocks.STONE_BRICKS);
        placeSingleDoor(world, 6, floor2 + 1, 4, Direction.EAST, Blocks.DARK_OAK_DOOR);

        // Floor 2 Ceiling (y = -49)
        fill(world, -14, ceiling2, -8, 14, ceiling2, 8, Blocks.SPRUCE_PLANKS);

        // Gabled Roof (ridge running East-West along z = 0, rising from z = -9 and z = +9)
        for (int step = 0; step <= 9; step++) {
            int ry = ceiling2 + step;
            int zNorth = -9 + step;
            int zSouth = 9 - step;
            Block stairBlock = (step == 0) ? Blocks.DARK_OAK_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS;
            for (int x = -15; x <= 15; x++) {
                boolean isTrim = (x == -15 || x == 15);
                Block sb = isTrim ? Blocks.DARK_OAK_STAIRS : stairBlock;
                set(world, x, ry, zNorth, sb.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH));
                if (zSouth != zNorth) {
                    set(world, x, ry, zSouth, sb.getDefaultState().with(StairsBlock.FACING, Direction.NORTH));
                }
            }
            if (zNorth + 1 <= zSouth - 1 && step > 0) {
                fill(world, -14, ry, zNorth + 1, -14, ry, zSouth - 1, Blocks.WHITE_CONCRETE);
                fill(world, 14, ry, zNorth + 1, 14, ry, zSouth - 1, Blocks.WHITE_CONCRETE);
            }
        }
        // Roof ridge beam
        fill(world, -15, ceiling2 + 9, 0, 15, ceiling2 + 9, 0, Blocks.DARK_OAK_SLAB);

        // Brick Chimney on West Wall rising from Fireplace (-14, z=0) above roof
        fill(world, -14, floor1 + 1, 0, -14, ceiling2 + 11, 1, Blocks.BRICKS);
        set(world, -14, ceiling2 + 12, 0, Blocks.CAMPFIRE);
        set(world, -14, ceiling2 + 12, 1, Blocks.BRICK_SLAB);

        // ==================== 4) PORCH & FLOOR 1 FURNITURE ====================
        int f1y = floor1 + 1; // -59

        // Front Porch
        placeMod(world, -3, f1y, -10, ModBlocks.PARK_BENCH, Direction.NORTH);
        placeMod(world, -2, f1y, -10, ModBlocks.PARK_BENCH, Direction.NORTH);
        placeMod(world, 3, f1y, -10, ModBlocks.BONSAI_TREE, Direction.NORTH);
        placeMod(world, -3, floor1 + 4, -10, ModBlocks.HANGING_LANTERN, Direction.NORTH);
        placeMod(world, 3, floor1 + 4, -10, ModBlocks.HANGING_LANTERN, Direction.NORTH);

        // --- ROOM 1: GRAND LIVING & MUSIC ROOM (x = -13..-3, z = -7..7) ---
        placeMod(world, -13, f1y, 0, ModBlocks.FIREPLACE, Direction.EAST);
        placeMod(world, -13, f1y + 2, 0, ModBlocks.WALL_PICTURE_FRAME, Direction.EAST);
        placeMod(world, -13, f1y, -2, ModBlocks.BOOKSHELF, Direction.EAST);
        placeMod(world, -13, f1y, 2, ModBlocks.BOOKSHELF, Direction.EAST);
        placeMod(world, -13, f1y, 6, ModBlocks.GRANDFATHER_CLOCK, Direction.EAST);
        placeMod(world, -13, f1y + 2, -6, ModBlocks.BRASS_WALL_SCONCE, Direction.EAST);
        placeMod(world, -13, f1y + 2, 6, ModBlocks.BRASS_WALL_SCONCE, Direction.EAST);

        // Curtains & Shutters & Blinds on Living Room Windows
        placeMod(world, -13, f1y + 1, -5, ModBlocks.CURTAIN, Direction.EAST, DyeColor.RED, true);
        placeMod(world, -13, f1y + 1, -4, ModBlocks.CURTAIN, Direction.EAST, DyeColor.RED, true);
        placeMod(world, -13, f1y + 1, 4, ModBlocks.LOUVERED_SHUTTER, Direction.EAST);
        placeMod(world, -13, f1y + 1, 5, ModBlocks.LOUVERED_SHUTTER, Direction.EAST);
        placeMod(world, -11, f1y + 2, -7, ModBlocks.ROLLER_BLIND, Direction.SOUTH, DyeColor.YELLOW, false);
        placeMod(world, -10, f1y + 2, -7, ModBlocks.ROLLER_BLIND, Direction.SOUTH, DyeColor.YELLOW, false);
        placeMod(world, -9, f1y + 2, -7, ModBlocks.ROLLER_BLIND, Direction.SOUTH, DyeColor.YELLOW, false);

        // Entryway & Music Corner
        placeMod(world, -4, f1y, -7, ModBlocks.SHOE_RACK, Direction.SOUTH);
        placeMod(world, -3, f1y, -7, ModBlocks.COAT_RACK, Direction.SOUTH);
        placeMod(world, -11, f1y, -6, ModBlocks.GRAND_PIANO, Direction.SOUTH);
        placeMod(world, -12, f1y, -6, ModBlocks.GUITAR_STAND, Direction.SOUTH);
        placeMod(world, -13, f1y, -7, ModBlocks.CORNER_SHELF, Direction.SOUTH);
        placeMod(world, -6, f1y, -7, ModBlocks.MODERN_HEATER, Direction.SOUTH);

        // Rug + Sofa Lounge + TV Wall
        for (int x = -10; x <= -6; x++) {
            for (int z = -2; z <= 2; z++) {
                placeMod(world, x, f1y, z, ModBlocks.PATTERNED_RUG, Direction.EAST, DyeColor.RED, false);
            }
        }
        placeMod(world, -10, f1y, -1, ModBlocks.SOFA, Direction.EAST, DyeColor.CYAN, false);
        placeMod(world, -10, f1y, 0, ModBlocks.SOFA, Direction.EAST, DyeColor.CYAN, false);
        placeMod(world, -10, f1y, 1, ModBlocks.SOFA, Direction.EAST, DyeColor.CYAN, false);
        placeMod(world, -7, f1y, -3, ModBlocks.ARMCHAIR, Direction.SOUTH, DyeColor.ORANGE, false);
        placeMod(world, -6, f1y, 3, ModBlocks.BEAN_BAG, Direction.NORTH, DyeColor.LIGHT_BLUE, false);
        placeMod(world, -9, f1y, 3, ModBlocks.OTTOMAN, Direction.NORTH, DyeColor.LIME, false);
        placeMod(world, -8, f1y, 0, ModBlocks.COFFEE_TABLE, Direction.EAST);
        placeMod(world, -8, f1y, 1, ModBlocks.COFFEE_TABLE, Direction.EAST);
        placeMod(world, -8, f1y, -1, ModBlocks.ROUND_COFFEE_TABLE, Direction.EAST);
        placeMod(world, -10, f1y, -2, ModBlocks.SIDE_TABLE, Direction.EAST);
        placeMod(world, -10, f1y + 1, -2, ModBlocks.BEDSIDE_LAMP, Direction.EAST, DyeColor.YELLOW, false);

        placeMod(world, -3, f1y, 0, ModBlocks.TV_STAND, Direction.WEST);
        placeMod(world, -3, f1y + 1, 0, ModBlocks.FLAT_SCREEN_TV, Direction.WEST);
        placeMod(world, -3, f1y, -1, ModBlocks.FLOOR_SPEAKER, Direction.WEST);
        placeMod(world, -3, f1y, 1, ModBlocks.FLOOR_SPEAKER, Direction.WEST);
        placeMod(world, -5, f1y, 6, ModBlocks.MINI_AQUARIUM, Direction.NORTH);
        placeMod(world, -10, f1y + 1, 7, ModBlocks.CURTAIN, Direction.NORTH, DyeColor.BLUE, true);
        placeMod(world, -9, f1y + 1, 7, ModBlocks.CURTAIN, Direction.NORTH, DyeColor.BLUE, true);
        placeMod(world, -8, floor1 + 5, 0, ModBlocks.CEILING_FAN, Direction.NORTH, null, false, true);

        // Foyer Chandelier
        placeMod(world, 0, floor1 + 5, -4, ModBlocks.CRYSTAL_CHANDELIER, Direction.NORTH);

        // --- ROOM 2: DINING & KITCHEN (x = 3..13, z = -7..7) ---
        // Dining Zone (x = 3..7, z = -6..-1)
        placeMod(world, 4, f1y, -4, ModBlocks.DINING_TABLE, Direction.NORTH);
        placeMod(world, 5, f1y, -4, ModBlocks.DINING_TABLE, Direction.NORTH);
        placeMod(world, 6, f1y, -4, ModBlocks.DINING_TABLE, Direction.NORTH);
        placeMod(world, 4, f1y + 1, -4, ModBlocks.FOOD_PLATE, Direction.NORTH);
        setFood(world, 4, f1y + 1, -4, Items.COOKED_BEEF);
        placeMod(world, 5, f1y + 1, -4, ModBlocks.TEA_SET, Direction.NORTH);
        placeMod(world, 6, f1y + 1, -4, ModBlocks.FOOD_PLATE, Direction.NORTH);
        setFood(world, 6, f1y + 1, -4, Items.CAKE);
        placeMod(world, 4, f1y, -5, ModBlocks.DINING_CHAIR, Direction.SOUTH, DyeColor.WHITE, false);
        placeMod(world, 6, f1y, -5, ModBlocks.DINING_CHAIR, Direction.SOUTH, DyeColor.WHITE, false);
        placeMod(world, 4, f1y, -3, ModBlocks.DINING_CHAIR, Direction.NORTH, DyeColor.WHITE, false);
        placeMod(world, 6, f1y, -3, ModBlocks.DINING_CHAIR, Direction.NORTH, DyeColor.WHITE, false);
        placeMod(world, 5, floor1 + 5, -4, ModBlocks.CRYSTAL_CHANDELIER, Direction.NORTH);
        placeMod(world, 4, f1y + 1, -7, ModBlocks.CURTAIN, Direction.SOUTH, DyeColor.WHITE, true);
        placeMod(world, 6, f1y + 1, -7, ModBlocks.CURTAIN, Direction.SOUTH, DyeColor.WHITE, true);

        // Bar Counter & Stools dividing Dining and Kitchen
        placeMod(world, 7, f1y, 2, ModBlocks.BAR_COUNTER, Direction.WEST);
        placeMod(world, 7, f1y, 3, ModBlocks.BAR_COUNTER, Direction.WEST);
        placeMod(world, 7, f1y, 4, ModBlocks.BAR_COUNTER, Direction.WEST);
        placeMod(world, 6, f1y, 2, ModBlocks.BAR_STOOL, Direction.EAST, DyeColor.RED, false);
        placeMod(world, 6, f1y, 3, ModBlocks.BAR_STOOL, Direction.EAST, DyeColor.RED, false);
        placeMod(world, 6, f1y, 4, ModBlocks.BAR_STOOL, Direction.EAST, DyeColor.RED, false);

        // Kitchen Counter Line along South-East (z = 7) & East (x = 13)
        placeMod(world, 13, f1y, 7, ModBlocks.DOUBLE_FRIDGE, Direction.NORTH);
        stockStorage(world, 13, f1y, 7, Items.APPLE, Items.COOKED_BEEF, Items.BREAD, Items.CAKE, Items.GOLDEN_CARROT, Items.MILK_BUCKET);
        placeMod(world, 12, f1y, 7, ModBlocks.KITCHEN_CABINET, Direction.NORTH);
        stockStorage(world, 12, f1y, 7, Items.WHEAT, Items.SUGAR, Items.EGG, Items.COCOA_BEANS);
        placeMod(world, 12, f1y + 1, 7, ModBlocks.COFFEE_MAKER, Direction.NORTH);
        placeMod(world, 12, f1y + 2, 7, ModBlocks.UPPER_KITCHEN_CABINET, Direction.NORTH);
        placeMod(world, 11, f1y, 7, ModBlocks.KITCHEN_SINK, Direction.NORTH);
        placeMod(world, 10, f1y, 7, ModBlocks.GAS_STOVE, Direction.NORTH, null, false, true);
        placeMod(world, 10, f1y + 2, 7, ModBlocks.RANGE_HOOD, Direction.NORTH, null, false, true);
        set(world, 10, f1y + 3, 7, Blocks.IRON_BLOCK);
        set(world, 10, f1y + 4, 7, Blocks.IRON_BLOCK);
        placeMod(world, 9, f1y, 7, ModBlocks.BAKING_OVEN, Direction.NORTH, null, false, true);
        placeMod(world, 8, f1y, 7, ModBlocks.KITCHEN_CABINET, Direction.NORTH);
        placeMod(world, 8, f1y + 1, 7, ModBlocks.MICROWAVE, Direction.NORTH, null, false, true);

        placeMod(world, 13, f1y, 5, ModBlocks.KITCHEN_CABINET, Direction.WEST);
        placeMod(world, 13, f1y + 1, 5, ModBlocks.TOASTER, Direction.WEST);
        placeMod(world, 13, f1y, 4, ModBlocks.KITCHEN_CABINET, Direction.WEST);
        placeMod(world, 13, f1y + 1, 4, ModBlocks.KNIFE_BLOCK, Direction.WEST);
        placeMod(world, 13, f1y, 1, ModBlocks.KITCHEN_TRASH_BIN, Direction.WEST);

        // Kitchen Island & Ceiling Pot Rack
        placeMod(world, 10, f1y, 3, ModBlocks.KITCHEN_ISLAND, Direction.NORTH);
        placeMod(world, 10, f1y + 1, 3, ModBlocks.CUTTING_BOARD, Direction.NORTH);
        placeMod(world, 10, f1y, 4, ModBlocks.KITCHEN_ISLAND, Direction.NORTH);
        placeMod(world, 10, f1y + 1, 4, ModBlocks.TABLE_VASE, Direction.NORTH);
        placeMod(world, 10, floor1 + 5, 4, ModBlocks.POT_RACK, Direction.NORTH);

        // --- ROOM 3: GROUND FLOOR BATHROOM (x = 9..13, z = -7..-2) ---
        placeMod(world, 13, f1y, -7, ModBlocks.BATHTUB, Direction.WEST);
        placeMod(world, 13, f1y, -6, ModBlocks.SHOWER_UNIT, Direction.WEST);
        // Set shower running
        setWaterFilled(world, 13, f1y, -6, true);
        placeMod(world, 12, f1y + 1, -7, ModBlocks.TOWEL_RACK, Direction.SOUTH, DyeColor.LIGHT_BLUE, false);
        placeMod(world, 10, f1y, -7, ModBlocks.BATHROOM_VANITY, Direction.SOUTH);
        placeMod(world, 10, f1y + 2, -7, ModBlocks.MIRROR_LAMP, Direction.SOUTH);
        placeMod(world, 11, f1y + 1, -7, ModBlocks.MEDICINE_CABINET, Direction.SOUTH);
        placeMod(world, 13, f1y, -2, ModBlocks.TOILET, Direction.WEST);
        placeMod(world, 12, f1y + 1, -2, ModBlocks.TOILET_PAPER_HOLDER, Direction.NORTH);
        placeMod(world, 10, f1y, -2, ModBlocks.WASHING_MACHINE, Direction.NORTH, null, false, true);
        placeMod(world, 11, f1y, -5, ModBlocks.BATH_MAT, Direction.SOUTH, DyeColor.CYAN, false);
        placeMod(world, 11, floor1 + 5, -4, ModBlocks.HANGING_LANTERN, Direction.SOUTH);
        placeMod(world, 11, floor1 + 5, 2, ModBlocks.HANGING_LANTERN, Direction.NORTH);

        // ==================== 5) FLOOR 2 FURNITURE ====================
        int f2y = floor2 + 1; // -53

        // --- MASTER BEDROOM (x = -13..-3, z = -7..7) ---
        placeBed(world, -13, f2y, 0, Direction.WEST, Blocks.LIGHT_BLUE_BED);
        placeBed(world, -13, f2y, 1, Direction.WEST, Blocks.LIGHT_BLUE_BED);
        placeMod(world, -11, f2y, 0, ModBlocks.BED_CHEST, Direction.EAST);
        placeMod(world, -11, f2y, 1, ModBlocks.BED_CHEST, Direction.EAST);
        stockStorage(world, -11, f2y, 0, Items.WHITE_WOOL, Items.BOOK, Items.LANTERN);
        placeMod(world, -13, f2y, -1, ModBlocks.NIGHTSTAND, Direction.EAST);
        placeMod(world, -13, f2y + 1, -1, ModBlocks.BEDSIDE_LAMP, Direction.EAST, DyeColor.PINK, false);
        placeMod(world, -13, f2y, 2, ModBlocks.NIGHTSTAND, Direction.EAST);
        placeMod(world, -13, f2y + 1, 2, ModBlocks.ALARM_CLOCK, Direction.EAST);
        placeMod(world, -13, f2y + 2, 0, ModBlocks.WALL_PICTURE_FRAME, Direction.EAST);

        for (int x = -10; x <= -8; x++) {
            for (int z = -1; z <= 2; z++) {
                placeMod(world, x, f2y, z, ModBlocks.PATTERNED_RUG, Direction.EAST, DyeColor.LIGHT_BLUE, false);
            }
        }
        placeMod(world, -9, f2y, 0, ModBlocks.THROW_PILLOW, Direction.EAST, DyeColor.PINK, false);
        placeMod(world, -9, f2y, 1, ModBlocks.THROW_PILLOW, Direction.EAST, DyeColor.LIGHT_BLUE, false);

        placeMod(world, -11, f2y, 7, ModBlocks.WARDROBE, Direction.NORTH);
        placeMod(world, -10, f2y, 7, ModBlocks.WARDROBE, Direction.NORTH);
        stockStorage(world, -11, f2y, 7, Items.LEATHER_CHESTPLATE, Items.LEATHER_BOOTS, Items.NAME_TAG);
        placeMod(world, -8, f2y, 7, ModBlocks.VANITY_TABLE, Direction.NORTH);
        placeMod(world, -6, f2y, 7, ModBlocks.NIGHTSTAND, Direction.NORTH);
        placeMod(world, -6, f2y + 1, 7, ModBlocks.JEWELRY_BOX, Direction.NORTH);
        placeMod(world, -4, f2y, 7, ModBlocks.FLOOR_LAMP, Direction.NORTH, DyeColor.YELLOW, false);
        placeMod(world, -5, f2y, 5, ModBlocks.ARMCHAIR, Direction.NORTH, DyeColor.PINK, false);
        placeMod(world, -4, f2y, -6, ModBlocks.INDOOR_POTTED_PLANT, Direction.SOUTH);
        placeMod(world, -8, floor2 + 4, 0, ModBlocks.CEILING_FAN, Direction.NORTH, null, false, true);

        placeMod(world, -11, f2y + 1, -7, ModBlocks.CURTAIN, Direction.SOUTH, DyeColor.PINK, true);
        placeMod(world, -9, f2y + 1, -7, ModBlocks.CURTAIN, Direction.SOUTH, DyeColor.PINK, true);
        placeMod(world, -6, f2y + 2, -7, ModBlocks.ROLLER_BLIND, Direction.SOUTH, DyeColor.WHITE, false);
        placeMod(world, -5, f2y + 2, -7, ModBlocks.ROLLER_BLIND, Direction.SOUTH, DyeColor.WHITE, false);

        // --- STUDY & WORKSHOP (x = -1..5, z = -7..-1) ---
        placeMod(world, -1, f2y, -7, ModBlocks.FURNITURE_WORKBENCH, Direction.SOUTH);
        placeMod(world, 1, f2y, -7, ModBlocks.STUDY_DESK, Direction.SOUTH);
        placeMod(world, 1, f2y + 1, -7, ModBlocks.LAPTOP_SETUP, Direction.SOUTH);
        placeMod(world, 2, f2y, -7, ModBlocks.STUDY_DESK, Direction.SOUTH);
        placeMod(world, 2, f2y + 1, -7, ModBlocks.DESK_LAMP, Direction.SOUTH);
        placeMod(world, 1, f2y, -5, ModBlocks.OFFICE_CHAIR, Direction.NORTH, DyeColor.BLUE, false);
        placeMod(world, 3, f2y + 1, -7, ModBlocks.WALL_BOOKSHELF, Direction.SOUTH);
        placeMod(world, 4, f2y, -7, ModBlocks.BOOKSHELF, Direction.SOUTH);
        placeMod(world, 5, f2y, -7, ModBlocks.CORNER_SHELF, Direction.SOUTH);
        placeMod(world, 5, f2y, -5, ModBlocks.INDOOR_POTTED_PLANT, Direction.WEST);
        placeMod(world, 5, f2y, -1, ModBlocks.FLOOR_LAMP, Direction.WEST, DyeColor.WHITE, false);
        placeMod(world, 1, floor2 + 4, 3, ModBlocks.HANGING_LANTERN, Direction.NORTH);

        // --- ARMORY & TREASURY VAULT (x = 7..13, z = -7..7) ---
        placeMod(world, 13, f2y + 1, -4, ModBlocks.WEAPON_RACK, Direction.WEST);
        setWeaponRack(world, 13, f2y + 1, -4, Items.DIAMOND_SWORD, Items.NETHERITE_AXE, ModProperties.RackOrientation.HORIZONTAL);
        placeMod(world, 13, f2y + 1, -2, ModBlocks.WEAPON_RACK, Direction.WEST);
        setWeaponRack(world, 13, f2y + 1, -2, Items.TRIDENT, Items.BOW, ModProperties.RackOrientation.VERTICAL);
        placeMod(world, 13, f2y + 1, 0, ModBlocks.SHIELD_RACK, Direction.WEST);
        setSingleDisplay(world, 13, f2y + 1, 0, Items.SHIELD);
        placeMod(world, 13, f2y + 1, 2, ModBlocks.SHIELD_RACK, Direction.WEST);
        setSingleDisplay(world, 13, f2y + 1, 2, Items.SHIELD);

        placeMod(world, 12, f2y, -6, ModBlocks.HELMET_STAND, Direction.WEST);
        setSingleDisplay(world, 12, f2y, -6, Items.NETHERITE_HELMET);
        placeMod(world, 12, f2y, 6, ModBlocks.HELMET_STAND, Direction.WEST);
        setSingleDisplay(world, 12, f2y, 6, Items.DIAMOND_HELMET);

        placeMod(world, 9, f2y, -2, ModBlocks.DISPLAY_PEDESTAL, Direction.WEST);
        setPedestal(world, 9, f2y, -2, Items.NETHER_STAR);
        placeMod(world, 9, f2y, 2, ModBlocks.DISPLAY_PEDESTAL, Direction.WEST);
        setPedestal(world, 9, f2y, 2, Items.HEART_OF_THE_SEA);
        placeMod(world, 11, f2y, -2, ModBlocks.LOCKED_SHOWCASE, Direction.WEST);
        setShowcase(world, 11, f2y, -2, Items.ENCHANTED_GOLDEN_APPLE);
        placeMod(world, 11, f2y, 2, ModBlocks.LOCKED_SHOWCASE, Direction.WEST);
        setShowcase(world, 11, f2y, 2, Items.DRAGON_EGG);

        placeMod(world, 10, f2y, 7, ModBlocks.TREASURE_CHEST, Direction.NORTH);
        stockStorage(world, 10, f2y, 7, Items.DIAMOND_BLOCK, Items.EMERALD_BLOCK, Items.GOLD_INGOT, Items.TOTEM_OF_UNDYING);
        placeMod(world, 11, f2y, 7, ModBlocks.TREASURE_CHEST, Direction.NORTH);
        stockStorage(world, 11, f2y, 7, Items.NETHERITE_INGOT, Items.ENCHANTED_GOLDEN_APPLE, Items.AMETHYST_SHARD);

        placeMod(world, 13, f2y, -7, ModBlocks.DECORATIVE_STATUE, Direction.WEST);
        placeMod(world, 13, f2y, 7, ModBlocks.DECORATIVE_STATUE, Direction.WEST);
        placeMod(world, 8, f2y, -6, ModBlocks.CANDLE_CANDELABRA, Direction.SOUTH);
        placeMod(world, 13, f2y + 2, -6, ModBlocks.BRASS_WALL_SCONCE, Direction.WEST);
        placeMod(world, 13, f2y + 2, 6, ModBlocks.BRASS_WALL_SCONCE, Direction.WEST);
        placeMod(world, 10, floor2 + 4, 0, ModBlocks.CRYSTAL_CHANDELIER, Direction.NORTH);

        // ==================== 6) BACKYARD CAFE, POOL & GARDEN ====================
        // Cafe Stone Terrace (x = -14..2, z = 9..15, surface at floor1)
        fillFloor(world, -14, 9, 2, 15, floor1, Blocks.STONE_BRICKS, Blocks.SMOOTH_SANDSTONE);
        for (int x = -6; x <= -4; x++) {
            set(world, x, floor1, 15, Blocks.STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.NORTH));
        }

        // Cafe Sign on South Exterior Wall (solid wall column at x = -3)
        placeMod(world, -3, f1y + 2, 9, ModBlocks.CAFE_SIGN, Direction.SOUTH);

        // Outdoor Cafe Umbrella Tables & Chairs
        placeMod(world, -8, f1y, 12, ModBlocks.PATIO_UMBRELLA_TABLE, Direction.SOUTH, DyeColor.RED, false);
        placeMod(world, -9, f1y, 12, ModBlocks.DINING_CHAIR, Direction.EAST, DyeColor.RED, false);
        placeMod(world, -7, f1y, 12, ModBlocks.DINING_CHAIR, Direction.WEST, DyeColor.RED, false);

        placeMod(world, -3, f1y, 12, ModBlocks.PATIO_UMBRELLA_TABLE, Direction.SOUTH, DyeColor.CYAN, false);
        placeMod(world, -4, f1y, 12, ModBlocks.DINING_CHAIR, Direction.EAST, DyeColor.CYAN, false);
        placeMod(world, -2, f1y, 12, ModBlocks.DINING_CHAIR, Direction.WEST, DyeColor.CYAN, false);

        placeMod(world, -12, f1y, 11, ModBlocks.BBQ_GRILL, Direction.SOUTH);
        placeMod(world, -11, f1y, 14, ModBlocks.OUTDOOR_CHESS_TABLE, Direction.SOUTH);
        placeMod(world, -12, f1y, 14, ModBlocks.OTTOMAN, Direction.EAST, DyeColor.BROWN, false);
        placeMod(world, -10, f1y, 14, ModBlocks.OTTOMAN, Direction.WEST, DyeColor.WHITE, false);
        placeMod(world, 1, f1y, 10, ModBlocks.PARK_BENCH, Direction.SOUTH);
        placeMod(world, 2, f1y, 10, ModBlocks.PARK_BENCH, Direction.SOUTH);
        placeMod(world, -1, f1y, 10, ModBlocks.BONSAI_TREE, Direction.SOUTH);

        // Garden Swing, Fountain, Birdhouse, Wheelbarrow on Lawn
        placeMod(world, -12, floor1, 18, ModBlocks.GARDEN_SWING, Direction.NORTH, DyeColor.GREEN, false);
        placeMod(world, 1, floor1, 17, ModBlocks.GARDEN_FOUNTAIN, Direction.NORTH);
        placeMod(world, -16, floor1, 11, ModBlocks.BIRDHOUSE, Direction.EAST);
        placeMod(world, -16, floor1, 15, ModBlocks.GARDEN_WHEELBARROW, Direction.EAST);

        // Swimming Pool & Deck (x = 4..15, z = 9..17)
        fill(world, 4, floor1, 9, 15, floor1, 17, Blocks.SMOOTH_QUARTZ);
        fill(world, 6, -63, 11, 13, -63, 15, Blocks.SMOOTH_QUARTZ);
        set(world, 7, -63, 13, Blocks.SEA_LANTERN);
        set(world, 12, -63, 13, Blocks.SEA_LANTERN);
        fill(world, 6, -62, 11, 13, floor1, 15, Blocks.WATER);

        // Poolside Loungers & Umbrella
        placeMod(world, 7, f1y, 10, ModBlocks.POOL_LOUNGER, Direction.SOUTH, DyeColor.LIGHT_BLUE, false);
        placeMod(world, 9, f1y, 10, ModBlocks.POOL_LOUNGER, Direction.SOUTH, DyeColor.LIGHT_BLUE, false);
        placeMod(world, 11, f1y, 10, ModBlocks.POOL_LOUNGER, Direction.SOUTH, DyeColor.WHITE, false);
        placeMod(world, 14, f1y, 10, ModBlocks.PATIO_UMBRELLA_TABLE, Direction.SOUTH, DyeColor.YELLOW, false);

        // ==================== 7) REFRESH ALL AUTO-CONNECTING SHAPES ====================
        refreshAllConnections(world);

        // Verify 101/101 blocks placed!
        int total = ModBlocks.getAllBlocks().size();
        System.out.println("NEOFORMA_FURNITURE_COVERAGE: " + usedModBlocks.size() + " / " + total + " unique blocks placed.");
        for (Block b : ModBlocks.getAllBlocks()) {
            if (!usedModBlocks.contains(b)) {
                System.err.println("MISSING_MOD_BLOCK: " + Registries.BLOCK.getId(b));
            }
        }

        // Initial camera setup
        ServerPlayerEntity player = server.getPlayerManager().getPlayerList().get(0);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.PAINTBRUSH));
        player.changeGameMode(GameMode.SPECTATOR);
        player.teleport(world, -18.5, -51.5, -24.5, -36.0f, 17.0f);
    }

    private void refreshAllConnections(ServerWorld world) {
        Direction[] horiz = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        for (BlockPos pos : placedPositions) {
            BlockState state = world.getBlockState(pos);
            BlockState updated = state;
            for (Direction d : horiz) {
                BlockPos nPos = pos.offset(d);
                updated = updated.getStateForNeighborUpdate(d, world.getBlockState(nPos), world, pos, nPos);
            }
            if (updated != state) {
                world.setBlockState(pos, updated, 2);
            }
        }
    }

    private void placeMod(ServerWorld world, int x, int y, int z, Block block, Direction facing) {
        placeMod(world, x, y, z, block, facing, null, false, null);
    }

    private void placeMod(ServerWorld world, int x, int y, int z, Block block, Direction facing, DyeColor color, boolean open) {
        placeMod(world, x, y, z, block, facing, color, open, null);
    }

    private void placeMod(ServerWorld world, int x, int y, int z, Block block, Direction facing, DyeColor color, boolean open, Boolean litOverride) {
        BlockState state = block.getDefaultState();
        if (state.contains(HorizontalFacingBlock.FACING)) {
            state = state.with(HorizontalFacingBlock.FACING, facing);
        }
        if (color != null && state.contains(ModProperties.COLOR)) {
            state = state.with(ModProperties.COLOR, color);
        }
        if (open && state.contains(ModProperties.OPEN)) {
            state = state.with(ModProperties.OPEN, true);
        }
        if (litOverride != null && state.contains(ModProperties.LIT)) {
            state = state.with(ModProperties.LIT, litOverride);
        }
        if (state.contains(ModProperties.BOOKS)) {
            state = state.with(ModProperties.BOOKS, 4);
        }
        BlockPos pos = new BlockPos(x, y, z);
        world.setBlockState(pos, state, 3);
        usedModBlocks.add(block);
        placedPositions.add(pos);
    }

    private static void setWaterFilled(ServerWorld world, int x, int y, int z, boolean filled) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = world.getBlockState(pos);
        if (state.contains(ModProperties.WATER_FILLED)) {
            world.setBlockState(pos, state.with(ModProperties.WATER_FILLED, filled), 3);
        }
    }

    private static void set(ServerWorld world, int x, int y, int z, Block block) {
        world.setBlockState(new BlockPos(x, y, z), block.getDefaultState(), 3);
    }

    private static void set(ServerWorld world, int x, int y, int z, BlockState state) {
        world.setBlockState(new BlockPos(x, y, z), state, 3);
    }

    private static void fill(ServerWorld world, int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    world.setBlockState(new BlockPos(x, y, z), block.getDefaultState(), 2);
                }
            }
        }
    }

    private static void fillFloor(ServerWorld world, int x1, int z1, int x2, int z2, int y, Block a, Block b) {
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                world.setBlockState(new BlockPos(x, y, z), ((x + z) & 1) == 0 ? a.getDefaultState() : b.getDefaultState(), 2);
            }
        }
    }

    private static void buildOuterWallZ(ServerWorld world, int x1, int x2, int z, int y1, int y2) {
        for (int x = x1; x <= x2; x++) {
            boolean pillar = (x == x1 || x == x2 || x == -2 || x == 2 || x == 8 || x == -8);
            for (int y = y1; y <= y2; y++) {
                set(world, x, y, z, pillar ? Blocks.STRIPPED_OAK_LOG : Blocks.WHITE_CONCRETE);
            }
        }
    }

    private static void buildOuterWallX(ServerWorld world, int z1, int z2, int x, int y1, int y2) {
        for (int z = z1; z <= z2; z++) {
            boolean pillar = (z == z1 || z == z2 || z == 0);
            for (int y = y1; y <= y2; y++) {
                set(world, x, y, z, pillar ? Blocks.STRIPPED_OAK_LOG : Blocks.WHITE_CONCRETE);
            }
        }
    }

    private static void carveWindowZ(ServerWorld world, int x1, int x2, int z, int y1, int y2) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                BlockState pane = Blocks.GLASS_PANE.getDefaultState()
                        .with(PaneBlock.WEST, true)
                        .with(PaneBlock.EAST, true);
                set(world, x, y, z, pane);
            }
        }
    }

    private static void carveWindowX(ServerWorld world, int z1, int z2, int x, int y1, int y2) {
        for (int z = z1; z <= z2; z++) {
            for (int y = y1; y <= y2; y++) {
                BlockState pane = Blocks.GLASS_PANE.getDefaultState()
                        .with(PaneBlock.NORTH, true)
                        .with(PaneBlock.SOUTH, true);
                set(world, x, y, z, pane);
            }
        }
    }

    private static void placeSingleDoor(ServerWorld world, int x, int y, int z, Direction facing, Block door) {
        BlockState lower = door.getDefaultState()
                .with(DoorBlock.FACING, facing)
                .with(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                .with(DoorBlock.HINGE, DoorHinge.LEFT);
        BlockState upper = lower.with(DoorBlock.HALF, DoubleBlockHalf.UPPER);
        set(world, x, y, z, lower);
        set(world, x, y + 1, z, upper);
    }

    private static void placeDoubleDoor(ServerWorld world, int leftX, int y, int z, Direction facing, Block door) {
        BlockState leftLow = door.getDefaultState()
                .with(DoorBlock.FACING, facing)
                .with(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                .with(DoorBlock.HINGE, DoorHinge.LEFT);
        set(world, leftX, y, z, leftLow);
        set(world, leftX, y + 1, z, leftLow.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        BlockState rightLow = leftLow.with(DoorBlock.HINGE, DoorHinge.RIGHT);
        set(world, leftX + 1, y, z, rightLow);
        set(world, leftX + 1, y + 1, z, rightLow.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private static void placeBed(ServerWorld world, int headX, int y, int headZ, Direction facing, Block bed) {
        BlockState head = bed.getDefaultState().with(BedBlock.FACING, facing).with(BedBlock.PART, BedPart.HEAD);
        BlockState foot = bed.getDefaultState().with(BedBlock.FACING, facing).with(BedBlock.PART, BedPart.FOOT);
        BlockPos headPos = new BlockPos(headX, y, headZ);
        BlockPos footPos = headPos.offset(facing.getOpposite());
        world.setBlockState(footPos, foot, 2);
        world.setBlockState(headPos, head, 2);
    }

    private static void buildTree(ServerWorld world, int x, int y, int z, Block log, Block leaves) {
        for (int dy = 0; dy < 4; dy++) {
            set(world, x, y + dy, z, log);
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 3; dy <= 5; dy++) {
                    if (dy == 5 && (Math.abs(dx) > 1 || Math.abs(dz) > 1)) continue;
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2 && dy == 4) continue;
                    BlockPos lp = new BlockPos(x + dx, y + dy, z + dz);
                    if (world.getBlockState(lp).isAir()) {
                        world.setBlockState(lp, leaves.getDefaultState().with(LeavesBlock.PERSISTENT, true), 2);
                    }
                }
            }
        }
    }

    private static void buildFlowerStrip(ServerWorld world, int x1, int y, int z1, int x2, int y2, int z2) {
        Block[] flowers = {Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.ALLIUM, Blocks.OXEYE_DAISY};
        int idx = 0;
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                if ((x + z) % 2 == 0) {
                    set(world, x, y, z, flowers[idx % flowers.length]);
                    idx++;
                }
            }
        }
    }

    private static void stockStorage(ServerWorld world, int x, int y, int z, Item... items) {
        if (world.getBlockEntity(new BlockPos(x, y, z)) instanceof GenericStorageBlockEntity be) {
            for (int i = 0; i < items.length && i < be.size(); i++) {
                be.setStack(i, new ItemStack(items[i], 4));
            }
            be.markDirty();
        }
    }

    private static void setMailbox(ServerWorld world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (world.getBlockEntity(pos) instanceof MailboxBlockEntity be) {
            be.depositMail(new ItemStack(Items.PAPER, 3));
        }
        BlockState state = world.getBlockState(pos);
        if (state.contains(ModProperties.HAS_MAIL)) {
            world.setBlockState(pos, state.with(ModProperties.HAS_MAIL, true), 3);
        }
    }

    private static void setWeaponRack(ServerWorld world, int x, int y, int z, Item a, Item b, ModProperties.RackOrientation orientation) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = world.getBlockState(pos);
        if (state.contains(ModProperties.RACK_ORIENTATION)) {
            world.setBlockState(pos, state.with(ModProperties.RACK_ORIENTATION, orientation), 3);
        }
        if (world.getBlockEntity(pos) instanceof WeaponRackBlockEntity be) {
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

    private static void deleteRecursively(Path dir) {
        if (!Files.exists(dir)) return;
        try (var stream = Files.walk(dir)) {
            stream.sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {}
            });
        } catch (IOException ignored) {}
    }
}
