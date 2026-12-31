package com.cad.optimizer;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

public final class CadDiagnostics {
    private CadDiagnostics() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("cad")
                        .then(ClientCommands.literal("diag")
                                .executes(context -> {
                                    Runtime runtime = Runtime.getRuntime();
                                    long used = runtime.totalMemory() - runtime.freeMemory();
                                    long allocated = runtime.totalMemory();
                                    long maximum = runtime.maxMemory();

                                    FabricClientCommandSource source = context.getSource();
                                    source.sendFeedback(Component.literal("§a[Cad Diagnostics] §fBasic runtime report"));
                                    source.sendFeedback(Component.literal("§eFPS: §f" + source.getClient().getFps()));
                                    source.sendFeedback(Component.literal("§eJava heap used: §f" + toMiB(used) + " MiB"));
                                    source.sendFeedback(Component.literal("§eHeap allocated: §f" + toMiB(allocated) + " MiB"));
                                    source.sendFeedback(Component.literal("§eHeap limit: §f" + toMiB(maximum) + " MiB"));
                                    source.sendFeedback(Component.literal("§7CPU/GPU bottleneck and lag cause: not measured yet"));
                                    return 1;
                                }))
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
                                        })))));
    }

    private static long toMiB(long bytes) {
        return bytes / (1024L * 1024L);
    }
}
