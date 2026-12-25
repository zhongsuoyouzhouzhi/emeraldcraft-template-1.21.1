package com.zhouzhi.emeraldcraft.item.trade;


import com.zhouzhi.emeraldcraft.init.TrustConfig;
import com.zhouzhi.emeraldcraft.trade.VillageTrust;
import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class EmeraldTokenItem extends Item {
    public EmeraldTokenItem() {
        super(new Item.Properties().rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        if (!(target instanceof Villager villager)) {
            return InteractionResult.PASS;
        }
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.CONSUME;
        }
        if (VillageTrust.get(villager, player) >= TrustConfig.TRUST_HARD_MAX.get()) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.trust_max"), true);
            return InteractionResult.CONSUME;
        }
        int after = VillageTrust.add(villager, player, 5);
        if (!GameModeUtils.isCreativeOrSpectator(player)) {
            stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, 10);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                villager.getX(), villager.getY() + 1.2D, villager.getZ(),
                12, 0.4D, 0.5D, 0.4D, 0.02D);
        serverLevel.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0F, 1.0F);
        MessageUtils.send(player, Component.translatable("message.emeraldcraft.trust_up_villager", after), true);
        return InteractionResult.CONSUME;
    }
}
