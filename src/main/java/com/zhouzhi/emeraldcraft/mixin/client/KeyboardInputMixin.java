package com.zhouzhi.emeraldcraft.mixin.client;

import com.zhouzhi.emeraldcraft.client.ChaosClientState;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void emeraldcraft$scrambleMovement(boolean slowDown, float slowFactor, CallbackInfo ci) {
        if (!ChaosClientState.isChaosActive()) {
            return;
        }
        KeyboardInput input = (KeyboardInput) (Object) this;
        boolean up = input.up;
        input.up = input.down;
        input.down = up;
        boolean left = input.left;
        input.left = input.right;
        input.right = left;
    }
}
