package com.cad.optimizer;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Locale;

/**
 * Low-overhead loading transition diagnostics. This records symptoms only;
 * it deliberately does not alter Minecraft's world-loading or network protocol.
 */
public final class CadLoadDiagnostics {
    private static final long WARNING_AFTER_NS = 12_000_000_000L;
    private static String currentScreen = "unknown";
    private static long screenEnteredAt;
    private static long lastWarningAt;
    private static boolean trackedScreen;

    private CadLoadDiagnostics() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> checkLongLoadingScreen());
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("cad")
                        .then(ClientCommands.literal("loadstatus")
                                .executes(context -> {
                                    context.getSource().sendFeedback(status());
                                    return 1;
                                }))));
    }

    public static void onScreenChanged(Screen screen) {
        long now = System.nanoTime();
        String next = screen == null ? "none" : screen.getClass().getName();
        if (next.equals(currentScreen)) return;

        if (trackedScreen && screenEnteredAt != 0L) {
            long durationMs = (now - screenEnteredAt) / 1_000_000L;
            append("EXIT " + currentScreen + " after " + durationMs + " ms");
        }

        currentScreen = next;
        screenEnteredAt = now;
        lastWarningAt = 0L;
        trackedScreen = isInteresting(next);

        append("ENTER " + currentScreen + (trackedScreen ? " [loading-sensitive]" : ""));
    }

    public static Component status() {
        long elapsed = screenEnteredAt == 0L ? 0L : (System.nanoTime() - screenEnteredAt) / 1_000_000L;
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        double heapPercent = runtime.maxMemory() > 0L ? used * 100.0 / runtime.maxMemory() : 0.0;
        return Component.literal("[Cad Load] Screen: " + currentScreen
                + " | duration: " + elapsed + " ms"
                + " | heap: " + String.format(Locale.ROOT, "%.1f", heapPercent) + "%");
    }

    private static void checkLongLoadingScreen() {
        if (!trackedScreen || screenEnteredAt == 0L) return;
        long now = System.nanoTime();
        long elapsed = now - screenEnteredAt;
        if (elapsed < WARNING_AFTER_NS || (lastWarningAt != 0L && now - lastWarningAt < WARNING_AFTER_NS)) return;
        lastWarningAt = now;

        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        double heapPercent = runtime.maxMemory() > 0L ? used * 100.0 / runtime.maxMemory() : 0.0;
        String warning = "LONG_LOADING_SCREEN " + currentScreen
                + " elapsedMs=" + (elapsed / 1_000_000L)
                + " heapUsedMiB=" + (used / 1_048_576L)
                + " heapLimitMiB=" + (runtime.maxMemory() / 1_048_576L)
                + " heapPercent=" + String.format(Locale.ROOT, "%.1f", heapPercent)
                + " gcMillis=" + gcMillis();
        CadOptimizerClient.LOGGER.warn("[Cad Load] {}", warning);
        append(warning);
    }

    private static boolean isInteresting(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.contains("worldloading")
                || lower.contains("levelloading")
                || lower.contains("receivinglevel")
                || lower.contains("reconfigur")
                || lower.contains("connectingscreen")
                || lower.contains("progressscreen");
    }

    private static long gcMillis() {
        long total = 0L;
        for (var bean : java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()) {
            if (bean.getCollectionTime() > 0L) total += bean.getCollectionTime();
        }
        return total;
    }

    private static void append(String line) {
        try {
            Path directory = FabricLoader.getInstance().getGameDir().resolve("cad-optimizer-reports");
            Files.createDirectories(directory);
            Path file = directory.resolve("loading-transitions.log");
            Files.writeString(file, Instant.now() + " " + line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            CadOptimizerClient.LOGGER.debug("[Cad Load] Could not append loading log", e);
        }
    }
}
