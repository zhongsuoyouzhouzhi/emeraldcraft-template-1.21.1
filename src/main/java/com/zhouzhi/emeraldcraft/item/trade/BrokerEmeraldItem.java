package com.zhouzhi.emeraldcraft.item.trade;


import com.zhouzhi.emeraldcraft.trade.VillageTrust;
import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

public class BrokerEmeraldItem extends Item {
    public BrokerEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).durability(256));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Level level = player.level();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        if (!(target instanceof Villager villager)) {
            return InteractionResult.PASS;
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.CONSUME;
        }
        MerchantOffers offers = villager.getOffers();
        if (offers.isEmpty()) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.broker_no_offer"), true);
            return InteractionResult.CONSUME;
        }
        villager.restock();
        for (MerchantOffer offer : offers) {
            offer.addToSpecialPriceDiff(-3);
        }
        villager.setVillagerXp(villager.getVillagerXp() + 2);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                villager.getX(), villager.getY() + 1.2D, villager.getZ(),
                16, 0.5D, 0.6D, 0.5D, 0.02D);
        serverLevel.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_TRADE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        if (!GameModeUtils.isCreativeOrSpectator(player)) {
            stack.hurtAndBreak(4, serverLevel, player, item -> {
            });
        }
        player.getCooldowns().addCooldown(this, 600);
        int trust = VillageTrust.add(villager, player, 8);
        MessageUtils.send(player, Component.translatable("message.emeraldcraft.broker_success", 3), true);
        MessageUtils.send(player, Component.translatable("message.emeraldcraft.trust_up_villager", trust), true);
        return InteractionResult.CONSUME;
    }
}
