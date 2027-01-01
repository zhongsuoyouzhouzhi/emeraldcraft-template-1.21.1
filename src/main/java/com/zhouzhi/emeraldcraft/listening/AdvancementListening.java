package com.zhouzhi.emeraldcraft.listening;


import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class AdvancementListening {
    @SubscribeEvent
    public void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack crafted = event.getCrafting();
        if (crafted.is(ModItems.EMERALD_UPGRADE_CORE.get())) {
            award(player, "fourth_enhancement");
        } else if (crafted.is(ModItems.LAVA_EMERALD.get())) {
            award(player, "craft_lava_emerald");
        } else if (crafted.is(ModItems.VOID_EMERALD.get())) {
            award(player, "craft_void_emerald");
        } else if (crafted.is(ModTags.EMERALD_SPEARS)) {
            award(player, "craft_emerald_spear");
        }
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) {
            return;
        }
        if (event.getServer().getTickCount() % 20 != 0) {
            return;
        }
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (ArmorUtils.GenesisArmorNumber(player) == 4) {
                award(player, "genesis_grace");
            } else if (ArmorUtils.InfernoArmorNumber(player) == 4) {
                award(player, "inferno_wrath");
            } else if (ArmorUtils.OblivionArmorNumber(player) == 4) {
                award(player, "oblivion_void");
            } else if (ArmorUtils.SingularityArmorNumber(player) == 4) {
                award(player, "oblivion_void");
            }
        }
    }

    public static void award(ServerPlayer player, String id) {
        AdvancementHolder holder = player.server.getAdvancements().get(ResourceLocation.parse("emeraldcraft:" + id));
        if (holder == null) {
            return;
        }
        var progress = player.getAdvancements().getOrStartProgress(holder);
        if (progress.isDone()) {
            return;
        }
        for (String criteria : progress.getRemainingCriteria()) {
            player.getAdvancements().award(holder, criteria);
        }
    }
}
