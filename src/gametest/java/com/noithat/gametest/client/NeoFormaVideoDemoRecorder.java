package com.noithat.gametest.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Records smooth 30fps walkthroughs of NeoForma-Villa-1.21.1:
 * - -Dnoithat.record_video=true  (16:9 full house tour)
 * - -Dnoithat.record_shorts=true (9:16 vertical slow showcase: Armory, Kitchen, Outdoor Cafe, Poolside)
 */
public class NeoFormaVideoDemoRecorder implements ClientModInitializer {

    private static final String WORLD_FOLDER = "NeoForma-Villa-1.21.1";
    private static final int WARMUP_TICKS = 50;

    private record Keyframe(double t, double x, double y, double z, float yaw, float pitch) {}

    // ---------------- 16:9 FULL TOUR ----------------
    private static final int TOTAL_FRAMES_16_9 = 960;
    private static final int INDOOR_FRAMES_16_9 = 780;
    private static final List<Keyframe> KEYFRAMES_16_9 = List.of(
            new Keyframe(0.00, -18.5, -51.5, -24.5, -36.0f, 17.0f),
            new Keyframe(0.06, -4.5, -56.4, -22.5, -14.0f, 10.0f),
            new Keyframe(0.11, 0.0, -57.6, -19.0, 0.0f, 5.0f),
            new Keyframe(0.16, 0.0, -57.6, -11.5, 0.0f, 4.0f),
            new Keyframe(0.20, 0.0, -57.6, -6.5, 22.0f, 6.0f),
            new Keyframe(0.24, -1.5, -57.4, -2.5, 78.0f, 10.0f),
            new Keyframe(0.29, -5.5, -57.1, -2.5, 58.0f, 14.0f),
            new Keyframe(0.34, -7.0, -57.0, -4.8, 38.0f, 15.0f),
            new Keyframe(0.39, -9.8, -57.1, 1.5, -75.0f, 13.0f),
            new Keyframe(0.44, -4.5, -57.3, -1.5, -92.0f, 9.0f),
            new Keyframe(0.49, 2.2, -57.1, -5.8, -32.0f, 15.0f),
            new Keyframe(0.54, 7.0, -57.1, 0.5, -32.0f, 15.0f),
            new Keyframe(0.59, 10.5, -57.1, 1.8, -12.0f, 16.0f),
            new Keyframe(0.63, 7.0, -57.6, -3.5, -90.0f, 8.0f),
            new Keyframe(0.67, 12.2, -57.3, -2.8, 145.0f, 15.0f),
            new Keyframe(0.71, 7.0, -57.6, -3.5, 85.0f, 8.0f),
            new Keyframe(0.75, 1.8, -57.4, 0.5, 0.0f, -14.0f),
            new Keyframe(0.79, 1.8, -51.8, 5.8, 35.0f, 8.0f),
            new Keyframe(0.83, 2.2, -51.6, -1.2, 162.0f, 15.0f),
            new Keyframe(0.86, -1.8, -51.8, -1.5, 90.0f, 8.0f),
            new Keyframe(0.90, -5.5, -51.5, -4.8, 42.0f, 16.0f),
            new Keyframe(0.93, 0.5, -51.8, -1.5, -95.0f, 8.0f),
            new Keyframe(0.95, 5.5, -51.8, 4.5, -110.0f, 9.0f),
            new Keyframe(0.98, 8.5, -51.4, -4.5, -38.0f, 16.0f),
            new Keyframe(1.00, 11.2, -51.4, 1.5, -25.0f, 14.0f)
    );
    private static final List<Keyframe> BACKYARD_16_9 = List.of(
            new Keyframe(0.00, 0.0, -57.6, 7.5, 0.0f, 10.0f),
            new Keyframe(0.20, -2.0, -55.8, 13.5, -25.0f, 15.0f),
            new Keyframe(0.55, -14.5, -51.8, 21.5, -135.0f, 18.0f),
            new Keyframe(1.00, 16.5, -49.5, 24.5, 138.0f, 21.0f)
    );

