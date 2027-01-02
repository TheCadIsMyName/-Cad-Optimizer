package com.cad.optimizer.mixin;

import com.cad.optimizer.CadFrameProfiler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftFrameMixin {
    @Inject(method = "renderFrame(Z)V", at = @At("HEAD"))
    private void cad$beginFrame(boolean advanceGameTime, CallbackInfo ci) {
        CadFrameProfiler.beginFrame();
    }

    @Inject(method = "renderFrame(Z)V", at = @At("RETURN"))
    private void cad$endFrame(boolean advanceGameTime, CallbackInfo ci) {
        CadFrameProfiler.endFrame();
    }
}
