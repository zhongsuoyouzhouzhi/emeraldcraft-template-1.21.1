package com.zhouzhi.emeraldcraft.trade;

import com.zhouzhi.emeraldcraft.init.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

public final class GiantificationTrade {
    public static final int REQUIRED_TRUST = 150;
    public static final int EMERALD_PRICE = 64;

    private GiantificationTrade() {
    }

    public static boolean isEligible(Villager villager, Player player) {
        return villager.getVillagerData().getProfession() == VillagerProfession.LIBRARIAN
                && VillageTrust.get(villager, player) >= REQUIRED_TRUST;
    }

    public static void refresh(Villager villager, Player player, ServerLevel level) {
        villager.getOffers().removeIf(offer -> offer instanceof GiantificationOffer);
        if (!isEligible(villager, player)) {
            return;
        }
        Holder<Enchantment> enchantment = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.GIANTIFICATION);
        ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, 1));
        villager.getOffers().add(new GiantificationOffer(book));
    }
}
