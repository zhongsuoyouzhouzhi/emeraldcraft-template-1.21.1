package com.zhouzhi.emeraldcraft.listening;


import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

public class TargetListening {
    @SubscribeEvent
    public void onLivingChangeTarget(LivingChangeTargetEvent event) {
        var living = event.getOriginalAboutToBeSetTarget();
        if (living != null) {
            var dimension = living.level().dimension();
            if (ArmorUtils.GenesisArmorNumber(living) == 4 && dimension.equals(Level.OVERWORLD)) {
                event.setCanceled(true);
            } else if (ArmorUtils.InfernoArmorNumber(living) == 4 && dimension.equals(Level.NETHER)) {
                event.setCanceled(true);
            } else if (ArmorUtils.OblivionArmorNumber(living) == 4 && dimension.equals(Level.END)) {
                event.setCanceled(true);
            } else if (ArmorUtils.SingularityArmorNumber(living) == 4 && dimension.equals(Level.END)) {
                event.setCanceled(true);
            }
        }
    }
}
