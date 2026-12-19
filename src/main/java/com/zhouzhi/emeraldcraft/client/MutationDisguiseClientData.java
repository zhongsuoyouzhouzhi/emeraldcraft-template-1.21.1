package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.network.MutationDisguiseMessage;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class MutationDisguiseClientData {
    private record Entry(long epoch, EntityType<?> type) {
    }

    private static final Map<Integer, Entry> DISGUISES = new HashMap<>();
    private static final Map<Integer, Entity> FAKES = new HashMap<>();
    private static final List<EntityType<?>> CANDIDATES = buildCandidates();

    private MutationDisguiseClientData() {
    }

    private static List<EntityType<?>> buildCandidates() {
        List<EntityType<?>> types = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            MobCategory category = type.getCategory();
            if (category == MobCategory.MONSTER || category == MobCategory.CREATURE || category == MobCategory.AMBIENT
                    || category == MobCategory.AXOLOTLS || category == MobCategory.UNDERGROUND_WATER_CREATURE
                    || category == MobCategory.WATER_CREATURE || category == MobCategory.WATER_AMBIENT) {
                if (type != EntityType.ENDER_DRAGON && type != EntityType.WITHER && type != EntityType.GIANT) {
                    types.add(type);
                }
            }
        }
        return types;
    }

    public static void handle(MutationDisguiseMessage message) {
        if (!message.active()) {
            DISGUISES.remove(message.entityId());
            FAKES.remove(message.entityId());
            return;
        }
        Entry existing = DISGUISES.get(message.entityId());
        if (existing != null && existing.epoch() == message.epoch()) {
            return;
        }
        EntityType<?> picked = pick(existing == null ? null : existing.type());
        if (picked == null) {
            return;
        }
        DISGUISES.put(message.entityId(), new Entry(message.epoch(), picked));
        FAKES.remove(message.entityId());
    }

    private static EntityType<?> pick(EntityType<?> previous) {
        if (CANDIDATES.isEmpty()) {
            return null;
        }
        EntityType<?> picked = previous;
        for (int attempt = 0; attempt < 12 && picked == previous; attempt++) {
            picked = CANDIDATES.get(ThreadLocalRandom.current().nextInt(CANDIDATES.size()));
        }
        return picked;
    }

    public static EntityType<?> getDisguiseType(int entityId) {
        Entry entry = DISGUISES.get(entityId);
        return entry == null ? null : entry.type();
    }

    public static Entity getOrCreateFake(int entityId, EntityType<?> type, ClientLevel level) {
        Entry entry = DISGUISES.get(entityId);
        if (entry == null || entry.type() != type) {
            return null;
        }
        Entity fake = FAKES.get(entityId);
        if (fake == null || fake.getType() != type) {
            fake = type.create(level);
            if (fake == null) {
                return null;
            }
            fake.setId(entityId);
            fake.setNoGravity(true);
            FAKES.put(entityId, fake);
        }
        return fake;
    }
}
