package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.trade.VillageTrust;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;

public class VillagerAuraListening {
    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) return;
        if (event.getServer().getTickCount() % Math.max(1, TrustConfig.AURA_INTERVAL.get()) != 0) return;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            boolean genesis = VillageTrust.hasGenesisPower(player);
            boolean oblivion = VillageTrust.hasOblivionPower(player);
            boolean inferno = VillageTrust.hasInfernoPower(player);
            if (!genesis && !oblivion && !inferno) continue;
            List<LivingEntity> villagers = VillageTrust.villagersLikeNear(level, player.position(), 16.0D);
            for (LivingEntity villager : villagers) {
                if (genesis) {
                    VillageTrust.addEntity(villager, player, TrustConfig.GENESIS_GAIN.get(), true);
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            villager.getX(), villager.getY() + 2.0D, villager.getZ(),
                            3, 0.3D, 0.3D, 0.3D, 0.0D);
                }
                if (oblivion) {
                    int min = TrustConfig.OBLIVION_MIN.get();
                    int max = Math.max(min, TrustConfig.OBLIVION_MAX.get());
                    int amount = min + level.getRandom().nextInt(max - min + 1);
                    boolean positive = level.getRandom().nextBoolean();
                    VillageTrust.addEntity(villager, player, positive ? amount : -amount, true);
                    level.sendParticles(ParticleTypes.WITCH,
                            villager.getX(), villager.getY() + 1.8D, villager.getZ(),
                            3, 0.4D, 0.4D, 0.4D, 0.01D);
                    level.sendParticles(ParticleTypes.PORTAL,
                            villager.getX(), villager.getY() + 1.2D, villager.getZ(),
                            4, 0.4D, 0.6D, 0.4D, 0.05D);
                    if (level.getRandom().nextInt(5) == 0) {
                        villager.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false));
                    }
                }
            }
            if (genesis) {
                level.sendParticles(ParticleTypes.END_ROD,
                        player.getX(), player.getY() + 1.5D, player.getZ(),
                        4, 0.5D, 0.5D, 0.5D, 0.02D);
            }
            if (inferno) {
                level.sendParticles(ParticleTypes.SMOKE,
                        player.getX(), player.getY() + 1.0D, player.getZ(),
                        8, 0.6D, 0.8D, 0.6D, 0.02D);
                level.sendParticles(ParticleTypes.FLAME,
                        player.getX(), player.getY() + 1.0D, player.getZ(),
                        4, 0.5D, 0.6D, 0.5D, 0.01D);
                for (LivingEntity villager : villagers) {
                    if (level.getRandom().nextInt(4) == 0) {
                        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.6F, 1.3F);
                    }
                }
            }
        }
    }
}
