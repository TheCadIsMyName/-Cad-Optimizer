package com.cad.optimizer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.Locale;

public final class CadBenchmark {
    private static final long SAMPLE_INTERVAL_NS = 1_000_000_000L;
    private static final long STALL_THRESHOLD_NS = 100_000_000L;
    private static final int MAX_SAMPLES = 18_000;
    private static final int[] fpsSamples = new int[MAX_SAMPLES];
    private static final long[] frameIntervalSamples = new long[MAX_SAMPLES];
    private static final long[] renderCpuSamples = new long[MAX_SAMPLES];
    private static final long[] worldPassSamples = new long[MAX_SAMPLES];
    private static int fpsCount;
    private static int frameIntervalCount;
    private static int renderCpuCount;
    private static int worldPassCount;
    private static boolean running;
    private static long startedAt;
    private static long lastTickAt;
    private static long lastSampleAt;
    private static long gcMillisAtStart;
    private static long heapAtStart;
    private static int tickStalls;
    private static long longestTickGapMs;

    private CadBenchmark() {}

    public static boolean isRunning() { return running; }

    public static void recordFrameInterval(long nanos) {
        if (running && CadConfig.enabled && nanos > 0L && frameIntervalCount < MAX_SAMPLES) {
            frameIntervalSamples[frameIntervalCount++] = nanos;
        }
    }

    public static void recordRenderCpuSample(long nanos) {
        if (running && CadConfig.enabled && nanos > 0L && renderCpuCount < MAX_SAMPLES) {
            renderCpuSamples[renderCpuCount++] = nanos;
        }
    }

    public static void recordWorldPassSample(long nanos) {
        if (running && CadConfig.enabled && nanos > 0L && worldPassCount < MAX_SAMPLES) {
            worldPassSamples[worldPassCount++] = nanos;
        }
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!running || !CadConfig.enabled) return;
            long now = System.nanoTime();
            if (lastTickAt != 0L) {
                long gap = now - lastTickAt;
                if (gap >= STALL_THRESHOLD_NS) {
                    tickStalls++;
                    longestTickGapMs = Math.max(longestTickGapMs, gap / 1_000_000L);
                }
            }
            lastTickAt = now;

