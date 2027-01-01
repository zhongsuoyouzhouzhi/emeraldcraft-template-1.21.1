package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.compat.spear.SpearEnchantmentHelper;
import com.zhouzhi.emeraldcraft.feature.entity.TimeStopManager;
import com.zhouzhi.emeraldcraft.init.BalanceConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class SpearSkillManager {
    private SpearSkillManager() {
    }

    public static void tryActivate(LivingEntity entity, ItemStack stack) {
        if (!(entity instanceof Player player) || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        boolean activated;
        int cooldown;
        int durabilityCost;
        switch (id) {
            case "refined_emerald_spear" -> {
                activated = refinedThrust(level, player, 40.0F, 20.0D, 1.6D, 0.45D, 0);
                cooldown = 100;
                durabilityCost = 8;
            }
            case "refined_emerald_spear_t_2" -> {
                activated = refinedThrust(level, player, 55.0F, 22.0D, 1.9D, 0.55D, 1);
                cooldown = 90;
                durabilityCost = 10;
            }
            case "refined_emerald_spear_t_3" -> {
                activated = refinedThrust(level, player, 110.0F, 24.0D, 2.2D, 0.75D, 2);
                cooldown = 80;
                durabilityCost = 12;
            }
            case "void_emerald_spear" -> {
                activated = voidThrust(level, player);
                cooldown = 160;
                durabilityCost = 20;
            }
            case "lava_emerald_spear" -> {
                activated = lavaThrust(level, player, 45.0F, 18.0D, 2.0D, 6.0F);
                cooldown = 140;
                durabilityCost = 12;
            }
            case "lava_emerald_spear_t_2" -> {
                activated = lavaThrust(level, player, 55.0F, 20.0D, 2.2D, 8.0F);
                cooldown = 130;
                durabilityCost = 14;
            }
            case "genesis_emerald_spear" -> {
                activated = genesisThrust(level, player);
                cooldown = 300;
                durabilityCost = 30;
            }
            case "inferno_emerald_spear" -> {
                activated = infernoDash(level, player);
                cooldown = 160;
                durabilityCost = 20;
            }
            case "oblivion_emerald_spear" -> {
                activated = oblivionThrust(level, player);
                cooldown = 180;
                durabilityCost = 25;
            }
            case "singularity_emerald_spear" -> {
                activated = singularityThrust(level, player);
                cooldown = 180;
                durabilityCost = 25;
            }
            case "conflict_emerald_spear" -> {
                activated = conflictThrust(level, player);
                cooldown = 160;
                durabilityCost = 18;
            }
            case "chaos_emerald_spear" -> {
                activated = chaosThrust(level, player);
                cooldown = 150;
                durabilityCost = 20;
            }
            case "mutation_emerald_spear" -> {
                activated = mutationThrust(level, player);
                cooldown = 160;
                durabilityCost = 18;
            }
            default -> {
                return;
            }
        }
        if (activated) {
            int charge = SpearEnchantmentHelper.chargeReduction(stack);
            double chargeFactor = Math.max(0.5D, 1.0D - 0.1D * charge);
            int scaledCooldown = Math.max(1, (int) Math.round(cooldown * BalanceConfig.SPEAR_SKILL_COOLDOWN_MULTIPLIER.get() * chargeFactor));
            player.getCooldowns().addCooldown(stack.getItem(), scaledCooldown);
            if (!player.isCreative() && !player.isSpectator()) {
                int cost = (int) Math.round(durabilityCost * BalanceConfig.SPEAR_SKILL_DURABILITY_MULTIPLIER.get());
                if (cost > 0) {
                    stack.hurtAndBreak(cost, level, player, item -> {
                    });
                }
            }
        }
    }

    private static float skillDamage(float base) {
        return (float) (base * BalanceConfig.SPEAR_SKILL_DAMAGE_MULTIPLIER.get());
    }

    private static boolean refinedThrust(ServerLevel level, Player player, float damage, double length, double width, double knockback, int tier) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        length += pierce * 2.0D;
        width += pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), skillDamage(damage));
            target.setDeltaMovement(target.getDeltaMovement().add(look.scale(knockback)));
            target.hasImpulse = true;
            if (tier >= 1) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, tier == 1 ? 40 : 60, 0, false, true));
            }
            if (tier >= 2) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, true));
            }
        }
        spawnLineParticles(level, eye, look, length, ParticleTypes.HAPPY_VILLAGER);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.4F, 1.1F);
        return true;
    }

    private static boolean voidThrust(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        double length = 22.0D + pierce * 2.0D;
        double width = 1.6D + pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().magic(), skillDamage(45.0F));
        }
        if (!targets.isEmpty()) {
            LivingEntity farthest = targets.get(targets.size() - 1);
            Vec3 towardPlayer = player.position().subtract(farthest.position());
            Vec3 destination = farthest.position().add(towardPlayer.lengthSqr() > 1.0E-4D ? towardPlayer.normalize().scale(2.0D) : Vec3.ZERO);
            teleportIfClear(level, player, destination);
        } else {
            Vec3 end = eye.add(look.scale(6.0D));
            BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (hit.getType() != HitResult.Type.BLOCK) {
                teleportIfClear(level, player, end.subtract(0.0D, player.getEyeHeight(), 0.0D));
            }
        }
        spawnLineParticles(level, eye, look, length, ParticleTypes.PORTAL);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.2F, 1.0F);
        return true;
    }

    private static boolean lavaThrust(ServerLevel level, Player player, float damage, double length, double width, float igniteSeconds) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        length += pierce * 1.5D;
        width += pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), skillDamage(damage));
            target.igniteForSeconds(igniteSeconds);
        }
        spawnLineParticles(level, eye, look, length, ParticleTypes.LAVA);
        spawnLineParticles(level, eye, look, length, ParticleTypes.FLAME);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.4F, 0.9F);
        return true;
    }

    private static boolean genesisThrust(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        double length = 20.0D + pierce * 2.0D;
        double width = 1.4D + pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), skillDamage(35.0F));
        }
        Vec3 center = targets.isEmpty() ? eye.add(look.scale(8.0D)) : targets.get(0).position();
        TimeStopManager.start(level, center, 8.0D, 60, player.getUUID());
        spawnLineParticles(level, eye, look, length, ParticleTypes.END_ROD);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.PLAYERS, 1.4F, 0.8F);
        return true;
    }

    private static boolean infernoDash(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        Vec3 end = eye.add(look.scale(8.0D));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double reach = hit.getType() == HitResult.Type.BLOCK ? Math.max(2.0D, hit.getLocation().distanceTo(eye) - 0.5D) : 8.0D;
        double moved = 0.0D;
        for (double d = reach; d >= 2.0D; d -= 0.5D) {
            Vec3 candidate = eye.add(look.scale(d)).subtract(0.0D, player.getEyeHeight(), 0.0D);
            if (teleportIfClear(level, player, candidate)) {
                moved = d;
                break;
            }
        }
        List<LivingEntity> targets = lineTargets(level, player, eye, look, reach, 1.8D + pierce * 0.3D);
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), skillDamage(60.0F));
            target.igniteForSeconds(8.0F);
            target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.45D, 0.0D));
            target.hasImpulse = true;
        }
        spawnLineParticles(level, eye, look, moved > 0.0D ? moved : reach, ParticleTypes.FLAME);
        spawnLineParticles(level, eye, look, moved > 0.0D ? moved : reach, ParticleTypes.LARGE_SMOKE);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.6F, 0.7F);
        return true;
    }

    private static boolean teleportIfClear(ServerLevel level, Player player, Vec3 destination) {
        if (destination.distanceToSqr(player.position()) < 1.0E-4D) {
            return false;
        }
        if (!level.noCollision(player, player.getBoundingBox().move(destination.subtract(player.position())))) {
            return false;
        }
        player.fallDistance = 0.0F;
        player.teleportTo(destination.x, destination.y, destination.z);
        return true;
    }

    private static boolean oblivionThrust(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        double length = 16.0D + pierce * 1.5D;
        double width = 1.4D + pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        for (LivingEntity target : targets) {
            float damage = target.getHealth() / Math.max(1.0F, target.getMaxHealth()) < 0.3F ? 112.5F : 75.0F;
            target.hurt(level.damageSources().playerAttack(player), skillDamage(damage));
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1, false, true));
        }
        spawnLineParticles(level, eye, look, length, ParticleTypes.SOUL);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 1.3F, 0.8F);
        return true;
    }

    private static boolean singularityThrust(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        double length = 16.0D + pierce * 1.5D;
        double width = 1.6D + pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        Vec3 gather = eye.add(look.scale(4.0D));
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), skillDamage(45.0F));
            Vec3 offset = gather.subtract(target.getBoundingBox().getCenter());
            if (offset.lengthSqr() > 1.0E-4D) {
                target.setDeltaMovement(offset.normalize().scale(Math.min(0.9D, 0.35D + offset.length() * 0.03D)));
                target.hasImpulse = true;
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true));
        }
        spawnLineParticles(level, eye, look, length, ParticleTypes.REVERSE_PORTAL);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.4F, 0.6F);
        return true;
    }

    private static boolean conflictThrust(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        double length = 18.0D + pierce * 1.5D;
        double width = 1.7D + pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), skillDamage(50.0F));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, true));
            Vec3 away = target.position().subtract(player.position());
            if (away.lengthSqr() > 1.0E-4D) {
                target.setDeltaMovement(target.getDeltaMovement().add(away.normalize().scale(0.6D)));
                target.hasImpulse = true;
            }
        }
        spawnLineParticles(level, eye, look, length, ParticleTypes.CRIT);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.4F, 0.9F);
        return true;
    }

    private static boolean chaosThrust(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        double length = 18.0D + pierce * 1.5D;
        double width = 1.7D + pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        for (LivingEntity target : targets) {
            float damage = 40.0F + level.random.nextFloat() * 50.0F;
            target.hurt(level.damageSources().playerAttack(player), skillDamage(damage));
            int roll = level.random.nextInt(3);
            if (roll == 0) {
                target.igniteForSeconds(4.0F);
            } else if (roll == 1) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, false, true));
            } else {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0, false, true));
            }
        }
        spawnLineParticles(level, eye, look, length, ParticleTypes.DRAGON_BREATH);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 1.2F, 0.9F);
        return true;
    }

    private static boolean mutationThrust(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int pierce = SpearEnchantmentHelper.pierce(player.getMainHandItem());
        double length = 18.0D + pierce * 1.5D;
        double width = 1.7D + pierce * 0.25D;
        List<LivingEntity> targets = lineTargets(level, player, eye, look, length, width);
        int hitCount = 0;
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), skillDamage(45.0F));
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0, false, true));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, false, true));
            hitCount++;
        }
        if (hitCount > 0) {
            player.heal(Math.min(6.0F, hitCount * 2.0F));
        }
        spawnLineParticles(level, eye, look, length, ParticleTypes.HAPPY_VILLAGER);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ZOMBIE_INFECT, SoundSource.PLAYERS, 1.1F, 1.2F);
        return true;
    }

    public static List<LivingEntity> lineTargets(ServerLevel level, Player owner, Vec3 eye, Vec3 look, double length, double width) {
        Vec3 end = eye.add(look.scale(length));
        AABB area = new AABB(Math.min(eye.x, end.x) - width, Math.min(eye.y, end.y) - width, Math.min(eye.z, end.z) - width,
                Math.max(eye.x, end.x) + width, Math.max(eye.y, end.y) + width, Math.max(eye.z, end.z) + width);
        List<LivingEntity> result = new ArrayList<>();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != owner && e.isAlive() && !e.isSpectator()
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            Vec3 center = entity.getBoundingBox().getCenter();
            Vec3 delta = center.subtract(eye);
            double t = delta.dot(look);
            if (t < 0.0D || t > length) {
                continue;
            }
            Vec3 closest = eye.add(look.scale(t));
            if (center.distanceTo(closest) <= width * 0.5D + entity.getBbWidth() * 0.35D) {
                result.add(entity);
            }
        }
        result.sort(Comparator.comparingDouble(e -> e.getBoundingBox().getCenter().subtract(eye).dot(look)));
        return result;
    }

    private static void spawnLineParticles(ServerLevel level, Vec3 eye, Vec3 look, double length, net.minecraft.core.particles.SimpleParticleType type) {
        for (double d = 1.0D; d <= length; d += 1.0D) {
            Vec3 p = eye.add(look.scale(d));
            level.sendParticles(type, p.x, p.y, p.z, 2, 0.12D, 0.12D, 0.12D, 0.01D);
        }
    }
}
