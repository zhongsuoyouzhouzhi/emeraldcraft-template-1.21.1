package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.client.screen.TrustScreen;
import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.network.TrustSyncMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;

public final class TrustClientData {
    private static final Map<Integer, Integer> ENTITY_TRUST = new HashMap<>();
    private static final Map<Integer, Component> ORIGINAL_NAMES = new HashMap<>();
    private static final Map<Integer, Boolean> ORIGINAL_VISIBLE = new HashMap<>();
    private static boolean openRequested;

    private TrustClientData() {
    }

    public static void handle(TrustSyncMessage message) {
        if (message.mode() == TrustSyncMessage.MODE_ENTITY) {
            applyEntityTrust(message.entries());
        } else if (message.mode() == TrustSyncMessage.MODE_LIST) {
            if (openRequested) {
                openRequested = false;
                Minecraft.getInstance().setScreen(new TrustScreen(message.entries()));
            }
        }
    }

    private static void applyEntityTrust(List<TrustSyncMessage.Entry> entries) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        ENTITY_TRUST.clear();
        Set<Integer> present = new HashSet<>();
        if (level != null && TrustConfig.NAMEPLATE_ENABLED.get()) {
            for (TrustSyncMessage.Entry entry : entries) {
                int id;
                try {
                    id = Integer.parseInt(entry.name());
                } catch (NumberFormatException ignored) {
                    continue;
                }
                ENTITY_TRUST.put(id, entry.trust());
                present.add(id);
                Entity entity = level.getEntity(id);
                if (entity instanceof Villager villager) {
                    if (!ORIGINAL_NAMES.containsKey(id)) {
                        ORIGINAL_NAMES.put(id, villager.getCustomName());
                        ORIGINAL_VISIBLE.put(id, villager.isCustomNameVisible());
                    }
                    villager.setCustomName(Component.literal(entry.trust() + "/" + TrustConfig.TRUST_MAX.get())
                            .withStyle(Style.EMPTY.withColor(colorFor(entry.trust()) & 0xFFFFFF)));
                    villager.setCustomNameVisible(true);
                }
            }
        }
        ORIGINAL_NAMES.keySet().removeIf(id -> {
            if (present.contains(id)) {
                return false;
            }
            if (level != null) {
                Entity entity = level.getEntity(id);
                if (entity instanceof Villager villager) {
                    villager.setCustomName(ORIGINAL_NAMES.get(id));
                    villager.setCustomNameVisible(Boolean.TRUE.equals(ORIGINAL_VISIBLE.get(id)));
                }
            }
            ORIGINAL_VISIBLE.remove(id);
            return true;
        });
    }

    public static Integer entityTrust(int entityId) {
        return ENTITY_TRUST.get(entityId);
    }

    public static void requestList() {
        openRequested = true;
        PacketDistributor.sendToServer(new TrustSyncMessage(TrustSyncMessage.MODE_REQUEST, List.of()));
    }

    public static int colorFor(int trust) {
        if (trust >= 100) {
            return 0xFF55AAFF;
        }
        if (trust >= 80) {
            return 0xFF55FF55;
        }
        if (trust >= 40) {
            return 0xFFFFFF55;
        }
        return 0xFFFF5555;
    }
}
