package com.zhouzhi.emeraldcraft.item.trade;

import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import com.zhouzhi.emeraldcraft.trade.AuctionSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class AuctionEmeraldItem extends Item {
    public AuctionEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).durability(256));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }
        if (TagChange.getOrCreateComponent(stack, "auction_active", false)) {
            AuctionSessions.bid(serverPlayer, stack);
            return InteractionResultHolder.success(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }
        AuctionSessions.start(serverPlayer, stack);
        return InteractionResultHolder.success(stack);
    }
}
