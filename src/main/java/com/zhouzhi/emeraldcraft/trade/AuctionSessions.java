package com.zhouzhi.emeraldcraft.trade;


import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class AuctionSessions {
    private static final String ACTIVE = "auction_active";
    private static final String SEED = "auction_seed";
    private static final String PRICE = "auction_price";
    private static final String COMMIT = "auction_commit";
    private static final String CAP = "auction_rival_cap";
    private static final String END = "auction_end";
    private static final int ROUND_TICKS = 40;
    public static final int DURATION = 400;

    public static void start(ServerPlayer player, ItemStack stack) {
        if (ComponentData.getOrCreateComponent(stack, ACTIVE, false)) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.auction_active"), true);
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        long seed = random.nextLong();
        EmeraldGacha.Lot lot = lot(serverLevel, seed);
        int base = EmeraldGacha.basePrice(lot.tier());
        int price = Math.max(1, (int) Math.round(base * (0.8D + random.nextDouble() * 0.4D)));
        int cap = (int) Math.max(price + 1, Math.round(price * (1.4D + random.nextDouble())));
        ComponentData.saveComponent(stack, ACTIVE, true);
        ComponentData.saveComponent(stack, SEED, Long.toString(seed));
        ComponentData.saveComponent(stack, PRICE, price);
        ComponentData.saveComponent(stack, COMMIT, 0);
        ComponentData.saveComponent(stack, CAP, cap);
        ComponentData.saveComponent(stack, END, Long.toString(serverLevel.getGameTime() + DURATION));
        MessageUtils.send(player, Component.translatable(
                "message.emeraldcraft.auction_start",
                lot.stack().getHoverName(),
                lot.stack().getCount(),
                price,
                DURATION / 20
        ).withStyle(ChatFormatting.GOLD), false);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1.5D, player.getZ(),
                20, 0.8D, 0.8D, 0.8D, 0.05D);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.4F);
        EmeraldCraft.queueServerWork(ROUND_TICKS, () -> tick(player, stack));
    }

    public static void bid(ServerPlayer player, ItemStack stack) {
        if (!ComponentData.getOrCreateComponent(stack, ACTIVE, false)) {
            return;
        }
        if (player.level() instanceof ServerLevel level && level.getGameTime() >= getLong(stack, END, 0L)) {
            settle(player, stack);
            return;
        }
        int price = ComponentData.getOrCreateComponent(stack, PRICE, 0);
        int commit = ComponentData.getOrCreateComponent(stack, COMMIT, 0);
        int target = price + EmeraldGacha.step(price);
        if (target <= commit) {
            target = commit + EmeraldGacha.step(commit);
        }
        int delta = target - commit;
        if (!EmeraldGacha.payEmeralds(player, delta)) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.auction_insufficient", delta), true);
            return;
        }
        ComponentData.saveComponent(stack, COMMIT, target);
        MessageUtils.send(player, Component.translatable("message.emeraldcraft.auction_bid", target).withStyle(ChatFormatting.GREEN), false);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    player.getX(), player.getY() + 1.2D, player.getZ(),
                    12, 0.5D, 0.5D, 0.5D, 0.02D);
        }
    }

    private static void tick(ServerPlayer player, ItemStack stack) {
        if (!ComponentData.getOrCreateComponent(stack, ACTIVE, false)) {
            return;
        }
        if (player.isRemoved()) {
            return;
        }
        if (!stillHeld(player, stack)) {
            refund(player, ComponentData.getOrCreateComponent(stack, COMMIT, 0));
            clear(stack);
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        long now = serverLevel.getGameTime();
        long end = getLong(stack, END, now);
        if (now >= end) {
            settle(player, stack);
            return;
        }
        RandomSource random = serverLevel.getRandom();
        int price = ComponentData.getOrCreateComponent(stack, PRICE, 0);
        int cap = ComponentData.getOrCreateComponent(stack, CAP, 0);
        int step = EmeraldGacha.step(price);
        if (random.nextFloat() < 0.7F && price + step <= cap) {
            price += step;
            ComponentData.saveComponent(stack, PRICE, price);
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.auction_rival", price).withStyle(ChatFormatting.YELLOW), false);
            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                    player.getX(), player.getY() + 2.0D, player.getZ(),
                    10, 0.6D, 0.4D, 0.6D, 0.1D);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.VILLAGER_TRADE, SoundSource.PLAYERS, 0.7F, 1.2F);
        }
        EmeraldCraft.queueServerWork(ROUND_TICKS, () -> tick(player, stack));
    }

    private static void settle(ServerPlayer player, ItemStack stack) {
        int commit = ComponentData.getOrCreateComponent(stack, COMMIT, 0);
        int price = ComponentData.getOrCreateComponent(stack, PRICE, 0);
        long seed = getLong(stack, SEED, 0L);
        boolean win = commit > 0 && commit >= price;
        clear(stack);
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (win) {
            EmeraldGacha.Lot lot = lot(serverLevel, seed);
            EmeraldGacha.give(player, lot.stack());
            MessageUtils.send(player, Component.translatable(
                    "message.emeraldcraft.auction_win",
                    commit,
                    lot.stack().getHoverName()
            ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
            EmeraldGacha.playEffect(player, serverLevel, true);
            VillageTrust.addNearby(serverLevel, player.position(), 32.0D, player, 3);
        } else {
            if (commit > 0) {
                refund(player, commit);
                MessageUtils.send(player, Component.translatable(
                        "message.emeraldcraft.auction_lose",
                        commit
                ).withStyle(ChatFormatting.GRAY), false);
            }
        }
        if (stillHeld(player, stack) && !GameModeUtils.isCreativeOrSpectator(player)) {
            stack.hurtAndBreak(4, serverLevel, player, item -> {
            });
        }
        player.getCooldowns().addCooldown(ModItems.AUCTION_EMERALD.get(), 1200);
    }

    private static void refund(ServerPlayer player, int commit) {
        if (commit <= 0 || player.isRemoved()) {
            return;
        }
        EmeraldGacha.giveEmeralds(player, commit);
    }

    private static void clear(ItemStack stack) {
        ComponentData.saveComponent(stack, ACTIVE, false);
        ComponentData.saveComponent(stack, COMMIT, 0);
        ComponentData.saveComponent(stack, PRICE, 0);
        ComponentData.saveComponent(stack, CAP, 0);
        ComponentData.saveComponent(stack, SEED, "0");
        ComponentData.saveComponent(stack, END, "0");
    }

    private static EmeraldGacha.Lot lot(ServerLevel level, long seed) {
        return EmeraldGacha.rollAuction(level, RandomSource.create(seed));
    }

    private static long getLong(ItemStack stack, String key, long fallback) {
        String raw = ComponentData.getOrCreateComponent(stack, key, Long.toString(fallback));
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean stillHeld(ServerPlayer player, ItemStack stack) {
        return contains(player.getInventory().items, stack) || contains(player.getInventory().offhand, stack);
    }

    private static boolean contains(NonNullList<ItemStack> stacks, ItemStack stack) {
        for (ItemStack held : stacks) {
            if (held == stack) {
                return true;
            }
        }
        return false;
    }

    public static void recover(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            recoverOne(player, stack);
        }
        for (ItemStack stack : player.getInventory().offhand) {
            recoverOne(player, stack);
        }
    }

    private static void recoverOne(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || !stack.is(ModItems.AUCTION_EMERALD.get())) {
            return;
        }
        if (!ComponentData.getOrCreateComponent(stack, ACTIVE, false)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getGameTime() >= getLong(stack, END, 0L)) {
            settle(player, stack);
        } else {
            EmeraldCraft.queueServerWork(ROUND_TICKS, () -> tick(player, stack));
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            recover(player);
        }
    }
}
