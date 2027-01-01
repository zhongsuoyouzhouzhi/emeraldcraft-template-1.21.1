package com.zhouzhi.emeraldcraft.entity;

import com.zhouzhi.emeraldcraft.init.BalanceConfig;
import com.zhouzhi.emeraldcraft.init.ModEntities;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.item.special.SingularityShieldItem;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class BlackHoleEntity extends Entity {
    public static final float GIANT_DISK_BODY_RADIUS = 14.0F;
    public static final float EVENT_HORIZON_BODY_RADIUS = 24.0F;
    public static final int DISK_APPEAR_TICKS = 30;
    public static final int HORIZON_APPEAR_TICKS = 40;
    private static final int DEFAULT_DURATION_TICKS = 1200;
    private static final int DISSIPATION_TICKS = 24;
    private static final double MERGE_ATTRACT_RANGE = 128.0D;
    private static final double MERGE_STAT_BONUS = 0.20D;
    private static final double MERGE_DURATION_BONUS = 0.20D;
    private static final double SPEED_RECALC_DISTANCE = 2.0D;
    private static final double MIN_PULL_SPEED = 1.0D;
    private static final double MAX_PULL_SPEED = 3.0D;
    private static final int MERGE_ANIMATION_TICKS = 40;
    private static final double DISK_ALIGN_RATE = 0.035D;
    private static final double DISK_MERGE_ALIGN_RATE = 0.16D;
    private static final double PROJECTILE_GRAVITY_FACTOR = 0.8D;
    private static final double MAX_PROJECTILE_ACCELERATION = 0.35D;
    private static final double MAX_PROJECTILE_SPEED = 4.5D;
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BODY_RADIUS = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_GIANTIFIED = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DISK_ACTIVE = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_DISK_APPEAR_TICKS = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HORIZON_ACTIVE = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_HORIZON_APPEAR_TICKS = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_DISK_PITCH = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DISK_YAW = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_MERGE_STATE = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MERGE_TICKS = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_JET_LEVEL = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.INT);
    private static final TicketType<ChunkPos> BLACK_HOLE_TICKET = TicketType.create(
            "emeraldcraft_black_hole", Comparator.comparingLong(ChunkPos::toLong));
    private static final int CHUNK_TICKET_RADIUS = 4;
    private UUID ownerId;
    private boolean giantified;
    private boolean mini;
    private boolean diskUnlocked;
    private int diskAppearTicks;
    private boolean horizonUnlocked;
    private int horizonAppearTicks;
    private int durationTicks = DEFAULT_DURATION_TICKS;
    private int age;
    private int growthTicks = 800;
    private int bodyGrowthTicks = 400;
    private float maxRadius = 128.0F;
    private float initialRadius = 0.0F;
    private float maxBodyRadius = 8.0F;
    private float initialBodyRadius = 0.0F;
    private double pullRate = 0.14D;
    private int blocksPerTick = 10;
    private ChunkPos ticketChunk;
    private final LongArrayFIFOQueue bodyClearQueue = new LongArrayFIFOQueue();
    private int queuedBodyShell;
    private final Set<UUID> trackedFallingBlocks = new HashSet<>();
    private float diskPitch = 25.0F;
    private float diskYaw = 0.0F;
    private int mergeRole;
    private int mergeAnimTicks;
    private int mergeAnimDuration = MERGE_ANIMATION_TICKS;
    private UUID mergePartnerId;
    private float mergeStartBodyRadius;
    private float mergeStartRadius;
    private float mergeTargetMaxRadius;
    private float mergeTargetMaxBodyRadius;
    private double mergeTargetPullRate;
    private int mergeTargetBlocksPerTick;
    private int mergeTargetDuration;
    private boolean mergeTargetGiantified;
    private boolean mergeTargetMini;
    private int mergeTargetJetLevel;
    private double mergeOrbitRadius;
    private double mergeOrbitAngle;
    private double mergeOrbitHeight;
    private float clientDiskPitchPrev;
    private float clientDiskYawPrev;
    private float clientDiskPitch;
    private float clientDiskYaw;
    private boolean clientDiskAnglesInit;

    public BlackHoleEntity(EntityType<? extends BlackHoleEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        this.noPhysics = true;
        this.noCulling = true;
        randomizeDiskOrientation();
        rollJetLevel();
    }

    public BlackHoleEntity(ServerLevel level, Player owner, Vec3 center, boolean giantified) {
        this(level, owner, center, giantified, false);
    }

    public BlackHoleEntity(ServerLevel level, Player owner, Vec3 center, boolean giantified, boolean mini) {
        this(ModEntities.BLACK_HOLE.get(), level);
        this.ownerId = owner.getUUID();
        this.mini = mini;
        this.giantified = giantified;
        entityData.set(DATA_GIANTIFIED, this.giantified);
        if (giantified && entityData.get(DATA_JET_LEVEL) == 0 && this.random.nextFloat() < 0.22F) {
            setJetLevel(1);
        } else if (giantified && entityData.get(DATA_JET_LEVEL) == 1 && this.random.nextFloat() < 0.12F) {
            setJetLevel(2);
        }
        this.diskUnlocked = giantified;
        this.diskAppearTicks = giantified ? DISK_APPEAR_TICKS : 0;
        entityData.set(DATA_DISK_ACTIVE, this.diskUnlocked);
        entityData.set(DATA_DISK_APPEAR_TICKS, this.diskAppearTicks);
        if (mini) {
            float sizeMultiplier = giantified ? 2.0F : 1.0F;
            this.maxRadius = 64.0F * sizeMultiplier;
            this.initialRadius = 4.0F * sizeMultiplier;
            this.pullRate = giantified ? 0.28D : 0.14D;
            this.blocksPerTick = giantified ? 24 : 12;
            this.growthTicks = 40;
            this.bodyGrowthTicks = 40;
            this.maxBodyRadius = 4.0F * sizeMultiplier;
            this.initialBodyRadius = 0.5F * sizeMultiplier;
            this.durationTicks = 300;
        } else {
            this.maxRadius = giantified ? 256.0F : 128.0F;
            this.initialRadius = giantified ? 16.0F : 0.0F;
            this.pullRate = giantified ? 0.55D : 0.14D;
            this.blocksPerTick = giantified ? 96 : 24;
            this.growthTicks = giantified ? 600 : 800;
            this.bodyGrowthTicks = giantified ? 300 : 400;
            this.maxBodyRadius = giantified ? 14.0F : 8.0F;
            this.initialBodyRadius = giantified ? 4.0F : 0.0F;
            this.durationTicks = BalanceConfig.BLACK_HOLE_DURATION_TICKS.get();
        }
        setPos(center.x, center.y, center.z);
        setRadius(initialRadius);
        setBodyRadius(initialBodyRadius);
    }

    public static BlackHoleEntity createMini(ServerLevel level, Player owner, Vec3 center) {
        return createMini(level, owner, center, false);
    }

    public static BlackHoleEntity createMini(ServerLevel level, Player owner, Vec3 center, boolean giantified) {
        return new BlackHoleEntity(level, owner, center, giantified, true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RADIUS, 0.0F);
        builder.define(DATA_BODY_RADIUS, 0.0F);
        builder.define(DATA_GIANTIFIED, false);
        builder.define(DATA_DISK_ACTIVE, false);
        builder.define(DATA_DISK_APPEAR_TICKS, 0);
        builder.define(DATA_HORIZON_ACTIVE, false);
        builder.define(DATA_HORIZON_APPEAR_TICKS, 0);
        builder.define(DATA_DISK_PITCH, 25.0F);
        builder.define(DATA_DISK_YAW, 0.0F);
        builder.define(DATA_MERGE_STATE, 0);
        builder.define(DATA_MERGE_TICKS, 0);
        builder.define(DATA_JET_LEVEL, 0);
    }

    public float getRadius() {
        return entityData.get(DATA_RADIUS);
    }

    public float getBodyRadius() {
        return entityData.get(DATA_BODY_RADIUS);
    }

    public boolean isGiantified() {
        return entityData.get(DATA_GIANTIFIED);
    }

    public boolean isMini() {
        return mini;
    }

    public boolean hasAccretionDisk() {
        return entityData.get(DATA_DISK_ACTIVE);
    }

    public int getDiskAppearTicks() {
        return entityData.get(DATA_DISK_APPEAR_TICKS);
    }

    public boolean hasEventHorizon() {
        return entityData.get(DATA_HORIZON_ACTIVE);
    }

    public int getHorizonAppearTicks() {
        return entityData.get(DATA_HORIZON_APPEAR_TICKS);
    }

    public float getDiskPitch() {
        return entityData.get(DATA_DISK_PITCH);
    }

    public float getDiskYaw() {
        return entityData.get(DATA_DISK_YAW);
    }

    public int getMergeState() {
        return entityData.get(DATA_MERGE_STATE);
    }

    public int getMergeTicks() {
        return entityData.get(DATA_MERGE_TICKS);
    }

    public int getJetLevel() {
        return entityData.get(DATA_JET_LEVEL);
    }

    private void setJetLevel(int level) {
        entityData.set(DATA_JET_LEVEL, Math.max(0, Math.min(3, level)));
    }

    private void rollJetLevel() {
        float roll = this.random.nextFloat();
        int level = 0;
        if (roll < 0.07F) {
            level = 2;
        } else if (roll < 0.40F) {
            level = 1;
        }
        setJetLevel(level);
    }

    public float getRenderDiskPitch(float partialTicks) {
        if (!clientDiskAnglesInit) {
            return getDiskPitch();
        }
        return Mth.lerp(partialTicks, clientDiskPitchPrev, clientDiskPitch);
    }

    public float getRenderDiskYaw(float partialTicks) {
        if (!clientDiskAnglesInit) {
            return getDiskYaw();
        }
        return clientDiskYawPrev + Mth.wrapDegrees(clientDiskYaw - clientDiskYawPrev) * partialTicks;
    }

    private void randomizeDiskOrientation() {
        this.diskPitch = 12.0F + this.random.nextFloat() * 56.0F;
        this.diskYaw = this.random.nextFloat() * 360.0F - 180.0F;
        this.entityData.set(DATA_DISK_PITCH, this.diskPitch);
        this.entityData.set(DATA_DISK_YAW, this.diskYaw);
    }

    private double[] localDiskNormal() {
        double p = Math.toRadians(this.diskPitch);
        double y = Math.toRadians(this.diskYaw);
        double sp = Math.sin(p);
        return new double[]{sp * Math.sin(y), Math.cos(p), sp * Math.cos(y)};
    }

    private void setDiskNormal(double nx, double ny, double nz) {
        double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length < 1.0E-6D) {
            return;
        }
        nx /= length;
        ny /= length;
        nz /= length;
        float pitch = (float) Math.toDegrees(Math.acos(Math.max(-1.0D, Math.min(1.0D, ny))));
        if (Math.abs(Math.sin(Math.toRadians(pitch))) < 1.0E-4D) {
            pitch = 0.0F;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(nx, nz));
        this.diskPitch = pitch;
        this.diskYaw = yaw;
        this.entityData.set(DATA_DISK_PITCH, pitch);
        this.entityData.set(DATA_DISK_YAW, yaw);
    }

    private void alignDisksWith(BlackHoleEntity other, double rate) {
        if (!diskUnlocked || !other.diskUnlocked) {
            return;
        }
        double[] a = localDiskNormal();
        double[] b = other.localDiskNormal();
        double dot = a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
        if (dot < 0.0D) {
            b[0] = -b[0];
            b[1] = -b[1];
            b[2] = -b[2];
        }
        double tx = a[0] + b[0];
        double ty = a[1] + b[1];
        double tz = a[2] + b[2];
        double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
        if (tl < 1.0E-6D) {
            return;
        }
        tx /= tl;
        ty /= tl;
        tz /= tl;
        setDiskNormal(a[0] + (tx - a[0]) * rate, a[1] + (ty - a[1]) * rate, a[2] + (tz - a[2]) * rate);
        other.setDiskNormal(b[0] + (tx - b[0]) * rate, b[1] + (ty - b[1]) * rate, b[2] + (tz - b[2]) * rate);
    }

    private void alignDiskTowards(BlackHoleEntity target, double rate) {
        if (!diskUnlocked || !target.diskUnlocked) {
            return;
        }
        double[] a = localDiskNormal();
        double[] b = target.localDiskNormal();
        double dot = a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
        if (dot < 0.0D) {
            b[0] = -b[0];
            b[1] = -b[1];
            b[2] = -b[2];
        }
        setDiskNormal(a[0] + (b[0] - a[0]) * rate, a[1] + (b[1] - a[1]) * rate, a[2] + (b[2] - a[2]) * rate);
    }

    public int getAge() {
        return age;
    }

    public int getDurationTicks() {
        return durationTicks;
    }

    private int getRemainingTicks() {
        return Math.max(0, durationTicks - age);
    }

    private void setRadius(float radius) {
        entityData.set(DATA_RADIUS, radius);
    }

    private void setBodyRadius(float radius) {
        entityData.set(DATA_BODY_RADIUS, radius);
    }

    @Override
    public boolean isAlwaysTicking() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 1024.0D * 1024.0D;
    }

    @Override
    public void tick() {
        baseTick();
        if (level().isClientSide()) {
            float pitch = getDiskPitch();
            float yaw = getDiskYaw();
            if (!clientDiskAnglesInit) {
                clientDiskAnglesInit = true;
                clientDiskPitchPrev = pitch;
                clientDiskYawPrev = yaw;
            } else {
                clientDiskPitchPrev = clientDiskPitch;
                clientDiskYawPrev = clientDiskYaw;
            }
            clientDiskPitch = pitch;
            clientDiskYaw = yaw;
            return;
        }
        if (isRemoved() || !(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        updateChunkTicket(serverLevel);
        if (mergeRole != 0) {
            tickMerge(serverLevel);
            return;
        }
        age++;
        if (age <= durationTicks) {
            interactWithNearbyHoles(serverLevel);
            if (isRemoved()) {
                return;
            }
        }
        if (age > durationTicks + DISSIPATION_TICKS) {
            discardTrackedFallingBlocks(serverLevel);
            float burst = Math.max(1.0F, getBodyRadius());
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 160, burst, burst, burst, 0.8D);
            serverLevel.sendParticles(ParticleTypes.FLASH, getX(), getY(), getZ(), 2, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.PLAYERS, 16.0F, 0.4F);
            discard();
            return;
        }
        float bodyProgress = bodyGrowthTicks <= 0 ? 1.0F : Math.min(1.0F, age / (float) bodyGrowthTicks);
        float activeBodyRadius = initialBodyRadius + (maxBodyRadius - initialBodyRadius) * bodyProgress;
        if (age > durationTicks) {
            freezeTrackedFallingBlocks(serverLevel);
            float dissipate = (age - durationTicks) / (float) DISSIPATION_TICKS;
            float shrink = 1.0F - dissipate;
            shrink *= shrink;
            setRadius(0.0F);
            setBodyRadius(activeBodyRadius * shrink);
            if (age == durationTicks + 1) {
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.PLAYERS, 2.0F, 1.4F);
            }
            if (age % 2 == 0) {
                float r = Math.max(0.3F, activeBodyRadius * shrink);
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 16, r, r, r, 0.4D);
                serverLevel.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 8, r * 0.6D, r * 0.6D, r * 0.6D, 0.1D);
            }
            return;
        }
        float progress = growthTicks <= 0 ? 1.0F : Math.min(1.0F, age / (float) growthTicks);
        float radius = initialRadius + (maxRadius - initialRadius) * progress;
        setRadius(radius);
        setBodyRadius(activeBodyRadius);
        updateSizeFeatures(serverLevel);
        clearBodyVolume(serverLevel, activeBodyRadius);
        if (age % 4 == 0) {
            float particleRadius = Math.max(1.0F, activeBodyRadius);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 12, particleRadius, particleRadius, particleRadius, 0.2D);
            serverLevel.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 6, particleRadius * 0.6D, particleRadius * 0.6D, particleRadius * 0.6D, 0.04D);
        }
        pullEntities(serverLevel, radius);
        pullNonLiving(serverLevel, radius);
        absorbNearbyBlocks(serverLevel, radius, activeBodyRadius, getEffectiveBlocksPerTick());
        pullFallingBlocks(serverLevel);
        discardFallingBlocksInBody(serverLevel);
    }

    private double getCurrentSizeFactor() {
        if (maxRadius <= 0.0F) {
            return 1.0D;
        }
        return Math.max(0.05D, Math.min(1.0D, (double) getRadius() / (double) maxRadius));
    }

    private int getEffectiveBlocksPerTick() {
        double multiplier = BalanceConfig.BLACK_HOLE_BLOCKS_PER_TICK_MULTIPLIER.get();
        return Math.max(1, (int) Math.round(blocksPerTick * getCurrentSizeFactor() * multiplier));
    }

    private int getEffectiveEntityCapacity() {
        double multiplier = BalanceConfig.BLACK_HOLE_ENTITY_CAPACITY_MULTIPLIER.get();
        return Math.max(1, (int) Math.ceil(getEffectiveBlocksPerTick() / 6.0D * multiplier));
    }

    private void updateSizeFeatures(ServerLevel serverLevel) {
        float body = getBodyRadius();
        if (!diskUnlocked && body >= GIANT_DISK_BODY_RADIUS) {
            diskUnlocked = true;
            diskAppearTicks = 0;
            entityData.set(DATA_DISK_ACTIVE, true);
            entityData.set(DATA_DISK_APPEAR_TICKS, 0);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 64,
                    body * 0.5D, body * 0.5D, body * 0.5D, 0.5D);
            serverLevel.sendParticles(ParticleTypes.FLASH, getX(), getY(), getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.5F, 1.2F);
        }
        if (diskUnlocked && diskAppearTicks < DISK_APPEAR_TICKS) {
            diskAppearTicks++;
            entityData.set(DATA_DISK_APPEAR_TICKS, diskAppearTicks);
        }
        if (!horizonUnlocked && body >= EVENT_HORIZON_BODY_RADIUS) {
            horizonUnlocked = true;
            horizonAppearTicks = 0;
            entityData.set(DATA_HORIZON_ACTIVE, true);
            entityData.set(DATA_HORIZON_APPEAR_TICKS, 0);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 120,
                    body * 0.6D, body * 0.6D, body * 0.6D, 0.6D);
            serverLevel.sendParticles(ParticleTypes.FLASH, getX(), getY(), getZ(), 2, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0F, 0.7F);
        }
        if (horizonUnlocked && horizonAppearTicks < HORIZON_APPEAR_TICKS) {
            horizonAppearTicks++;
            entityData.set(DATA_HORIZON_APPEAR_TICKS, horizonAppearTicks);
        }
    }

    private double fallingBlockSpeedAt(double distance) {
        double radius = Math.max(1.0D, getRadius());
        double closeness = 1.0D - Math.max(0.0D, Math.min(1.0D, distance / radius));
        return MIN_PULL_SPEED + (MAX_PULL_SPEED - MIN_PULL_SPEED) * closeness;
    }

    private double entitySpeedAt(double distance, double radius) {
        double nearSpeed = Math.min(4.0D, 0.35D + pullRate * 2.2D);
        double farSpeed = Math.max(0.08D, nearSpeed * 0.25D);
        double closeness = 1.0D - Math.max(0.0D, Math.min(1.0D, distance / Math.max(1.0D, radius)));
        return farSpeed + (nearSpeed - farSpeed) * closeness * closeness;
    }

    private void interactWithNearbyHoles(ServerLevel serverLevel) {
        double range = Math.max(64.0D, Math.min(MERGE_ATTRACT_RANGE, maxRadius));
        AABB area = new AABB(getX() - range, getY() - range, getZ() - range,
                getX() + range, getY() + range, getZ() + range);
        for (BlackHoleEntity other : serverLevel.getEntitiesOfClass(BlackHoleEntity.class, area,
                e -> e != this && !e.isRemoved() && e.age <= e.durationTicks && e.mergeRole == 0 && mergeRole == 0)) {
            double dx = other.getX() - getX();
            double dy = other.getY() - getY();
            double dz = other.getZ() - getZ();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance > range) {
                continue;
            }
            if (diskUnlocked && other.diskUnlocked) {
                alignDisksWith(other, DISK_ALIGN_RATE);
            }
            if (distance <= 0.001D) {
                if (canAbsorb(other)) {
                    beginMerge(serverLevel, other);
                } else {
                    other.beginMerge(serverLevel, this);
                }
                return;
            }
            double closingSpeed = Math.min(1.2D, Math.max(0.25D, (pullRate + other.pullRate) * 0.45D));
            double step = Math.min(closingSpeed * 0.5D, distance * 0.45D);
            double nx = dx / distance;
            double ny = dy / distance;
            double nz = dz / distance;
            setPos(getX() + nx * step, getY() + ny * step, getZ() + nz * step);
            double remaining = distance - step;
            double mergeDistance = Math.max(2.0D, (double) getBodyRadius() + other.getBodyRadius());
            if (age % 4 == 0) {
                serverLevel.sendParticles(ParticleTypes.PORTAL,
                        (getX() + other.getX()) * 0.5D,
                        (getY() + other.getY()) * 0.5D,
                        (getZ() + other.getZ()) * 0.5D,
                        8, mergeDistance * 0.25D, mergeDistance * 0.25D, mergeDistance * 0.25D, 0.05D);
            }
            if (remaining <= mergeDistance) {
                if (canAbsorb(other)) {
                    beginMerge(serverLevel, other);
                } else {
                    other.beginMerge(serverLevel, this);
                }
                return;
            }
        }
    }

    private boolean canAbsorb(BlackHoleEntity other) {
        if (maxRadius != other.maxRadius) {
            return maxRadius > other.maxRadius;
        }
        return getId() < other.getId();
    }

    private void beginMerge(ServerLevel serverLevel, BlackHoleEntity other) {
        if (mergeRole != 0 || other.mergeRole != 0) {
            return;
        }
        float mergedMaxRadius = (float) ((maxRadius + other.maxRadius) * (1.0D + MERGE_STAT_BONUS));
        float mergedMaxBodyRadius = (float) ((maxBodyRadius + other.maxBodyRadius) * (1.0D + MERGE_STAT_BONUS));
        double mergedPullRate = (pullRate + other.pullRate) * (1.0D + MERGE_STAT_BONUS);
        int mergedBlocksPerTick = (int) Math.ceil((blocksPerTick + other.blocksPerTick) * (1.0D + MERGE_STAT_BONUS));
        int remainingSum = getRemainingTicks() + other.getRemainingTicks();
        int adjustedRemaining = remainingSum >= 20 ? remainingSum - 20 : remainingSum;
        int mergedDuration = (int) Math.ceil(adjustedRemaining * (1.0D + MERGE_DURATION_BONUS));
        if (ownerId == null) {
            ownerId = other.ownerId;
        }
        this.mergeTargetMaxRadius = mergedMaxRadius;
        this.mergeTargetMaxBodyRadius = mergedMaxBodyRadius;
        this.mergeTargetPullRate = mergedPullRate;
        this.mergeTargetBlocksPerTick = mergedBlocksPerTick;
        this.mergeTargetDuration = Math.max(1, mergedDuration);
        this.mergeTargetGiantified = giantified || other.giantified;
        this.mergeTargetMini = mini && other.mini;
        int hostJetLevel = getJetLevel();
        int otherJetLevel = other.getJetLevel();
        this.mergeTargetJetLevel = hostJetLevel > 0 && otherJetLevel > 0
                ? Math.min(3, hostJetLevel + otherJetLevel)
                : Math.max(hostJetLevel, otherJetLevel);
        this.mergeRole = 1;
        this.mergeAnimTicks = 0;
        this.mergeAnimDuration = MERGE_ANIMATION_TICKS;
        this.mergePartnerId = other.getUUID();
        this.mergeStartBodyRadius = getBodyRadius();
        this.mergeStartRadius = getRadius();
        entityData.set(DATA_MERGE_STATE, 1);
        entityData.set(DATA_MERGE_TICKS, 0);

        other.mergeRole = 2;
        other.mergeAnimTicks = 0;
        other.mergeAnimDuration = MERGE_ANIMATION_TICKS;
        other.mergePartnerId = getUUID();
        other.mergeStartBodyRadius = other.getBodyRadius();
        other.mergeStartRadius = other.getRadius();
        double dx = other.getX() - getX();
        double dy = other.getY() - getY();
        double dz = other.getZ() - getZ();
        other.mergeOrbitRadius = Math.sqrt(dx * dx + dz * dz);
        other.mergeOrbitAngle = Math.atan2(dz, dx);
        other.mergeOrbitHeight = dy;
        other.entityData.set(DATA_MERGE_STATE, 2);
        other.entityData.set(DATA_MERGE_TICKS, 0);

        if (!diskUnlocked && other.diskUnlocked) {
            diskUnlocked = true;
            diskAppearTicks = 0;
            diskPitch = other.diskPitch;
            diskYaw = other.diskYaw;
            entityData.set(DATA_DISK_ACTIVE, true);
            entityData.set(DATA_DISK_APPEAR_TICKS, 0);
            entityData.set(DATA_DISK_PITCH, diskPitch);
            entityData.set(DATA_DISK_YAW, diskYaw);
        }
        if (!horizonUnlocked && other.horizonUnlocked) {
            horizonUnlocked = true;
            horizonAppearTicks = 0;
            entityData.set(DATA_HORIZON_ACTIVE, true);
            entityData.set(DATA_HORIZON_APPEAR_TICKS, 0);
        }
        trackedFallingBlocks.addAll(other.trackedFallingBlocks);
        other.trackedFallingBlocks.clear();
        other.bodyClearQueue.clear();
        serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.6F, 1.3F);
    }

    private void tickMerge(ServerLevel serverLevel) {
        Entity partner = mergePartnerId == null ? null : serverLevel.getEntity(mergePartnerId);
        if (mergeRole == 1) {
            if (!(partner instanceof BlackHoleEntity victim) || victim.mergeRole != 2 || victim.isRemoved()) {
                finishMerge(serverLevel, null);
                return;
            }
            mergeAnimTicks++;
            entityData.set(DATA_MERGE_TICKS, mergeAnimTicks);
            float progress = Math.min(1.0F, mergeAnimTicks / (float) Math.max(1, mergeAnimDuration));
            float ease = 1.0F - (1.0F - progress) * (1.0F - progress) * (1.0F - progress);
            float body = mergeStartBodyRadius + (mergeTargetMaxBodyRadius - mergeStartBodyRadius) * ease;
            float radius = mergeStartRadius + (mergeTargetMaxRadius - mergeStartRadius) * ease;
            setRadius(radius);
            setBodyRadius(body);
            updateSizeFeatures(serverLevel);
            clearBodyVolume(serverLevel, body);
            pullFallingBlocks(serverLevel);
            discardFallingBlocksInBody(serverLevel);
            if (victim.diskUnlocked && diskUnlocked) {
                victim.alignDiskTowards(this, DISK_MERGE_ALIGN_RATE);
            }
            if (mergeAnimTicks % 2 == 0) {
                double midX = (getX() + victim.getX()) * 0.5D;
                double midY = (getY() + victim.getY()) * 0.5D;
                double midZ = (getZ() + victim.getZ()) * 0.5D;
                double spread = Math.max(0.8D, Math.hypot(victim.getX() - getX(), victim.getZ() - getZ()) * 0.35D);
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, midX, midY, midZ, 14, spread, spread * 0.6D, spread, 0.18D);
                serverLevel.sendParticles(ParticleTypes.PORTAL, midX, midY, midZ, 10, spread * 0.8D, spread * 0.8D, spread * 0.8D, 0.35D);
            }
            if (mergeAnimTicks >= mergeAnimDuration) {
                finishMerge(serverLevel, victim);
            }
            return;
        }
        if (!(partner instanceof BlackHoleEntity host) || host.mergeRole != 1 || host.isRemoved()) {
            discard();
            return;
        }
        mergeAnimTicks++;
        entityData.set(DATA_MERGE_TICKS, mergeAnimTicks);
        float progress = Math.min(1.0F, mergeAnimTicks / (float) Math.max(1, mergeAnimDuration));
        double angle = mergeOrbitAngle + progress * progress * Math.PI * 3.0D;
        double orbitRadius = mergeOrbitRadius * Math.pow(1.0D - progress, 2.2D);
        double lift = Math.sin(progress * Math.PI) * 1.5D + mergeOrbitHeight * (1.0D - progress) * (1.0D - progress);
        setPos(host.getX() + Math.cos(angle) * orbitRadius, host.getY() + lift, host.getZ() + Math.sin(angle) * orbitRadius);
        float shrink = 1.0F - progress;
        shrink = shrink * shrink * (0.4F + 0.6F * shrink);
        float body = mergeStartBodyRadius * shrink;
        setRadius(mergeStartRadius * shrink);
        setBodyRadius(body);
        if (diskUnlocked && host.diskUnlocked) {
            alignDiskTowards(host, DISK_MERGE_ALIGN_RATE);
        }
        if (mergeAnimTicks % 2 == 0) {
            double spread = Math.max(0.3D, body);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 10, spread, spread, spread, 0.25D);
        }
    }

    private void finishMerge(ServerLevel serverLevel, BlackHoleEntity victim) {
        double x = getX();
        double y = getY();
        double z = getZ();
        giantified = mergeTargetGiantified;
        entityData.set(DATA_GIANTIFIED, giantified);
        mini = mergeTargetMini;
        setJetLevel(mergeTargetJetLevel);
        maxRadius = mergeTargetMaxRadius;
        initialRadius = mergeTargetMaxRadius;
        maxBodyRadius = mergeTargetMaxBodyRadius;
        initialBodyRadius = mergeTargetMaxBodyRadius;
        pullRate = mergeTargetPullRate;
        blocksPerTick = mergeTargetBlocksPerTick;
        growthTicks = 0;
        bodyGrowthTicks = 0;
        durationTicks = mergeTargetDuration;
        age = 0;
        bodyClearQueue.clear();
        queuedBodyShell = 0;
        mergeRole = 0;
        mergePartnerId = null;
        mergeAnimTicks = 0;
        entityData.set(DATA_MERGE_STATE, 0);
        entityData.set(DATA_MERGE_TICKS, 0);
        setRadius(maxRadius);
        setBodyRadius(maxBodyRadius);
        updateSizeFeatures(serverLevel);
        if (victim != null) {
            trackedFallingBlocks.addAll(victim.trackedFallingBlocks);
            victim.trackedFallingBlocks.clear();
            victim.mergeRole = 0;
            victim.discard();
        }
        float burst = Math.max(1.0F, maxBodyRadius);
        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 120, burst * 0.45D, burst * 0.45D, burst * 0.45D, 0.5D);
        serverLevel.sendParticles(ParticleTypes.FLASH, x, y, z, 2, 0.0D, 0.0D, 0.0D, 0.0D);
        serverLevel.playSound(null, x, y, z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 2.0F, 0.5F);
    }

    private void clearBodyVolume(ServerLevel serverLevel, float bodyRadius) {
        if (bodyRadius <= 0.0F) {
            return;
        }
        int targetShell = (int) Math.ceil(bodyRadius);
        if (queuedBodyShell < targetShell) {
            queuedBodyShell++;
            double outer = (double) queuedBodyShell * queuedBodyShell;
            double inner = (double) (queuedBodyShell - 1) * (queuedBodyShell - 1);
            int baseX = (int) Math.floor(getX());
            int baseY = (int) Math.floor(getY());
            int baseZ = (int) Math.floor(getZ());
            for (int dx = -queuedBodyShell; dx <= queuedBodyShell; dx++) {
                for (int dy = -queuedBodyShell; dy <= queuedBodyShell; dy++) {
                    for (int dz = -queuedBodyShell; dz <= queuedBodyShell; dz++) {
                        double cx = baseX + dx + 0.5D - getX();
                        double cy = baseY + dy + 0.5D - getY();
                        double cz = baseZ + dz + 0.5D - getZ();
                        double distanceSq = cx * cx + cy * cy + cz * cz;
                        if (distanceSq <= outer && (queuedBodyShell == 1 || distanceSq > inner)) {
                            bodyClearQueue.enqueue(BlockPos.asLong(baseX + dx, baseY + dy, baseZ + dz));
                        }
                    }
                }
            }
        }
        int clearBudget = 256;
        int scanBudget = 4096;
        int pending = bodyClearQueue.size();
        double radiusSq = (double) bodyRadius * bodyRadius;
        double maxRadiusSq = (double) maxBodyRadius * maxBodyRadius;
        while (clearBudget > 0 && pending > 0 && scanBudget-- > 0 && !bodyClearQueue.isEmpty()) {
            pending--;
            long packedPos = bodyClearQueue.dequeueLong();
            BlockPos pos = BlockPos.of(packedPos);
            double dx = Math.abs(pos.getX() + 0.5D - getX()) + 0.5D;
            double dy = Math.abs(pos.getY() + 0.5D - getY()) + 0.5D;
            double dz = Math.abs(pos.getZ() + 0.5D - getZ()) + 0.5D;
            double farthestCornerSq = dx * dx + dy * dy + dz * dz;
            if (farthestCornerSq > radiusSq) {
                if (farthestCornerSq <= maxRadiusSq) {
                    bodyClearQueue.enqueue(packedPos);
                }
                continue;
            }
            if (!serverLevel.hasChunkAt(pos) || pos.getY() < serverLevel.getMinBuildHeight() || pos.getY() >= serverLevel.getMaxBuildHeight()) {
                continue;
            }
            BlockState state = serverLevel.getBlockState(pos);
            if (state.isAir() || !state.getFluidState().isEmpty() || state.getDestroySpeed(serverLevel, pos) < 0.0F) {
                continue;
            }
            serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            clearBudget--;
        }
    }

    private void pullEntities(ServerLevel serverLevel, float radius) {
        if (radius < 0.5F) {
            return;
        }
        Player owner = ownerId == null ? null : serverLevel.getPlayerByUUID(ownerId);
        AABB area = new AABB(getX() - radius, getY() - radius, getZ() - radius, getX() + radius, getY() + radius, getZ() + radius);
        Vec3 center = position();
        List<LivingEntity> candidates = new ArrayList<>(serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != owner && e.isAlive() && !e.isSpectator()
                        && !(e instanceof Player player && (player.isCreative() || player.isSpectator()))));
        candidates.sort(Comparator.comparingDouble(entity -> entity.getBoundingBox().getCenter().distanceToSqr(center)));
        int capacity = getEffectiveEntityCapacity();
        int processed = 0;
        for (LivingEntity entity : candidates) {
            if (processed >= capacity) {
                break;
            }
            Vec3 offset = center.subtract(entity.getBoundingBox().getCenter());
            double distance = offset.length();
            if (distance > radius) {
                continue;
            }
            processed++;
            double killRadius = Math.max(1.6D, radius * 0.02D);
            if (distance <= killRadius) {
                killEntity(serverLevel, entity, owner);
                continue;
            }
            CompoundTag data = entity.getPersistentData();
            double speed = data.getDouble("blackHoleEntitySpeed");
            double lastDistance = data.getDouble("blackHoleEntityDistance");
            if (data.getInt("blackHolePullId") != getId() || speed <= 0.0D
                    || lastDistance - distance >= SPEED_RECALC_DISTANCE || distance > lastDistance + 0.01D) {
                speed = entitySpeedAt(distance, radius);
                data.putInt("blackHolePullId", getId());
                data.putDouble("blackHoleEntitySpeed", speed);
                data.putDouble("blackHoleEntityDistance", distance);
            }
            Vec3 pull = offset.normalize().scale(speed);
            entity.setDeltaMovement(pull.x, pull.y, pull.z);
            entity.hasImpulse = true;
        }
    }

    private void killEntity(ServerLevel serverLevel, LivingEntity entity, Player owner) {
        if (entity.getType().is(ModTags.DEVOUR_IMMUNE_ENTITY)) {
            DamageSource source = owner != null ? serverLevel.damageSources().playerAttack(owner) : serverLevel.damageSources().magic();
            if (entity.invulnerableTime <= 0) {
                entity.hurt(source, Math.max(20.0F, entity.getMaxHealth() * 0.05F));
            }
            return;
        }
        Vec3 center = entity.getBoundingBox().getCenter();
        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z,
                16, 0.4D, 0.5D, 0.4D, 0.2D);
        if (owner != null) {
            ItemStack main = owner.getMainHandItem();
            if (main.is(ModItems.SINGULARITY_SHIELD.get())) {
                SingularityShieldItem.addDevouredCount(main, 1);
            } else {
                ItemStack off = owner.getOffhandItem();
                if (off.is(ModItems.SINGULARITY_SHIELD.get())) {
                    SingularityShieldItem.addDevouredCount(off, 1);
                }
            }
        }
        entity.discard();
    }

    private void pullNonLiving(ServerLevel serverLevel, float radius) {
        if (radius < 0.5F) {
            return;
        }
        Player owner = ownerId == null ? null : serverLevel.getPlayerByUUID(ownerId);
        AABB area = new AABB(getX() - radius, getY() - radius, getZ() - radius,
                getX() + radius, getY() + radius, getZ() + radius);
        Vec3 center = position();
        List<Entity> candidates = new ArrayList<>(serverLevel.getEntitiesOfClass(Entity.class, area,
                e -> e.isAlive() && !e.isRemoved()
                        && (e instanceof ItemEntity || e instanceof ExperienceOrb
                        || (e instanceof Projectile projectile && (owner == null || projectile.getOwner() != owner)))));
        candidates.sort(Comparator.comparingDouble(e -> e.getBoundingBox().getCenter().distanceToSqr(center)));
        int limit = Math.max(8, getEffectiveEntityCapacity() * 2);
        int processed = 0;
        for (Entity entity : candidates) {
            if (processed >= limit) {
                break;
            }
            Vec3 offset = center.subtract(entity.getBoundingBox().getCenter());
            double distance = offset.length();
            if (distance > radius) {
                continue;
            }
            processed++;
            double killRadius = Math.max(1.6D, radius * 0.02D);
            if (distance <= killRadius) {
                if (entity instanceof ExperienceOrb orb && owner != null) {
                    owner.giveExperiencePoints(orb.getValue());
                }
                Vec3 point = entity.getBoundingBox().getCenter();
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, point.x, point.y, point.z,
                        8, 0.25D, 0.25D, 0.25D, 0.05D);
                entity.discard();
                continue;
            }
            if (entity instanceof Projectile projectile) {
                distortProjectile(projectile, center, distance, radius);
                continue;
            }
            double speed = entitySpeedAt(distance, radius);
            entity.setDeltaMovement(offset.normalize().scale(speed));
            entity.hasImpulse = true;
        }
    }

    private void distortProjectile(Projectile projectile, Vec3 center, double distance, float radius) {
        Vec3 velocity = projectile.getDeltaMovement();
        Vec3 toCenter = center.subtract(projectile.getBoundingBox().getCenter());
        double centerLength = toCenter.length();
        if (centerLength < 1.0E-6D) {
            return;
        }
        double acceleration = pullRate * Math.max(4.0D, radius) / Math.max(4.0D, distance * distance) * PROJECTILE_GRAVITY_FACTOR;
        acceleration = Math.min(acceleration, MAX_PROJECTILE_ACCELERATION);
        Vec3 newVelocity = velocity.add(toCenter.scale(1.0D / centerLength).scale(acceleration));
        if (newVelocity.lengthSqr() > MAX_PROJECTILE_SPEED * MAX_PROJECTILE_SPEED) {
            newVelocity = newVelocity.normalize().scale(MAX_PROJECTILE_SPEED);
        }
        projectile.setDeltaMovement(newVelocity);
        projectile.hasImpulse = true;
    }

    private void absorbNearbyBlocks(ServerLevel serverLevel, float radius, float bodyRadius, int blockLimit) {
        if (radius < 1.5F) {
            return;
        }
        double innerRadius = Math.max(0.5D, bodyRadius);
        if (radius <= innerRadius + 0.5D) {
            return;
        }
        Vec3 center = position();
        int absorbed = 0;
        double innerVolume = innerRadius * innerRadius * innerRadius;
        double outerVolume = (double) radius * radius * radius;
        int attempts = blockLimit * 16;
        int maxTracked = BalanceConfig.BLACK_HOLE_MAX_TRACKED_FALLING_BLOCKS.get();
        while (absorbed < blockLimit && attempts-- > 0 && trackedFallingBlocks.size() < maxTracked) {
            double distance = Math.cbrt(innerVolume + (outerVolume - innerVolume) * serverLevel.random.nextDouble());
            double theta = serverLevel.random.nextDouble() * Math.PI * 2.0D;
            double yFactor = serverLevel.random.nextDouble() * 2.0D - 1.0D;
            double horizontal = Math.sqrt(Math.max(0.0D, 1.0D - yFactor * yFactor));
            double x = center.x + distance * horizontal * Math.cos(theta);
            double y = center.y + distance * yFactor;
            double z = center.z + distance * horizontal * Math.sin(theta);
            Vec3 target = new Vec3(x, y, z);
            BlockPos samplePos = BlockPos.containing(target);
            if (!serverLevel.hasChunkAt(samplePos) || samplePos.getY() < serverLevel.getMinBuildHeight() || samplePos.getY() >= serverLevel.getMaxBuildHeight()) {
                continue;
            }
            if (serverLevel.getBlockState(samplePos).isAir()) {
                continue;
            }
            BlockPos pos = findNearestBlockAlongRay(serverLevel, center, target, Math.max(0.0D, innerRadius - 0.01D));
            if (pos == null) {
                continue;
            }
            BlockState state = serverLevel.getBlockState(pos);
            if (state.isAir() || !state.getFluidState().isEmpty() || state.getDestroySpeed(serverLevel, pos) < 0.0F) {
                continue;
            }
            absorbBlock(serverLevel, pos, state);
            absorbed++;
        }
    }

    private BlockPos findNearestBlockAlongRay(ServerLevel serverLevel, Vec3 center, Vec3 target, double startDistance) {
        Vec3 delta = target.subtract(center);
        double length = delta.length();
        if (length <= startDistance + 0.001D) {
            return null;
        }
        double invLength = 1.0D / length;
        double dx = delta.x * invLength;
        double dy = delta.y * invLength;
        double dz = delta.z * invLength;
        Vec3 start = center.add(dx * startDistance, dy * startDistance, dz * startDistance);
        int bx = (int) Math.floor(start.x);
        int by = (int) Math.floor(start.y);
        int bz = (int) Math.floor(start.z);
        int stepX = dx > 0.0D ? 1 : (dx < 0.0D ? -1 : 0);
        int stepY = dy > 0.0D ? 1 : (dy < 0.0D ? -1 : 0);
        int stepZ = dz > 0.0D ? 1 : (dz < 0.0D ? -1 : 0);
        double tDeltaX = stepX != 0 ? Math.abs(1.0D / dx) : Double.MAX_VALUE;
        double tDeltaY = stepY != 0 ? Math.abs(1.0D / dy) : Double.MAX_VALUE;
        double tDeltaZ = stepZ != 0 ? Math.abs(1.0D / dz) : Double.MAX_VALUE;
        double tMaxX = stepX > 0 ? (bx + 1 - start.x) / dx : (stepX < 0 ? (bx - start.x) / dx : Double.MAX_VALUE);
        double tMaxY = stepY > 0 ? (by + 1 - start.y) / dy : (stepY < 0 ? (by - start.y) / dy : Double.MAX_VALUE);
        double tMaxZ = stepZ > 0 ? (bz + 1 - start.z) / dz : (stepZ < 0 ? (bz - start.z) / dz : Double.MAX_VALUE);
        double maxDistance = length - startDistance;
        int minHeight = serverLevel.getMinBuildHeight();
        int maxHeight = serverLevel.getMaxBuildHeight();
        double travelled = 0.0D;
        for (int guard = 0; guard < 2048 && travelled <= maxDistance; guard++) {
            if (by < minHeight || by >= maxHeight) {
                return null;
            }
            BlockPos pos = new BlockPos(bx, by, bz);
            if (!serverLevel.hasChunkAt(pos)) {
                return null;
            }
            BlockState state = serverLevel.getBlockState(pos);
            if (!state.isAir() && state.getFluidState().isEmpty() && state.getDestroySpeed(serverLevel, pos) >= 0.0F) {
                return pos;
            }
            if (tMaxX <= tMaxY && tMaxX <= tMaxZ) {
                bx += stepX;
                travelled = tMaxX;
                if (tMaxX == Double.MAX_VALUE) {
                    return null;
                }
                tMaxX += tDeltaX;
            } else if (tMaxY <= tMaxZ) {
                by += stepY;
                travelled = tMaxY;
                if (tMaxY == Double.MAX_VALUE) {
                    return null;
                }
                tMaxY += tDeltaY;
            } else {
                bz += stepZ;
                travelled = tMaxZ;
                if (tMaxZ == Double.MAX_VALUE) {
                    return null;
                }
                tMaxZ += tDeltaZ;
            }
        }
        return null;
    }

    private void absorbBlock(ServerLevel serverLevel, BlockPos pos, BlockState state) {
        Vec3 center = position();
        FallingBlockEntity falling = FallingBlockEntity.fall(serverLevel, pos, state);
        falling.setNoGravity(true);
        falling.noPhysics = true;
        falling.disableDrop();
        falling.dropItem = false;
        falling.getPersistentData().putInt("blackHoleId", getId());
        Vec3 toward = center.subtract(falling.getBoundingBox().getCenter());
        double d = toward.length();
        if (d > 0.001D) {
            double speed = fallingBlockSpeedAt(d);
            falling.getPersistentData().putDouble("blackHoleSpeed", speed);
            falling.getPersistentData().putDouble("blackHoleSpeedDistance", d);
            falling.setDeltaMovement(toward.normalize().scale(speed));
        }
        serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        trackedFallingBlocks.add(falling.getUUID());
    }

    private void pullFallingBlocks(ServerLevel serverLevel) {
        if (trackedFallingBlocks.isEmpty()) {
            return;
        }
        Vec3 center = position();
        double captureRadius = Math.max(0.5D, getBodyRadius());
        Iterator<UUID> iterator = trackedFallingBlocks.iterator();
        while (iterator.hasNext()) {
            Entity entity = serverLevel.getEntity(iterator.next());
            if (!(entity instanceof FallingBlockEntity falling) || falling.isRemoved()) {
                iterator.remove();
                continue;
            }
            Vec3 offset = center.subtract(falling.getBoundingBox().getCenter());
            double distance = offset.length();
            if (distance <= captureRadius) {
                falling.discard();
                iterator.remove();
                continue;
            }
            falling.setNoGravity(true);
            falling.noPhysics = true;
            falling.disableDrop();
            falling.dropItem = false;
            double speed = falling.getPersistentData().getDouble("blackHoleSpeed");
            double lastDistance = falling.getPersistentData().getDouble("blackHoleSpeedDistance");
            if (speed <= 0.0D || lastDistance - distance >= SPEED_RECALC_DISTANCE || distance > lastDistance + 0.01D) {
                speed = fallingBlockSpeedAt(distance);
                falling.getPersistentData().putDouble("blackHoleSpeed", speed);
                falling.getPersistentData().putDouble("blackHoleSpeedDistance", distance);
            }
            falling.setDeltaMovement(offset.normalize().scale(speed));
            falling.hasImpulse = true;
        }
    }

    private void discardTrackedFallingBlocks(ServerLevel serverLevel) {
        if (trackedFallingBlocks.isEmpty()) {
            return;
        }
        for (UUID fallingId : trackedFallingBlocks) {
            Entity entity = serverLevel.getEntity(fallingId);
            if (entity instanceof FallingBlockEntity falling && !falling.isRemoved()) {
                falling.discard();
            }
        }
        trackedFallingBlocks.clear();
    }

    private void freezeTrackedFallingBlocks(ServerLevel serverLevel) {
        for (UUID fallingId : trackedFallingBlocks) {
            Entity entity = serverLevel.getEntity(fallingId);
            if (entity instanceof FallingBlockEntity falling && !falling.isRemoved()) {
                falling.setDeltaMovement(Vec3.ZERO);
                falling.hasImpulse = true;
            }
        }
    }

    private void discardFallingBlocksInBody(ServerLevel serverLevel) {
        float bodyRadius = getBodyRadius();
        if (bodyRadius <= 0.02F) {
            return;
        }
        Vec3 center = position();
        double radiusSq = (double) bodyRadius * bodyRadius;
        AABB area = new AABB(getX() - bodyRadius, getY() - bodyRadius, getZ() - bodyRadius,
                getX() + bodyRadius, getY() + bodyRadius, getZ() + bodyRadius);
        for (FallingBlockEntity falling : serverLevel.getEntitiesOfClass(FallingBlockEntity.class, area)) {
            if (falling.isRemoved()) {
                continue;
            }
            if (falling.getBoundingBox().getCenter().distanceToSqr(center) <= radiusSq) {
                falling.discard();
            }
        }
    }

    private void updateChunkTicket(ServerLevel serverLevel) {
        ChunkPos current = new ChunkPos(blockPosition());
        if (current.equals(this.ticketChunk)) {
            return;
        }
        if (this.ticketChunk != null) {
            serverLevel.getChunkSource().removeRegionTicket(BLACK_HOLE_TICKET, this.ticketChunk, CHUNK_TICKET_RADIUS, this.ticketChunk);
        }
        this.ticketChunk = current;
        serverLevel.getChunkSource().addRegionTicket(BLACK_HOLE_TICKET, current, CHUNK_TICKET_RADIUS, current);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel serverLevel) {
            discardTrackedFallingBlocks(serverLevel);
            if (this.ticketChunk != null) {
                serverLevel.getChunkSource().removeRegionTicket(BLACK_HOLE_TICKET, this.ticketChunk, CHUNK_TICKET_RADIUS, this.ticketChunk);
                this.ticketChunk = null;
            }
        }
        super.remove(reason);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            ownerId = tag.getUUID("Owner");
        }
        giantified = tag.getBoolean("Giantified");
        entityData.set(DATA_GIANTIFIED, giantified);
        age = tag.getInt("Age");
        durationTicks = tag.contains("Duration") ? tag.getInt("Duration") : BalanceConfig.BLACK_HOLE_DURATION_TICKS.get();
        mini = tag.getBoolean("Mini");
        growthTicks = tag.contains("GrowthTicks") ? tag.getInt("GrowthTicks") : growthTicks;
        bodyGrowthTicks = tag.contains("BodyGrowthTicks") ? tag.getInt("BodyGrowthTicks") : bodyGrowthTicks;
        maxRadius = tag.contains("MaxRadius") ? tag.getFloat("MaxRadius") : maxRadius;
        initialRadius = tag.contains("InitialRadius") ? tag.getFloat("InitialRadius") : initialRadius;
        maxBodyRadius = tag.contains("MaxBodyRadius") ? tag.getFloat("MaxBodyRadius") : maxBodyRadius;
        initialBodyRadius = tag.contains("InitialBodyRadius") ? tag.getFloat("InitialBodyRadius") : initialBodyRadius;
        pullRate = tag.contains("PullRate") ? tag.getDouble("PullRate") : pullRate;
        blocksPerTick = tag.contains("BlocksPerTick") ? tag.getInt("BlocksPerTick") : blocksPerTick;
        setRadius(tag.getFloat("Radius"));
        setBodyRadius(tag.getFloat("BodyRadius"));
        diskUnlocked = tag.contains("DiskUnlocked") ? tag.getBoolean("DiskUnlocked") : giantified;
        diskAppearTicks = tag.contains("DiskAppearTicks") ? tag.getInt("DiskAppearTicks")
                : (diskUnlocked ? DISK_APPEAR_TICKS : 0);
        horizonUnlocked = tag.contains("HorizonUnlocked") && tag.getBoolean("HorizonUnlocked");
        horizonAppearTicks = tag.contains("HorizonAppearTicks") ? tag.getInt("HorizonAppearTicks")
                : (horizonUnlocked ? HORIZON_APPEAR_TICKS : 0);
        entityData.set(DATA_DISK_ACTIVE, diskUnlocked);
        entityData.set(DATA_DISK_APPEAR_TICKS, diskAppearTicks);
        entityData.set(DATA_HORIZON_ACTIVE, horizonUnlocked);
        entityData.set(DATA_HORIZON_APPEAR_TICKS, horizonAppearTicks);
        if (tag.contains("DiskPitch") && tag.contains("DiskYaw")) {
            diskPitch = tag.getFloat("DiskPitch");
            diskYaw = tag.getFloat("DiskYaw");
            entityData.set(DATA_DISK_PITCH, diskPitch);
            entityData.set(DATA_DISK_YAW, diskYaw);
        } else {
            entityData.set(DATA_DISK_PITCH, diskPitch);
            entityData.set(DATA_DISK_YAW, diskYaw);
        }
        mergeRole = tag.getInt("MergeRole");
        mergeAnimTicks = tag.getInt("MergeAnimTicks");
        mergeAnimDuration = tag.contains("MergeAnimDuration") ? tag.getInt("MergeAnimDuration") : MERGE_ANIMATION_TICKS;
        mergePartnerId = tag.hasUUID("MergePartner") ? tag.getUUID("MergePartner") : null;
        mergeStartBodyRadius = tag.getFloat("MergeStartBodyRadius");
        mergeStartRadius = tag.getFloat("MergeStartRadius");
        mergeTargetMaxRadius = tag.getFloat("MergeTargetMaxRadius");
        mergeTargetMaxBodyRadius = tag.getFloat("MergeTargetMaxBodyRadius");
        mergeTargetPullRate = tag.getDouble("MergeTargetPullRate");
        mergeTargetBlocksPerTick = tag.getInt("MergeTargetBlocksPerTick");
        mergeTargetDuration = tag.getInt("MergeTargetDuration");
        mergeTargetGiantified = tag.getBoolean("MergeTargetGiantified");
        mergeTargetMini = tag.getBoolean("MergeTargetMini");
        mergeTargetJetLevel = tag.getInt("MergeTargetJetLevel");
        if (mergeTargetJetLevel == 0) {
            mergeTargetJetLevel = getJetLevel();
        }
        mergeOrbitRadius = tag.getDouble("MergeOrbitRadius");
        mergeOrbitAngle = tag.getDouble("MergeOrbitAngle");
        mergeOrbitHeight = tag.getDouble("MergeOrbitHeight");
        entityData.set(DATA_MERGE_STATE, mergeRole);
        entityData.set(DATA_MERGE_TICKS, mergeAnimTicks);
        if (tag.contains("JetLevel")) {
            setJetLevel(tag.getInt("JetLevel"));
        }
        bodyClearQueue.clear();
        queuedBodyShell = 0;
        trackedFallingBlocks.clear();
        ListTag tracked = tag.getList("TrackedFallingBlocks", 10);
        for (int i = 0; i < tracked.size(); i++) {
            CompoundTag entry = tracked.getCompound(i);
            if (entry.hasUUID("Id")) {
                trackedFallingBlocks.add(entry.getUUID("Id"));
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerId != null) {
            tag.putUUID("Owner", ownerId);
        }
        tag.putBoolean("Giantified", giantified);
        tag.putInt("Age", age);
        tag.putInt("Duration", durationTicks);
        tag.putBoolean("Mini", mini);
        tag.putInt("GrowthTicks", growthTicks);
        tag.putInt("BodyGrowthTicks", bodyGrowthTicks);
        tag.putFloat("MaxRadius", maxRadius);
        tag.putFloat("InitialRadius", initialRadius);
        tag.putFloat("MaxBodyRadius", maxBodyRadius);
        tag.putFloat("InitialBodyRadius", initialBodyRadius);
        tag.putDouble("PullRate", pullRate);
        tag.putInt("BlocksPerTick", blocksPerTick);
        tag.putFloat("Radius", getRadius());
        tag.putFloat("BodyRadius", getBodyRadius());
        tag.putBoolean("DiskUnlocked", diskUnlocked);
        tag.putInt("DiskAppearTicks", diskAppearTicks);
        tag.putBoolean("HorizonUnlocked", horizonUnlocked);
        tag.putInt("HorizonAppearTicks", horizonAppearTicks);
        tag.putFloat("DiskPitch", diskPitch);
        tag.putFloat("DiskYaw", diskYaw);
        tag.putInt("JetLevel", getJetLevel());
        tag.putInt("MergeRole", mergeRole);
        tag.putInt("MergeAnimTicks", mergeAnimTicks);
        tag.putInt("MergeAnimDuration", mergeAnimDuration);
        if (mergePartnerId != null) {
            tag.putUUID("MergePartner", mergePartnerId);
        }
        tag.putFloat("MergeStartBodyRadius", mergeStartBodyRadius);
        tag.putFloat("MergeStartRadius", mergeStartRadius);
        tag.putFloat("MergeTargetMaxRadius", mergeTargetMaxRadius);
        tag.putFloat("MergeTargetMaxBodyRadius", mergeTargetMaxBodyRadius);
        tag.putDouble("MergeTargetPullRate", mergeTargetPullRate);
        tag.putInt("MergeTargetBlocksPerTick", mergeTargetBlocksPerTick);
        tag.putInt("MergeTargetDuration", mergeTargetDuration);
        tag.putBoolean("MergeTargetGiantified", mergeTargetGiantified);
        tag.putBoolean("MergeTargetMini", mergeTargetMini);
        tag.putInt("MergeTargetJetLevel", mergeTargetJetLevel);
        tag.putDouble("MergeOrbitRadius", mergeOrbitRadius);
        tag.putDouble("MergeOrbitAngle", mergeOrbitAngle);
        tag.putDouble("MergeOrbitHeight", mergeOrbitHeight);
        ListTag tracked = new ListTag();
        for (UUID fallingId : trackedFallingBlocks) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Id", fallingId);
            tracked.add(entry);
        }
        tag.put("TrackedFallingBlocks", tracked);
    }
}
