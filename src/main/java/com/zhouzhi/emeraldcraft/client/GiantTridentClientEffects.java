package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID, value = Dist.CLIENT)
public final class GiantTridentClientEffects {
    private static volatile long shakeStartMillis;
    private static volatile long shakeEndMillis;
    private static volatile float shakeAmplitude;

    private GiantTridentClientEffects() {
    }

    public static synchronized void shake(int durationTicks, float amplitude) {
        long now = System.currentTimeMillis();
        if (now < shakeEndMillis && amplitude <= currentAmplitude(now)) {
            return;
        }
        shakeStartMillis = now;
        shakeEndMillis = now + Math.max(1, durationTicks) * 50L;
        shakeAmplitude = amplitude;
    }

    private static float currentAmplitude(long now) {
        if (now >= shakeEndMillis) {
            return 0.0F;
        }
        long total = Math.max(1L, shakeEndMillis - shakeStartMillis);
        float progress = Math.max(0.0F, Math.min(1.0F, (now - shakeStartMillis) / (float) total));
        return shakeAmplitude * (1.0F - progress);
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        long now = System.currentTimeMillis();
        float amplitude = currentAmplitude(now);
        if (amplitude <= 0.0F) {
            return;
        }
        double seconds = now * 0.001D;
        event.setYaw(event.getYaw() + (float) (Math.sin(seconds * 43.0D) * amplitude));
        event.setPitch(event.getPitch() + (float) (Math.cos(seconds * 51.0D) * amplitude * 0.7D));
        event.setRoll(event.getRoll() + (float) (Math.sin(seconds * 37.0D) * amplitude * 0.8D));
    }
}
