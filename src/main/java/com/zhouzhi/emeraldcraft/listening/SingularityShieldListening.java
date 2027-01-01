package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.feature.combat.SingularityShieldManager;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.item.special.SingularityShieldItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class SingularityShieldListening {
    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || event.isCanceled()) {
            return;
        }
        if (!entity.isBlocking()) {
            return;
        }
        ItemStack use = entity.getUseItem();
        if (!use.is(ModItems.SINGULARITY_SHIELD.get())) {
            return;
        }
        float amount = event.getAmount();
        if (amount <= 0.0F) {
            return;
        }
        SingularityShieldItem.addAbsorbedDamage(use, amount);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) {
            return;
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            SingularityShieldManager.tickReleasing(level);
            for (ServerPlayer player : level.players()) {
                SingularityShieldManager.tick(level, player);
            }
        }
    }
}
