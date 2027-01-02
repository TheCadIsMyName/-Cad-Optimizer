package com.cad.optimizer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

/**
 * Applies the safe vanilla brightness part of PvP mode.
 * Fire, totem and particle rendering are intentionally handled separately
 * because they require version-specific renderer hooks and independent tests.
 */
public final class CadPvp {
    private static Double originalGamma;
    private static boolean changedGamma;

    private CadPvp() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(CadPvp::tick);
    }

    private static void tick(Minecraft client) {
        if (client.options == null) return;

        if (!CadConfig.enabled) {
            if (changedGamma && originalGamma != null) {
                client.options.gamma().set(originalGamma);
                originalGamma = null;
                changedGamma = false;
            }
            return;
        }

        boolean shouldBrighten = CadConfig.pvpMode && CadConfig.brighterWorld;
        if (shouldBrighten) {
            if (!changedGamma) {
                originalGamma = client.options.gamma().get();
                changedGamma = true;
            }
            if (Math.abs(client.options.gamma().get() - CadConfig.brightnessPercent / 100.0) > 0.001) {
                client.options.gamma().set(CadConfig.brightnessPercent / 100.0);
            }
        } else if (changedGamma && originalGamma != null) {
            client.options.gamma().set(originalGamma);
            originalGamma = null;
            changedGamma = false;
        }
    }
}
