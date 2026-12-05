package dev.plumajb.godeye;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    public boolean killAura = false;
    public double range = 3.0;             // blocks, measured to the target's hitbox
    public double fov = 360.0;             // total degrees in front of the camera
    public double cooldownThreshold = 0.92; // attack strength 0..1 required before a hit
    public double rotationSpeed = 0.6;     // fraction of the remaining angle per tick, 1 = snap
    public double maxTurnPerTick = 45.0;   // degrees
    public double attackAngle = 15.0;      // max aim error to allow a hit
    public boolean targetPlayers = true;
    public boolean targetHostile = true;
    public boolean targetPassive = false;
    public boolean targetInvisible = false;
    public boolean throughWalls = false;
    public int priority = 0;               // 0 = closest, 1 = lowest health

    public boolean autoMace = true;
    public double minFallDistance = 1.5;   // blocks
    public boolean useInventory = true;    // also pull a mace from the main inventory

    public boolean speedEnabled = false;
    public double speedValue = 0.30;        // horizontal blocks per tick (uncalibrated)
    public boolean speedInAir = true;
    public boolean strafeEnabled = false;   // air control: redirect velocity by input, keep magnitude

    public boolean espEnabled = false;
    public double espRange = 48.0;
    public boolean espPlayers = true;
    public boolean espHostile = true;
    public boolean espPassive = false;

    public boolean superBow = false;
    public double superBowMultiplier = 3.0; // 1 = off; extra packets = (multiplier - 1) * packetsPerStep
    public int superBowPacketsPerStep = 10; // uncalibrated
    public boolean superBowFullDrawOnly = true;

    public static Config get() { return instance; }

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("godeye.json"); }

    public static void load() {
        Path p = path();
        if (Files.isRegularFile(p)) {
            try (Reader r = Files.newBufferedReader(p)) {
                Config c = GSON.fromJson(r, Config.class);
                if (c != null) instance = c;
            } catch (IOException | RuntimeException e) {
                System.err.println("[godeye] config unreadable, using defaults: " + e);
            }
        }
        instance.sanitize();
    }

    public static void save() {
        instance.sanitize();
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(instance, w);
        } catch (IOException e) {
            System.err.println("[godeye] config save failed: " + e);
        }
    }

    private void sanitize() {
        range = clamp(range, 1.0, 6.0);
        fov = clamp(fov, 10.0, 360.0);
        cooldownThreshold = clamp(cooldownThreshold, 0.0, 1.0);
        rotationSpeed = clamp(rotationSpeed, 0.05, 1.0);
        maxTurnPerTick = clamp(maxTurnPerTick, 1.0, 180.0);
        attackAngle = clamp(attackAngle, 1.0, 90.0);
        minFallDistance = clamp(minFallDistance, 0.0, 50.0);
        speedValue = clamp(speedValue, 0.05, 1.5);
        espRange = clamp(espRange, 8.0, 128.0);
        superBowMultiplier = clamp(superBowMultiplier, 1.0, 10.0);
        superBowPacketsPerStep = (int) clamp(superBowPacketsPerStep, 1, 50);
        if (priority < 0 || priority > 1) priority = 0;
    }

    private static double clamp(double v, double lo, double hi) {
        return Double.isFinite(v) ? Math.max(lo, Math.min(hi, v)) : lo;
    }
}
