package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.entity.FlyingSwordEntity;
import com.zhouzhi.emeraldcraft.entity.GiantSwordEntity;
import com.zhouzhi.emeraldcraft.init.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class GiantSwordAbility {
    private static final int FLYING_SWORD_COUNT = 8;
    private static final int SWORD_DELAY_STEP = 4;
    private static final int DURABILITY_COST = 120;
    private static final int COOLDOWN_TICKS = 240;
    private static final double TARGET_RANGE = 64.0D;

    private GiantSwordAbility() {
    }

    public static boolean isGiantifiedSword(Level level, ItemStack stack) {
        if (!stack.is(ItemTags.SWORDS) || stack.isEmpty()) {
            return false;
        }
        Holder<Enchantment> holder = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.GIANTIFICATION);
        return stack.getEnchantmentLevel(holder) > 0;
    }

    public static boolean summon(ServerPlayer player, ItemStack stack) {
        if (!(player.level() instanceof ServerLevel serverLevel) || !isGiantifiedSword(serverLevel, stack)) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return false;
        }
        LivingEntity target = findTarget(player, serverLevel);
        if (target == null) {
            return false;
        }
        ItemStack swordCopy = stack.copy();
        float damage = Math.max(6.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (!player.isCreative()) {
            stack.hurtAndBreak(DURABILITY_COST, serverLevel, player, item -> {
            });
        }
        player.getCooldowns().addCooldown(swordCopy.getItem(), COOLDOWN_TICKS);
        UUID ownerId = player.getUUID();
        UUID targetId = target.getUUID();
        Vec3 targetCenter = target.getBoundingBox().getCenter();
        Vec3 targetPos = target.position();
        double startAngle = serverLevel.random.nextDouble() * Math.PI * 2.0D;
        int lastHitTick = 0;
        for (int i = 0; i < FLYING_SWORD_COUNT; i++) {
            int delay = i * SWORD_DELAY_STEP;
            int duration = 20 + i * 3 + serverLevel.random.nextInt(3);
            lastHitTick = Math.max(lastHitTick, delay + duration + 1);
            double angle = startAngle + i * (Math.PI * 2.0D / FLYING_SWORD_COUNT) + (serverLevel.random.nextDouble() - 0.5D) * 0.35D;
            double radius = 13.0D + serverLevel.random.nextDouble() * 5.0D;
            double startY = targetCenter.y + 9.0D + serverLevel.random.nextDouble() * 5.0D;
            Vec3 startPos = new Vec3(targetCenter.x + Math.cos(angle) * radius, startY, targetCenter.z + Math.sin(angle) * radius);
            int finalDuration = duration;
            int finalIndex = i;
            EmeraldCraft.queueServerWork(delay + 1, () -> {
                if (serverLevel.getServer().isStopped()) {
                    return;
                }
                FlyingSwordEntity sword = new FlyingSwordEntity(serverLevel, player, targetId, swordCopy,
                        startPos, targetCenter, finalDuration, damage, finalIndex);
                serverLevel.addFreshEntity(sword);
                serverLevel.playSound(null, startPos.x, startPos.y, startPos.z,
                        SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.9F, 1.15F);
            });
        }
        int giantSpawnDelay = lastHitTick + 6;
        Vec3 fallbackTargetPos = targetPos;
        EmeraldCraft.queueServerWork(giantSpawnDelay, () -> {
            if (serverLevel.getServer().isStopped()) {
                return;
            }
            Vec3 spawnTarget = fallbackTargetPos;
            if (serverLevel.getEntity(targetId) instanceof LivingEntity living && living.isAlive()) {
                spawnTarget = living.position();
            }
            int blockX = (int) Math.floor(spawnTarget.x);
            int blockZ = (int) Math.floor(spawnTarget.z);
            BlockPos heightPos = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos(blockX, 0, blockZ));
            double groundY = heightPos.getY();
            GiantSwordEntity giantSword = new GiantSwordEntity(serverLevel, ownerId, targetId, swordCopy,
                    spawnTarget, groundY, Math.max(200.0F, damage * 8.0F));
            serverLevel.addFreshEntity(giantSword);
            serverLevel.playSound(null, spawnTarget.x, groundY + 12.0D, spawnTarget.z,
                    SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 1.6F, 1.2F);
        });
        return true;
    }

    private static LivingEntity findTarget(ServerPlayer player, ServerLevel level) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(TARGET_RANGE),
                entity -> entity != player && entity.isAlive() && !entity.isSpectator()
                        && !(entity instanceof Player other && other.isCreative()))) {
            Vec3 center = candidate.getBoundingBox().getCenter();
            Vec3 offset = center.subtract(eye);
            double distance = offset.length();
            if (distance < 0.5D || distance > TARGET_RANGE) {
                continue;
            }
            double dot = offset.normalize().dot(look);
            if (dot < 0.45D) {
                continue;
            }
            BlockHitResult hit = level.clip(new ClipContext(eye, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceToSqr(eye) < center.distanceToSqr(eye) - 1.0D) {
                continue;
            }
            double score = dot * 2.0D - distance / TARGET_RANGE;
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }
}
