package com.zhouzhi.emeraldcraft.entity;

import com.zhouzhi.emeraldcraft.init.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class GenesisEmeraldArrow extends AbstractArrow implements ItemSupplier {
    private final Set<UUID> trackedEntities = new HashSet<>();
    private static final double TRACK_SPEED = 1.2;
    private int trackCount = 0;
    private float originalDamage = 0.0F;

    public GenesisEmeraldArrow(EntityType<? extends GenesisEmeraldArrow> type, Level level) {
        super(type, level);
    }

    public GenesisEmeraldArrow(Level level, LivingEntity shooter,
                               ItemStack pickupItemStack, ItemStack weaponStack, float originalDamage) {
        super(ModEntities.GENESIS_EMERALD_ARROW.get(), shooter, level, pickupItemStack, weaponStack);
        this.originalDamage = originalDamage;
        this.setNoGravity(true);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) return;
        Entity hitEntity = result.getEntity();
        if (!(hitEntity instanceof LivingEntity living)) return;
        if (trackedEntities.contains(living.getUUID())) return;
        trackedEntities.add(living.getUUID());
        float damage;
        if (trackedEntities.size() > 1) {
            trackCount++;
        }
        if (trackedEntities.size() == 1) {
            damage = 100.0F;
        } else
            damage = calculateDamage(trackCount, originalDamage);
        living.hurt(this.damageSources().arrow(this, this.getOwner()), damage);
        this.playSound(SoundEvents.ARROW_HIT);
        if (trackCount >= 15) {
            this.discard();
            return;
        }
        LivingEntity nextTarget = findNextTarget(living);
        if (nextTarget == null) {
            this.discard();
            return;
        }
        Vec3 currentPos = this.position();
        Vec3 targetPos = nextTarget.position().add(0, nextTarget.getBbHeight() / 2.0, 0);
        Vec3 direction = targetPos.subtract(currentPos).normalize();
        this.setDeltaMovement(direction.scale(TRACK_SPEED));
        this.setNoGravity(true);
        this.inGround = false;
        this.hasImpulse = true;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!this.level().isClientSide) {
            this.discard();
            this.playSound(SoundEvents.ARROW_HIT);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack getItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TrackCount", trackCount);
        tag.putLongArray("TrackedMost", trackedEntities.stream()
                .mapToLong(UUID::getMostSignificantBits).toArray());
        tag.putLongArray("TrackedLeast", trackedEntities.stream()
                .mapToLong(UUID::getLeastSignificantBits).toArray());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        trackCount = tag.getInt("TrackCount");
        trackedEntities.clear();
        long[] mostArray = tag.getLongArray("TrackedMost");
        long[] leastArray = tag.getLongArray("TrackedLeast");
        int len = Math.min(mostArray.length, leastArray.length);
        for (int i = 0; i < len; i++) {
            trackedEntities.add(new UUID(mostArray[i], leastArray[i]));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount > 800) {
            this.discard();
        } else if (this.tickCount > 60 && this.getDeltaMovement().lengthSqr() < 0.1) {
            this.addDeltaMovement(this.getDeltaMovement().scale(5));
        }
    }

    /**
     * @param time     追踪次数
     * @param original 基础伤害值
     * @return 计算后的伤害
     */
    private float calculateDamage(int time, float original) {
        if (time <= 10) {
            return 0.25F * (float) Math.pow(time + 1, 2) + original * time + 15F;
            // damage = 0.25 * (time + 1)^2 + original * time + 1
        } else if (time <= 15) {
            return 200.0F;
        }
        return 0.0F;
    }

    private LivingEntity findNextTarget(LivingEntity exclude) {
        AABB searchBox = this.getBoundingBox().inflate(16.0);
        List<LivingEntity> candidates = this.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> e.isAlive()
                        && e != exclude
                        && e != this.getOwner()
                        && !trackedEntities.contains(e.getUUID())
        );
        LivingEntity closest = null;
        double closestDist = Double.MAX_VALUE;
        for (LivingEntity e : candidates) {
            double d = this.distanceToSqr(e);
            if (d < closestDist) {
                closestDist = d;
                closest = e;
            }
        }
        return closest;
    }
}