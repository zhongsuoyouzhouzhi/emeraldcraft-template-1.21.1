package com.zhouzhi.emeraldcraft.network;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.client.GiantTridentClientEffects;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record GiantTridentShakeMessage(int durationTicks, float amplitude) implements CustomPacketPayload {
    public static final Type<GiantTridentShakeMessage> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "giant_trident_shake"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GiantTridentShakeMessage> STREAM_CODEC = StreamCodec.of(
            (buffer, message) -> {
                buffer.writeVarInt(message.durationTicks());
                buffer.writeFloat(message.amplitude());
            },
            buffer -> new GiantTridentShakeMessage(buffer.readVarInt(), buffer.readFloat())
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(GiantTridentShakeMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                GiantTridentClientEffects.shake(message.durationTicks(), message.amplitude());
            }
        });
    }
}
