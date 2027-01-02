package com.cad.optimizer.mixin;

import com.cad.optimizer.CadLoadDiagnostics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftScreenMixin {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void cad$trackScreenChange(Screen screen, CallbackInfo ci) {
        CadLoadDiagnostics.onScreenChanged(screen);
    }
}
