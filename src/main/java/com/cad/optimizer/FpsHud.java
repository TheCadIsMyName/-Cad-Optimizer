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
            if (!CadConfig.enabled || mc.player == null) return;
            if (CadConfig.showFps) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(CadConfig.fpsX, CadConfig.fpsY);
                graphics.pose().scale(CadConfig.fpsScale / 100.0f, CadConfig.fpsScale / 100.0f);
                String fpsText = "FPS: " + mc.getFps();
                int fpsBackgroundWidth = mc.font.width(fpsText) + 10;
                graphics.fill(0, 0, fpsBackgroundWidth, 20, CadConfig.backgroundColor());
                graphics.text(mc.font, fpsText, 5, 6, 0xFFFFFFFF);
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
            if (CadConfig.showSpeed) {
                // Entity velocity is measured in blocks per tick; convert to blocks per second.
                var velocity = player.getDeltaMovement();
                double blocksPerSecond = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0;
                String speed = String.format(java.util.Locale.ROOT, "Speed: %.1f blocks/s", blocksPerSecond);
                graphics.pose().pushMatrix();
                graphics.pose().translate(CadConfig.speedX, CadConfig.speedY);
                graphics.pose().scale(CadConfig.speedScale / 100.0f, CadConfig.speedScale / 100.0f);
                int speedWidth = mc.font.width(speed);
                graphics.fill(0, 0, speedWidth + 6, 16, CadConfig.backgroundColor());
                graphics.text(mc.font, Component.literal(speed), 3, 4, 0xFFFFFFFF);
                graphics.pose().popMatrix();
            }
            if (CadConfig.showPing && mc.getConnection() != null) {
                var playerInfo = mc.getConnection().getPlayerInfo(player.getUUID());
                if (playerInfo != null) {
                    String ping = "Ping: " + Math.max(0, playerInfo.getLatency()) + " ms";
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(CadConfig.pingX, CadConfig.pingY);
                    graphics.pose().scale(CadConfig.pingScale / 100.0f, CadConfig.pingScale / 100.0f);
                    int pingWidth = mc.font.width(ping);
                    graphics.fill(0, 0, pingWidth + 6, 16, CadConfig.backgroundColor());
                    graphics.text(mc.font, Component.literal(ping), 3, 4, 0xFFFFFFFF);
                    graphics.pose().popMatrix();
                }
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