package com.zhouzhi.emeraldcraft.util.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class GameModeUtils {
    private GameModeUtils() {
    }

    public static @Nullable GameType getEntityGameType(Entity entity) {
        if (entity instanceof ServerPlayer serverPlayer) {
            return serverPlayer.gameMode.getGameModeForPlayer();
        } else if (entity instanceof Player player && player.getCommandSenderWorld().isClientSide()) {
            PlayerInfo playerInfo = Objects.requireNonNull(Minecraft.getInstance().getConnection())
                    .getPlayerInfo(player.getGameProfile().getId());
            if (playerInfo != null) {
                return playerInfo.getGameMode();
            }
        }
        return null;
    }

    public static boolean isCreativeOrSpectator(Entity entity) {
        GameType type = getEntityGameType(entity);
        return type == GameType.CREATIVE || type == GameType.SPECTATOR;
    }
}
