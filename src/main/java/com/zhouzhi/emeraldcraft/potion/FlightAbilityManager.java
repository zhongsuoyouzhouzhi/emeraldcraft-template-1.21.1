package com.zhouzhi.emeraldcraft.potion;

import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;

import java.util.*;

public final class FlightAbilityManager {
    private static final Map<UUID, Set<MobEffect>> ACTIVE = new HashMap<>();
    private static final Map<UUID, Boolean> ORIGINAL_MAYFLY = new HashMap<>();
    private static final Set<UUID> ARMOR_FLIGHT = new HashSet<>();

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
        boolean hadFlight = hasFlightSource(id);
        Set<MobEffect> active = ACTIVE.computeIfAbsent(id, key -> new HashSet<>());
        if (!hadFlight) {
            ORIGINAL_MAYFLY.put(id, player.getAbilities().mayfly);
        }
        active.add(effect);
        enableFlight(player);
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
        if (active.isEmpty()) {
            ACTIVE.remove(id);
        }
        if (!hasFlightSource(id)) {
            restoreFlight(player, id);
        }
    }

    public static void setArmorFlight(Player player, boolean active) {
        UUID id = player.getUUID();
        if (active) {
            if (!hasFlightSource(id)) {
                ORIGINAL_MAYFLY.put(id, player.getAbilities().mayfly);
            }
            ARMOR_FLIGHT.add(id);
            enableFlight(player);
        } else {
            if (!ARMOR_FLIGHT.remove(id)) {
                return;
            }
            if (!hasFlightSource(id)) {
                restoreFlight(player, id);
            }
        }
    }

    private static boolean hasFlightSource(UUID id) {
        if (ARMOR_FLIGHT.contains(id)) {
            return true;
        }
        Set<MobEffect> active = ACTIVE.get(id);
        return active != null && !active.isEmpty();
    }

    private static void enableFlight(Player player) {
        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        }
    }

    private static void restoreFlight(Player player, UUID id) {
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
        ARMOR_FLIGHT.remove(id);
    }
}
