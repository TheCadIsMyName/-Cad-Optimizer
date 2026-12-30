package com.cad.optimizer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class FpsHud {
    private FpsHud() {
    }

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.BOSS_BAR,
                Identifier.fromNamespaceAndPath(CadOptimizerClient.MOD_ID, "fps"),
                graphics -> {
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.player == null) {
                        return;
                    }

                    graphics.text(
                            minecraft.font,
                            "FPS: " + minecraft.getFps(),
                            6,
                            6,
                            0xFFFFFFFF
                    );
                }
        );
    }
}
