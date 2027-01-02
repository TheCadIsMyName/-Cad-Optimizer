package com.cad.optimizer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class CadBenchmark {
    private static final long SAMPLE_INTERVAL_NS = 1_000_000_000L;
    private static final long STALL_THRESHOLD_NS = 100_000_000L;
    private static final int MAX_SAMPLES = 18_000;
    private static final List<Integer> fpsSamples = new ArrayList<>();
    private static final List<Long> frameIntervalSamples = new ArrayList<>();
    private static final List<Long> renderCpuSamples = new ArrayList<>();
    private static final List<Long> worldPassSamples = new ArrayList<>();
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
        if (running && nanos > 0L && frameIntervalSamples.size() < MAX_SAMPLES) {
            frameIntervalSamples.add(nanos);
        }
    }

    public static void recordRenderCpuSample(long nanos) {
        if (running && nanos > 0L && renderCpuSamples.size() < MAX_SAMPLES) {
            renderCpuSamples.add(nanos);
        }
    }

    public static void recordWorldPassSample(long nanos) {
        if (running && nanos > 0L && worldPassSamples.size() < MAX_SAMPLES) {
            worldPassSamples.add(nanos);
        }
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!running) return;
            long now = System.nanoTime();
            if (lastTickAt != 0L) {
                long gap = now - lastTickAt;
                if (gap >= STALL_THRESHOLD_NS) {
                    tickStalls++;
                    longestTickGapMs = Math.max(longestTickGapMs, gap / 1_000_000L);
                }
            }
            lastTickAt = now;

            if (now - lastSampleAt >= SAMPLE_INTERVAL_NS) {
                fpsSamples.add(client.getFps());
                lastSampleAt = now;
            }
        });
    }

    public static Component start() {
        if (running) return Component.literal("[Cad Benchmark] Тест уже запущен.");
        fpsSamples.clear();
        frameIntervalSamples.clear();
        renderCpuSamples.clear();
        worldPassSamples.clear();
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
        List<Integer> sortedFps = new ArrayList<>(fpsSamples);
        sortedFps.sort(Comparator.naturalOrder());
        double average = fpsSamples.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        int p10 = percentile(sortedFps, 10);
        int min = sortedFps.isEmpty() ? 0 : sortedFps.get(0);
        String report = buildReport(durationMs, average, p10, min, heapEnd, gcDelta);

        try {
            Path dir = net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("cad-optimizer-reports");
            Files.createDirectories(dir);
            Path file = dir.resolve("benchmark-" + Instant.now().toString().replace(':', '-') + ".txt");
            Files.writeString(file, report);
            return Component.literal("[Cad Benchmark] Готово: " + file.toAbsolutePath()
                    + " | средний FPS (секундные замеры): " + String.format(java.util.Locale.ROOT, "%.1f", average)
                    + " | фризы тика: " + tickStalls + " | кадров: " + frameIntervalSamples.size());
        } catch (IOException e) {
            CadOptimizerClient.LOGGER.error("Could not write benchmark report", e);
            return Component.literal("[Cad Benchmark] Не удалось сохранить отчёт: " + e.getMessage());
        }
    }

    public static Component status() {
        return Component.literal(running
                ? "[Cad Benchmark] Идёт тест; секундных замеров: " + fpsSamples.size()
                    + ", кадровых интервалов: " + frameIntervalSamples.size() + ", фризов тика: " + tickStalls
                : "[Cad Benchmark] Тест не запущен.");
    }

    private static String buildReport(long durationMs, double average, int p10, int min, long heapEnd, long gcDelta) {
        StringBuilder out = new StringBuilder();
        out.append("CAD OPTIMIZER BENCHMARK\n");
        out.append("Started: ").append(Instant.now().minusMillis(durationMs)).append('\n');
        out.append("Duration: ").append(durationMs).append(" ms\n");
        out.append("FPS average (1-second samples): ").append(String.format(java.util.Locale.ROOT, "%.2f", average)).append('\n');
        out.append("FPS P10 (1-second samples; coarse metric, not frame percentile): ").append(p10).append('\n');
        out.append("FPS minimum (1-second samples): ").append(min).append('\n');

        List<Long> intervals = new ArrayList<>(frameIntervalSamples);
        intervals.sort(Comparator.naturalOrder());
        out.append("\nFRAME PACING (CPU frame-start intervals; not GPU/display presentation timing)\n");
        out.append("Captured frame intervals: ").append(intervals.size()).append('\n');
        out.append("Average cadence FPS: ").append(String.format(java.util.Locale.ROOT, "%.2f", averageFps(intervals))).append('\n');
        out.append("Frame interval P50/P95/P99: ")
                .append(ms(percentileLong(intervals, 50))).append(" / ")
                .append(ms(percentileLong(intervals, 95))).append(" / ")
                .append(ms(percentileLong(intervals, 99))).append(" ms\n");
        out.append("1% low FPS (mean cadence of slowest 1% intervals): ")
                .append(String.format(java.util.Locale.ROOT, "%.2f", onePercentLow(intervals))).append('\n');

        List<Long> renderSorted = new ArrayList<>(renderCpuSamples);
        renderSorted.sort(Comparator.naturalOrder());
        out.append("\nRENDER LOOP CPU TIME (Minecraft.renderFrame execution)\n");
        out.append("Samples: ").append(renderSorted.size()).append('\n');
        out.append("CPU duration P50/P95/P99/max: ")
                .append(ms(percentileLong(renderSorted, 50))).append(" / ")
                .append(ms(percentileLong(renderSorted, 95))).append(" / ")
                .append(ms(percentileLong(renderSorted, 99))).append(" / ")
                .append(ms(renderSorted.isEmpty() ? 0L : renderSorted.get(renderSorted.size() - 1))).append(" ms\n");

        List<Long> worldSorted = new ArrayList<>(worldPassSamples);
        worldSorted.sort(Comparator.naturalOrder());
        out.append("\nWORLD RENDER PASS CPU INTERVAL\n");
        out.append("Samples: ").append(worldSorted.size()).append('\n');
        out.append("P50/P95/P99/max: ")
                .append(ms(percentileLong(worldSorted, 50))).append(" / ")
                .append(ms(percentileLong(worldSorted, 95))).append(" / ")
                .append(ms(percentileLong(worldSorted, 99))).append(" / ")
                .append(ms(worldSorted.isEmpty() ? 0L : worldSorted.get(worldSorted.size() - 1))).append(" ms\n");

        out.append("\nMAIN THREAD\n");
        out.append("Tick gaps >= 100 ms: ").append(tickStalls).append('\n');
        out.append("Longest main-thread tick gap: ").append(longestTickGapMs).append(" ms\n");
        out.append("\nMEMORY\n");
        out.append("Heap used at start: ").append(toMiB(heapAtStart)).append(" MiB\n");
        out.append("Heap used at end: ").append(toMiB(heapEnd)).append(" MiB\n");
        out.append("GC time during test: ").append(gcDelta).append(" ms (JVM cumulative delta)\n");

        out.append("\nFPS samples (one per second):\n");
        for (int i = 0; i < fpsSamples.size(); i++) {
            out.append(i + 1).append(": ").append(fpsSamples.get(i)).append('\n');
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

    private static double onePercentLow(List<Long> sortedAscending) {
        if (sortedAscending.isEmpty()) return 0.0;
        int slowCount = Math.max(1, (int) Math.ceil(sortedAscending.size() * 0.01));
        long sum = 0L;
        for (int i = sortedAscending.size() - slowCount; i < sortedAscending.size(); i++) {
            sum += sortedAscending.get(i);
        }
        double averageInterval = (double) sum / slowCount;
        return averageInterval <= 0.0 ? 0.0 : 1_000_000_000.0 / averageInterval;
    }

    private static double averageFps(List<Long> intervals) {
        if (intervals.isEmpty()) return 0.0;
        double average = intervals.stream().mapToLong(Long::longValue).average().orElse(0.0);
        return average <= 0.0 ? 0.0 : 1_000_000_000.0 / average;
    }

    private static double ms(long nanos) {
        return nanos / 1_000_000.0;
    }

    private static long percentileLong(List<Long> sorted, int percentile) {
        if (sorted.isEmpty()) return 0L;
        int index = Math.max(0, (int) Math.ceil(percentile / 100.0 * sorted.size()) - 1);
        return sorted.get(index);
    }

    private static int percentile(List<Integer> sorted, int percentile) {
        if (sorted.isEmpty()) return 0;
        int index = Math.max(0, (int) Math.ceil(percentile / 100.0 * sorted.size()) - 1);
        return sorted.get(index);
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
