package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import com.zhouzhi.emeraldcraft.procedures.net.Use;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 服务器每 tick 的实体收尾处理（暂停恢复 + 待处决）。
 * <p>
 * 性能：原来这里每 tick 对每个 level 扫两遍全区实体（{@code EntityPause.tickPausedEntities} 一遍、
 * {@code ShouldBeKilled} 一遍）。现在合并为一次遍历，并且先取一次 NBT 根标签，
 * 空标签（绝大多数实体）直接跳过，不再对每个实体重复取值/判断。
 */
public class TickListening {
    private static final String KEY_PAUSED = "PausedByGenesisEmeraldSword";
    private static final String KEY_SHOULD_BE_KILLED = "ShouldBeKilled";
    /**
     * 暂停时长（秒）
     */
    private static final int PAUSE_SECONDS = 10;

    @SubscribeEvent
    public void serverTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) {
            return;
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.isClientSide()) continue;
            final long currentTick = level.getGameTime();
            for (Entity entity : level.getEntities().getAll()) {
                if (!(entity instanceof LivingEntity livingEntity)) continue;
                final CompoundTag data = livingEntity.getPersistentData();
                // 没有任何标记的实体占绝大多数：一次 isEmpty 就跳过，不再做后续任何取值
                if (data.isEmpty()) continue;
                if (data.getBoolean(KEY_PAUSED)) {
                    Use.EntityPause.tickPausedEntity(level, livingEntity, currentTick, PAUSE_SECONDS);
                }
                if (data.getBoolean(KEY_SHOULD_BE_KILLED)) {
                    finishKill(livingEntity);
                }
            }
        }
    }

    /**
     * 补刀：把被标记为「必死」但仍活着的生物杀掉。
     */
    private static void finishKill(LivingEntity livingEntity) {
        if (livingEntity.getHealth() <= 0) return;
        if (!(livingEntity instanceof Player)) {
            livingEntity.setHealth(0);
        }
        livingEntity.setInvulnerable(false);
        livingEntity.hurt(livingEntity.damageSources().genericKill(), Float.MAX_VALUE);
        if (livingEntity.getHealth() <= 0) {
            TagChange.saveComponent(livingEntity, KEY_SHOULD_BE_KILLED, false);
        }
    }
}
