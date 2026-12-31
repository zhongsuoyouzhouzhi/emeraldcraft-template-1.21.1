package com.zhouzhi.emeraldcraft.compat.mca;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.CompatConfig;
import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.trade.VillageTrust;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID)
public final class McaFavorBridge {
    private static final Map<String, Integer> SNAPSHOTS = new HashMap<>();
    private static boolean warned;

    private McaFavorBridge() {
    }

    private static Object memories(Entity entity, Player player) {
        try {
            Object brain = entity.getClass().getMethod("getVillagerBrain").invoke(entity);
            Method method = brain.getClass().getMethod("getMemoriesForPlayer", Player.class);
            return method.invoke(brain, player);
        } catch (Exception exception) {
            return null;
        }
    }

    public static Integer getFavor(Entity entity, Player player) {
        try {
            Object memories = memories(entity, player);
            if (memories == null) {
                return null;
            }
            Object value = memories.getClass().getMethod("getHearts").invoke(memories);
            return value instanceof Number number ? number.intValue() : null;
        } catch (Exception exception) {
            return null;
        }
    }

    public static boolean setFavor(Entity entity, Player player, int value) {
        try {
            Object memories = memories(entity, player);
            if (memories == null) {
                return false;
            }
            int clamped = Mth.clamp(value, CompatConfig.MCA_FAVOR_MIN.get(), CompatConfig.MCA_FAVOR_MAX.get());
            memories.getClass().getMethod("setHearts", int.class).invoke(memories, clamped);
            return true;
        } catch (Exception exception) {
            if (!warned) {
                warned = true;
                EmeraldCraft.LOGGER.warn("[compat/mca] Unable to access MCA hearts: {}", exception.toString());
            }
        }
        return false;
    }

    public static void mirrorTrustChange(Entity entity, Player player, int trustDelta) {
        if (trustDelta == 0 || !CompatConfig.MCA_ENABLED.get() || !ModList.get().isLoaded("mca") || !VillagerCompat.isMcaVillager(entity)) {
            return;
        }
        Integer favor = getFavor(entity, player);
        if (favor == null) {
            return;
        }
        int favorDelta = (int) Math.round(trustDelta * CompatConfig.MCA_FAVOR_PER_TRUST.get());
        int next = Mth.clamp(favor + favorDelta, CompatConfig.MCA_FAVOR_MIN.get(), CompatConfig.MCA_FAVOR_MAX.get());
        if (next != favor && setFavor(entity, player, next)) {
            SNAPSHOTS.put(key(entity, player), next);
        }
    }

    private static String key(Entity entity, Player player) {
        return entity.getUUID() + "|" + player.getUUID();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!CompatConfig.MCA_ENABLED.get() || !ModList.get().isLoaded("mca")) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 5 != 0) {
            return;
        }
        if (SNAPSHOTS.size() > 50000) {
            SNAPSHOTS.clear();
        }
        for (ServerLevel level : server.getAllLevels()) {
            if (level.players().isEmpty()) {
                continue;
            }
            for (Entity entity : level.getAllEntities()) {
                if (!VillagerCompat.isMcaVillager(entity)) {
                    continue;
                }
                for (ServerPlayer player : level.players()) {
                    if (player.isSpectator() || player.distanceToSqr(entity) > 1024.0D) {
                        continue;
                    }
                    Integer favor = getFavor(entity, player);
                    if (favor == null) {
                        continue;
                    }
                    String key = key(entity, player);
                    Integer previous = SNAPSHOTS.get(key);
                    if (previous == null) {
                        if (!VillageTrust.hasRecord(entity, player)) {
                            int initial = TrustConfig.TRUST_START.get() + (int) Math.round(
                                    (favor - CompatConfig.MCA_FAVOR_NEUTRAL.get()) * CompatConfig.MCA_TRUST_PER_FAVOR.get());
                            VillageTrust.setEntity(entity, player, initial, false);
                        }
                        SNAPSHOTS.put(key, favor);
                    } else if (previous.intValue() != favor.intValue()) {
                        int trustDelta = (int) Math.round((favor - previous) * CompatConfig.MCA_TRUST_PER_FAVOR.get());
                        if (trustDelta != 0) {
                            VillageTrust.addEntity(entity, player, trustDelta, false);
                        }
                        SNAPSHOTS.put(key, favor);
                    }
                }
            }
        }
    }
}
