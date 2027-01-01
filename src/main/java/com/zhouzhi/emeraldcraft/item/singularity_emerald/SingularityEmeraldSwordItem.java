package com.zhouzhi.emeraldcraft.item.singularity_emerald;

import com.zhouzhi.emeraldcraft.feature.combat.OblivionEmeraldAbilities;
import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SingularityEmeraldSwordItem extends SwordItem {
    private static final int BAR_COLOR = FastColor.ARGB32.color(0, 34, 0, 226);

    public SingularityEmeraldSwordItem() {
        super(SingularityEmeraldTier.INSTANCE, createProperties());
    }

    private static Item.Properties createProperties() {
        return new Item.Properties()
                .attributes(SwordItem.createAttributes(SingularityEmeraldTier.INSTANCE, 20.0F, -1.8F))
                .fireResistant()
                .rarity(Rarity.EPIC);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> result = super.use(level, player, hand);
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && OblivionEmeraldAbilities.OblivionEmeraldSwordRight_click(player) != 0) {
            player.getCooldowns().addCooldown(this, 80);
            if (!GameModeUtils.isCreativeOrSpectator(player) && level instanceof ServerLevel serverLevel) {
                stack.hurtAndBreak(250, serverLevel, player, item -> {
                });
            }
        }
        return result;
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return BAR_COLOR;
    }
}
