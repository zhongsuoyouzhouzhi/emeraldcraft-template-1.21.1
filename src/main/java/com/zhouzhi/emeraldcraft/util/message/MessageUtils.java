package com.zhouzhi.emeraldcraft.util.message;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public final class MessageUtils {
    private MessageUtils() {
    }

    public static void send(Player player, String message, boolean isTranslate) {
        player.displayClientMessage(isTranslate ? Component.translatable(message) : Component.literal(message), true);
    }

    public static void send(Player player, String message, boolean isTranslate, boolean actionBar) {
        player.displayClientMessage(isTranslate ? Component.translatable(message) : Component.literal(message), actionBar);
    }

    public static void send(Player player, Component message, boolean actionBar) {
        player.displayClientMessage(message, actionBar);
    }

    public static void sendSkillState(Player player, boolean enabled) {
        send(player, Component.translatable("message.emeraldcraft.skill").append(
                Component.translatable(enabled ? "message.emeraldcraft.true" : "message.emeraldcraft.false")), true);
    }
}
