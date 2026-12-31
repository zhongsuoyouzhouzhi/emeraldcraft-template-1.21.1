package com.zhouzhi.emeraldcraft.util.entity;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class EntityEffectUtils {
    private EntityEffectUtils() {
    }

    public static int getEffectLevel(Entity entity, Holder<MobEffect> effect) {
        if (entity instanceof LivingEntity livingEntity) {
            MobEffectInstance instance = livingEntity.getEffect(effect);
            if (instance != null) {
                return instance.getAmplifier();
            }
        }
        return -1;
    }
}
