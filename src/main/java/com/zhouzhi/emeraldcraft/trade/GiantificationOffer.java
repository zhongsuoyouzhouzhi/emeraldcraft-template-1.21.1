package com.zhouzhi.emeraldcraft.trade;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public class GiantificationOffer extends MerchantOffer {
    public GiantificationOffer(ItemStack book) {
        super(new ItemCost(Items.EMERALD, GiantificationTrade.EMERALD_PRICE), book, 12, 0, 0.0F);
    }

    @Override
    public ItemStack getCostA() {
        return new ItemStack(Items.EMERALD, GiantificationTrade.EMERALD_PRICE);
    }

    @Override
    public int getSpecialPriceDiff() {
        return 0;
    }

    @Override
    public void setSpecialPriceDiff(int diff) {
    }

    @Override
    public void addToSpecialPriceDiff(int add) {
    }

    @Override
    public void resetSpecialPriceDiff() {
    }

    @Override
    public int getDemand() {
        return 0;
    }

    @Override
    public void updateDemand() {
    }

    @Override
    public float getPriceMultiplier() {
        return 0.0F;
    }

    @Override
    public MerchantOffer copy() {
        return new GiantificationOffer(this.getResult().copy());
    }
}
