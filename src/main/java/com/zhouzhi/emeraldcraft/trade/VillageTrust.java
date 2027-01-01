package com.zhouzhi.emeraldcraft.trade;


import com.zhouzhi.emeraldcraft.compat.mca.McaFavorBridge;
import com.zhouzhi.emeraldcraft.compat.mca.VillagerCompat;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import com.zhouzhi.emeraldcraft.util.entity.CuriosUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public final class VillageTrust {
    private static final String MAP_KEY = "emerald_trust";
    private static final int MAP_LIMIT = 256;

    private VillageTrust() {
    }

    public static int get(Villager villager, Player player) {
        return getEntity(villager, player);
    }

    public static void set(Villager villager, Player player, int value) {
        setEntity(villager, player, value, true);
    }

    public static int add(Villager villager, Player player, int delta) {
        return addEntity(villager, player, delta, true);
    }

    public static int getEntity(Entity entity, Player player) {
        CompoundTag map = entity.getPersistentData().getCompound(MAP_KEY);
        String key = player.getStringUUID();
        int value = map.contains(key) ? map.getInt(key) : TrustConfig.TRUST_START.get();
        return Mth.clamp(value, 0, TrustConfig.TRUST_HARD_MAX.get());
    }

    public static boolean hasRecord(Entity entity, Player player) {
        return entity.getPersistentData().getCompound(MAP_KEY).contains(player.getStringUUID());
    }

    public static void setEntity(Entity entity, Player player, int value, boolean mirror) {
        int before = getEntity(entity, player);
        int clamped = Mth.clamp(value, 0, TrustConfig.TRUST_HARD_MAX.get());
        CompoundTag root = entity.getPersistentData();
        CompoundTag map = root.getCompound(MAP_KEY);
        if (map.size() > MAP_LIMIT) {
            prune(map);
        }
        map.putInt(player.getStringUUID(), clamped);
        root.put(MAP_KEY, map);
        if (mirror && clamped != before) {
            McaFavorBridge.mirrorTrustChange(entity, player, clamped - before);
        }
    }

    public static int addEntity(Entity entity, Player player, int delta, boolean mirror) {
        int before = getEntity(entity, player);
        int value = Mth.clamp(before + delta, 0, TrustConfig.TRUST_HARD_MAX.get());
        setEntity(entity, player, value, mirror);
        if (delta > 0 && before < TrustConfig.BARTER_TRUST_MIN.get() && value >= TrustConfig.BARTER_TRUST_MIN.get()
                && !ComponentData.getOrCreateComponent(player, "barter_hint", false)) {
            ComponentData.saveComponent(player, "barter_hint", true);
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.barter_unlock"), false);
        }
        return value;
    }

    private static void prune(CompoundTag map) {
        int start = TrustConfig.TRUST_START.get();
        for (String key : List.copyOf(map.getAllKeys())) {
            if (map.getInt(key) == start) {
                map.remove(key);
            }
        }
    }

    public static List<Villager> villagersNear(ServerLevel level, Vec3 center, double radius) {
        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        return level.getEntitiesOfClass(Villager.class, box, Villager::isAlive);
    }

    public static List<LivingEntity> villagersLikeNear(ServerLevel level, Vec3 center, double radius) {
        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        return level.getEntitiesOfClass(LivingEntity.class, box, entity -> entity.isAlive() && VillagerCompat.isVillager(entity));
    }

    public static List<Villager> villagersNear(ServerLevel level, Entity center, double radius) {
        return level.getEntitiesOfClass(Villager.class, center.getBoundingBox().inflate(radius), Villager::isAlive);
    }

    public static int witnesses(ServerLevel level, Vec3 center, Entity exclude) {
        return (int) villagersNear(level, center, TrustConfig.WITNESS_RADIUS.get())
                .stream()
                .filter(villager -> villager != exclude && !villager.isSleeping())
                .limit(TrustConfig.WITNESS_CAP.get())
                .count();
    }

    public static int addNearby(ServerLevel level, Vec3 center, double radius, Player player, int delta) {
        List<Villager> villagers = villagersNear(level, center, radius);
        for (Villager villager : villagers) {
            add(villager, player, delta);
        }
        return villagers.size();
    }

    public static Villager nearestVillager(ServerLevel level, Vec3 center, double radius) {
        return villagersNear(level, center, radius)
                .stream()
                .min(Comparator.comparingDouble(villager -> villager.distanceToSqr(center)))
                .orElse(null);
    }

    public static Villager nearestVillager(ServerLevel level, Player player, double radius) {
        return nearestVillager(level, player.position(), radius);
    }

    public static boolean hasGenesisPower(LivingEntity entity) {
        return ArmorUtils.GenesisArmorNumber(entity) > 0
                || CuriosUtils.hasCurios(entity, ModItems.GENESIS_EMERALD.get());
    }

    public static boolean hasOblivionPower(LivingEntity entity) {
        return ArmorUtils.OblivionArmorNumber(entity) > 0
                || ArmorUtils.SingularityArmorNumber(entity) > 0
                || CuriosUtils.hasCurios(entity, ModItems.OBLIVION_EMERALD.get())
                || CuriosUtils.hasCurios(entity, ModItems.SINGULARITY_EMERALD.get());
    }

    public static boolean hasInfernoPower(LivingEntity entity) {
        return ArmorUtils.InfernoArmorNumber(entity) > 0
                || CuriosUtils.hasCurios(entity, ModItems.INFERNO_EMERALD.get());
    }

    public static int fleeThreshold(Player player) {
        return hasInfernoPower(player) ? TrustConfig.INFERNO_FLEE_BELOW.get() : TrustConfig.FLEE_BELOW.get();
    }

    public static int priceDelta(int trust) {
        if (trust >= TrustConfig.TRUST_ELITE_THRESHOLD.get()) {
            return TrustConfig.PRICE_ELITE_DELTA.get();
        }
        if (trust >= TrustConfig.PRICE_SUPER_THRESHOLD.get()) {
            return TrustConfig.PRICE_SUPER_DELTA.get();
        }
        if (trust >= TrustConfig.PRICE_CHEAP_THRESHOLD.get()) {
            return TrustConfig.PRICE_CHEAP_DELTA.get();
        }
        if (trust < TrustConfig.PRICE_EXPENSIVE_THRESHOLD.get()) {
            return TrustConfig.PRICE_EXPENSIVE_DELTA.get();
        }
        return 0;
    }

    public static int haggleLimit(int trust) {
        if (trust >= TrustConfig.TRUST_ELITE_THRESHOLD.get()) {
            return TrustConfig.HAGGLE_SUPER_LIMIT.get();
        }
        if (trust >= TrustConfig.PRICE_CHEAP_THRESHOLD.get()) {
            return TrustConfig.HAGGLE_LIMIT_HIGH.get();
        }
        if (trust >= TrustConfig.PRICE_EXPENSIVE_THRESHOLD.get()) {
            return TrustConfig.HAGGLE_LIMIT_MID.get();
        }
        return TrustConfig.HAGGLE_LIMIT_LOW.get();
    }

    public static int haggleDiscount(int trust) {
        if (trust >= TrustConfig.TRUST_ELITE_THRESHOLD.get()) {
            return TrustConfig.HAGGLE_SUPER_DISCOUNT.get();
        }
        return TrustConfig.HAGGLE_DISCOUNT.get();
    }

    public static int countItems(Player player, Item item) {
        int count = 0;
        NonNullList<ItemStack> items = player.getInventory().items;
        for (ItemStack stack : items) {
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static boolean hasItems(Player player, Item item, int count) {
        return countItems(player, item) >= count;
    }

    public static void consumeItems(Player player, Item item, int count) {
        int left = count;
        left = consume(player.getInventory().items, item, left);
        consume(player.getInventory().offhand, item, left);
    }

    private static int consume(NonNullList<ItemStack> stacks, Item item, int left) {
        for (ItemStack stack : stacks) {
            if (left <= 0) {
                break;
            }
            if (!stack.is(item)) {
                continue;
            }
            int amount = Math.min(left, stack.getCount());
            stack.shrink(amount);
            left -= amount;
        }
        return left;
    }
}
