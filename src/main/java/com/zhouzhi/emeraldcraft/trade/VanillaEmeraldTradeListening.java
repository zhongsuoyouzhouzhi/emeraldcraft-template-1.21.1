package com.zhouzhi.emeraldcraft.trade;

import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class VanillaEmeraldTradeListening {
    private static final int HAGGLE_COST = 2;
    private static final String DAY = "haggle_day";
    private static final String COUNT = "haggle_count";
    private static final String DISCOUNT = "haggle_discount";

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (!(event.getTarget() instanceof Villager villager)) return;
        ItemStack held = event.getItemStack();
        int trust = VillageTrust.get(villager, player);
        int day = (int) (serverLevel.getDayTime() / 24000L);

        if (player.isShiftKeyDown()) {
            if (held.is(Items.DIRT)) {
                event.setCanceled(true);
                VillagerBarter.tryBarter(player, villager, serverLevel);
                return;
            }
            if (!held.is(Items.EMERALD)) return;
            event.setCanceled(true);
            haggle(serverLevel, villager, player, trust, day);
            return;
        }

        if (held.is(Items.NAME_TAG) || held.is(Items.LEAD)) return;
        if (trust < TrustConfig.TRADE_MIN.get()) {
            event.setCanceled(true);
            deny(serverLevel, villager, player, trust);
            return;
        }
        applyPrices(villager, day, trust);
    }

    private void haggle(ServerLevel level, Villager villager, Player player, int trust, int day) {
        if (trust < TrustConfig.TRADE_MIN.get()) {
            deny(level, villager, player, trust);
            return;
        }
        if (villager.getOffers().isEmpty()) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.haggle_no_offer"), true);
            return;
        }
        int storedDay = TagChange.getOrCreateComponent(villager, DAY, -1);
        int count = storedDay == day ? TagChange.getOrCreateComponent(villager, COUNT, 0) : 0;
        int limit = VillageTrust.haggleLimit(trust);
        if (count >= limit) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.haggle_exhausted"), true);
            return;
        }
        if (!EmeraldGacha.payEmeralds(player, HAGGLE_COST)) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.gacha_insufficient", HAGGLE_COST), true);
            return;
        }
        int discount = (storedDay == day ? TagChange.getOrCreateComponent(villager, DISCOUNT, 0) : 0)
                + VillageTrust.haggleDiscount(trust);
        TagChange.saveComponent(villager, DAY, day);
        TagChange.saveComponent(villager, COUNT, count + 1);
        TagChange.saveComponent(villager, DISCOUNT, discount);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                villager.getX(), villager.getY() + 1.2D, villager.getZ(),
                12, 0.5D, 0.5D, 0.5D, 0.02D);
        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0F, 1.0F);
        SimpleUse.Message.send(player, Component.translatable(
                "message.emeraldcraft.haggle_success",
                limit - count - 1
        ), true);
    }

    private void applyPrices(Villager villager, int day, int trust) {
        if (villager.getOffers().isEmpty()) return;
        int storedDay = TagChange.getOrCreateComponent(villager, DAY, -1);
        int discount = storedDay == day ? TagChange.getOrCreateComponent(villager, DISCOUNT, 0) : 0;
        int delta = VillageTrust.priceDelta(trust);
        for (MerchantOffer offer : villager.getOffers()) {
            offer.resetSpecialPriceDiff();
            offer.addToSpecialPriceDiff(-discount + delta);
        }
    }

    private void deny(ServerLevel level, Villager villager, Player player, int trust) {
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                villager.getX(), villager.getY() + 2.0D, villager.getZ(),
                4, 0.3D, 0.2D, 0.3D, 0.0D);
        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.0F, 1.0F);
        SimpleUse.Message.send(player, Component.translatable(
                "message.emeraldcraft.trust_trade_blocked",
                trust,
                TrustConfig.TRADE_MIN.get()
        ), true);
    }
}
