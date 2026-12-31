package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.feature.entity.TimeStopManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

public class TimeStopListening {
    private static boolean frozenAt(Player player, BlockPos pos) {
        return TimeStopManager.isPositionFrozen(player.level(), pos) || TimeStopManager.isPositionFrozen(player.level(), player.position());
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (frozenAt(event.getEntity(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (frozenAt(event.getEntity(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (TimeStopManager.isPositionFrozen(event.getEntity().level(), event.getEntity().position())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (frozenAt(event.getEntity(), event.getTarget().blockPosition())
                || TimeStopManager.isPositionFrozen(event.getEntity().level(), event.getTarget().position())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (frozenAt(event.getEntity(), event.getTarget().blockPosition())
                || TimeStopManager.isPositionFrozen(event.getEntity().level(), event.getTarget().position())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        if (TimeStopManager.isPositionFrozen(event.getEntity().level(), event.getEntity().position())
                || TimeStopManager.isPositionFrozen(event.getEntity().level(), event.getTarget().position())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (TimeStopManager.isPositionFrozen(event.getPlayer().level(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (TimeStopManager.isPositionFrozen(event.getEntity().level(), event.getPos())) {
            event.setCanceled(true);
        }
    }
}
