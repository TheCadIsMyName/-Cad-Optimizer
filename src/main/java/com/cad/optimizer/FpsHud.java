package com.cad.optimizer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class FpsHud {
    private FpsHud() {
    }

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.BOSS_BAR,
                Identifier.fromNamespaceAndPath(CadOptimizerClient.MOD_ID, "hud"),
                graphics -> {
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.player == null) {
                        return;
                    }

                    int y = 4;
                    if (CadConfig.showFps) {
                        graphics.fill(4, y, 82, y + 20, CadConfig.backgroundColor());
                        int green = 0xFF55C878;
                        int trunk = 0xFFB9824A;
                        graphics.fill(7, y + 4, 13, y + 6, green);
                        graphics.fill(5, y + 6, 11, y + 8, green);
                        graphics.fill(12, y + 6, 17, y + 8, green);
                        graphics.fill(8, y + 8, 15, y + 10, green);
                        graphics.fill(10, y + 9, 12, y + 17, trunk);
                        graphics.fill(8, y + 15, 14, y + 17, trunk);
                        graphics.text(minecraft.font, "FPS: " + minecraft.getFps(), 23, y + 6, 0xFFFFFFFF);
                        y += 23;
                    }

                    var player = minecraft.player;
                    if (CadConfig.showMovement && player.isSprinting()) {
                        String movement = player.isSwimming() ? "SWIM" : "SPRINT";
                        int width = minecraft.font.width(movement);
                        graphics.fill(4, y, 10 + width, y + 16, CadConfig.backgroundColor());
                        graphics.text(minecraft.font, Component.literal(movement), 7, y + 4, 0xFFFFFFFF);
                        y += 19;
                    }

                    if (CadConfig.showCoordinates) {
                        String coords = String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                                player.getX(), player.getY(), player.getZ());
                        int width = minecraft.font.width(coords);
                        graphics.fill(4, y, 10 + width, y + 16, CadConfig.backgroundColor());
                        graphics.text(minecraft.font, Component.literal(coords), 7, y + 4, 0xFFFFFFFF);
                    }
                }
        );
    }
}
