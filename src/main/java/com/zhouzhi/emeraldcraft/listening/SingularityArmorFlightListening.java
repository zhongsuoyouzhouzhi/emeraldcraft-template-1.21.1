package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.feature.combat.SingularityGravityManager;
import com.zhouzhi.emeraldcraft.init.BalanceConfig;
import com.zhouzhi.emeraldcraft.potion.FlightAbilityManager;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class SingularityArmorFlightListening {
    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) {
            return;
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            SingularityGravityManager.tickFields(level);
            for (ServerPlayer player : level.players()) {
                int armorCount = ArmorUtils.SingularityArmorNumber(player);
                boolean fullSet = armorCount == 4;
                boolean flightEnabled = fullSet && BalanceConfig.SINGULARITY_SET_FLIGHT_ENABLED.get();
                FlightAbilityManager.setArmorFlight(player, flightEnabled);
                if (fullSet) {
                    player.fallDistance = 0.0F;
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 1, false, false));
                    player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    player.removeEffect(MobEffects.WEAKNESS);
                    player.removeEffect(MobEffects.DIG_SLOWDOWN);
                } else if (armorCount >= 2) {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, false, false));
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FlightAbilityManager.setArmorFlight(player, false);
            FlightAbilityManager.clear(player.getUUID());
        }
    }
}
