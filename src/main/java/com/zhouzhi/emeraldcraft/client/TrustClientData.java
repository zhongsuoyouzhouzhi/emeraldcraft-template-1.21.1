package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.client.screen.TrustScreen;
import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.network.TrustSyncMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TrustClientData {
    private static final Map<Integer, Integer> ENTITY_TRUST = new HashMap<>();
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
        if (level == null || !TrustConfig.NAMEPLATE_ENABLED.get()) {
            return;
        }
        for (TrustSyncMessage.Entry entry : entries) {
            int id;
            try {
                id = Integer.parseInt(entry.name());
            } catch (NumberFormatException ignored) {
                continue;
            }
            ENTITY_TRUST.put(id, entry.trust());
        }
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
