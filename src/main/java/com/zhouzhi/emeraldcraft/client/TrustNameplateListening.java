package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.compat.mca.VillagerCompat;
import com.zhouzhi.emeraldcraft.init.TrustConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID, value = Dist.CLIENT)
public final class TrustNameplateListening {
    private TrustNameplateListening() {
    }

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (!TrustConfig.NAMEPLATE_ENABLED.get()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!VillagerCompat.isVillager(entity)) {
            return;
        }
        Integer trust = TrustClientData.entityTrust(entity.getId());
        if (trust == null) {
            return;
        }
        Component suffix = Component.literal(" " + trust + "/" + TrustConfig.TRUST_MAX.get())
                .withStyle(Style.EMPTY.withColor(TrustClientData.colorFor(trust) & 0xFFFFFF));
        event.setContent(event.getContent().copy().append(suffix));
        event.setCanRender(TriState.TRUE);
    }
}