            if (now - lastSampleAt >= SAMPLE_INTERVAL_NS && fpsCount < MAX_SAMPLES) {
                fpsSamples[fpsCount++] = client.getFps();
                lastSampleAt = now;
            }
        });
    }

    public static Component start() {
        if (!CadConfig.enabled) return Component.literal("[Oxygen] Функции мода отключены в настройках.");
        if (running) return Component.literal("[Cad Benchmark] Тест уже запущен.");
        fpsCount = 0;
        frameIntervalCount = 0;
        renderCpuCount = 0;
        worldPassCount = 0;
        tickStalls = 0;
        longestTickGapMs = 0L;
        startedAt = System.nanoTime();
        lastTickAt = 0L;
        lastSampleAt = startedAt;
        heapAtStart = usedHeap();
        gcMillisAtStart = totalGcMillis();
        CadFrameProfiler.resetFrameTiming();
        running = true;
        return Component.literal("[Cad Benchmark] Тест начат. Играй как обычно; остановка: /cad bench stop");
    }

    public static Component stop() {
        if (!running) return Component.literal("[Cad Benchmark] Нет активного теста.");
        running = false;
        CadFrameProfiler.resetFrameTiming();

        long durationMs = (System.nanoTime() - startedAt) / 1_000_000L;
        long heapEnd = usedHeap();
        long gcDelta = Math.max(0L, totalGcMillis() - gcMillisAtStart);
        int[] sortedFps = Arrays.copyOf(fpsSamples, fpsCount);
        Arrays.sort(sortedFps);
        double average = averageFpsSamples();
        int p10 = percentile(sortedFps, 10);
        int min = sortedFps.length == 0 ? 0 : sortedFps[0];
        String report = buildReport(durationMs, average, p10, min, heapEnd, gcDelta);

        try {
            Path dir = net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("cad-optimizer-reports");
            Files.createDirectories(dir);
            Path file = dir.resolve("benchmark-" + Instant.now().toString().replace(':', '-') + ".txt");
            Files.writeString(file, report);
            return Component.literal("[Cad Benchmark] Готово: " + file.toAbsolutePath()
                    + " | средний FPS (секундные замеры): " + String.format(Locale.ROOT, "%.1f", average)
                    + " | фризы тика: " + tickStalls + " | кадров: " + frameIntervalCount);
        } catch (IOException e) {
            CadOptimizerClient.LOGGER.error("Could not write benchmark report", e);
            return Component.literal("[Cad Benchmark] Не удалось сохранить отчёт: " + e.getMessage());
        }
    }

    public static Component status() {
        return Component.literal(running
                ? "[Cad Benchmark] Идёт тест; секундных замеров: " + fpsCount
                    + ", кадровых интервалов: " + frameIntervalCount + ", фризов тика: " + tickStalls
                : "[Cad Benchmark] Тест не запущен.");
    }

    private static String buildReport(long durationMs, double average, int p10, int min, long heapEnd, long gcDelta) {
        StringBuilder out = new StringBuilder();
        out.append("CAD OPTIMIZER BENCHMARK\n");
        out.append("Started: ").append(Instant.now().minusMillis(durationMs)).append('\n');
        out.append("Duration: ").append(durationMs).append(" ms\n");
        out.append("FPS average (1-second samples): ").append(String.format(Locale.ROOT, "%.2f", average)).append('\n');
        out.append("FPS P10 (1-second samples; coarse metric, not frame percentile): ").append(p10).append('\n');
        out.append("FPS minimum (1-second samples): ").append(min).append('\n');

        long[] intervals = sortedCopy(frameIntervalSamples, frameIntervalCount);
        out.append("\nFRAME PACING (CPU frame-start intervals; not GPU/display presentation timing)\n");
        out.append("Captured frame intervals: ").append(intervals.length).append('\n');
        out.append("Average cadence FPS: ").append(String.format(Locale.ROOT, "%.2f", averageFps(intervals))).append('\n');
        out.append("Frame interval P50/P95/P99: ")
                .append(ms(percentileLong(intervals, 50))).append(" / ")
                .append(ms(percentileLong(intervals, 95))).append(" / ")
                .append(ms(percentileLong(intervals, 99))).append(" ms\n");
        out.append("1% low FPS (mean cadence of slowest 1% intervals): ")
                .append(String.format(Locale.ROOT, "%.2f", onePercentLow(intervals))).append('\n');

        long[] renderSorted = sortedCopy(renderCpuSamples, renderCpuCount);
        out.append("\nRENDER LOOP CPU TIME (Minecraft.renderFrame execution)\n");
        out.append("Samples: ").append(renderSorted.length).append('\n');
        out.append("CPU duration P50/P95/P99/max: ")
                .append(ms(percentileLong(renderSorted, 50))).append(" / ")
                .append(ms(percentileLong(renderSorted, 95))).append(" / ")
                .append(ms(percentileLong(renderSorted, 99))).append(" / ")
                .append(ms(renderSorted.length == 0 ? 0L : renderSorted[renderSorted.length - 1])).append(" ms\n");

        long[] worldSorted = sortedCopy(worldPassSamples, worldPassCount);
        out.append("\nWORLD RENDER PASS CPU INTERVAL\n");
        out.append("Samples: ").append(worldSorted.length).append('\n');
        out.append("P50/P95/P99/max: ")
                .append(ms(percentileLong(worldSorted, 50))).append(" / ")
                .append(ms(percentileLong(worldSorted, 95))).append(" / ")
                .append(ms(percentileLong(worldSorted, 99))).append(" / ")
                .append(ms(worldSorted.length == 0 ? 0L : worldSorted[worldSorted.length - 1])).append(" ms\n");

        out.append("\nMAIN THREAD\n");
        out.append("Tick gaps >= 100 ms: ").append(tickStalls).append('\n');
        out.append("Longest main-thread tick gap: ").append(longestTickGapMs).append(" ms\n");
        out.append("\nMEMORY\n");
        out.append("Heap used at start: ").append(toMiB(heapAtStart)).append(" MiB\n");
        out.append("Heap used at end: ").append(toMiB(heapEnd)).append(" MiB\n");
        out.append("GC time during test: ").append(gcDelta).append(" ms (JVM cumulative delta)\n");

        out.append("\nFPS samples (one per second):\n");
        for (int i = 0; i < fpsCount; i++) {
            out.append(i + 1).append(": ").append(fpsSamples[i]).append('\n');
        }

        out.append("\nMEASUREMENT LIMITATIONS\n");
        out.append("Frame intervals are measured between entries into Minecraft.renderFrame; they estimate CPU-side frame cadence. ");
        out.append("They are not GPU completion time or Android display presentation timestamps. ");
        out.append("renderFrame duration is CPU wall-clock execution time and may include waits performed inside that method. ");
        out.append("World render-pass timing is a separate CPU interval between Fabric START_MAIN and AFTER_RENDER_PASS; ");
        out.append("with improved transparency enabled, AFTER_RENDER_PASS can occur before later translucent passes. ");
        out.append("GPU utilization and GPU execution time are not measured by this report. ");
        out.append("Compare runs with identical world/location, settings, render distance, launcher, and test duration.\n");
        return out.toString();
    }

    private static long[] sortedCopy(long[] source, int count) {
        long[] copy = Arrays.copyOf(source, count);
        Arrays.sort(copy);
        return copy;
    }

    private static double averageFpsSamples() {
        if (fpsCount == 0) return 0.0;
        long sum = 0L;
        for (int i = 0; i < fpsCount; i++) sum += fpsSamples[i];
        return (double) sum / fpsCount;
    }

    private static double onePercentLow(long[] sortedAscending) {
        if (sortedAscending.length == 0) return 0.0;
        int slowCount = Math.max(1, (int) Math.ceil(sortedAscending.length * 0.01));
        double sum = 0.0;
        for (int i = sortedAscending.length - slowCount; i < sortedAscending.length; i++) {
            sum += sortedAscending[i];
        }
        double averageInterval = sum / slowCount;
        return averageInterval <= 0.0 ? 0.0 : 1_000_000_000.0 / averageInterval;
    }

    private static double averageFps(long[] intervals) {
        if (intervals.length == 0) return 0.0;
        double sum = 0.0;
        for (long interval : intervals) sum += interval;
        double average = sum / intervals.length;
        return average <= 0.0 ? 0.0 : 1_000_000_000.0 / average;
    }

    private static double ms(long nanos) {
        return nanos / 1_000_000.0;
    }

    private static long percentileLong(long[] sorted, int percentile) {
        if (sorted.length == 0) return 0L;
        int index = Math.max(0, (int) Math.ceil(percentile / 100.0 * sorted.length) - 1);
        return sorted[index];
    }

    private static int percentile(int[] sorted, int percentile) {
        if (sorted.length == 0) return 0;
        int index = Math.max(0, (int) Math.ceil(percentile / 100.0 * sorted.length) - 1);
        return sorted[index];
    }

    private static long usedHeap() {
        Runtime r = Runtime.getRuntime();
        return r.totalMemory() - r.freeMemory();
    }

    private static long totalGcMillis() {
        long total = 0L;
        for (GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long time = bean.getCollectionTime();
            if (time > 0L) total += time;
        }
        return total;
    }

    private static long toMiB(long bytes) {
        return bytes / (1024L * 1024L);
    }
}
