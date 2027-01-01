package com.zhouzhi.emeraldcraft.listening;


import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class ArmorVisualListening {
    private static final int INTERVAL = 3;
    private static final int ACCENT_INTERVAL = 45;
    private static final double SPREAD = 0.42D;

    @SubscribeEvent
    public void serverTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) return;
        long tick = event.getServer().getTickCount();
        if (tick % INTERVAL != 0) return;
        boolean accent = tick % ACCENT_INTERVAL == 0;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            if (ArmorUtils.GenesisArmorNumber(player) == 4) {
                emit(level, player, ParticleTypes.END_ROD, 2, 0.0D);
                if (accent) emit(level, player, ParticleTypes.HAPPY_VILLAGER, 1, 0.0D);
            } else if (ArmorUtils.InfernoArmorNumber(player) == 4) {
                emit(level, player, ParticleTypes.SMALL_FLAME, 2, 0.005D);
                if (accent) emit(level, player, ParticleTypes.FLAME, 1, 0.005D);
            } else if (ArmorUtils.OblivionArmorNumber(player) == 4) {
                emit(level, player, ParticleTypes.PORTAL, 2, 0.01D);
                if (accent) emit(level, player, ParticleTypes.ASH, 1, 0.0D);
            } else if (ArmorUtils.SingularityArmorNumber(player) == 4) {
                emit(level, player, ParticleTypes.PORTAL, 2, 0.01D);
                if (accent) emit(level, player, ParticleTypes.REVERSE_PORTAL, 1, 0.02D);
            }
        }
    }

    private static void emit(ServerLevel level, ServerPlayer player, SimpleParticleType type, int count, double speed) {
        double height = player.getBbHeight();
        level.sendParticles(type,
                player.getX(), player.getY() + height * 0.5D, player.getZ(),
                count, SPREAD, height * 0.5D, SPREAD, speed);
    }
}
