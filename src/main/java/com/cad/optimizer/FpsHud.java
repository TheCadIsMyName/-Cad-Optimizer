package com.cad.optimizer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class FpsHud {
    private FpsHud() {}
    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR,
                Identifier.fromNamespaceAndPath(CadOptimizerClient.MOD_ID, "hud"), graphics -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            if (CadConfig.showFps) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(CadConfig.fpsX, CadConfig.fpsY);
                graphics.pose().scale(CadConfig.fpsScale / 100.0f, CadConfig.fpsScale / 100.0f);
                graphics.fill(0, 0, 78, 20, CadConfig.backgroundColor());
                int green = 0xFF55C878, trunk = 0xFFB9824A;
                graphics.fill(3, 4, 9, 6, green); graphics.fill(1, 6, 7, 8, green);
                graphics.fill(8, 6, 13, 8, green); graphics.fill(4, 8, 11, 10, green);
                graphics.fill(6, 9, 8, 17, trunk); graphics.fill(4, 15, 10, 17, trunk);
                graphics.text(mc.font, "FPS: " + mc.getFps(), 19, 6, 0xFFFFFFFF);
                graphics.pose().popMatrix();
            }
            var player = mc.player;
            if (CadConfig.showMovement && (player.isSprinting() || player.isSwimming())) {
                String movement = player.isSwimming() ? "SWIM" : "SPRINT";
                graphics.pose().pushMatrix();
                graphics.pose().translate(CadConfig.movementX, CadConfig.movementY);
                graphics.pose().scale(CadConfig.movementScale / 100.0f, CadConfig.movementScale / 100.0f);
                int width = mc.font.width(movement);
                graphics.fill(0, 0, 6 + width, 16, CadConfig.backgroundColor());
                graphics.text(mc.font, Component.literal(movement), 3, 4, 0xFFFFFFFF);
                graphics.pose().popMatrix();
            }
            if (CadConfig.showCoordinates) {
                String coords = String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ());
                graphics.pose().pushMatrix();
                graphics.pose().translate(CadConfig.coordinatesX, CadConfig.coordinatesY);
                graphics.pose().scale(CadConfig.coordinatesScale / 100.0f, CadConfig.coordinatesScale / 100.0f);
                int width = mc.font.width(coords);
                graphics.fill(0, 0, 6 + width, 16, CadConfig.backgroundColor());
                graphics.text(mc.font, Component.literal(coords), 3, 4, 0xFFFFFFFF);
                graphics.pose().popMatrix();
            }
        });
    }
}