package com.zhouzhi.emeraldcraft.network;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.client.TrustClientData;
import com.zhouzhi.emeraldcraft.trade.VillageTrust;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public record TrustSyncMessage(byte mode, List<Entry> entries) implements CustomPacketPayload {
    public static final byte MODE_HUD = 0;
    public static final byte MODE_LIST = 1;
    public static final byte MODE_REQUEST = 2;
    public static final byte MODE_ENTITY = 3;

    public record Entry(String name, int trust) {
    }

    public static final Type<TrustSyncMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "trust_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TrustSyncMessage> STREAM_CODEC = StreamCodec.of(
            (buffer, message) -> {
                buffer.writeByte(message.mode());
                buffer.writeVarInt(message.entries().size());
                for (Entry entry : message.entries()) {
                    buffer.writeUtf(entry.name(), 128);
                    buffer.writeVarInt(entry.trust());
                }
            },
            buffer -> {
                byte mode = buffer.readByte();
                int size = buffer.readVarInt();
                List<Entry> entries = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    entries.add(new Entry(buffer.readUtf(128), buffer.readVarInt()));
                }
                return new TrustSyncMessage(mode, entries);
            }
    );

    @Override
    public @NotNull Type<TrustSyncMessage> type() {
        return TYPE;
    }

    public static void handleData(TrustSyncMessage message, IPayloadContext context) {
        if (context.flow() == PacketFlow.SERVERBOUND) {
            context.enqueueWork(() -> respond(context.player(), message));
        } else {
            context.enqueueWork(() -> {
                if (FMLEnvironment.dist == Dist.CLIENT) {
                    TrustClientData.handle(message);
                }
            });
        }
    }

    private static void respond(Player player, TrustSyncMessage message) {
        if (message.mode() != MODE_REQUEST) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (!(serverPlayer.level() instanceof ServerLevel level)) return;
        List<Entry> entries = VillageTrust.villagersNear(level, serverPlayer.position(), 32.0D)
                .stream()
                .sorted(Comparator.comparingInt((Villager villager) -> VillageTrust.get(villager, serverPlayer)).reversed())
                .limit(12)
                .map(villager -> new Entry(villager.getName().getString(), VillageTrust.get(villager, serverPlayer)))
                .toList();
        PacketDistributor.sendToPlayer(serverPlayer, new TrustSyncMessage(MODE_LIST, entries));
    }
}
