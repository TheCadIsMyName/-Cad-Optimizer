package com.cad.optimizer;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandSource;
import net.minecraft.network.chat.Component;

public final class CadDiagnostics {
    private CadDiagnostics() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(LiteralArgumentBuilder.<ClientCommandSource>literal("cad")
                        .then(LiteralArgumentBuilder.<ClientCommandSource>literal("diag")
                                .executes(context -> {
                                    Runtime runtime = Runtime.getRuntime();
                                    long used = runtime.totalMemory() - runtime.freeMemory();
                                    long allocated = runtime.totalMemory();
                                    long maximum = runtime.maxMemory();

                                    context.getSource().sendFeedback(Component.literal("§a[Cad Diagnostics] §fBasic runtime report"));
                                    context.getSource().sendFeedback(Component.literal("§eFPS: §f" + context.getSource().getClient().getFps()));
                                    context.getSource().sendFeedback(Component.literal("§eJava heap used: §f" + toMiB(used) + " MiB"));
                                    context.getSource().sendFeedback(Component.literal("§eHeap allocated: §f" + toMiB(allocated) + " MiB"));
                                    context.getSource().sendFeedback(Component.literal("§eHeap limit: §f" + toMiB(maximum) + " MiB"));
                                    context.getSource().sendFeedback(Component.literal("§7CPU/GPU bottleneck and lag cause: not measured yet"));
                                    return 1;
                                }))));
    }

    private static long toMiB(long bytes) {
        return bytes / (1024L * 1024L);
    }
}