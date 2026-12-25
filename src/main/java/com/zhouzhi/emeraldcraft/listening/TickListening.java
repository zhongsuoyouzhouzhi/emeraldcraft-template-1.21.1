package com.zhouzhi.emeraldcraft.listening;


import com.zhouzhi.emeraldcraft.feature.entity.EntityPauseManager;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.world.InfernoTerrain;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class TickListening {
    private static final String KEY_PAUSED = "PausedByGenesisEmeraldSword";
    private static final String KEY_SHOULD_BE_KILLED = "ShouldBeKilled";
    private static final int PAUSE_SECONDS = 10;

    @SubscribeEvent
    public void serverTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) {
            return;
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.isClientSide()) continue;
            InfernoTerrain.processQueuedConversion(level, 3000);
            final long currentTick = level.getGameTime();
            for (Entity entity : level.getEntities().getAll()) {
                if (!(entity instanceof LivingEntity livingEntity)) continue;
                final CompoundTag data = livingEntity.getPersistentData();
                if (data.isEmpty()) continue;
                if (data.getBoolean(KEY_PAUSED)) {
                    EntityPauseManager.tickPausedEntity(level, livingEntity, currentTick, PAUSE_SECONDS);
                }
                if (data.getBoolean(KEY_SHOULD_BE_KILLED)) {
                    finishKill(livingEntity);
                }
            }
        }
    }

    private static void finishKill(LivingEntity livingEntity) {
        if (livingEntity.getHealth() <= 0) return;
        if (!(livingEntity instanceof Player)) {
            livingEntity.setHealth(0);
        }
        livingEntity.setInvulnerable(false);
        livingEntity.hurt(livingEntity.damageSources().genericKill(), Float.MAX_VALUE);
        if (livingEntity.getHealth() <= 0) {
            ComponentData.saveComponent(livingEntity, KEY_SHOULD_BE_KILLED, false);
        }
    }
}
