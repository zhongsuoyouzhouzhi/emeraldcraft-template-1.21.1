package com.zhouzhi.emeraldcraft.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.zhouzhi.emeraldcraft.trade.VillageTrust;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Comparator;
import java.util.List;

public class TrustCommand {
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("emeraldtrust")
                        .then(Commands.literal("get")
                                .executes(context -> getNearest(context, context.getSource().getPlayerOrException()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(context -> getNearest(context, EntityArgument.getPlayer(context, "player")))))
                        .then(Commands.literal("list")
                                .executes(context -> list(context, context.getSource().getPlayerOrException()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(context -> list(context, EntityArgument.getPlayer(context, "player")))))
                        .then(Commands.literal("set")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("value", IntegerArgumentType.integer(0, com.zhouzhi.emeraldcraft.init.TrustConfig.TRUST_HARD_MAX.get()))
                                                .executes(context -> set(context, IntegerArgumentType.getInteger(context, "value"), 32))
                                                .then(Commands.argument("radius", IntegerArgumentType.integer(1, 256))
                                                        .executes(context -> set(context,
                                                                IntegerArgumentType.getInteger(context, "value"),
                                                                IntegerArgumentType.getInteger(context, "radius")))))))
                        .then(Commands.literal("reset")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> reset(context, 32))
                                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 256))
                                                .executes(context -> reset(context, IntegerArgumentType.getInteger(context, "radius"))))))
        );
    }

    private static int getNearest(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        CommandSourceStack source = context.getSource();
        if (!(target.level() instanceof ServerLevel level)) {
            return 0;
        }
        Villager villager = VillageTrust.nearestVillager(level, target, 8.0D);
        if (villager == null) {
            source.sendSuccess(() -> Component.translatable("command.emeraldcraft.trust.no_villager"), false);
            return 0;
        }
        int trust = VillageTrust.get(villager, target);
        source.sendSuccess(() -> Component.translatable("command.emeraldcraft.trust.get", villager.getName(), trust), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int list(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        CommandSourceStack source = context.getSource();
        if (!(target.level() instanceof ServerLevel level)) {
            return 0;
        }
        List<Villager> villagers = VillageTrust.villagersNear(level, target, 32.0D);
        if (villagers.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("command.emeraldcraft.trust.no_villager"), false);
            return 0;
        }
        villagers.sort(Comparator.comparingInt((Villager villager) -> VillageTrust.get(villager, target)).reversed());
        source.sendSuccess(() -> Component.translatable("command.emeraldcraft.trust.list_header", target.getName(), villagers.size()), false);
        for (Villager villager : villagers.stream().limit(10).toList()) {
            int trust = VillageTrust.get(villager, target);
            source.sendSuccess(() -> Component.translatable("command.emeraldcraft.trust.line", villager.getName(), trust), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int set(CommandContext<CommandSourceStack> context, int value, int radius) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "player");
        CommandSourceStack source = context.getSource();
        if (!(target.level() instanceof ServerLevel level)) {
            return 0;
        }
        List<Villager> villagers = VillageTrust.villagersNear(level, target, radius);
        for (Villager villager : villagers) {
            VillageTrust.set(villager, target, value);
        }
        source.sendSuccess(() -> Component.translatable("command.emeraldcraft.trust.set", villagers.size(), target.getName(), value), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int reset(CommandContext<CommandSourceStack> context, int radius) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "player");
        CommandSourceStack source = context.getSource();
        if (!(target.level() instanceof ServerLevel level)) {
            return 0;
        }
        List<Villager> villagers = VillageTrust.villagersNear(level, target, radius);
        for (Villager villager : villagers) {
            VillageTrust.set(villager, target, com.zhouzhi.emeraldcraft.init.TrustConfig.TRUST_START.get());
        }
        source.sendSuccess(() -> Component.translatable("command.emeraldcraft.trust.reset", villagers.size(), target.getName()), true);
        return Command.SINGLE_SUCCESS;
    }
}
