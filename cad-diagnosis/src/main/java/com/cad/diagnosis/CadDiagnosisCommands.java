package com.cad.diagnosis;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

public final class CadDiagnosisCommands {
    private CadDiagnosisCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("cdiag")
                        .then(ClientCommands.literal("report").executes(context -> {
                            var source = context.getSource();
                            source.sendFeedback(Component.literal(
                                    "Cad Diagnosis | FPS: " + source.getClient().getFps()
                                    + " | Heap: " + mb(CadDiagnosisSampler.getHeapUsedBytes())
                                    + " / " + mb(CadDiagnosisSampler.getHeapMaxBytes()) + " MB"
                                    + " | Last client tick gap: " + CadDiagnosisSampler.getLastTickGapMillis() + " ms"
                                    + " | GC count/time: " + CadDiagnosisSampler.getGcCollectionCount()
                                    + " / " + CadDiagnosisSampler.getGcCollectionTimeMillis() + " ms"
                            ));
                            source.sendFeedback(Component.literal(
                                    "Not measured yet: GPU load, CPU utilization, frame-time percentiles and per-mod costs."
                            ));
                            return Command.SINGLE_SUCCESS;
                        }))));
    }

    private static long mb(long bytes) { return bytes / (1024L * 1024L); }
}