    // ---------------- 9:16 VERTICAL SLOW YOUTUBE SHORTS SHOWCASE ----------------
    // 4 scenes x 300 frames (10s each at 30 FPS) = 1200 frames (40s raw -> 38.8s with crossfades)
    private static final int SHORTS_SCENE_FRAMES = 300;
    private static final int TOTAL_FRAMES_SHORTS = SHORTS_SCENE_FRAMES * 4;

    // Scene 1 (0..299): Armory & Treasury Showcase (slow museum glide)
    private static final List<Keyframe> SHORTS_ARMORY = List.of(
            new Keyframe(0.00, 7.6, -51.6, -5.2, -52.0f, 17.0f),
            new Keyframe(0.35, 7.8, -51.5, -1.8, -80.0f, 15.0f),
            new Keyframe(0.70, 8.2, -51.4, 2.0, -44.0f, 15.0f),
            new Keyframe(1.00, 8.8, -51.5, 4.0, -35.0f, 16.0f)
    );

    // Scene 2 (300..599): Dining & Kitchen Showcase (slow smooth pan)
    private static final List<Keyframe> SHORTS_KITCHEN = List.of(
            new Keyframe(0.00, 3.8, -57.1, -1.2, -154.0f, 14.0f),
            new Keyframe(0.32, 5.2, -57.2, 0.4, -55.0f, 14.0f),
            new Keyframe(0.66, 7.8, -57.1, 1.4, -34.0f, 15.0f),
            new Keyframe(1.00, 10.2, -57.1, 1.8, -14.0f, 14.0f)
    );

    // Scene 3 (600..899): Outdoor Cafe & Coffee Seating (slow lateral dolly)
    private static final List<Keyframe> SHORTS_CAFE = List.of(
            new Keyframe(0.00, -14.5, -56.9, 15.8, -142.0f, 16.0f),
            new Keyframe(0.35, -10.5, -56.9, 15.8, -147.0f, 15.0f),
            new Keyframe(0.70, -5.5, -56.9, 15.8, -147.0f, 14.0f),
            new Keyframe(1.00, -1.2, -56.8, 15.2, -158.0f, 15.0f)
    );

    // Scene 4 (900..1199): Outdoor Pool & Poolside Loungers (slow sunset orbit)
    private static final List<Keyframe> SHORTS_POOL = List.of(
            new Keyframe(0.00, 4.2, -56.9, 14.5, -132.0f, 16.0f),
            new Keyframe(0.35, 8.5, -56.8, 17.2, -176.0f, 16.0f),
            new Keyframe(0.70, 14.2, -56.5, 16.5, 150.0f, 17.0f),
            new Keyframe(1.00, 16.2, -54.5, 19.2, 135.0f, 20.0f)
    );

    private boolean shortsMode;
    private boolean started;
    private boolean worldLoaded;
    private int warmupTicks;
    private int frameIndex;
    private Path framesDir;

    @Override
    public void onInitializeClient() {
        boolean video = System.getProperty("noithat.record_video") != null;
        boolean shorts = System.getProperty("noithat.record_shorts") != null;
        if (!video && !shorts) {
            return;
        }
        this.shortsMode = shorts;
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        WorldRenderEvents.START.register(ctx -> onWorldRenderStart(MinecraftClient.getInstance()));
        WorldRenderEvents.END.register(ctx -> onWorldRenderEnd(MinecraftClient.getInstance()));
    }

    private int totalFrames() {
        return shortsMode ? TOTAL_FRAMES_SHORTS : TOTAL_FRAMES_16_9;
    }

