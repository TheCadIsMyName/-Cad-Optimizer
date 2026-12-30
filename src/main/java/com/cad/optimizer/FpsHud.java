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

                    // 75% transparent background (25% opacity).
                    graphics.fill(4, 4, 82, 24, 0x40000000);

                    // Small pixel-style palm tree icon.
                    int green = 0xFF55C878;
                    int trunk = 0xFFB9824A;
                    graphics.fill(7, 8, 13, 10, green);
                    graphics.fill(5, 10, 11, 12, green);
                    graphics.fill(12, 10, 17, 12, green);
                    graphics.fill(8, 12, 15, 14, green);
                    graphics.fill(10, 13, 12, 21, trunk);
                    graphics.fill(8, 19, 14, 21, trunk);

                    graphics.text(
                            minecraft.font,
                            "FPS: " + minecraft.getFps(),
                            23,
                            10,
                            0xFFFFFFFF
                    );
                }
        );
    }
}
