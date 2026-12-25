package com.zhouzhi.emeraldcraft.item.trade;


import com.zhouzhi.emeraldcraft.trade.EmeraldGacha;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class EmeraldLedgerItem extends Item {
    private static final String PITY = "ledger_pity";

    public EmeraldLedgerItem() {
        super(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).durability(512));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.success(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }
        boolean ten = player.isShiftKeyDown();
        int cost = ten ? 8 : 1;
        if (!EmeraldGacha.payEmeralds(player, cost)) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.gacha_insufficient", cost), true);
            return InteractionResultHolder.fail(stack);
        }
        int pity = ComponentData.getOrCreateComponent(stack, PITY, 0);
        int rolls = ten ? 10 : 1;
        List<EmeraldGacha.Lot> lots = new ArrayList<>(rolls);
        boolean big = ten;
        for (int i = 0; i < rolls; i++) {
            pity++;
            EmeraldGacha.Lot lot;
            if (pity >= 10) {
                lot = EmeraldGacha.roll(serverLevel, serverLevel.getRandom(), EmeraldGacha.Tier.RARE);
                pity = 0;
            } else {
                lot = EmeraldGacha.roll(serverLevel, serverLevel.getRandom());
            }
            if (lot.tier().ordinal() >= EmeraldGacha.Tier.RARE.ordinal()) {
                big = true;
            }
            EmeraldGacha.give(player, lot.stack());
            lots.add(lot);
        }
        ComponentData.saveComponent(stack, PITY, pity);
        EmeraldGacha.playEffect(player, serverLevel, big);
        if (ten) {
            EmeraldGacha.showSummary(player, lots);
        } else {
            EmeraldGacha.showResult(player, lots.get(0));
        }
        if (!GameModeUtils.isCreativeOrSpectator(player)) {
            stack.hurtAndBreak(ten ? 2 : 1, serverLevel, player, item -> {
            });
        }
        player.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.success(stack);
    }
}