    private void onTick(MinecraftClient client) {
        if (!started && client.getOverlay() == null && client.currentScreen != null) {
            started = true;
            client.options.onboardAccessibility = false;
            client.options.pauseOnLostFocus = false;
            client.options.hudHidden = true;
            client.options.smoothCameraEnabled = false;
            client.options.getViewDistance().setValue(12);
            client.options.getMaxFps().setValue(60);
            client.options.getFov().setValue(shortsMode ? 80 : 68);

            framesDir = client.runDirectory.toPath().resolve("frames");
            deleteRecursively(framesDir);
            try {
                Files.createDirectories(framesDir);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            Path rootDir = client.runDirectory.toPath().toAbsolutePath().normalize().getParent().getParent();
            Path srcWorld = rootDir.resolve("maps").resolve(WORLD_FOLDER);
            if (!Files.exists(srcWorld)) {
                srcWorld = rootDir.resolve("build").resolve("housemap").resolve("saves").resolve(WORLD_FOLDER);
            }
            String demoWorldName = WORLD_FOLDER + (shortsMode ? "-ShortsDemo" : "-Demo");
            Path dstWorld = client.runDirectory.toPath().resolve("saves").resolve(demoWorldName);
            deleteRecursively(dstWorld);
            copyRecursively(srcWorld, dstWorld);

            client.createIntegratedServerLoader().start(demoWorldName, () -> client.setScreen(new TitleScreen()));
        }

        if (!started || client.world == null || client.player == null || client.getServer() == null) {
            return;
        }

        if (!worldLoaded) {
            worldLoaded = true;
            client.setScreen(null);
            IntegratedServer srv = client.getServer();
            srv.execute(() -> {
                ServerWorld world = srv.getOverworld();
                world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, srv);
                world.setTimeOfDay(2500);
                ServerPlayerEntity sp = srv.getPlayerManager().getPlayerList().get(0);
                sp.changeGameMode(GameMode.SPECTATOR);
                sp.teleport(world, 0.0, -55.0, 0.0, 0.0f, 0.0f);
                openAllHouseDoors(world);
            });
        }

        if (warmupTicks < WARMUP_TICKS) {
            warmupTicks++;
            return;
        }

        if (frameIndex >= totalFrames()) {
            System.out.println("NEOFORMA_VIDEO_FRAMES_COMPLETE: " + frameIndex + " frames captured.");
            client.scheduleStop();
        }
    }

    private void onWorldRenderStart(MinecraftClient client) {
        if (!worldLoaded || warmupTicks < WARMUP_TICKS || frameIndex >= totalFrames() || client.player == null) {
            return;
        }

        double[] pose;
        if (shortsMode) {
            int scene = Math.min(3, frameIndex / SHORTS_SCENE_FRAMES);
            int localFrame = frameIndex - scene * SHORTS_SCENE_FRAMES;
            double rawU = (double) localFrame / (SHORTS_SCENE_FRAMES - 1);
            // Smooth ease-in-out on each scene for ultra-gentle slow start & finish
            double u = easeInOutSine(rawU);
            pose = switch (scene) {
                case 0 -> samplePath(SHORTS_ARMORY, u);
                case 1 -> samplePath(SHORTS_KITCHEN, u);
                case 2 -> samplePath(SHORTS_CAFE, u);
                default -> samplePath(SHORTS_POOL, u);
            };
            if (client.getServer() != null) {
                long tod = switch (scene) {
                    case 0, 1 -> 2500L; // Bright crisp indoor daylight
                    case 2 -> 11850L;   // Warm golden afternoon for cafe & BBQ
                    default -> 12450L + Math.round(450.0 * rawU); // Sunset glow over pool
                };
                client.getServer().execute(() -> client.getServer().getOverworld().setTimeOfDay(tod));
            }
        } else {
            if (frameIndex < INDOOR_FRAMES_16_9) {
                double u = (double) frameIndex / (INDOOR_FRAMES_16_9 - 1);
                pose = samplePath(KEYFRAMES_16_9, u);
            } else {
                double u = (double) (frameIndex - INDOOR_FRAMES_16_9) / (TOTAL_FRAMES_16_9 - INDOOR_FRAMES_16_9 - 1);
                pose = samplePath(BACKYARD_16_9, u);
                if (client.getServer() != null) {
                    long tod = 12650 + Math.round(350 * u);
                    client.getServer().execute(() -> client.getServer().getOverworld().setTimeOfDay(tod));
                }
            }
        }

        ClientPlayerEntity p = client.player;
        double x = pose[0], y = pose[1], z = pose[2];
        float yaw = (float) pose[3], pitch = (float) pose[4];
        p.setPosition(x, y, z);
        p.prevX = x;
        p.prevY = y;
        p.prevZ = z;
        p.lastRenderX = x;
        p.lastRenderY = y;
        p.lastRenderZ = z;
        p.setYaw(yaw);
        p.prevYaw = yaw;
        p.setHeadYaw(yaw);
        p.prevHeadYaw = yaw;
        p.setPitch(pitch);
        p.prevPitch = pitch;
    }

