package com.cad.optimizer;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/**
 * Captures CPU-side frame cadence and renderFrame execution time.
 * These measurements do not represent GPU completion or display presentation time.
 */
public final class CadFrameProfiler {
    private static long previousFrameStartedAt;
    private static long currentFrameStartedAt;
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

    public static void beginFrame() {
        if (!CadBenchmark.isRunning()) {
            previousFrameStartedAt = 0L;
            currentFrameStartedAt = 0L;
            return;
        }

        long now = System.nanoTime();
        if (previousFrameStartedAt != 0L) {
            CadBenchmark.recordFrameInterval(now - previousFrameStartedAt);
        }
        previousFrameStartedAt = now;
        currentFrameStartedAt = now;
    }

    public static void endFrame() {
        long startedAt = currentFrameStartedAt;
        currentFrameStartedAt = 0L;
        if (startedAt == 0L || !CadBenchmark.isRunning()) return;

        long elapsed = System.nanoTime() - startedAt;
        if (elapsed > 0L) {
            CadBenchmark.recordRenderCpuSample(elapsed);
        }
    }

    public static void resetFrameTiming() {
        previousFrameStartedAt = 0L;
        currentFrameStartedAt = 0L;
        worldPassStartedAt = 0L;
    }
}
