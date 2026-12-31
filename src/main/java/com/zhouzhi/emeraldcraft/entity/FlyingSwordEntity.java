package com.zhouzhi.emeraldcraft.entity;

import com.zhouzhi.emeraldcraft.feature.combat.EmeraldSwordCombat;
import com.zhouzhi.emeraldcraft.init.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

public class FlyingSwordEntity extends Entity {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(FlyingSwordEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final double SPEED_CURVE = 4.2D;
    private UUID ownerId;
    private UUID targetId;
    private Vec3 startPos = Vec3.ZERO;
    private Vec3 fallbackTarget = Vec3.ZERO;
    private int flightTicks;
    private int flightDuration = 24;
    private float damage;
    private int swordIndex;

    public FlyingSwordEntity(EntityType<? extends FlyingSwordEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public FlyingSwordEntity(Level level, Player owner, UUID targetId, ItemStack sword, Vec3 startPos,
                             Vec3 fallbackTarget, int flightDuration, float damage, int swordIndex) {
        this(ModEntities.FLYING_SWORD.get(), level);
        this.ownerId = owner.getUUID();
        this.targetId = targetId;
        this.startPos = startPos;
        this.fallbackTarget = fallbackTarget;
        this.flightDuration = Math.max(5, flightDuration);
        this.damage = damage;
        this.swordIndex = swordIndex;
        setItemStack(sword.copy());
        setPos(startPos.x, startPos.y, startPos.z);
        xo = startPos.x;
        yo = startPos.y;
        zo = startPos.z;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ITEM, ItemStack.EMPTY);
    }

    public ItemStack getSwordStack() {
        return entityData.get(DATA_ITEM);
    }

    public void setItemStack(ItemStack stack) {
        entityData.set(DATA_ITEM, stack.copy());
    }

    public int getSwordIndex() {
        return swordIndex;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 512.0D * 512.0D;
    }

    @Override
    public void tick() {
        xo = getX();
        yo = getY();
        zo = getZ();
        xRotO = getXRot();
        yRotO = getYRot();
        baseTick();
        if (level().isClientSide() || isRemoved()) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level();
        flightTicks++;
        Vec3 previous = position();
        Vec3 targetPos = fallbackTarget;
        if (targetId != null) {
            Entity target = serverLevel.getEntity(targetId);
            if (target instanceof LivingEntity living && living.isAlive()) {
                targetPos = living.getBoundingBox().getCenter();
                fallbackTarget = targetPos;
            }
        }
        double u = Math.min(1.0D, flightTicks / (double) flightDuration);
        double progress = (Math.exp(SPEED_CURVE * u) - 1.0D) / (Math.exp(SPEED_CURVE) - 1.0D);
        Vec3 next = startPos.lerp(targetPos, progress);
        Vec3 motion = next.subtract(previous);
        setPos(next.x, next.y, next.z);
        if (motion.lengthSqr() > 1.0E-8D) {
            updateRotation(motion);
        }
        if (u >= 1.0D) {
            hitTarget(serverLevel, targetPos);
        }
    }

    private void hitTarget(ServerLevel serverLevel, Vec3 targetPos) {
        Entity target = targetId == null ? null : serverLevel.getEntity(targetId);
        Player owner = ownerId == null ? null : serverLevel.getPlayerByUUID(ownerId);
        if (target instanceof LivingEntity living && living.isAlive()) {
            Vec3 direction = Vec3.directionFromRotation(getXRot(), getYRot());
            EmeraldSwordCombat.hit(serverLevel, living, owner, getSwordStack(), damage, position(), direction, true);
        }
        serverLevel.sendParticles(ParticleTypes.CRIT, targetPos.x, targetPos.y, targetPos.z, 18, 0.5D, 0.5D, 0.5D, 0.25D);
        discard();
    }

    private void updateRotation(Vec3 motion) {
        double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        setYRot((float) (Mth.atan2(motion.x, motion.z) * 180.0D / Math.PI));
        setXRot((float) (-Mth.atan2(motion.y, horizontal) * 180.0D / Math.PI));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            ownerId = tag.getUUID("Owner");
        }
        if (tag.hasUUID("Target")) {
            targetId = tag.getUUID("Target");
        }
        startPos = new Vec3(tag.getDouble("StartX"), tag.getDouble("StartY"), tag.getDouble("StartZ"));
        fallbackTarget = new Vec3(tag.getDouble("TargetX"), tag.getDouble("TargetY"), tag.getDouble("TargetZ"));
        flightTicks = tag.getInt("FlightTicks");
        flightDuration = tag.getInt("FlightDuration");
        damage = tag.getFloat("Damage");
        swordIndex = tag.getInt("SwordIndex");
        if (tag.contains("Item")) {
            Optional<ItemStack> parsed = ItemStack.parse(level().registryAccess(), tag.getCompound("Item"));
            parsed.ifPresent(this::setItemStack);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerId != null) {
            tag.putUUID("Owner", ownerId);
        }
        if (targetId != null) {
            tag.putUUID("Target", targetId);
        }
        tag.putDouble("StartX", startPos.x);
        tag.putDouble("StartY", startPos.y);
        tag.putDouble("StartZ", startPos.z);
        tag.putDouble("TargetX", fallbackTarget.x);
        tag.putDouble("TargetY", fallbackTarget.y);
        tag.putDouble("TargetZ", fallbackTarget.z);
        tag.putInt("FlightTicks", flightTicks);
        tag.putInt("FlightDuration", flightDuration);
        tag.putFloat("Damage", damage);
        tag.putInt("SwordIndex", swordIndex);
        tag.put("Item", getSwordStack().save(level().registryAccess()));
    }
}
