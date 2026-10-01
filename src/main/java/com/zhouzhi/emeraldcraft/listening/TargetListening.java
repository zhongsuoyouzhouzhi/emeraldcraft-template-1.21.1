package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

public class TargetListening {
    @SubscribeEvent
    public void onLivingChangeTarget(LivingChangeTargetEvent event) {
        var living = event.getOriginalAboutToBeSetTarget();
        if (living != null) {
            if (SimpleUse.GenesisArmorNumber(living) == 4 && living.level().dimension().equals(Level.OVERWORLD)) {
                event.setCanceled(true);
            }
        }
    }
}
