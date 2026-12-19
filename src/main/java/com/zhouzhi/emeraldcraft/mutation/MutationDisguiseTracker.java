package com.zhouzhi.emeraldcraft.mutation;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.network.MutationDisguiseMessage;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID)
public final class MutationDisguiseTracker {
    private record ActiveDisguise(int entityId, long epoch) {
    }

    private static final Map<UUID, ActiveDisguise> ACTIVE = new HashMap<>();

    private MutationDisguiseTracker() {
    }

    private static boolean hasMutationCurio(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player)
                .map(inventory -> !inventory.findCurios(stack -> stack.is(ModItems.MUTATION_EMERALD.get())).isEmpty())
                .orElse(false);
    }

    private static void broadcast(List<ServerPlayer> players, CustomPacketPayload payload) {
        for (ServerPlayer player : players) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) {
            ACTIVE.clear();
            return;
        }
        Set<UUID> online = new HashSet<>();
        for (ServerPlayer player : players) {
            online.add(player.getUUID());
            boolean has = hasMutationCurio(player);
            ActiveDisguise active = ACTIVE.get(player.getUUID());
            if (has) {
                if (active == null || active.entityId() != player.getId()) {
                    if (active != null) {
                        broadcast(players, new MutationDisguiseMessage(active.entityId(), false, active.epoch()));
                    }
                    ActiveDisguise next = new ActiveDisguise(player.getId(), ThreadLocalRandom.current().nextLong());
                    ACTIVE.put(player.getUUID(), next);
                    broadcast(players, new MutationDisguiseMessage(next.entityId(), true, next.epoch()));
                } else {
                    broadcast(players, new MutationDisguiseMessage(active.entityId(), true, active.epoch()));
                }
            } else if (active != null) {
                ACTIVE.remove(player.getUUID());
                broadcast(players, new MutationDisguiseMessage(active.entityId(), false, active.epoch()));
            }
        }
        Iterator<Map.Entry<UUID, ActiveDisguise>> iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, ActiveDisguise> entry = iterator.next();
            if (!online.contains(entry.getKey())) {
                ActiveDisguise active = entry.getValue();
                broadcast(players, new MutationDisguiseMessage(active.entityId(), false, active.epoch()));
                iterator.remove();
            }
        }
    }
}
