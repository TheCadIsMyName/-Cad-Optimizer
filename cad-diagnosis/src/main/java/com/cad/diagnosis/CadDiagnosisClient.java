package com.cad.diagnosis;

import net.fabricmc.api.ClientModInitializer;

public final class CadDiagnosisClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CadDiagnosisCommands.register();
        CadDiagnosisSampler.start();
    }
}
