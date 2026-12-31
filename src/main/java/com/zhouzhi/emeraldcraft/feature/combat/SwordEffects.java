package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.init.ModDamageTypes;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.effect.AreaEffectUtils;
import com.zhouzhi.emeraldcraft.util.entity.CuriosUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class SwordEffects {
    private SwordEffects() {
    }

    public static void EmeraldSwordHitLivingThings(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 40, 1, false, true));
    }

    public static void EmeraldSwordT2HitLivingThings(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 50, 2, false, true));
    }

    public static void EmeraldSwordT3HitLivingThings(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 60, 3, false, true));
    }

    public static void IronSwordHitLivingThings(LivingEntity entity, LivingEntity source) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 20, 0, false, true));
        heal(source, 1.0F);
    }

    public static void IronSwordT2HitLivingThings(LivingEntity entity, LivingEntity source) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 40, 1, false, true));
        heal(source, 2.0F);
    }

    private static void heal(LivingEntity entity, float amount) {
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.setHealth(entity.getHealth() + amount);
        } else {
            entity.setHealth(entity.getMaxHealth());
        }
    }

    public static void VoidEmeraldSwordHitLivingThings(ItemStack stack, LivingEntity entity, LivingEntity source) {
        if (source instanceof Player player && !player.getCooldowns().isOnCooldown(stack.getItem())) {
            if (entity.getTags().contains("void")) {
                return;
            }
            entity.addTag("void");
        }
    }

    public static void blood_boilBrand(Level level, LivingEntity target, LivingEntity sourceEntity, float damageRatio) {
        int brand = ComponentData.getOrCreateComponent(target, "Blood-boil Brand", 0);
        ComponentData.saveComponent(target, "Blood-boil Brand", ++brand);
        if (brand < 3) {
            return;
        }
        ComponentData.saveComponent(target, "Blood-boil Brand", 0);
        float multiplier = Math.max(1.0F, damageRatio);
        if (CuriosUtils.hasCurios(sourceEntity, ModItems.INFERNO_EMERALD.get())) {
            multiplier += 0.5F;
        }
        target.hurt(new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ModDamageTypes.EMERALD_RADIATION), sourceEntity),
                0.5F * multiplier * (target.getMaxHealth() - target.getHealth()));
        MobEffectInstance[] effects = {
                new MobEffectInstance(MobEffects.WEAKNESS, 80, 7, false, true),
                new MobEffectInstance(MobEffects.BLINDNESS, 80, 4, false, true)
        };
        AreaEffectUtils.execute(target.getCommandSenderWorld(), effects, target);
        if (level instanceof ServerLevel serverLevel && !serverLevel.isClientSide()) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.LAVA,
                    target.getX(), target.getY(), target.getZ(), 256, 0, 0.2, 0, 3);
        }
    }
}
