package com.zhouzhi.emeraldcraft.mixin.client;

import com.zhouzhi.emeraldcraft.client.ChaosClientState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow
    private boolean startAttack() {
        return false;
    }

    @Shadow
    private void startUseItem() {
    }

    @Unique
    private static boolean emeraldcraft$swapping;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$swapAttackForUse(CallbackInfoReturnable<Boolean> cir) {
        if (emeraldcraft$swapping || !ChaosClientState.isChaosActive()) {
            return;
        }
        emeraldcraft$swapping = true;
        try {
            this.startUseItem();
        } finally {
            emeraldcraft$swapping = false;
        }
        cir.setReturnValue(false);
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$swapUseForAttack(CallbackInfo ci) {
        if (emeraldcraft$swapping || !ChaosClientState.isChaosActive()) {
            return;
        }
        emeraldcraft$swapping = true;
        try {
            this.startAttack();
        } finally {
            emeraldcraft$swapping = false;
        }
        ci.cancel();
    }
}
