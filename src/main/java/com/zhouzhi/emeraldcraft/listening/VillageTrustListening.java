package com.zhouzhi.emeraldcraft.listening;


import com.zhouzhi.emeraldcraft.compat.mca.VillagerCompat;
import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.network.TrustSyncMessage;
import com.zhouzhi.emeraldcraft.trade.VillageTrust;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Comparator;
import java.util.List;

public class VillageTrustListening {
    @SubscribeEvent
    public void onVillagerDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (!VillagerCompat.isVillager(target)) return;
        LivingEntity villager = target;
        if (event.getNewDamage() <= 0.0F) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (!(target.level() instanceof ServerLevel level)) return;
        if (event.getNewDamage() >= target.getHealth()) return;
        VillageTrust.addEntity(villager, player, -effectivePenalty(villager, player, TrustConfig.ATTACK_VICTIM_PENALTY.get()), true);
        int witnesses = penalizeWitnesses(level, villager, player, TrustConfig.ATTACK_WITNESS_PENALTY.get());
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                villager.getX(), villager.getY() + 2.0D, villager.getZ(),
                6, 0.3D, 0.2D, 0.3D, 0.0D);
        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.0F, 1.0F);
        if (witnesses > 0) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.trust_down_nearby", witnesses), true);
        } else {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.trust_down_victim"), true);
        }
        angerGolems(level, villager.position(), player);
    }

    @SubscribeEvent
    public void onVillagerDeath(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (!VillagerCompat.isVillager(target)) return;
        LivingEntity villager = target;
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (!(target.level() instanceof ServerLevel level)) return;
        int witnesses = penalizeWitnesses(level, villager, player, TrustConfig.KILL_WITNESS_PENALTY.get());
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                villager.getX(), villager.getY() + 1.0D, villager.getZ(),
                10, 0.4D, 0.4D, 0.4D, 0.02D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE,
                villager.getX(), villager.getY() + 0.8D, villager.getZ(),
                8, 0.3D, 0.3D, 0.3D, 0.01D);
        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.4F, 0.8F);
        if (witnesses > 0) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.trust_down_nearby", witnesses), true);
        }
        angerGolems(level, villager.position(), player);
    }

    @SubscribeEvent
    public void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!event.getEffectInstance().getEffect().is(MobEffects.HERO_OF_THE_VILLAGE)) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        int day = (int) (level.getDayTime() / 24000L);
        if (ComponentData.getOrCreateComponent(player, "hero_trust_day", -1) == day) return;
        ComponentData.saveComponent(player, "hero_trust_day", day);
        List<Villager> villagers = VillageTrust.villagersNear(level, player.position(), TrustConfig.HERO_RADIUS.get());
        for (Villager villager : villagers) {
            VillageTrust.add(villager, player, TrustConfig.HERO_GAIN.get());
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + 2.0D, player.getZ(),
                60, 3.0D, 1.5D, 3.0D, 0.05D);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                20, 1.5D, 1.0D, 1.5D, 0.2D);
        level.playSound(null, player.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        MessageUtils.send(player, Component.translatable("message.emeraldcraft.hero_trust", TrustConfig.HERO_GAIN.get()), false);
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) return;
        MinecraftServer server = event.getServer();
        long tick = server.getTickCount();
        if (tick % 10 == 0) {
            updateVillagerFear(server);
            syncHud(server);
        }
        if (tick % Math.max(1, TrustConfig.RAID_CHECK_INTERVAL.get()) == 0) {
            tryTriggerRaids(server);
        }
        if (tick % Math.max(1, TrustConfig.BREEDING_INTERVAL.get()) == 0) {
            encourageBreeding(server);
        }
    }

    private void updateVillagerFear(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            int threshold = VillageTrust.fleeThreshold(player);
            boolean fearing = false;
            for (Villager villager : VillageTrust.villagersNear(level, player, 16.0D)) {
                int trust = VillageTrust.get(villager, player);
                if (villager.getTradingPlayer() == player && trust < TrustConfig.TRADE_MIN.get()) {
                    player.closeContainer();
                }
                if (trust >= threshold || villager.isSleeping()) continue;
                Vec3 away = villager.position().subtract(player.position());
                if (away.lengthSqr() < 1.0E-4D) {
                    away = new Vec3(1.0D, 0.0D, 0.0D);
                }
                Vec3 target = villager.position().add(away.normalize().scale(12.0D));
                villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, 1.3F, 1));
                if (!villager.hasEffect(MobEffects.MOVEMENT_SPEED)) {
                    villager.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false));
                }
                if (level.getRandom().nextInt(6) == 0) {
                    level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.7F, 1.2F);
                    level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                            villager.getX(), villager.getY() + 2.0D, villager.getZ(),
                            3, 0.3D, 0.2D, 0.3D, 0.0D);
                }
                fearing = true;
            }
            boolean shown = ComponentData.getOrCreateComponent(player, "trust_fear_shown", false);
            if (fearing && !shown) {
                ComponentData.saveComponent(player, "trust_fear_shown", true);
                MessageUtils.send(player, Component.translatable("message.emeraldcraft.trust_fear"), true);
            } else if (!fearing && shown) {
                ComponentData.saveComponent(player, "trust_fear_shown", false);
            }
            angerGolemsIfHated(level, player);
        }
    }

    private void syncHud(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            List<TrustSyncMessage.Entry> entries = new java.util.ArrayList<>();
            if (TrustConfig.NAMEPLATE_ENABLED.get()) {
                for (LivingEntity villager : VillageTrust.villagersLikeNear(level, player.position(), TrustConfig.NAMEPLATE_RANGE.get())) {
                    entries.add(new TrustSyncMessage.Entry(String.valueOf(villager.getId()),
                            VillageTrust.getEntity(villager, player)));
                }
            }
            PacketDistributor.sendToPlayer(player, new TrustSyncMessage(TrustSyncMessage.MODE_ENTITY, entries));
        }
    }

    private void tryTriggerRaids(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            int day = (int) (level.getDayTime() / 24000L);
            int lastDay = ComponentData.getOrCreateComponent(player, "raid_day", -10000);
            if (day - lastDay < TrustConfig.RAID_COOLDOWN_DAYS.get()) continue;
            List<Villager> villagers = VillageTrust.villagersNear(level, player, 32.0D);
            if (villagers.isEmpty()) continue;
            boolean hated = villagers.stream().anyMatch(villager ->
                    VillageTrust.get(villager, player) < TrustConfig.RAID_TRUST_BELOW.get());
            if (!hated) continue;
            if (level.getRandom().nextDouble() >= TrustConfig.RAID_CHANCE.get()) continue;
            BlockPos pos = villagers.get(0).blockPosition();
            if (level.getRaids().createOrExtendRaid(player, pos) != null) {
                ComponentData.saveComponent(player, "raid_day", day);
                level.playSound(null, player.blockPosition(), SoundEvents.PILLAGER_AMBIENT, SoundSource.NEUTRAL, 1.5F, 0.8F);
                MessageUtils.send(player, Component.translatable("message.emeraldcraft.raid_triggered"), false);
            }
        }
    }

    private void encourageBreeding(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            List<Villager> villagers = VillageTrust.villagersNear(level, player, 12.0D)
                    .stream()
                    .filter(villager -> !villager.isBaby() && !villager.isSleeping()
                            && VillageTrust.get(villager, player) >= TrustConfig.BREEDING_TRUST_ABOVE.get())
                    .toList();
            if (villagers.size() < 2) continue;
            if (level.getRandom().nextDouble() >= TrustConfig.BREEDING_CHANCE.get()) continue;
            Villager first = villagers.get(0);
            Villager second = villagers.get(1);
            if (!first.canBreed() || !second.canBreed()) continue;
            first.getBrain().setMemory(MemoryModuleType.BREED_TARGET, second);
            second.getBrain().setMemory(MemoryModuleType.BREED_TARGET, first);
            level.sendParticles(ParticleTypes.HEART,
                    (first.getX() + second.getX()) * 0.5D,
                    (first.getY() + second.getY()) * 0.5D + 1.5D,
                    (first.getZ() + second.getZ()) * 0.5D,
                    8, 0.4D, 0.4D, 0.4D, 0.02D);
        }
    }

    private static int effectivePenalty(LivingEntity villager, Player player, int base) {
        if (VillageTrust.getEntity(villager, player) >= TrustConfig.TRUST_ELITE_THRESHOLD.get()) {
            return Math.max(TrustConfig.ELITE_PENALTY_FLOOR.get(),
                    base / Math.max(1, TrustConfig.ELITE_PENALTY_DIVISOR.get()));
        }
        return base;
    }

    private int penalizeWitnesses(ServerLevel level, LivingEntity victim, Player player, int penalty) {
        List<LivingEntity> villagers = VillageTrust.villagersLikeNear(level, victim.position(), TrustConfig.WITNESS_RADIUS.get());
        villagers.sort(Comparator.comparingDouble(villager -> villager.distanceToSqr(victim)));
        int affected = 0;
        for (LivingEntity witness : villagers) {
            if (witness == victim || witness.isSleeping()) continue;
            if (affected >= TrustConfig.WITNESS_CAP.get()) break;
            VillageTrust.addEntity(witness, player, -effectivePenalty(witness, player, penalty), true);
            affected++;
        }
        return affected;
    }

    private void angerGolems(ServerLevel level, Vec3 center, Player player) {
        for (IronGolem golem : level.getEntitiesOfClass(IronGolem.class,
                new net.minecraft.world.phys.AABB(center.x - TrustConfig.GOLEM_RADIUS.get(), center.y - TrustConfig.GOLEM_RADIUS.get(), center.z - TrustConfig.GOLEM_RADIUS.get(),
                        center.x + TrustConfig.GOLEM_RADIUS.get(), center.y + TrustConfig.GOLEM_RADIUS.get(), center.z + TrustConfig.GOLEM_RADIUS.get()),
                IronGolem::isAlive)) {
            golem.setTarget(player);
            golem.setPersistentAngerTarget(player.getUUID());
        }
    }

    private void angerGolemsIfHated(ServerLevel level, ServerPlayer player) {
        boolean hated = VillageTrust.villagersNear(level, player, 16.0D).stream()
                .anyMatch(villager -> VillageTrust.get(villager, player) < TrustConfig.GOLEM_AGGRO_BELOW.get());
        if (hated) {
            angerGolems(level, player.position(), player);
        }
    }
}
