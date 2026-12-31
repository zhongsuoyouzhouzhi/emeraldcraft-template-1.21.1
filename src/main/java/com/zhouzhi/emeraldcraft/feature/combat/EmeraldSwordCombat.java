package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.item.remined_emerald.EmeraldSwordT3Item;
import com.zhouzhi.emeraldcraft.item.void_emerald.VoidEmeraldSwordItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class EmeraldSwordCombat {
    private EmeraldSwordCombat() {
    }

    public static void hit(ServerLevel level, LivingEntity target, Player owner, ItemStack sword, float baseDamage,
                           Vec3 sourcePos, Vec3 direction, boolean spawnT3Arrow) {
        if (!target.isAlive()) {
            return;
        }
        ItemStack previousMainHand = owner != null ? owner.getMainHandItem().copy() : ItemStack.EMPTY;
        if (owner != null) {
            owner.setItemSlot(EquipmentSlot.MAINHAND, sword.copy());
        }
        try {
            target.invulnerableTime = 0;
            DamageSource source = owner != null ? level.damageSources().playerAttack(owner) : level.damageSources().generic();
            float damage = owner != null
                    ? EnchantmentHelper.modifyDamage(level, sword, target, source, baseDamage)
                    : baseDamage;
            boolean hurt = target.hurt(source, damage);
            if (!hurt || owner == null || !(sword.getItem() instanceof SwordItem)) {
                return;
            }
            if (sword.getItem() instanceof EmeraldSwordT3Item) {
                SwordEffects.EmeraldSwordT3HitLivingThings(target);
                if (spawnT3Arrow) {
                    queueT3Arrow(level, owner, sourcePos, direction);
                }
            } else {
                ItemStack effectStack = sword.copy();
                sword.getItem().hurtEnemy(effectStack, target, owner);
            }
            if (sword.getItem() instanceof VoidEmeraldSwordItem && target.isAlive() && !target.getTags().contains("void")) {
                target.addTag("void");
            }
            var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            int fireAspect = EnchantmentHelper.getItemEnchantmentLevel(enchantments.getOrThrow(Enchantments.FIRE_ASPECT), sword);
            if (fireAspect > 0) {
                target.igniteForSeconds(4 * fireAspect);
            }
            int knockback = EnchantmentHelper.getItemEnchantmentLevel(enchantments.getOrThrow(Enchantments.KNOCKBACK), sword);
            if (knockback > 0) {
                target.knockback(0.5F * knockback, owner.getX() - target.getX(), owner.getZ() - target.getZ());
            }
        } finally {
            if (owner != null) {
                owner.setItemSlot(EquipmentSlot.MAINHAND, previousMainHand);
            }
        }
    }

    public static void hit(ServerLevel level, LivingEntity target, Player owner, ItemStack sword, float baseDamage) {
        hit(level, target, owner, sword, baseDamage, target.position(), new Vec3(0.0D, -1.0D, 0.0D), false);
    }

    private static void queueT3Arrow(ServerLevel level, Player owner, Vec3 sourcePos, Vec3 direction) {
        UUID ownerId = owner.getUUID();
        Vec3 dir = direction.lengthSqr() > 1.0E-6D ? direction.normalize() : new Vec3(0.0D, -1.0D, 0.0D);
        Vec3 arrowPos = sourcePos.subtract(dir.scale(2.0D));
        EmeraldCraft.queueServerWork(10, () -> {
            if (level.getServer().isStopped()) {
                return;
            }
            Player currentOwner = level.getPlayerByUUID(ownerId);
            ItemStack weapon = new ItemStack(Items.ARROW);
            var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            weapon.enchant(registry.getOrThrow(Enchantments.KNOCKBACK), 1);
            weapon.enchant(registry.getOrThrow(Enchantments.PIERCING), 127);
            Arrow arrow = new Arrow(level, 0.0D, 0.0D, 0.0D, new ItemStack(Items.ARROW), weapon);
            arrow.setOwner(currentOwner);
            arrow.setBaseDamage(10.0F);
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            arrow.setPos(arrowPos.x, arrowPos.y, arrowPos.z);
            arrow.shoot(dir.x, dir.y, dir.z, 2.0F, 0.0F);
            level.addFreshEntity(arrow);
        });
    }
}
