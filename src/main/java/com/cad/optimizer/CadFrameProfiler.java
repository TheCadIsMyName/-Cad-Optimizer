package com.cad.optimizer;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import java.util.ArrayList;
import java.util.List;

/**
 * Measures the CPU wall-clock interval spent inside the main world render pass.
 * This is not full-frame time and does not measure GPU completion time.
 */
public final class CadFrameProfiler {
    private static final int MAX_SAMPLES = 18_000;
    private static final List<Long> worldPassSamples = new ArrayList<>();
    private static long worldPassStartedAt;

    private CadFrameProfiler() {}

    public static void register() {
        LevelRenderEvents.START_MAIN.register(context -> {
            if (CadBenchmark.isRunning()) {
                worldPassStartedAt = System.nanoTime();
            }
        });

        LevelRenderEvents.AFTER_RENDER_PASS.register(context -> {
            long startedAt = worldPassStartedAt;
            worldPassStartedAt = 0L;
            if (startedAt == 0L || !CadBenchmark.isRunning()) return;

            long elapsed = System.nanoTime() - startedAt;
            if (elapsed > 0L) {
                CadBenchmark.recordWorldPassSample(elapsed);
            }
        });
    }

    public static void clearSamples() {
        worldPassSamples.clear();
        worldPassStartedAt = 0L;
    }

    static void addSample(long nanos) {
        if (worldPassSamples.size() < MAX_SAMPLES) {
            worldPassSamples.add(nanos);
        }
    }

    public static List<Long> getWorldPassSamples() {
        return new ArrayList<>(worldPassSamples);
    }
}
