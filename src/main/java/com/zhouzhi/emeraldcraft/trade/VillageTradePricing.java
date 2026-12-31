package com.zhouzhi.emeraldcraft.trade;


import com.zhouzhi.emeraldcraft.util.ComponentData;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;

public final class VillageTradePricing {
    private static final String DAY = "haggle_day";
    private static final String DISCOUNT = "haggle_discount";

    private VillageTradePricing() {
    }

    public static void apply(Villager villager, Player player) {
        int trust = VillageTrust.get(villager, player);
        int day = (int) (villager.level().getDayTime() / 24000L);
        int storedDay = ComponentData.getOrCreateComponent(villager, DAY, -1);
        int discount = storedDay == day ? ComponentData.getOrCreateComponent(villager, DISCOUNT, 0) : 0;
        int delta = VillageTrust.priceDelta(trust);
        for (MerchantOffer offer : villager.getOffers()) {
            if (offer instanceof GiantificationOffer) {
                continue;
            }
            offer.resetSpecialPriceDiff();
            offer.addToSpecialPriceDiff(-discount + delta);
        }
    }
}
