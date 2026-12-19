package com.zhouzhi.emeraldcraft.entity;

import com.zhouzhi.emeraldcraft.init.ModEntities;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.mutation.MutationEffectManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class MutationEmeraldProjectile extends ThrowableItemProjectile {
    private static final int MAX_AIR_TICKS = 100;

    public MutationEmeraldProjectile(EntityType<? extends MutationEmeraldProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public MutationEmeraldProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.MUTATION_EMERALD_PROJECTILE.get(), shooter, level);
        this.setNoGravity(true);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.MUTATION_EMERALD.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            LivingEntity target = result.getEntity() instanceof LivingEntity living ? living : null;
            Vec3 center = target != null ? target.position() : result.getLocation();
            MutationEffectManager.trigger(serverLevel, center, target);
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            Vec3 center = result.getLocation();
            LivingEntity nearest = null;
            double best = 16.0D;
            for (LivingEntity candidate : serverLevel.getEntitiesOfClass(LivingEntity.class,
                    AABB.ofSize(center, 8.0D, 8.0D, 8.0D), entity -> entity.isAlive() && !entity.isSpectator())) {
                double distance = candidate.distanceToSqr(center);
                if (distance < best) {
                    best = distance;
                    nearest = candidate;
                }
            }
            Vec3 effectCenter = nearest != null ? nearest.position() : center;
            MutationEffectManager.trigger(serverLevel, effectCenter, nearest);
        }
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount > MAX_AIR_TICKS) {
            this.discard();
        }
    }
}
