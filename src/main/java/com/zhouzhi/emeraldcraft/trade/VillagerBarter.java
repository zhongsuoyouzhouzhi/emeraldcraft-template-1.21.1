package com.zhouzhi.emeraldcraft.trade;

import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class VillagerBarter {
    private static final String DAY_KEY = "barter_day";
    private static final String COUNT_KEY = "barter_count";
    private static final int TRUST_GAIN = 2;

    private VillagerBarter() {
    }

    public static void tryBarter(Player player, Villager villager, ServerLevel level) {
        int trust = VillageTrust.get(villager, player);
        if (trust < TrustConfig.BARTER_TRUST_MIN.get()) {
            SimpleUse.Message.send(player, Component.translatable(
                    "message.emeraldcraft.barter_low_trust",
                    trust,
                    TrustConfig.BARTER_TRUST_MIN.get()
            ), true);
            return;
        }
        int day = (int) (level.getDayTime() / 24000L);
        int storedDay = TagChange.getOrCreateComponent(player, DAY_KEY, -1);
        int count = storedDay == day ? TagChange.getOrCreateComponent(player, COUNT_KEY, 0) : 0;
        int limit = TrustConfig.BARTER_DAILY_LIMIT.get();
        if (count >= limit) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.barter_exhausted"), true);
            return;
        }
        int cost = TrustConfig.BARTER_COST_COUNT.get();
        int have = VillageTrust.countItems(player, Items.DIRT);
        if (have < cost) {
            SimpleUse.Message.send(player, Component.translatable(
                    "message.emeraldcraft.barter_need",
                    cost - have
            ), true);
            return;
        }
        VillageTrust.consumeItems(player, Items.DIRT, cost);
        ItemStack reward = roll(level);
        EmeraldGacha.give(player, reward);
        TagChange.saveComponent(player, DAY_KEY, day);
        TagChange.saveComponent(player, COUNT_KEY, count + 1);
        VillageTrust.add(villager, player, TRUST_GAIN);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                villager.getX(), villager.getY() + 1.6D, villager.getZ(),
                16, 0.5D, 0.5D, 0.5D, 0.03D);
        level.sendParticles(ParticleTypes.END_ROD,
                villager.getX(), villager.getY() + 1.2D, villager.getZ(),
                8, 0.4D, 0.4D, 0.4D, 0.05D);
        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_TRADE, SoundSource.NEUTRAL, 1.0F, 1.1F);
        SimpleUse.Message.send(player, Component.translatable(
                "message.emeraldcraft.barter_done",
                reward.getHoverName(),
                reward.getCount()
        ).withStyle(ChatFormatting.GREEN), false);
    }

    private static ItemStack roll(ServerLevel level) {
        return switch (level.getRandom().nextInt(3)) {
            case 0 -> new ItemStack(Items.DIAMOND, 1);
            case 1 -> new ItemStack(ModItems.REFINED_EMERALD.get(), 2);
            default -> new ItemStack(ModItems.EMERALD_TOKEN.get(), 4);
        };
    }
}
