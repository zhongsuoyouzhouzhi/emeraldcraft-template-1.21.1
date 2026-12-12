package com.zhouzhi.emeraldcraft.item.combat;

import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class FrostEmeraldItem extends Item {
    private static final double RADIUS = 6.0D;
    private static final int FROZEN_TICKS = 400;

    public FrostEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).durability(1024));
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
        AABB area = player.getBoundingBox().inflate(RADIUS);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isInvulnerable());
        for (LivingEntity target : targets) {
            target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + FROZEN_TICKS, FROZEN_TICKS * 2));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1, false, false));
            target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 0, false, false));
            target.hurt(serverLevel.damageSources().magic(), 12.0F);
        }
        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                80, RADIUS * 0.8D, 1.5D, RADIUS * 0.8D, 0.1D);
        serverLevel.sendParticles(ParticleTypes.ITEM_SNOWBALL,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                40, RADIUS * 0.7D, 1.2D, RADIUS * 0.7D, 0.15D);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.4F, 0.6F);
        if (!SimpleUse.GameTypeGetter.isCreativeOrSpectator(player)) {
            stack.hurtAndBreak(20, serverLevel, player, item -> {
            });
        }
        player.getCooldowns().addCooldown(this, 120);
        return InteractionResultHolder.success(stack);
    }
}
