package com.zhouzhi.emeraldcraft.compat.epicfight;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.Optional;

public final class EpicFightCompat {
    private EpicFightCompat() {
    }

    public static void playShootingAnimation(LivingEntity entity) {
        if (!ModList.get().isLoaded("epicfight")) {
            return;
        }
        try {
            Class<?> capabilities = Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities");
            Class<?> patchType = Class.forName("yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch");
            Method getPatch = capabilities.getMethod("getUnparameterizedEntityPatch", net.minecraft.world.entity.Entity.class, Class.class);
            Object result = getPatch.invoke(null, entity, patchType);
            if (result instanceof Optional<?> optional) {
                optional.ifPresent(patch -> {
                    try {
                        patch.getClass().getMethod("playShootingAnimation").invoke(patch);
                    } catch (Exception ignored) {
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }
}
