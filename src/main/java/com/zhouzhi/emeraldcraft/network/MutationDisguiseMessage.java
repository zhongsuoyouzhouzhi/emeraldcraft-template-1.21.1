package com.zhouzhi.emeraldcraft.network;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.client.MutationDisguiseClientData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record MutationDisguiseMessage(int entityId, boolean active, long epoch) implements CustomPacketPayload {
    public static final Type<MutationDisguiseMessage> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "mutation_disguise"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MutationDisguiseMessage> STREAM_CODEC = StreamCodec.of(
            (buffer, message) -> {
                buffer.writeVarInt(message.entityId());
                buffer.writeBoolean(message.active());
                buffer.writeLong(message.epoch());
            },
            buffer -> new MutationDisguiseMessage(buffer.readVarInt(), buffer.readBoolean(), buffer.readLong()));

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MutationDisguiseMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                MutationDisguiseClientData.handle(message);
            }
        });
    }
}
