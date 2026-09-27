package com.zhouzhi.emeraldcraft.item.genesis_emerald;

import com.zhouzhi.emeraldcraft.entity.GenesisEmeraldArrow;
import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.function.Predicate;

public class GenesisEmeraldBowItem extends BowItem {
    public GenesisEmeraldBowItem() {
        super(new Properties()
                .durability(38428)
                .fireResistant()
                .rarity(Rarity.EPIC));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            int charge = this.getUseDuration(stack, entity) - timeLeft;
            float power = BowItem.getPowerForTime(charge);
            if (power >= 0.1F && !level.isClientSide) {
                GenesisEmeraldArrow arrow = new GenesisEmeraldArrow(
                        level, player, new ItemStack(Items.ARROW), stack, 15
                );
                arrow.shootFromRotation(player, player.getXRot(), player.getYRot(),
                        0.0F, power * 3.0F, 0);
                arrow.setNoGravity(true);
                level.addFreshEntity(arrow);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
                        1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
                if (level instanceof ServerLevel serverLevel)
                    stack.hurtAndBreak(1, serverLevel, player, ignore -> {
                    });
            }
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ARROW_ONLY;
    }

    @Override
    public int getDefaultProjectileRange() {
        return 15;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 100;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(ModItems.GENESIS_EMERALD);
    }
}