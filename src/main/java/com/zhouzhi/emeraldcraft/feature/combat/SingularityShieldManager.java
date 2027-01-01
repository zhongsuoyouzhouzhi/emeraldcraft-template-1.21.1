package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.entity.BlackHoleEntity;
import com.zhouzhi.emeraldcraft.init.ModEnchantments;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.item.special.SingularityShieldItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public final class SingularityShieldManager {
    private static final double CONE_RANGE = 20.0D;
    private static final double CONE_COS = Math.cos(Math.toRadians(35.0D));
    private static final int BLOCKS_PER_TICK = 4;
    private static final double SWALLOW_RADIUS = 2.4D;
    private static final double DAMAGE_RANGE = 16.0D;
    private static final double DAMAGE_COS = Math.cos(Math.toRadians(40.0D));
    private static final double DAMAGE_PER_ABSORBED = 0.5D;
    private static final double DAMAGE_PER_DEVOURED = 0.25D;
    private static final double SPEED_RECALC_DISTANCE = 2.0D;
    private static final String SHIELD_SPEED_KEY = "singularityShieldSpeed";
    private static final String SHIELD_SPEED_DISTANCE_KEY = "singularityShieldSpeedDistance";
    private static final String SHIELD_OWNER_KEY = "singularityShieldOwner";
    private static final String SHIELD_ENTITY_SPEED_KEY = "singularityShieldEntitySpeed";
    private static final String SHIELD_ENTITY_DISTANCE_KEY = "singularityShieldEntityDistance";
    private static final int RELEASE_DURATION_TICKS = 16;
    private static final Map<UUID, Set<UUID>> TRACKED_FALLING_BLOCKS = new HashMap<>();
    private static final Map<UUID, ReleaseState> RELEASING_FALLING_BLOCKS = new HashMap<>();

    private SingularityShieldManager() {
    }

    public static void tick(ServerLevel level, ServerPlayer player) {
        ItemStack use = player.getUseItem();
        boolean blocking = player.isBlocking() && use.is(ModItems.SINGULARITY_SHIELD.get());
        if (!blocking) {
            releaseTrackedFallingBlocks(level, player.getUUID());
            return;
        }
        absorbConeBlocks(level, player);
        int gained = pullConeEntities(level, player);
        gained += pullFallingBlocks(level, player);
        if (gained > 0) {
            SingularityShieldItem.addDevouredCount(use, gained);
        }
        int devoured = SingularityShieldItem.getDevouredCount(use);
        if (devoured > SingularityShieldItem.DEVOUR_THRESHOLD) {
            triggerDevourBurst(level, player, use, devoured);
        }
    }

    public static boolean tryActivateShield(ServerPlayer player) {
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        ItemStack shieldStack = mainHand.is(ModItems.SINGULARITY_SHIELD.get()) ? mainHand
                : offHand.is(ModItems.SINGULARITY_SHIELD.get()) ? offHand : ItemStack.EMPTY;
        if (shieldStack.isEmpty() || player.getCooldowns().isOnCooldown(shieldStack.getItem())) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        placeMiniBlackHole(level, player, shieldStack);
        player.getCooldowns().addCooldown(shieldStack.getItem(), 200);
        if (!player.isCreative() && !player.isSpectator()) {
            shieldStack.hurtAndBreak(5, level, player, item -> {
            });
        }
        return true;
    }

    private static void placeMiniBlackHole(ServerLevel level, Player player, ItemStack shieldStack) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(24.0D));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 center;
        if (hit.getType() == HitResult.Type.BLOCK) {
            center = Vec3.atCenterOf(hit.getBlockPos()).add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.6D));
        } else {
            center = end;
        }
        Holder<Enchantment> giantification = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.GIANTIFICATION);
        boolean giantified = shieldStack.getEnchantmentLevel(giantification) > 0;
        BlackHoleEntity blackHole = BlackHoleEntity.createMini(level, player, center, giantified);
        level.addFreshEntity(blackHole);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.5F, 0.8F);
    }

    private static double fallingBlockSpeedAt(double distance) {
        double closeness = 1.0D - Math.max(0.0D, Math.min(1.0D, distance / CONE_RANGE));
        return 1.0D + 2.0D * closeness;
    }

    private static double entitySpeedAt(double distance) {
        double closeness = 1.0D - Math.max(0.0D, Math.min(1.0D, distance / CONE_RANGE));
        return 0.35D + 0.9D * closeness * closeness;
    }

    private static void absorbConeBlocks(ServerLevel level, ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 worldUp = Math.abs(look.y) > 0.99D ? new Vec3(0.0D, 0.0D, 1.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = look.cross(worldUp).normalize();
        Vec3 up = right.cross(look).normalize();
        double minDistance = SWALLOW_RADIUS;
        double minVolume = minDistance * minDistance * minDistance;
        double maxVolume = CONE_RANGE * CONE_RANGE * CONE_RANGE;
        int absorbed = 0;
        int attempts = BLOCKS_PER_TICK * 12;
        Set<UUID> tracked = TRACKED_FALLING_BLOCKS.computeIfAbsent(player.getUUID(), id -> new HashSet<>());
        while (absorbed < BLOCKS_PER_TICK && attempts-- > 0) {
            double cosTheta = CONE_COS + (1.0D - CONE_COS) * level.random.nextDouble();
            double sinTheta = Math.sqrt(Math.max(0.0D, 1.0D - cosTheta * cosTheta));
            double phi = level.random.nextDouble() * Math.PI * 2.0D;
            Vec3 direction = look.scale(cosTheta)
                    .add(right.scale(sinTheta * Math.cos(phi)))
                    .add(up.scale(sinTheta * Math.sin(phi)));
            double distance = Math.cbrt(minVolume + (maxVolume - minVolume) * level.random.nextDouble());
            BlockPos pos = BlockPos.containing(eye.add(direction.scale(distance)));
            if (!level.hasChunkAt(pos) || pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || !state.getFluidState().isEmpty() || state.getDestroySpeed(level, pos) < 0.0F) {
                continue;
            }
            Vec3 center = player.getBoundingBox().getCenter();
            FallingBlockEntity falling = FallingBlockEntity.fall(level, pos, state);
            falling.setNoGravity(true);
            falling.noPhysics = true;
            falling.disableDrop();
            falling.dropItem = false;
            Vec3 toward = center.subtract(falling.getBoundingBox().getCenter());
            double d = toward.length();
            if (d > 0.001D) {
                double speed = fallingBlockSpeedAt(d);
                falling.getPersistentData().putDouble(SHIELD_SPEED_KEY, speed);
                falling.getPersistentData().putDouble(SHIELD_SPEED_DISTANCE_KEY, d);
                falling.setDeltaMovement(toward.normalize().scale(speed));
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            tracked.add(falling.getUUID());
            absorbed++;
        }
        if (tracked.isEmpty()) {
            TRACKED_FALLING_BLOCKS.remove(player.getUUID());
        }
    }

    private static int pullConeEntities(ServerLevel level, ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 targetCenter = player.getBoundingBox().getCenter();
        AABB area = new AABB(eye.x - CONE_RANGE, eye.y - CONE_RANGE, eye.z - CONE_RANGE,
                eye.x + CONE_RANGE, eye.y + CONE_RANGE, eye.z + CONE_RANGE);
        int swallowed = 0;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive() && !e.isSpectator()
                        && !(e instanceof Player other && (other.isCreative() || other.isSpectator())))) {
            Vec3 entityCenter = entity.getBoundingBox().getCenter();
            Vec3 delta = entityCenter.subtract(eye);
            double distance = delta.length();
            if (distance > CONE_RANGE || distance <= 0.001D) {
                continue;
            }
            if (delta.normalize().dot(look) < CONE_COS) {
                continue;
            }
            if (entityCenter.distanceTo(targetCenter) <= SWALLOW_RADIUS) {
                if (entity.getType().is(ModTags.DEVOUR_IMMUNE_ENTITY)) {
                    if (entity.invulnerableTime <= 0) {
                        entity.hurt(level.damageSources().playerAttack(player), Math.max(20.0F, entity.getMaxHealth() * 0.05F));
                    }
                    continue;
                }
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, entityCenter.x, entityCenter.y, entityCenter.z,
                        16, 0.4D, 0.5D, 0.4D, 0.2D);
                entity.discard();
                swallowed++;
                continue;
            }
            Vec3 toward = targetCenter.subtract(entityCenter);
            CompoundTag data = entity.getPersistentData();
            String ownerKey = player.getUUID().toString();
            double speed = data.getDouble(SHIELD_ENTITY_SPEED_KEY);
            double lastDistance = data.getDouble(SHIELD_ENTITY_DISTANCE_KEY);
            if (!ownerKey.equals(data.getString(SHIELD_OWNER_KEY)) || speed <= 0.0D
                    || lastDistance - distance >= SPEED_RECALC_DISTANCE || distance > lastDistance + 0.01D) {
                speed = entitySpeedAt(distance);
                data.putString(SHIELD_OWNER_KEY, ownerKey);
                data.putDouble(SHIELD_ENTITY_SPEED_KEY, speed);
                data.putDouble(SHIELD_ENTITY_DISTANCE_KEY, distance);
            }
            Vec3 pull = toward.normalize().scale(speed);
            entity.setDeltaMovement(pull.x, pull.y, pull.z);
            entity.hasImpulse = true;
        }
        return swallowed;
    }

    private static int pullFallingBlocks(ServerLevel level, ServerPlayer player) {
        Set<UUID> tracked = TRACKED_FALLING_BLOCKS.get(player.getUUID());
        if (tracked == null || tracked.isEmpty()) {
            return 0;
        }
        Vec3 target = player.getBoundingBox().getCenter();
        int swallowed = 0;
        Iterator<UUID> iterator = tracked.iterator();
        while (iterator.hasNext()) {
            Entity entity = level.getEntity(iterator.next());
            if (!(entity instanceof FallingBlockEntity falling) || falling.isRemoved()) {
                iterator.remove();
                continue;
            }
            Vec3 offset = target.subtract(falling.getBoundingBox().getCenter());
            double distance = offset.length();
            if (distance <= SWALLOW_RADIUS) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, falling.getX(), falling.getY() + 0.4D, falling.getZ(),
                        6, 0.25D, 0.25D, 0.25D, 0.05D);
                falling.discard();
                iterator.remove();
                swallowed++;
                continue;
            }
            double speed = falling.getPersistentData().getDouble(SHIELD_SPEED_KEY);
            double lastDistance = falling.getPersistentData().getDouble(SHIELD_SPEED_DISTANCE_KEY);
            if (speed <= 0.0D || lastDistance - distance >= SPEED_RECALC_DISTANCE || distance > lastDistance + 0.01D) {
                speed = fallingBlockSpeedAt(distance);
                falling.getPersistentData().putDouble(SHIELD_SPEED_KEY, speed);
                falling.getPersistentData().putDouble(SHIELD_SPEED_DISTANCE_KEY, distance);
            }
            falling.setNoGravity(true);
            falling.noPhysics = true;
            falling.disableDrop();
            falling.dropItem = false;
            falling.setDeltaMovement(offset.normalize().scale(speed));
            falling.hasImpulse = true;
        }
        if (tracked.isEmpty()) {
            TRACKED_FALLING_BLOCKS.remove(player.getUUID());
        }
        return swallowed;
    }

    private static void releaseTrackedFallingBlocks(ServerLevel level, UUID playerId) {
        Set<UUID> tracked = TRACKED_FALLING_BLOCKS.remove(playerId);
        if (tracked == null) {
            return;
        }
        for (UUID fallingId : tracked) {
            Entity entity = level.getEntity(fallingId);
            if (entity instanceof FallingBlockEntity falling && !falling.isRemoved()) {
                RELEASING_FALLING_BLOCKS.put(fallingId, new ReleaseState(level, RELEASE_DURATION_TICKS));
            }
        }
    }

    public static void tickReleasing(ServerLevel level) {
        if (RELEASING_FALLING_BLOCKS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, ReleaseState>> iterator = RELEASING_FALLING_BLOCKS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, ReleaseState> entry = iterator.next();
            ReleaseState state = entry.getValue();
            if (state.level != level) {
                continue;
            }
            Entity entity = level.getEntity(entry.getKey());
            if (!(entity instanceof FallingBlockEntity falling) || falling.isRemoved()) {
                iterator.remove();
                continue;
            }
            state.remainingTicks--;
            falling.setNoGravity(true);
            falling.noPhysics = true;
            falling.disableDrop();
            falling.dropItem = false;
            falling.setDeltaMovement(falling.getDeltaMovement().scale(0.8D));
            falling.hasImpulse = true;
            Vec3 center = falling.getBoundingBox().getCenter();
            double progress = 1.0D - (double) state.remainingTicks / state.totalTicks;
            if (state.remainingTicks <= 0) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z,
                        16, 0.3D, 0.3D, 0.3D, 0.08D);
                level.sendParticles(ParticleTypes.SMOKE, center.x, center.y, center.z,
                        8, 0.25D, 0.25D, 0.25D, 0.02D);
                falling.discard();
                iterator.remove();
            } else if (state.remainingTicks % 2 == 0) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z,
                        2 + (int) (progress * 4.0D), 0.25D, 0.25D, 0.25D, 0.02D);
                level.sendParticles(ParticleTypes.SMOKE, center.x, center.y, center.z,
                        1, 0.2D, 0.2D, 0.2D, 0.01D);
            }
        }
    }

    private static final class ReleaseState {
        private final ServerLevel level;
        private final int totalTicks;
        private int remainingTicks;

        private ReleaseState(ServerLevel level, int totalTicks) {
            this.level = level;
            this.totalTicks = totalTicks;
            this.remainingTicks = totalTicks;
        }
    }

    private static void triggerDevourBurst(ServerLevel level, ServerPlayer player, ItemStack use, int devoured) {
        double absorbed = SingularityShieldItem.getAbsorbedDamage(use);
        float damage = (float) (absorbed * DAMAGE_PER_ABSORBED + devoured * DAMAGE_PER_DEVOURED);
        SingularityShieldItem.setAbsorbedDamage(use, 0.0D);
        SingularityShieldItem.setDevouredCount(use, 0);
        if (damage <= 0.0F) {
            return;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        AABB area = new AABB(eye.x - DAMAGE_RANGE, eye.y - DAMAGE_RANGE, eye.z - DAMAGE_RANGE,
                eye.x + DAMAGE_RANGE, eye.y + DAMAGE_RANGE, eye.z + DAMAGE_RANGE);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive() && !e.isSpectator()
                        && !(e instanceof Player other && (other.isCreative() || other.isSpectator())))) {
            Vec3 delta = target.getBoundingBox().getCenter().subtract(eye);
            double distance = delta.length();
            if (distance > DAMAGE_RANGE || distance <= 0.001D) {
                continue;
            }
            if (delta.normalize().dot(look) < DAMAGE_COS) {
                continue;
            }
            target.hurt(level.damageSources().playerAttack(player), damage);
        }
        Vec3 burstPos = eye.add(look.scale(DAMAGE_RANGE * 0.5D));
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, burstPos.x, burstPos.y, burstPos.z,
                48, 2.0D, 2.0D, 2.0D, 0.4D);
        level.sendParticles(ParticleTypes.FLASH, burstPos.x, burstPos.y, burstPos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.5F, 1.2F);
    }
}
