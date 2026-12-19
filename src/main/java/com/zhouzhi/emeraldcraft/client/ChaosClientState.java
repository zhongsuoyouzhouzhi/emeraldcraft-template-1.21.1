package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import net.minecraft.client.Minecraft;

public final class ChaosClientState {
    private ChaosClientState() {
    }

    public static boolean isChaosActive() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.player.hasEffect(ModMobEffects.CHAOS);
    }
}
