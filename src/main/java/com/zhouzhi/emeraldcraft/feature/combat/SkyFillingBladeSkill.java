package com.zhouzhi.emeraldcraft.feature.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class SkyFillingBladeSkill {
    private SkyFillingBladeSkill() {
    }

    public static void SkyFillingBladeSpecialSkill2(Entity sourceEntity, float damage, double radius) {
        if (sourceEntity == null || sourceEntity.getCommandSenderWorld().isClientSide()) {
            return;
        }
        Level level = sourceEntity.getCommandSenderWorld();
        AABB area = new AABB(
                sourceEntity.getX() - radius, sourceEntity.getY() - radius, sourceEntity.getZ() - radius,
                sourceEntity.getX() + radius, sourceEntity.getY() + radius, sourceEntity.getZ() + radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (target == sourceEntity) {
                continue;
            }
            spawnLightningAtEntity(target);
            if (damage > 0) {
                target.hurt(level.damageSources().magic(), damage);
                if (sourceEntity instanceof Player player) {
                    target.hurt(level.damageSources().playerAttack(player), damage);
                } else if (sourceEntity instanceof LivingEntity living) {
                    target.hurt(level.damageSources().mobAttack(living), damage);
                }
            }
        }
        spawnLightningAtPosition(level, sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ());
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ(),
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 5.0F, 1.0F);
            serverLevel.playSound(null, sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ(),
                    SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 1.0F, 1.0F);
        }
    }

    private static void spawnLightningAtEntity(LivingEntity entity) {
        if (entity.getCommandSenderWorld() instanceof ServerLevel serverLevel) {
            LightningBolt lightning = new LightningBolt(EntityType.LIGHTNING_BOLT, serverLevel);
            lightning.moveTo(entity.getX(), entity.getY(), entity.getZ());
            lightning.setVisualOnly(false);
            lightning.setCause(entity instanceof Player player ? (ServerPlayer) player : null);
            serverLevel.addFreshEntity(lightning);
        }
    }

    private static void spawnLightningAtPosition(Level level, double x, double y, double z) {
        if (level instanceof ServerLevel serverLevel) {
            LightningBolt lightning = new LightningBolt(EntityType.LIGHTNING_BOLT, serverLevel);
            lightning.moveTo(x, y, z);
            lightning.setVisualOnly(true);
            serverLevel.addFreshEntity(lightning);
        }
    }
}
