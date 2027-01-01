package com.zhouzhi.emeraldcraft.trade;

import com.zhouzhi.emeraldcraft.compat.spear.EmeraldSpearItems;
import com.zhouzhi.emeraldcraft.init.ModItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.List;

public class EmeraldTrades {
    @SubscribeEvent
    public void onVillagerTrades(VillagerTradesEvent event) {
        VillagerProfession type = event.getType();
        Int2ObjectMap<List<ItemListing>> trades = event.getTrades();
        if (type == VillagerProfession.FARMER || type == VillagerProfession.TOOLSMITH || type == VillagerProfession.WEAPONSMITH) {
            add(trades, 1, new BasicItemListing(new ItemStack(Items.EMERALD, 2), new ItemStack(ModItems.EMERALD_TOKEN.get()), 12, 5, 0.05F));
            add(trades, 1, new BasicItemListing(new ItemStack(ModItems.EMERALD_TOKEN.get()), new ItemStack(Items.EMERALD, 4), 12, 5, 0.05F));
        }
        if (type == VillagerProfession.LIBRARIAN || type == VillagerProfession.CLERIC) {
            add(trades, 2, new BasicItemListing(new ItemStack(ModItems.EMERALD_TOKEN.get(), 4), new ItemStack(ModItems.LEDGER_EMERALD.get()), 6, 10, 0.05F));
        }
        if (type == VillagerProfession.CARTOGRAPHER || type == VillagerProfession.MASON) {
            add(trades, 3, new BasicItemListing(new ItemStack(ModItems.EMERALD_TOKEN.get(), 6), new ItemStack(ModItems.ARCHITECT_EMERALD.get()), 4, 15, 0.05F));
        }
        if (type == VillagerProfession.TOOLSMITH || type == VillagerProfession.WEAPONSMITH) {
            add(trades, 4, new BasicItemListing(new ItemStack(ModItems.EMERALD_TOKEN.get(), 8), new ItemStack(ModItems.REFINED_EMERALD.get()), new ItemStack(ModItems.VEIN_EMERALD.get()), 3, 20, 0.05F));
        }
        if (type == VillagerProfession.WEAPONSMITH) {
            if (EmeraldSpearItems.isAvailable()) {
                add(trades, 3, new BasicItemListing(new ItemStack(Items.EMERALD, 16), new ItemStack(ModItems.REFINED_EMERALD_SPEAR.get()), 3, 15, 0.05F));
                add(trades, 4, new BasicItemListing(new ItemStack(ModItems.EMERALD_TOKEN.get(), 16), new ItemStack(ModItems.REFINED_EMERALD_SPEAR_T_3.get()), 2, 25, 0.05F));
            }
        }
    }

    @SubscribeEvent
    public void onWandererTrades(WandererTradesEvent event) {
        event.getGenericTrades().add(new BasicItemListing(new ItemStack(Items.EMERALD, 3), new ItemStack(ModItems.EMERALD_TOKEN.get(), 2), 12, 5, 0.05F));
        event.getRareTrades().add(new BasicItemListing(new ItemStack(Items.EMERALD, 16), new ItemStack(ModItems.BROKER_EMERALD.get()), 3, 20, 0.05F));
    }

    private static void add(Int2ObjectMap<List<ItemListing>> trades, int level, ItemListing listing) {
        List<ItemListing> listings = trades.get(level);
        if (listings != null) {
            listings.add(listing);
        }
    }
}
