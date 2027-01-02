package com.cad.optimizer;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class CadConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cad-optimizer.properties");
    public static boolean enabled = true;
    public static boolean showFps = true, showMovement = true, showCoordinates = false, showSpeed = true, showPing = true;
    public static boolean pvpMode = false;
    public static boolean brighterWorld = true;
    public static int brightnessPercent = 100;
    public static boolean lowFire = false;
    public static boolean reduceParticles = false;
    public static boolean reduceExplosions = false;
    public static boolean reduceShield = false;
    public static boolean reduceTotem = false;
    public static boolean reducePumpkin = false;
    public static boolean reduceSpyglass = false;
    public static int selectedHudElement = 0;
    public static int backgroundOpacity = 25;
    public static int fpsX = 4, fpsY = 4, fpsScale = 100;
    public static int movementX = 4, movementY = 27, movementScale = 100;
    public static int coordinatesX = 4, coordinatesY = 46, coordinatesScale = 100;
    public static int speedX = 4, speedY = 65, speedScale = 100;
    public static int pingX = 4, pingY = 84, pingScale = 100;
    private CadConfig() {}
    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            p.load(reader);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            showFps = Boolean.parseBoolean(p.getProperty("showFps", "true"));
            showMovement = Boolean.parseBoolean(p.getProperty("showMovement", "true"));
            showCoordinates = Boolean.parseBoolean(p.getProperty("showCoordinates", "false"));
            showSpeed = Boolean.parseBoolean(p.getProperty("showSpeed", "true"));
            showPing = Boolean.parseBoolean(p.getProperty("showPing", "true"));
            pvpMode = Boolean.parseBoolean(p.getProperty("pvpMode", "false"));
            brighterWorld = Boolean.parseBoolean(p.getProperty("brighterWorld", "true"));
            brightnessPercent = clamp(parseInt(p.getProperty("brightnessPercent"), 100), 0, 100);
            lowFire = Boolean.parseBoolean(p.getProperty("lowFire", "false"));
            reduceParticles = Boolean.parseBoolean(p.getProperty("reduceParticles", "false"));
            reduceExplosions = Boolean.parseBoolean(p.getProperty("reduceExplosions", "false"));
            reduceShield = Boolean.parseBoolean(p.getProperty("reduceShield", "false"));
            reduceTotem = Boolean.parseBoolean(p.getProperty("reduceTotem", "false"));
            reducePumpkin = Boolean.parseBoolean(p.getProperty("reducePumpkin", "false"));
            reduceSpyglass = Boolean.parseBoolean(p.getProperty("reduceSpyglass", "false"));
            selectedHudElement = clamp(parseInt(p.getProperty("selectedHudElement"), 0), 0, 4);
            backgroundOpacity = clamp(parseInt(p.getProperty("backgroundOpacity"), 25), 0, 100);
            fpsX = clamp(parseInt(p.getProperty("fpsX"), 4), 0, 1000); fpsY = clamp(parseInt(p.getProperty("fpsY"), 4), 0, 1000); fpsScale = clamp(parseInt(p.getProperty("fpsScale"), 100), 50, 200);
            movementX = clamp(parseInt(p.getProperty("movementX"), 4), 0, 1000); movementY = clamp(parseInt(p.getProperty("movementY"), 27), 0, 1000); movementScale = clamp(parseInt(p.getProperty("movementScale"), 100), 50, 200);
            coordinatesX = clamp(parseInt(p.getProperty("coordinatesX"), 4), 0, 1000); coordinatesY = clamp(parseInt(p.getProperty("coordinatesY"), 46), 0, 1000); coordinatesScale = clamp(parseInt(p.getProperty("coordinatesScale"), 100), 50, 200);
            speedX = clamp(parseInt(p.getProperty("speedX"), 4), 0, 1000); speedY = clamp(parseInt(p.getProperty("speedY"), 65), 0, 1000); speedScale = clamp(parseInt(p.getProperty("speedScale"), 100), 50, 200);
            pingX = clamp(parseInt(p.getProperty("pingX"), 4), 0, 1000); pingY = clamp(parseInt(p.getProperty("pingY"), 84), 0, 1000); pingScale = clamp(parseInt(p.getProperty("pingScale"), 100), 50, 200);
        } catch (IOException e) { CadOptimizerClient.LOGGER.error("Could not load Cad Optimizer settings", e); }
    }
    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("showFps", Boolean.toString(showFps)); p.setProperty("showMovement", Boolean.toString(showMovement)); p.setProperty("showCoordinates", Boolean.toString(showCoordinates)); p.setProperty("showSpeed", Boolean.toString(showSpeed)); p.setProperty("showPing", Boolean.toString(showPing));
        p.setProperty("pvpMode", Boolean.toString(pvpMode));
        p.setProperty("brighterWorld", Boolean.toString(brighterWorld));
        p.setProperty("brightnessPercent", Integer.toString(brightnessPercent));
        p.setProperty("lowFire", Boolean.toString(lowFire));
        p.setProperty("reduceParticles", Boolean.toString(reduceParticles));
        p.setProperty("reduceExplosions", Boolean.toString(reduceExplosions));
        p.setProperty("reduceShield", Boolean.toString(reduceShield));
        p.setProperty("reduceTotem", Boolean.toString(reduceTotem));
        p.setProperty("reducePumpkin", Boolean.toString(reducePumpkin));
        p.setProperty("reduceSpyglass", Boolean.toString(reduceSpyglass));
        p.setProperty("selectedHudElement", Integer.toString(selectedHudElement)); p.setProperty("backgroundOpacity", Integer.toString(backgroundOpacity));
        p.setProperty("fpsX", Integer.toString(fpsX)); p.setProperty("fpsY", Integer.toString(fpsY)); p.setProperty("fpsScale", Integer.toString(fpsScale));
        p.setProperty("movementX", Integer.toString(movementX)); p.setProperty("movementY", Integer.toString(movementY)); p.setProperty("movementScale", Integer.toString(movementScale));
        p.setProperty("coordinatesX", Integer.toString(coordinatesX)); p.setProperty("coordinatesY", Integer.toString(coordinatesY)); p.setProperty("coordinatesScale", Integer.toString(coordinatesScale));
        p.setProperty("speedX", Integer.toString(speedX)); p.setProperty("speedY", Integer.toString(speedY)); p.setProperty("speedScale", Integer.toString(speedScale));
        p.setProperty("pingX", Integer.toString(pingX)); p.setProperty("pingY", Integer.toString(pingY)); p.setProperty("pingScale", Integer.toString(pingScale));
        try { Files.createDirectories(FILE.getParent()); try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "Cad Optimizer settings"); } }
        catch (IOException e) { CadOptimizerClient.LOGGER.error("Could not save Cad Optimizer settings", e); }
    }
    public static void setAllPvpEffects(boolean enabled) {
        lowFire = reduceParticles = reduceExplosions = reduceShield = reduceTotem = reducePumpkin = reduceSpyglass = enabled;
        save();
    }
    public static int backgroundColor() { return (backgroundOpacity * 255 / 100) << 24; }
    private static int parseInt(String s, int fallback) { try { return Integer.parseInt(s); } catch (NumberFormatException e) { return fallback; } }
    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
}