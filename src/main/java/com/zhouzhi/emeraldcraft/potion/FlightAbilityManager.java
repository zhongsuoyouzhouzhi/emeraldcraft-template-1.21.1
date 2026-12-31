package com.zhouzhi.emeraldcraft.potion;

import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class FlightAbilityManager {
    private static final Map<UUID, Set<MobEffect>> ACTIVE = new HashMap<>();
    private static final Map<UUID, Boolean> ORIGINAL_MAYFLY = new HashMap<>();

    private FlightAbilityManager() {
    }

    public static boolean isFlightEffect(MobEffect effect) {
        return effect == ModMobEffects.EMERALD_ATTACH.get()
                || effect == ModMobEffects.THROUGH_FLAME.get()
                || effect == ModMobEffects.VOID.get();
    }

    public static void onAdded(Player player, MobEffect effect) {
        if (!isFlightEffect(effect)) {
            return;
        }
        UUID id = player.getUUID();
        Set<MobEffect> active = ACTIVE.computeIfAbsent(id, key -> new HashSet<>());
        if (active.isEmpty()) {
            ORIGINAL_MAYFLY.put(id, player.getAbilities().mayfly);
        }
        active.add(effect);
        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        }
    }

    public static void onRemoved(Player player, MobEffect effect) {
        if (!isFlightEffect(effect)) {
            return;
        }
        UUID id = player.getUUID();
        Set<MobEffect> active = ACTIVE.get(id);
        if (active == null) {
            return;
        }
        active.remove(effect);
        if (!active.isEmpty()) {
            return;
        }
        ACTIVE.remove(id);
        Boolean original = ORIGINAL_MAYFLY.remove(id);
        if (Boolean.TRUE.equals(original)) {
            return;
        }
        if (!player.getAbilities().mayfly) {
            return;
        }
        player.getAbilities().mayfly = false;
        if (player.getAbilities().flying) {
            player.getAbilities().flying = false;
        }
        player.onUpdateAbilities();
    }

    public static void clear(UUID id) {
        ACTIVE.remove(id);
        ORIGINAL_MAYFLY.remove(id);
    }
}
