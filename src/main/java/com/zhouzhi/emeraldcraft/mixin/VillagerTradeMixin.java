package com.zhouzhi.emeraldcraft.mixin;

import com.zhouzhi.emeraldcraft.trade.GiantificationTrade;
import com.zhouzhi.emeraldcraft.trade.VillageTradePricing;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public abstract class VillagerTradeMixin {
    @Inject(method = "startTrading", at = @At("HEAD"))
    private void emeraldcraft$prepareTrading(Player player, CallbackInfo ci) {
        Villager villager = (Villager) (Object) this;
        if (villager.level() instanceof ServerLevel serverLevel) {
            GiantificationTrade.refresh(villager, player, serverLevel);
            VillageTradePricing.apply(villager, player);
        }
    }
}
