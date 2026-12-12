package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.trade.VillagerCommission;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class VillagerCommissionListening {
    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getTarget() instanceof Villager villager)) return;
        if (!player.isShiftKeyDown()) return;
        if (!event.getItemStack().isEmpty()) return;
        VillagerCommission.handleInteraction(player, villager, serverLevel);
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) return;
        if (event.getServer().getTickCount() % 20 != 0) return;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            VillagerCommission.renderMarkers(player, level);
        }
    }
}
