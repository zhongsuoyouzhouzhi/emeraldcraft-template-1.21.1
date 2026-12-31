package com.zhouzhi.emeraldcraft.feature.entity;

import com.zhouzhi.emeraldcraft.util.ComponentData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class EntityPauseManager {
    private static final String PAUSED_KEY = "PausedByGenesisEmeraldSword";
    private static final String START_TICK_KEY = "PausedStartTickByGenesisEmeraldSword";
    private static final String PREV_NO_AI_KEY = "PrevNoAiByGenesisEmeraldSword";
    private static final String PREV_NO_GRAVITY_KEY = "PrevNoGravityByGenesisEmeraldSword";

    private EntityPauseManager() {
    }

    public static void pauseEntities(Level level, Vec3 center, double radius, int time) {
        if (level.isClientSide()) {
            return;
        }
        long currentTick = level.getGameTime();
        AABB area = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, area);
        for (LivingEntity entity : entities) {
            if (entity instanceof Player) {
                continue;
            }
            boolean alreadyPaused = isPaused(entity);
            if (!alreadyPaused) {
                ComponentData.saveComponent(entity, PREV_NO_GRAVITY_KEY, entity.isNoGravity());
                if (entity instanceof Mob mob) {
                    ComponentData.saveComponent(entity, PREV_NO_AI_KEY, mob.isNoAi());
                    mob.setNoAi(true);
                    mob.setTarget(null);
                    mob.getNavigation().stop();
                } else {
                    stopBrain(entity);
                }
            }
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, entity.getX(), entity.getY() + 0.5, entity.getZ(),
                        16, 0.5, 1, 0.5, 0.5);
            }
            ComponentData.saveComponent(entity, PAUSED_KEY, true);
            ComponentData.saveComponent(entity, START_TICK_KEY, currentTick);
        }
    }

    public static void tickPausedEntity(ServerLevel level, LivingEntity livingEntity, long currentTick, int time) {
        if (livingEntity instanceof Player) {
            return;
        }
        long startTick = ComponentData.getOrCreateComponent(livingEntity, START_TICK_KEY, currentTick);
        if (currentTick - startTick >= (long) time * 20) {
            if (livingEntity instanceof Mob mob) {
                boolean previousNoAi = ComponentData.getOrCreateComponent(livingEntity, PREV_NO_AI_KEY, false);
                mob.setNoAi(previousNoAi);
            }
            boolean previousNoGravity = ComponentData.getOrCreateComponent(livingEntity, PREV_NO_GRAVITY_KEY, false);
            livingEntity.setNoGravity(previousNoGravity);
            ComponentData.saveComponent(livingEntity, PAUSED_KEY, false);
            ComponentData.saveComponent(livingEntity, START_TICK_KEY, 0L);
            ComponentData.saveComponent(livingEntity, PREV_NO_AI_KEY, false);
            ComponentData.saveComponent(livingEntity, PREV_NO_GRAVITY_KEY, false);
            return;
        }
        if (!(livingEntity instanceof Mob)) {
            stopBrain(livingEntity);
        }
    }

    public static boolean isPaused(LivingEntity entity) {
        return ComponentData.getOrCreateComponent(entity, PAUSED_KEY, false);
    }

    @SuppressWarnings("unchecked")
    private static void stopBrain(LivingEntity entity) {
        Brain<?> brain = entity.getBrain();
        if (brain == null) {
            return;
        }
        ((Brain<LivingEntity>) brain).stopAll((ServerLevel) entity.level(), entity);
        brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
        brain.eraseMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
        brain.eraseMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        brain.eraseMemory(MemoryModuleType.ANGRY_AT);
    }
}
