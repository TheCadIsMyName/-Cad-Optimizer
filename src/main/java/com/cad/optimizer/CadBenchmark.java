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
    private static final List<Integer> fpsSamples = new ArrayList<>();
    private static final List<Long> worldPassSamples = new ArrayList<>();
    private static boolean running;
    private static long startedAt;
    private static long lastTickAt;
    private static long lastSampleAt;
    private static long lastGcMillis;
    private static long gcMillisAtStart;
    private static long heapAtStart;
    private static int tickStalls;
    private static long longestTickGapMs;

    private CadBenchmark() {}

    public static boolean isRunning() { return running; }

    public static void recordWorldPassSample(long nanos) {
        if (running && worldPassSamples.size() < 18_000) worldPassSamples.add(nanos);
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!running) return;
            long now = System.nanoTime();
            if (lastTickAt != 0) {
                long gap = now - lastTickAt;
                if (gap >= STALL_THRESHOLD_NS) {
                    tickStalls++;
                    longestTickGapMs = Math.max(longestTickGapMs, gap / 1_000_000L);
                }
            }
            lastTickAt = now;

            long gcNow = totalGcMillis();
            if (gcNow - lastGcMillis >= 100) {
                // GC time is tracked cumulatively and summarized when the test ends.
            }
            lastGcMillis = gcNow;

            if (now - lastSampleAt >= SAMPLE_INTERVAL_NS) {
                fpsSamples.add(client.getFps());
                lastSampleAt = now;
            }
        });
    }

    public static Component start() {
        if (running) return Component.literal("[Cad Benchmark] Тест уже запущен.");
        fpsSamples.clear();
        worldPassSamples.clear();
        tickStalls = 0;
        longestTickGapMs = 0;
        startedAt = System.nanoTime();
        lastTickAt = 0;
        lastSampleAt = startedAt;
        heapAtStart = usedHeap();
        gcMillisAtStart = totalGcMillis();
        lastGcMillis = gcMillisAtStart;
        running = true;
        return Component.literal("[Cad Benchmark] Тест начат. Играй как обычно; остановка: /cad bench stop");
    }

    public static Component stop() {
        if (!running) return Component.literal("[Cad Benchmark] Нет активного теста.");
        running = false;
        long durationMs = (System.nanoTime() - startedAt) / 1_000_000L;
        long heapEnd = usedHeap();
        long gcDelta = Math.max(0, totalGcMillis() - gcMillisAtStart);
        List<Integer> sorted = new ArrayList<>(fpsSamples);
        sorted.sort(Comparator.naturalOrder());
        double average = fpsSamples.stream().mapToInt(Integer::intValue).average().orElse(0);
        int p10 = percentile(sorted, 10);
        int min = sorted.isEmpty() ? 0 : sorted.get(0);
        String report = buildReport(durationMs, average, p10, min, heapEnd, gcDelta);
        try {
            Path dir = net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("cad-optimizer-reports");
            Files.createDirectories(dir);
            Path file = dir.resolve("benchmark-" + Instant.now().toString().replace(':', '-') + ".txt");
            Files.writeString(file, report);
            return Component.literal("[Cad Benchmark] Готово: " + file.toAbsolutePath()
                    + " | средний FPS: " + String.format(java.util.Locale.ROOT, "%.1f", average)
                    + " | P10 FPS: " + p10 + " | фризы тика: " + tickStalls);
        } catch (IOException e) {
            CadOptimizerClient.LOGGER.error("Could not write benchmark report", e);
            return Component.literal("[Cad Benchmark] Не удалось сохранить отчёт: " + e.getMessage());
        }
    }

    public static Component status() {
        return Component.literal(running
                ? "[Cad Benchmark] Идёт тест; секундных замеров: " + fpsSamples.size() + ", фризов тика: " + tickStalls
                : "[Cad Benchmark] Тест не запущен.");
    }

    private static String buildReport(long durationMs, double average, int p10, int min, long heapEnd, long gcDelta) {
        StringBuilder out = new StringBuilder();
        out.append("CAD OPTIMIZER BENCHMARK\n");
        out.append("Started: ").append(Instant.now().minusMillis(durationMs)).append('\n');
        out.append("Duration: ").append(durationMs).append(" ms\n");
        out.append("FPS average (1-second samples): ").append(String.format(java.util.Locale.ROOT, "%.2f", average)).append('\n');
        out.append("FPS P10 (1-second samples; not true frame-time 1% low): ").append(p10).append('\n');
        out.append("FPS minimum (1-second samples): ").append(min).append('\n');
        out.append("Main-thread tick gaps >= 100 ms: ").append(tickStalls).append('\n');
        List<Long> renderSorted = new ArrayList<>(worldPassSamples);
        renderSorted.sort(Comparator.naturalOrder());
        out.append("World render-pass CPU time samples: ").append(renderSorted.size()).append('\n');
        out.append("World render-pass CPU time P50/P95/P99: ")
                .append(percentileLong(renderSorted, 50) / 1_000_000.0).append(" / ")
                .append(percentileLong(renderSorted, 95) / 1_000_000.0).append(" / ")
                .append(percentileLong(renderSorted, 99) / 1_000_000.0).append(" ms\n");
        out.append("World render-pass CPU time max: ")
                .append(renderSorted.isEmpty() ? 0 : renderSorted.get(renderSorted.size() - 1) / 1_000_000.0).append(" ms\n");
        out.append("Longest main-thread tick gap: ").append(longestTickGapMs).append(" ms\n");
        out.append("Heap used at start: ").append(toMiB(heapAtStart)).append(" MiB\n");
        out.append("Heap used at end: ").append(toMiB(heapEnd)).append(" MiB\n");
        out.append("GC time during test: ").append(gcDelta).append(" ms (JVM-reported cumulative delta)\n");
        out.append("\nFPS samples (one per second):\n");
        for (int i = 0; i < fpsSamples.size(); i++) out.append(i + 1).append(": ").append(fpsSamples.get(i)).append('\n');
        out.append("\nLimitations: world render-pass values are CPU wall-clock intervals between Fabric START_MAIN and AFTER_RENDER_PASS. ");
        out.append("They are not full-frame frametime and do not measure GPU completion/utilization. ");
        out.append("FPS P10 is still based on one-second FPS samples, not true frame-time 1% low. ");
        out.append("Compare runs only with the same world, location, settings, render distance, and test duration.\n");
        return out.toString();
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
        long total = 0;
        for (GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long time = bean.getCollectionTime();
            if (time > 0) total += time;
        }
        return total;
    }

    private static long toMiB(long bytes) {
        return bytes / (1024L * 1024L);
    }
}
