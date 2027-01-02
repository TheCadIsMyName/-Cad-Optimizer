package com.cad.optimizer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputConstants;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class OxygenAccess {
    private static KeyMapping openSettings;

    private OxygenAccess() {}

    public static void register() {
        openSettings = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.cad_optimizer.open_settings",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.cad_optimizer"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettings.consumeClick()) {
                if (client.screen == null || client.screen instanceof CadConfigScreen) {
                    client.setScreen(new CadConfigScreen(client.screen));
                }
            }
        });
    }
}
