package com.cad.optimizer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;

public final class OxygenAccess {
    private static KeyMapping openSettings;

    private OxygenAccess() {}

    public static void register() {
        openSettings = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.cad_optimizer.open_settings",
                InputConstants.KEY_O,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettings.consumeClick()) {
                if (client.player != null) {
                    client.gui.setScreen(new CadConfigScreen(null));
                }
            }
        });
    }
}
