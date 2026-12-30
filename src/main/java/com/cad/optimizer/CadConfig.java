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

    public static boolean showFps = true;
    public static boolean showMovement = true;
    public static boolean showCoordinates = false;
    public static int backgroundOpacity = 25;

    private CadConfig() {
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            properties.load(reader);
            showFps = Boolean.parseBoolean(properties.getProperty("showFps", "true"));
            showMovement = Boolean.parseBoolean(properties.getProperty("showMovement", "true"));
            showCoordinates = Boolean.parseBoolean(properties.getProperty("showCoordinates", "false"));
            backgroundOpacity = clamp(parseInt(properties.getProperty("backgroundOpacity"), 25), 0, 100);
        } catch (IOException exception) {
            CadOptimizerClient.LOGGER.error("Could not load Cad Optimizer settings", exception);
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("showFps", Boolean.toString(showFps));
        properties.setProperty("showMovement", Boolean.toString(showMovement));
        properties.setProperty("showCoordinates", Boolean.toString(showCoordinates));
        properties.setProperty("backgroundOpacity", Integer.toString(backgroundOpacity));
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, "Cad Optimizer settings");
            }
        } catch (IOException exception) {
            CadOptimizerClient.LOGGER.error("Could not save Cad Optimizer settings", exception);
        }
    }

    public static int backgroundColor() {
        return (backgroundOpacity * 255 / 100) << 24;
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
