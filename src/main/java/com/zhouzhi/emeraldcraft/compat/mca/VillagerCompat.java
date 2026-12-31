package com.zhouzhi.emeraldcraft.compat.mca;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.fml.ModList;

public final class VillagerCompat {
    private VillagerCompat() {
    }

    public static boolean isVillager(Entity entity) {
        return entity instanceof Villager || isMcaVillager(entity);
    }

    public static boolean isMcaVillager(Entity entity) {
        if (entity == null || !ModList.get().isLoaded("mca")) {
            return false;
        }
        Class<?> type = entity.getClass();
        if (!type.getName().toLowerCase(java.util.Locale.ROOT).contains("mca")) {
            return false;
        }
        try {
            type.getMethod("getVillagerBrain");
            return true;
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }
}