    private void onWorldRenderEnd(MinecraftClient client) {
        if (!worldLoaded || warmupTicks < WARMUP_TICKS || frameIndex >= totalFrames() || client.player == null) {
            return;
        }

        Path out = framesDir.resolve(String.format("frame_%05d.png", frameIndex));
        try (NativeImage img = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
            img.writeTo(out);
        } catch (IOException e) {
            throw new RuntimeException("Failed saving frame " + frameIndex, e);
        }
        frameIndex++;
    }

    private static double easeInOutSine(double x) {
        return 0.5 * (1.0 - Math.cos(Math.PI * x));
    }

    private static double[] samplePath(List<Keyframe> keys, double u) {
        u = Math.max(0.0, Math.min(1.0, u));
        int seg = 0;
        while (seg < keys.size() - 2 && u > keys.get(seg + 1).t) {
            seg++;
        }
        Keyframe k0 = keys.get(Math.max(0, seg - 1));
        Keyframe k1 = keys.get(seg);
        Keyframe k2 = keys.get(Math.min(keys.size() - 1, seg + 1));
        Keyframe k3 = keys.get(Math.min(keys.size() - 1, seg + 2));

        double span = Math.max(1e-6, k2.t - k1.t);
        double t = Math.max(0.0, Math.min(1.0, (u - k1.t) / span));

        double x = catmull(k0.x, k1.x, k2.x, k3.x, t);
        double y = catmull(k0.y, k1.y, k2.y, k3.y, t);
        double z = catmull(k0.z, k1.z, k2.z, k3.z, t);

        float y1 = k1.yaw;
        float y0 = unwrapNear(k0.yaw, y1);
        float y2 = unwrapNear(k2.yaw, y1);
        float y3 = unwrapNear(k3.yaw, y2);
        double yaw = catmull(y0, y1, y2, y3, t);
        double pitch = catmull(k0.pitch, k1.pitch, k2.pitch, k3.pitch, t);
        return new double[]{x, y, z, yaw, pitch};
    }

    private static float unwrapNear(float angle, float ref) {
        float diff = angle - ref;
        while (diff > 180.0f) diff -= 360.0f;
        while (diff < -180.0f) diff += 360.0f;
        return ref + diff;
    }

    private static double catmull(double p0, double p1, double p2, double p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        return 0.5 * ((2.0 * p1)
                + (-p0 + p2) * t
                + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t2
                + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * t3);
    }

    private static void openAllHouseDoors(ServerWorld world) {
        int[][] doors = {
                {-1, -59, -8}, {0, -59, -8},
                {-1, -59, 8}, {0, -59, 8},
                {8, -59, -4},
                {-2, -53, -2},
                {6, -53, 4}
        };
        for (int[] d : doors) {
            for (int dy = 0; dy <= 1; dy++) {
                BlockPos pos = new BlockPos(d[0], d[1] + dy, d[2]);
                BlockState state = world.getBlockState(pos);
                if (state.contains(DoorBlock.OPEN)) {
                    world.setBlockState(pos, state.with(DoorBlock.OPEN, true), 3);
                }
            }
        }
    }

    private static void copyRecursively(Path src, Path dst) {
        try (var stream = Files.walk(src)) {
            stream.forEach(p -> {
                if (p.getFileName().toString().equals("session.lock")) return;
                Path target = dst.resolve(src.relativize(p));
                try {
                    if (Files.isDirectory(p)) {
                        Files.createDirectories(target);
                    } else {
                        Files.createDirectories(target.getParent());
                        Files.copy(p, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException("Failed copying world from " + src + " to " + dst, e);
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
