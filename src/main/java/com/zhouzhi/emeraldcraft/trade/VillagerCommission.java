package com.zhouzhi.emeraldcraft.trade;

import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.listening.AdvancementListening;
import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.UUID;

public final class VillagerCommission {
    public record Definition(Item item, int count, ItemStack reward, int trust) {
    }

    private static final String VILLAGER_KEY = "commission_villager";
    private static final String TYPE_KEY = "commission_type";
    private static final String COUNT_KEY = "commission_count";
    private static final String DAY_KEY = "commission_day";
    private static final int REWARD_EXP = 20;
    private static final int NEARBY_TRUST = 4;

    private static List<Definition> definitions;

    private VillagerCommission() {
    }

    public static List<Definition> definitions() {
        if (definitions == null) {
            definitions = List.of(
                    new Definition(Items.EMERALD, 8, new ItemStack(ModItems.EMERALD_TOKEN.get(), 3), 10),
                    new Definition(ModItems.REFINED_EMERALD.get(), 4, new ItemStack(ModItems.EMERALD_TOKEN.get(), 2), 12),
                    new Definition(ModItems.EMERALD_TOKEN.get(), 6, new ItemStack(Items.DIAMOND), 10),
                    new Definition(Items.WHEAT, 16, new ItemStack(Items.BREAD, 6), 8)
            );
        }
        return definitions;
    }

    public static Definition definition(int type) {
        List<Definition> list = definitions();
        return list.get(Math.max(0, Math.min(type, list.size() - 1)));
    }

    public static boolean hasActive(ServerPlayer player) {
        return !TagChange.getOrCreateComponent(player, VILLAGER_KEY, "").isEmpty();
    }

    public static UUID targetUuid(ServerPlayer player) {
        String raw = TagChange.getOrCreateComponent(player, VILLAGER_KEY, "");
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public static void clear(ServerPlayer player) {
        TagChange.saveComponent(player, VILLAGER_KEY, "");
        TagChange.saveComponent(player, TYPE_KEY, 0);
        TagChange.saveComponent(player, COUNT_KEY, 0);
    }

    public static void handleInteraction(ServerPlayer player, Villager villager, ServerLevel level) {
        if (hasActive(player)) {
            turnIn(player, villager, level);
        } else {
            ask(player, villager, level);
        }
    }

    private static void ask(ServerPlayer player, Villager villager, ServerLevel level) {
        int trust = VillageTrust.get(villager, player);
        if (trust < TrustConfig.COMMISSION_MIN.get()) {
            SimpleUse.Message.send(player, Component.translatable(
                    "message.emeraldcraft.commission_low_trust",
                    trust,
                    TrustConfig.COMMISSION_MIN.get()
            ), true);
            return;
        }
        int day = (int) (level.getDayTime() / 24000L);
        if (TagChange.getOrCreateComponent(player, DAY_KEY, -1) == day) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.commission_none"), true);
            return;
        }
        TagChange.saveComponent(player, DAY_KEY, day);
        if (level.getRandom().nextDouble() >= TrustConfig.COMMISSION_CHANCE.get()) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.commission_none"), true);
            return;
        }
        int type = level.getRandom().nextInt(definitions().size());
        Definition definition = definition(type);
        TagChange.saveComponent(player, VILLAGER_KEY, villager.getStringUUID());
        TagChange.saveComponent(player, TYPE_KEY, type);
        TagChange.saveComponent(player, COUNT_KEY, definition.count());
        SimpleUse.Message.send(player, Component.translatable(
                "message.emeraldcraft.commission_offer",
                new ItemStack(definition.item()).getHoverName(),
                definition.count()
        ).withStyle(ChatFormatting.GOLD), false);
        level.sendParticles(player, ParticleTypes.HAPPY_VILLAGER, true,
                villager.getX(), villager.getY() + 2.0D, villager.getZ(),
                8, 0.4D, 0.4D, 0.4D, 0.02D);
        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    private static void turnIn(ServerPlayer player, Villager villager, ServerLevel level) {
        UUID target = targetUuid(player);
        if (target == null) {
            clear(player);
            return;
        }
        if (!target.equals(villager.getUUID())) {
            Entity entity = level.getEntity(target);
            if (!(entity instanceof Villager)) {
                clear(player);
                SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.commission_none"), true);
                return;
            }
            String name = entity.getName().getString();
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.commission_busy", name), true);
            return;
        }
        Definition definition = definition(TagChange.getOrCreateComponent(player, TYPE_KEY, 0));
        int need = definition.count();
        int have = VillageTrust.countItems(player, definition.item());
        if (have < need) {
            SimpleUse.Message.send(player, Component.translatable(
                    "message.emeraldcraft.commission_need",
                    new ItemStack(definition.item()).getHoverName(),
                    need - have
            ), true);
            return;
        }
        VillageTrust.consumeItems(player, definition.item(), need);
        EmeraldGacha.give(player, definition.reward().copy());
        int newTrust = VillageTrust.add(villager, player, definition.trust());
        VillageTrust.addNearby(level, villager.position(), 16.0D, player, NEARBY_TRUST);
        player.giveExperiencePoints(REWARD_EXP);
        clear(player);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                villager.getX(), villager.getY() + 2.0D, villager.getZ(),
                30, 0.6D, 0.6D, 0.6D, 0.05D);
        level.sendParticles(ParticleTypes.ENCHANT,
                villager.getX(), villager.getY() + 2.2D, villager.getZ(),
                20, 0.5D, 0.5D, 0.5D, 0.02D);
        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        SimpleUse.Message.send(player, Component.translatable(
                "message.emeraldcraft.commission_done",
                definition.trust(),
                newTrust
        ).withStyle(ChatFormatting.GREEN), false);
        AdvancementListening.award(player, "first_commission");
    }

    public static void renderMarkers(ServerPlayer player, ServerLevel level) {
        UUID target = targetUuid(player);
        if (target != null) {
            Entity entity = level.getEntity(target);
            if (entity instanceof Villager villager && villager.isAlive()) {
                level.sendParticles(player, ParticleTypes.ENCHANT, true,
                        villager.getX(), villager.getY() + 2.2D, villager.getZ(),
                        2, 0.25D, 0.25D, 0.25D, 0.02D);
                if (villager.distanceToSqr(player) <= 1024.0D) {
                    level.sendParticles(player, ParticleTypes.GLOW, true,
                            villager.getX(), villager.getY() + 2.6D, villager.getZ(),
                            1, 0.2D, 0.1D, 0.2D, 0.0D);
                }
            }
            return;
        }
        for (Villager villager : VillageTrust.villagersNear(level, player, 16.0D)) {
            if (VillageTrust.get(villager, player) < TrustConfig.COMMISSION_MIN.get()) continue;
            if (level.getRandom().nextInt(3) != 0) continue;
            level.sendParticles(player, ParticleTypes.HAPPY_VILLAGER, true,
                    villager.getX(), villager.getY() + 2.2D, villager.getZ(),
                    1, 0.3D, 0.2D, 0.3D, 0.0D);
        }
    }
}
