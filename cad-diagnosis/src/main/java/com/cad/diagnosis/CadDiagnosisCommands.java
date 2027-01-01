package com.cad.diagnosis;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

public final class CadDiagnosisCommands {
    private CadDiagnosisCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("cdiag")
                        .then(ClientCommandManager.literal("report").executes(context -> {
                            var client = net.minecraft.client.MinecraftClient.getInstance();
                            context.getSource().sendFeedback(Text.literal(
                                    "Cad Diagnosis | FPS: " + client.getCurrentFps()
                                    + " | Heap: " + mb(CadDiagnosisSampler.getHeapUsedBytes())
                                    + " / " + mb(CadDiagnosisSampler.getHeapMaxBytes()) + " MB"
                                    + " | Last client tick gap: " + CadDiagnosisSampler.getLastTickGapMillis() + " ms"
                                    + " | GC count/time: " + CadDiagnosisSampler.getGcCollectionCount()
                                    + " / " + CadDiagnosisSampler.getGcCollectionTimeMillis() + " ms"
                            ));
                            context.getSource().sendFeedback(Text.literal(
                                    "Not measured yet: GPU load, CPU utilization, frame-time percentiles and per-mod costs."
                            ));
                            return Command.SINGLE_SUCCESS;
                        }))));
    }

    private static long mb(long bytes) { return bytes / (1024L * 1024L); }
}
