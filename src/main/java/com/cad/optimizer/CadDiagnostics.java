package com.cad.optimizer;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Locale;

public final class CadDiagnostics {
    private CadDiagnostics() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("cad")
                        .then(ClientCommands.literal("diag")
                                .executes(context -> {
                                    sendSummary(context.getSource());
                                    return 1;
                                })
                                .then(ClientCommands.literal("save")
                                        .executes(context -> {
                                            saveReport(context.getSource());
                                            return 1;
                                        })))
                        .then(ClientCommands.literal("bench")
                                .then(ClientCommands.literal("start")
                                        .executes(context -> {
                                            context.getSource().sendFeedback(CadBenchmark.start());
                                            return 1;
                                        }))
                                .then(ClientCommands.literal("stop")
                                        .executes(context -> {
                                            context.getSource().sendFeedback(CadBenchmark.stop());
                                            return 1;
                                        }))
                                .then(ClientCommands.literal("status")
                                        .executes(context -> {
                                            context.getSource().sendFeedback(CadBenchmark.status());
                                            return 1;
                                        })))
                        .then(ClientCommands.literal("setup")
                                .executes(context -> {
                                    CadAdaptiveSetup.report(context.getSource().getClient(), context.getSource()::sendFeedback);
                                    return 1;
                                }))
                        .then(ClientCommands.literal("settings")
                                .executes(context -> {
                                    var client = context.getSource().getClient();
                                    client.gui.setScreen(new CadConfigScreen(client.screen));
                                    return 1;
                                }))));
    }

    private static void sendSummary(FabricClientCommandSource source) {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        source.sendFeedback(Component.literal("§a[Cad Diagnostics] §fRuntime snapshot"));
        source.sendFeedback(Component.literal("§eFPS: §f" + source.getClient().getFps()));
        double heapPercent = runtime.maxMemory() > 0L ? used * 100.0 / runtime.maxMemory() : 0.0;
        source.sendFeedback(Component.literal("§eHeap used / allocated / limit: §f"
                + toMiB(used) + " / " + toMiB(runtime.totalMemory()) + " / " + toMiB(runtime.maxMemory()) + " MiB"
                + " (" + String.format(Locale.ROOT, "%.1f", heapPercent) + "% used)"));
        if (heapPercent >= 90.0) {
            source.sendFeedback(Component.literal("§c[Cad] Heap pressure: CRITICAL — почти исчерпан лимит памяти JVM."));
        } else if (heapPercent >= 80.0) {
            source.sendFeedback(Component.literal("§e[Cad] Heap pressure: HIGH — мало свободного места в heap."));
        }
        source.sendFeedback(Component.literal("§eLogical CPU processors: §f" + runtime.availableProcessors()));
        source.sendFeedback(Component.literal("§eLoaded mods: §f" + FabricLoader.getInstance().getAllMods().size()));
        source.sendFeedback(Component.literal("§7GPU utilization and per-frame GPU time: not exposed by this report"));
        source.sendFeedback(Component.literal("§7Use /cad diag save to create a detailed report for analysis."));
    }

    private static void saveReport(FabricClientCommandSource source) {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        StringBuilder out = new StringBuilder();
        out.append("CAD DIAGNOSTICS REPORT\n");
        out.append("Created: ").append(Instant.now()).append('\n');
        out.append("\nSYSTEM\n");
        out.append("OS: ").append(System.getProperty("os.name", "unknown")).append(' ')
                .append(System.getProperty("os.version", "unknown")).append('\n');
        out.append("Architecture: ").append(System.getProperty("os.arch", "unknown")).append('\n');
        out.append("Java: ").append(System.getProperty("java.version", "unknown")).append('\n');
        out.append("Logical processors reported by JVM: ").append(runtime.availableProcessors()).append('\n');
        out.append("\nRUNTIME\n");
        out.append("FPS snapshot: ").append(source.getClient().getFps()).append('\n');
        out.append("Heap used: ").append(toMiB(used)).append(" MiB\n");
        out.append("Heap allocated: ").append(toMiB(runtime.totalMemory())).append(" MiB\n");
        out.append("Heap limit: ").append(toMiB(runtime.maxMemory())).append(" MiB\n");
        double heapPercent = runtime.maxMemory() > 0L ? used * 100.0 / runtime.maxMemory() : 0.0;
        out.append("Heap used percentage: ").append(String.format(Locale.ROOT, "%.1f", heapPercent)).append("%\n");
        out.append("Heap pressure assessment: ").append(heapPercent >= 90.0 ? "CRITICAL" : heapPercent >= 80.0 ? "HIGH" : heapPercent >= 65.0 ? "MODERATE" : "LOW").append('\n');
        out.append("Assessment note: high heap usage can increase GC pressure, but does not by itself prove the cause of a frame drop.\n");
        long gcCount = 0;
        long gcMillis = 0;
        for (GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
            if (bean.getCollectionCount() > 0) gcCount += bean.getCollectionCount();
            if (bean.getCollectionTime() > 0) gcMillis += bean.getCollectionTime();
        }
        out.append("GC count (JVM cumulative): ").append(gcCount).append('\n');
        out.append("GC time (JVM cumulative): ").append(gcMillis).append(" ms\n");
        out.append("\nLOADED MODS\n");
        FabricLoader.getInstance().getAllMods().stream()
                .sorted((a, b) -> a.getMetadata().getId().compareToIgnoreCase(b.getMetadata().getId()))
                .forEach(mod -> out.append(mod.getMetadata().getId()).append(" : ")
                        .append(mod.getMetadata().getVersion().getFriendlyString()).append('\n'));
        out.append("\nMEASUREMENT LIMITATIONS\n");
        out.append("This snapshot does not measure GPU utilization, GPU frame time, per-mod execution cost, ");
        out.append("or true frame-time percentiles. Heap and GC values are JVM-wide cumulative/current values.\n");
        try {
            Path dir = FabricLoader.getInstance().getGameDir().resolve("cad-optimizer-reports");
            Files.createDirectories(dir);
            Path file = dir.resolve("diagnostics-" + Instant.now().toString().replace(':', '-') + ".txt");
            Files.writeString(file, out.toString());
            source.sendFeedback(Component.literal("§a[Cad Diagnostics] §fReport saved: " + file.toAbsolutePath()));
        } catch (IOException e) {
            CadOptimizerClient.LOGGER.error("Could not write diagnostics report", e);
            source.sendFeedback(Component.literal("§c[Cad Diagnostics] Could not save report: " + e.getMessage()));
        }
    }

    private static long toMiB(long bytes) {
        return bytes / (1024L * 1024L);
    }
}
