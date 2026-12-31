package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.init.ModDamageTypes;
import com.zhouzhi.emeraldcraft.init.ModEntities;
import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.effect.AreaEffectUtils;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import com.zhouzhi.emeraldcraft.util.entity.EntityPushUtils;
import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.item.ItemUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class VoidEmeraldAbilities {
    private VoidEmeraldAbilities() {
    }

    public static void VoidEmeraldSwordRight_clickOnAir(ItemStack stack, Player source, Level world) {
        if (!ComponentData.getOrCreateComponent(stack, "Void_Open", true)) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        for (Entity entity : serverLevel.getAllEntities()) {
            if (entity == source || entity.getUUID().equals(source.getUUID())) {
                continue;
            }
            if (entity == source.getVehicle() || source.getPassengers().contains(entity)) {
                continue;
            }
            if (!entity.getTags().contains("void")) {
                continue;
            }
            entity.setInvisible(true);
            entity.setInvulnerable(false);
            entity.setSilent(true);
            killEntity(entity, source);
            entity.removeTag("void");
            if (entity.getType().equals(EntityType.ENDER_DRAGON)) {
                continue;
            }
            serverLevel.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY(), entity.getZ(),
                    64, 0.5, 0.5, 0.5, 0);
            if (!entity.isAlive()) {
                entity.moveTo(entity.getX(), -200, entity.getZ());
            }
        }
        if (!GameModeUtils.isCreativeOrSpectator(source)) {
            stack.hurtAndBreak(2, serverLevel, null, ignored -> {
            });
        }
        source.getCooldowns().addCooldown(stack.getItem(), 200);
    }

    public static void killEntity(Entity entity, LivingEntity source) {
        if (entity.level().isClientSide()) {
            return;
        }
        if (entity == source || entity.getUUID().equals(source.getUUID())) {
            return;
        }
        float damage = Float.MAX_VALUE;
        if (entity instanceof LivingEntity livingEntity) {
            DamageSource mobAttack = livingEntity.damageSources().mobAttack(source);
            boolean notPlayer = !(livingEntity instanceof Player);
            livingEntity.hurt(mobAttack, damage);
            if (notPlayer) {
                livingEntity.setHealth(0);
            }
            livingEntity.hurt(mobAttack, damage);
            if (notPlayer) {
                livingEntity.die(mobAttack);
            }
            if (livingEntity.getHealth() > 0f) {
                livingEntity.hurt(new DamageSource(
                        source.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                                .getHolderOrThrow(ModDamageTypes.EMERALD_RADIATION), source), damage);
            }
            if (notPlayer && !ComponentData.getOrCreateComponent(livingEntity, "ShouldBeKilled", false)) {
                ComponentData.saveComponent(livingEntity, "ShouldBeKilled", true);
            }
        } else {
            entity.kill();
        }
    }

    public static void VoidEmeraldArmorPerTick(Level world, Player player, ItemStack stack) {
        if (ArmorUtils.VoidArmorNumber(player) != 4) {
            return;
        }
        if (ComponentData.getOrCreateComponent(stack, "Void", false)) {
            MobEffectInstance[] effects = {
                    new MobEffectInstance(ModMobEffects.VOID, 5, 5, false, false)
            };
            AreaEffectUtils.execute(world, effects, player);
            EntityPushUtils.executeWhen(world, player, player.getX(), player.getY(), player.getZ(), 3.5, entity ->
                    entity.getType().equals(EntityType.ARROW)
                            || entity.getType().equals(EntityType.ENDER_PEARL)
                            || entity.getType().equals(EntityType.SHULKER_BULLET)
                            || entity.getType().equals(EntityType.POTION)
                            || entity.getType().is(EntityTypeTags.IMPACT_PROJECTILES)
                            || entity.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE)
                            || entity.getType().equals(ModEntities.EMERALD_PROJECTILE.get()));
        } else if (player.isInWaterRainOrBubble()) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemUtils.subDamageValue(player.getItemBySlot(slot), 1);
            }
        }
    }
}
