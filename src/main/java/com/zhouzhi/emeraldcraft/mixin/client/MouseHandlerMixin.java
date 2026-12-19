package com.zhouzhi.emeraldcraft.mixin.client;

import com.zhouzhi.emeraldcraft.client.ChaosClientState;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void emeraldcraft$invertLook(double movementTime, CallbackInfo ci) {
        if (!ChaosClientState.isChaosActive()) {
            return;
        }
        this.accumulatedDX = -this.accumulatedDX;
        this.accumulatedDY = -this.accumulatedDY;
    }
}
