package com.cad.optimizer;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CadOptimizerClient implements ClientModInitializer {
    public static final String MOD_ID = "cad_optimizer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        CadConfig.load();
        OxygenAccess.register();
        CadPvp.register();
        FpsHud.register();
        CadDiagnostics.register();
        CadLoadDiagnostics.register();
        CadBenchmark.register();
        CadFrameProfiler.register();
        LOGGER.info("Cad Optimizer initialized.");
    }
}
