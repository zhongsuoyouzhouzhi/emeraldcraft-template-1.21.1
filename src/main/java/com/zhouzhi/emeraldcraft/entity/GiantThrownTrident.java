package com.zhouzhi.emeraldcraft.entity;


import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.init.ModEntities;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.network.GiantTridentShakeMessage;
import com.zhouzhi.emeraldcraft.world.InfernoTerrain;
import com.zhouzhi.emeraldcraft.world.TerrainBatch;
import com.zhouzhi.emeraldcraft.world.DirectionalDestroyQueue;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Comparator;

public class GiantThrownTrident extends ThrownTrident {
    public static final float RENDER_SCALE = 100.0F;
    private static final EntityDataAccessor<Boolean> DATA_STOPPED = SynchedEntityData.defineId(GiantThrownTrident.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_INFERNO = SynchedEntityData.defineId(GiantThrownTrident.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FOIL = SynchedEntityData.defineId(GiantThrownTrident.class, EntityDataSerializers.BOOLEAN);
    private static final int DESTROY_THRESHOLD = 32;
    private static final double TRAVEL_AFTER_THRESHOLD = 256.0D;
    private static final double DEFAULT_FLIGHT_SPEED = 4.0D;
    private static final int MAX_FLIGHT_TICKS = 2400;
    private static final int REPEL_COOLDOWN_TICKS = 20;
    private static final double REPEL_MARGIN = 4.0D;
    private static final float REPEL_DAMAGE = 12.0F;
    private static final int TRAIL_MARGIN = 10;
    private static final int TRAIL_SCAN_CHANCE = 16;
    private static final int TRAIL_CONVERT_BUDGET = 1000;
    private static final double PICKUP_MARGIN = 2.0D;
    private static final int FINAL_CONVERSION_RADIUS = 64;
    private static final double FINAL_DAMAGE_RADIUS = 160.0D;
    private static final float FINAL_DAMAGE = 200.0F;
    private static final float INFERNO_UNTOGGLED_FINAL_DAMAGE = 400.0F;
    private static final int DESTROY_BLOCKS_PER_TICK = 2500;
    private static final int AIRBORNE_AUTO_RETURN_TICKS = 400;
    private static final int INFERNO_WATER_DESTROY_MARGIN = 8;
    private static final int WATER_CONVERSION_MARGIN = 24;
    private static final TicketType<ChunkPos> GIANT_TRIDENT_TICKET = TicketType.create(
            "emeraldcraft_giant_trident", Comparator.comparingLong(ChunkPos::toLong));
    private static final int CHUNK_TICKET_RADIUS = 3;
    private final Set<UUID> hitEntityIds = new HashSet<>();
    private final Map<UUID, Vec3> pinnedOffsets = new LinkedHashMap<>();
    private final Map<UUID, Integer> repelCooldowns = new HashMap<>();
    private final LongArrayFIFOQueue trailQueue = new LongArrayFIFOQueue();
    private final LongOpenHashSet trailOwnedPositions = new LongOpenHashSet();
    private final DirectionalDestroyQueue destroyQueue = new DirectionalDestroyQueue(DirectionalDestroyQueue.AXIS_Z);
    private int destroyedBlocks;
    private boolean travelStarted;
    private double travelDistance;
    private boolean flightInitialized;
    private Vec3 flightDirection = Vec3.ZERO;
    private double flightSpeed = DEFAULT_FLIGHT_SPEED;
    private int flightTicks;
    private boolean giantSpecialSkill;
    private boolean terrainScanInitialized;
    private int scanMinX;
    private int scanMaxX;
    private int scanMinY;
    private int scanMaxY;
    private int scanMinZ;
    private int scanMaxZ;
    private boolean trailScanInitialized;
    private int trailMinX;
    private int trailMaxX;
    private int trailMinY;
    private int trailMaxY;
    private int trailMinZ;
    private int trailMaxZ;
    private long lastRepelScanTick = -1L;
    private boolean finalConversionPending;
    private boolean finalConversionQueued;
    private ChunkPos ticketChunk;
    private boolean creativeThrown;
    private final ScanBounds waterDestroyScan = new ScanBounds();
    private final ScanBounds waterConversionScan = new ScanBounds();

    private static final class ScanBounds {
        private boolean initialized;
        private int minX;
        private int maxX;
        private int minY;
        private int maxY;
        private int minZ;
        private int maxZ;
    }

    @FunctionalInterface
    private interface RegionConsumer {
        void accept(int minX, int maxX, int minY, int maxY, int minZ, int maxZ);
    }

    public GiantThrownTrident(EntityType<? extends GiantThrownTrident> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        setNoPhysics(true);
        this.noCulling = true;
    }

    public GiantThrownTrident(Level level, LivingEntity shooter, ItemStack stack) {
        this(ModEntities.GIANT_TRIDENT.get(), level);
        setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
        setOwner(shooter);
        creativeThrown = shooter instanceof Player player && player.isCreative();
        initializeFromStack(stack);
    }

    public GiantThrownTrident(Level level, double x, double y, double z, ItemStack stack) {
        this(ModEntities.GIANT_TRIDENT.get(), level);
        setPos(x, y, z);
        initializeFromStack(stack);
    }

    private void initializeFromStack(ItemStack stack) {
        ItemStack copy = stack.copyWithCount(1);
        setPickupItemStack(copy);
        pickup = AbstractArrow.Pickup.DISALLOWED;
        setBaseDamage(isInferno(copy) ? 37.5D : 8.0D);
        entityData.set(DATA_INFERNO, isInferno(copy));
        entityData.set(DATA_FOIL, copy.hasFoil());
        giantSpecialSkill = ComponentData.getOrCreateComponent(stack, "Inferno", false);
    }

    private static boolean isInferno(ItemStack stack) {
        return stack.is(ModItems.INFERNO_EMERALD_TRIDENT.get());
    }

    public boolean isInferno() {
        return entityData.get(DATA_INFERNO);
    }

    public boolean hasFoil() {
        return entityData.get(DATA_FOIL);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void setRemainingFireTicks(int ticks) {
        super.setRemainingFireTicks(0);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(256.0D);
    }

    @Override
    public boolean isAlwaysTicking() {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STOPPED, false);
        builder.define(DATA_INFERNO, false);
        builder.define(DATA_FOIL, false);
    }

    public boolean isStopped() {
        return entityData.get(DATA_STOPPED);
    }

    @Override
    public void tick() {
        if (level().isClientSide()) {
            tickClient();
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level();
        xo = getX();
        yo = getY();
        zo = getZ();
        xRotO = getXRot();
        yRotO = getYRot();
        baseTick();
        if (isRemoved()) {
            return;
        }
        updateChunkTicket(serverLevel);
        if (isStopped()) {
            setDeltaMovement(Vec3.ZERO);
            pickup = getOwner() instanceof Player ? AbstractArrow.Pickup.ALLOWED : AbstractArrow.Pickup.DISALLOWED;
            processDestroyQueue(serverLevel);
            if (isInferno() && giantSpecialSkill && destroyQueue.isEmpty()) {
                processTrailQueue(serverLevel);
                if (finalConversionPending && !finalConversionQueued) {
                    InfernoTerrain.queueFullConversion(serverLevel, blockPosition(), FINAL_CONVERSION_RADIUS, trailOwnedPositions);
                    finalConversionPending = false;
                    finalConversionQueued = true;
                }
            }
            positionPinned(serverLevel);
            long now = serverLevel.getGameTime();
            if (this.lastRepelScanTick < 0L) {
                this.lastRepelScanTick = now - 10L;
            }
            long elapsed = now - this.lastRepelScanTick;
            if (elapsed >= 10L) {
                repelNearby(serverLevel, (int) Math.min(20L, elapsed));
                this.lastRepelScanTick = now;
            }
            if (getOwner() instanceof Player owner && owner.level() == serverLevel && !owner.isSpectator()
                    && getBoundingBox().inflate(PICKUP_MARGIN).intersects(owner.getBoundingBox())) {
                tryPickupByOwner(owner);
            }
            return;
        }
        double minBuildY = serverLevel.getMinBuildHeight();
        if (getY() <= minBuildY) {
            setPos(getX(), minBuildY, getZ());
            stopFlight(serverLevel);
            return;
        }
        if (!flightInitialized) {
            Vec3 initial = getDeltaMovement();
            if (initial.lengthSqr() > 1.0E-8D) {
                flightDirection = initial.normalize();
                flightSpeed = Math.max(DEFAULT_FLIGHT_SPEED, initial.length());
            } else {
                flightDirection = Vec3.directionFromRotation(getXRot(), getYRot());
                flightSpeed = DEFAULT_FLIGHT_SPEED;
            }
        flightInitialized = true;
        destroyQueue.setAxisIfEmpty(DirectionalDestroyQueue.axisForDirection(flightDirection));
        }
        Vec3 motion = flightDirection.scale(flightSpeed);
        setDeltaMovement(motion);
        setNoPhysics(true);
        pickup = AbstractArrow.Pickup.DISALLOWED;
        if (getY() + motion.y <= minBuildY) {
            setDeltaMovement(Vec3.ZERO);
            setPos(getX() + motion.x, minBuildY, getZ() + motion.z);
            updateRotationFromMovement(motion);
            stopFlight(serverLevel);
            return;
        }
        setPos(getX() + motion.x, getY() + motion.y, getZ() + motion.z);
        updateRotationFromMovement(motion);
        ensureChunksLoaded(serverLevel);
        destroyTerrain(serverLevel);
        if (isInferno() && giantSpecialSkill) {
            queueTrailTerrain(serverLevel);
            queueWaterTrailTerrain(serverLevel);
            processTrailQueue(serverLevel);
        }
        hitEntities(serverLevel);
        boolean startedNow = false;
        if (destroyedBlocks >= DESTROY_THRESHOLD && !travelStarted) {
            travelStarted = true;
            travelDistance = 0.0D;
            startedNow = true;
        }
        if (travelStarted) {
            travelDistance += motion.length();
        }
        positionPinned(serverLevel);
        if (travelStarted && travelDistance >= TRAVEL_AFTER_THRESHOLD) {
            stopFlight(serverLevel);
            return;
        }
        flightTicks++;
        if (!creativeThrown && destroyedBlocks == 0 && flightTicks >= AIRBORNE_AUTO_RETURN_TICKS
                && getOwner() instanceof ServerPlayer owner) {
            returnToThrower(owner);
            return;
        }
        if (startedNow) {
            broadcastShake(serverLevel, 120, 6.0F);
        } else if (travelStarted && flightTicks % 10 == 0) {
            float progress = (float) Math.min(1.0D, travelDistance / TRAVEL_AFTER_THRESHOLD);
            broadcastShake(serverLevel, 120, 6.0F * (1.0F - 0.9F * progress));
        }
        if (flightTicks > MAX_FLIGHT_TICKS
                || getY() < serverLevel.getMinBuildHeight() - 128.0D
                || getY() > serverLevel.getMaxBuildHeight() + 512.0D) {
            stopFlight(serverLevel);
        }
    }

    private void tickClient() {
        xo = getX();
        yo = getY();
        zo = getZ();
        xRotO = getXRot();
        yRotO = getYRot();
        baseTick();
        if (isRemoved()) {
            return;
        }
        if (isStopped()) {
            setDeltaMovement(Vec3.ZERO);
        }
    }

    private void updateRotationFromMovement(Vec3 motion) {
        double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        setYRot((float) (Mth.atan2(motion.x, motion.z) * 180.0D / Math.PI));
        setXRot((float) (Mth.atan2(motion.y, horizontal) * 180.0D / Math.PI));
    }

    private void ensureChunksLoaded(ServerLevel serverLevel) {
        AABB box = getBoundingBox();
        int minChunkX = Mth.floor(box.minX) >> 4;
        int maxChunkX = Mth.floor(box.maxX) >> 4;
        int minChunkZ = Mth.floor(box.minZ) >> 4;
        int maxChunkZ = Mth.floor(box.maxZ) >> 4;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                serverLevel.getChunk(chunkX, chunkZ);
            }
        }
    }

    private void updateChunkTicket(ServerLevel serverLevel) {
        ChunkPos current = new ChunkPos(blockPosition());
        if (current.equals(this.ticketChunk)) {
            return;
        }
        if (this.ticketChunk != null) {
            serverLevel.getChunkSource().removeRegionTicket(
                    GIANT_TRIDENT_TICKET, this.ticketChunk, CHUNK_TICKET_RADIUS, this.ticketChunk);
        }
        this.ticketChunk = current;
        serverLevel.getChunkSource().addRegionTicket(
                GIANT_TRIDENT_TICKET, current, CHUNK_TICKET_RADIUS, current);
    }

    private void releaseChunkTicket(ServerLevel serverLevel) {
        if (this.ticketChunk != null) {
            serverLevel.getChunkSource().removeRegionTicket(
                    GIANT_TRIDENT_TICKET, this.ticketChunk, CHUNK_TICKET_RADIUS, this.ticketChunk);
            this.ticketChunk = null;
        }
    }

    private void scanExpansion(ServerLevel serverLevel, AABB baseBox, int margin, ScanBounds bounds, RegionConsumer consumer) {
        int minX = Mth.floor(baseBox.minX - margin);
        int maxX = Mth.floor(baseBox.maxX + margin);
        int minZ = Mth.floor(baseBox.minZ - margin);
        int maxZ = Mth.floor(baseBox.maxZ + margin);
        int minY = Math.max(serverLevel.getMinBuildHeight(), Mth.floor(baseBox.minY - margin));
        int maxY = Math.min(serverLevel.getMaxBuildHeight() - 1, Mth.floor(baseBox.maxY + margin));
        if (!bounds.initialized) {
            consumer.accept(minX, maxX, minY, maxY, minZ, maxZ);
            bounds.initialized = true;
        } else {
            if (minX < bounds.minX) {
                consumer.accept(minX, bounds.minX - 1, minY, maxY, minZ, maxZ);
            }
            if (maxX > bounds.maxX) {
                consumer.accept(bounds.maxX + 1, maxX, minY, maxY, minZ, maxZ);
            }
            int commonMinX = Math.max(minX, bounds.minX);
            int commonMaxX = Math.min(maxX, bounds.maxX);
            if (commonMinX <= commonMaxX) {
                if (minY < bounds.minY) {
                    consumer.accept(commonMinX, commonMaxX, minY, bounds.minY - 1, minZ, maxZ);
                }
                if (maxY > bounds.maxY) {
                    consumer.accept(commonMinX, commonMaxX, bounds.maxY + 1, maxY, minZ, maxZ);
                }
                int commonMinY = Math.max(minY, bounds.minY);
                int commonMaxY = Math.min(maxY, bounds.maxY);
                if (commonMinY <= commonMaxY) {
                    if (minZ < bounds.minZ) {
                        consumer.accept(commonMinX, commonMaxX, commonMinY, commonMaxY, minZ, bounds.minZ - 1);
                    }
                    if (maxZ > bounds.maxZ) {
                        consumer.accept(commonMinX, commonMaxX, commonMinY, commonMaxY, bounds.maxZ + 1, maxZ);
                    }
                }
            }
        }
        bounds.minX = minX;
        bounds.maxX = maxX;
        bounds.minY = minY;
        bounds.maxY = maxY;
        bounds.minZ = minZ;
        bounds.maxZ = maxZ;
    }

    private void destroyTerrain(ServerLevel serverLevel) {
        AABB box = getBoundingBox();
        int minX = Mth.floor(box.minX);
        int maxX = Mth.floor(box.maxX);
        int minZ = Mth.floor(box.minZ);
        int maxZ = Mth.floor(box.maxZ);
        int minY = Math.max(serverLevel.getMinBuildHeight(), Mth.floor(box.minY));
        int maxY = Math.min(serverLevel.getMaxBuildHeight() - 1, Mth.floor(box.maxY));
        int before = destroyedBlocks;
        if (!terrainScanInitialized) {
            destroyBox(serverLevel, minX, maxX, minY, maxY, minZ, maxZ);
            terrainScanInitialized = true;
        } else {
            if (minX < scanMinX) {
                destroyBox(serverLevel, minX, scanMinX - 1, minY, maxY, minZ, maxZ);
            }
            if (maxX > scanMaxX) {
                destroyBox(serverLevel, scanMaxX + 1, maxX, minY, maxY, minZ, maxZ);
            }
            int commonMinX = Math.max(minX, scanMinX);
            int commonMaxX = Math.min(maxX, scanMaxX);
            if (commonMinX <= commonMaxX) {
                if (minY < scanMinY) {
                    destroyBox(serverLevel, commonMinX, commonMaxX, minY, scanMinY - 1, minZ, maxZ);
                }
                if (maxY > scanMaxY) {
                    destroyBox(serverLevel, commonMinX, commonMaxX, scanMaxY + 1, maxY, minZ, maxZ);
                }
                int commonMinY = Math.max(minY, scanMinY);
                int commonMaxY = Math.min(maxY, scanMaxY);
                if (commonMinY <= commonMaxY) {
                    if (minZ < scanMinZ) {
                        destroyBox(serverLevel, commonMinX, commonMaxX, commonMinY, commonMaxY, minZ, scanMinZ - 1);
                    }
                    if (maxZ > scanMaxZ) {
                        destroyBox(serverLevel, commonMinX, commonMaxX, commonMinY, commonMaxY, scanMaxZ + 1, maxZ);
                    }
                }
            }
        }
        scanMinX = minX;
        scanMaxX = maxX;
        scanMinY = minY;
        scanMaxY = maxY;
        scanMinZ = minZ;
        scanMaxZ = maxZ;
        if (isInferno()) {
            scanExpansion(serverLevel, box, INFERNO_WATER_DESTROY_MARGIN, waterDestroyScan,
                    (rMinX, rMaxX, rMinY, rMaxY, rMinZ, rMaxZ) ->
                            enqueueWaterDestroyRegion(serverLevel, box, rMinX, rMaxX, rMinY, rMaxY, rMinZ, rMaxZ));
        }
        processDestroyQueue(serverLevel);
        if (before == 0 && destroyedBlocks > 0) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 4, 2.0D, 2.0D, 2.0D, 0.0D);
            serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 3.0F, 0.4F);
        }
    }

    private void destroyBox(ServerLevel serverLevel, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = serverLevel.getBlockState(pos);
                    if (state.isAir()) {
                        continue;
                    }
                    if (!state.getFluidState().isEmpty() && !state.getFluidState().is(FluidTags.WATER)) {
                        continue;
                    }
                    if (state.getDestroySpeed(serverLevel, pos) < 0.0F) {
                        continue;
                    }
                    destroyQueue.enqueue(pos.asLong());
                }
            }
        }
    }

    private void processDestroyQueue(ServerLevel serverLevel) {
        if (destroyQueue.isEmpty()) {
            return;
        }
        TerrainBatch batch = new TerrainBatch(serverLevel);
        destroyedBlocks += destroyQueue.process(serverLevel, DESTROY_BLOCKS_PER_TICK, batch);
        batch.flush();
    }

    private void queueTrailTerrain(ServerLevel serverLevel) {
        AABB box = getBoundingBox();
        int minX = Mth.floor(box.minX - TRAIL_MARGIN);
        int maxX = Mth.floor(box.maxX + TRAIL_MARGIN);
        int minZ = Mth.floor(box.minZ - TRAIL_MARGIN);
        int maxZ = Mth.floor(box.maxZ + TRAIL_MARGIN);
        int minY = Math.max(serverLevel.getMinBuildHeight(), Mth.floor(box.minY - TRAIL_MARGIN));
        int maxY = Math.min(serverLevel.getMaxBuildHeight() - 1, Mth.floor(box.maxY + TRAIL_MARGIN));
        if (!trailScanInitialized) {
            enqueueTrailRegion(serverLevel, box, minX, maxX, minY, maxY, minZ, maxZ);
            trailScanInitialized = true;
        } else {
            if (minX < trailMinX) {
                enqueueTrailRegion(serverLevel, box, minX, trailMinX - 1, minY, maxY, minZ, maxZ);
            }
            if (maxX > trailMaxX) {
                enqueueTrailRegion(serverLevel, box, trailMaxX + 1, maxX, minY, maxY, minZ, maxZ);
            }
            int commonMinX = Math.max(minX, trailMinX);
            int commonMaxX = Math.min(maxX, trailMaxX);
            if (commonMinX <= commonMaxX) {
                if (minY < trailMinY) {
                    enqueueTrailRegion(serverLevel, box, commonMinX, commonMaxX, minY, trailMinY - 1, minZ, maxZ);
                }
                if (maxY > trailMaxY) {
                    enqueueTrailRegion(serverLevel, box, commonMinX, commonMaxX, trailMaxY + 1, maxY, minZ, maxZ);
                }
                int commonMinY = Math.max(minY, trailMinY);
                int commonMaxY = Math.min(maxY, trailMaxY);
                if (commonMinY <= commonMaxY) {
                    if (minZ < trailMinZ) {
                        enqueueTrailRegion(serverLevel, box, commonMinX, commonMaxX, commonMinY, commonMaxY, minZ, trailMinZ - 1);
                    }
                    if (maxZ > trailMaxZ) {
                        enqueueTrailRegion(serverLevel, box, commonMinX, commonMaxX, commonMinY, commonMaxY, trailMaxZ + 1, maxZ);
                    }
                }
            }
        }
        trailMinX = minX;
        trailMaxX = maxX;
        trailMinY = minY;
        trailMaxY = maxY;
        trailMinZ = minZ;
        trailMaxZ = maxZ;
    }

    private void enqueueTrailRegion(ServerLevel serverLevel, AABB currentBox,
                                    int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (currentBox.contains(pos.getCenter())) {
                        continue;
                    }
                    if (serverLevel.random.nextInt(TRAIL_SCAN_CHANCE) != 0) {
                        continue;
                    }
                    BlockState state = serverLevel.getBlockState(pos);
                    if (state.isAir() || isWaterFamily(state) || InfernoTerrain.replacementFor(state) == null) {
                        continue;
                    }
                    long packed = pos.asLong();
                    trailOwnedPositions.add(packed);
                    trailQueue.enqueue(packed);
                }
            }
        }
    }

    private void enqueueWaterDestroyRegion(ServerLevel serverLevel, AABB baseBox,
                                           int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (baseBox.contains(pos.getCenter())) {
                        continue;
                    }
                    if (isWaterFamily(serverLevel.getBlockState(pos))) {
                        destroyQueue.enqueue(pos.asLong());
                    }
                }
            }
        }
    }

    private void queueWaterTrailTerrain(ServerLevel serverLevel) {
        AABB box = getBoundingBox();
        scanExpansion(serverLevel, box, WATER_CONVERSION_MARGIN, waterConversionScan,
                (rMinX, rMaxX, rMinY, rMaxY, rMinZ, rMaxZ) ->
                        enqueueWaterConversionRegion(serverLevel, box, rMinX, rMaxX, rMinY, rMaxY, rMinZ, rMaxZ));
    }

    private void enqueueWaterConversionRegion(ServerLevel serverLevel, AABB baseBox,
                                              int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        AABB waterDestroyBox = baseBox.inflate(INFERNO_WATER_DESTROY_MARGIN);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (waterDestroyBox.contains(pos.getCenter())) {
                        continue;
                    }
                    if (serverLevel.random.nextInt(TRAIL_SCAN_CHANCE) != 0) {
                        continue;
                    }
                    if (isWaterFamily(serverLevel.getBlockState(pos))) {
                        long packed = pos.asLong();
                        trailOwnedPositions.add(packed);
                        trailQueue.enqueue(packed);
                    }
                }
            }
        }
    }

    private void processTrailQueue(ServerLevel serverLevel) {
        if (trailQueue.isEmpty()) {
            return;
        }
        TerrainBatch batch = new TerrainBatch(serverLevel);
        int remaining = TRAIL_CONVERT_BUDGET;
        while (remaining-- > 0 && !trailQueue.isEmpty()) {
            BlockPos pos = BlockPos.of(trailQueue.dequeueLong());
            BlockState state = serverLevel.getBlockState(pos);
            BlockState replacement = InfernoTerrain.replacementFor(state);
            if (replacement != null) {
                batch.set(pos, replacement);
            }
        }
        batch.flush();
    }

    private static boolean isWaterFamily(BlockState state) {
        return state.is(Blocks.WATER) || state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE) || state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK);
    }

    private void hitEntities(ServerLevel serverLevel) {
        List<Entity> entities = serverLevel.getEntities(this, getBoundingBox(), this::isGiantTarget);
        if (entities.isEmpty()) {
            return;
        }
        Entity owner = getOwner();
        DamageSource source = damageSources().trident(this, owner == null ? this : owner);
        float damage = isInferno() ? 37.5F : (float) getBaseDamage();
        for (Entity entity : entities) {
            if (!hitEntityIds.add(entity.getUUID())) {
                continue;
            }
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            living.invulnerableTime = 0;
            if (isInferno()) {
                living.igniteForSeconds(6.0F);
            }
            boolean hurt = living.hurt(source, damage);
            if (hurt && living.isAlive()) {
                living.stopRiding();
                living.setDeltaMovement(Vec3.ZERO);
                pinnedOffsets.put(living.getUUID(), living.position().subtract(position()));
            }
        }
    }

    private boolean isGiantTarget(Entity entity) {
        if (!(entity instanceof LivingEntity) || !entity.isAlive() || entity == getOwner()) {
            return false;
        }
        return !(entity instanceof Player player && player.isSpectator());
    }

    private void positionPinned(ServerLevel serverLevel) {
        Iterator<Map.Entry<UUID, Vec3>> iterator = pinnedOffsets.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Vec3> entry = iterator.next();
            Entity entity = serverLevel.getEntity(entry.getKey());
            if (entity == null) {
                continue;
            }
            if (!(entity instanceof LivingEntity living) || !living.isAlive() || living.isRemoved()) {
                iterator.remove();
                continue;
            }
            Vec3 target = position().add(entry.getValue());
            living.setPos(target.x, target.y, target.z);
            living.setDeltaMovement(Vec3.ZERO);
            living.fallDistance = 0.0F;
            living.hurtMarked = true;
            if (living instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.teleport(target.x, target.y, target.z, serverPlayer.getYRot(), serverPlayer.getXRot());
            }
        }
    }

    private void repelNearby(ServerLevel serverLevel, int elapsedTicks) {
        Iterator<Map.Entry<UUID, Integer>> cooldownIterator = repelCooldowns.entrySet().iterator();
        while (cooldownIterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = cooldownIterator.next();
            if (entry.getValue() <= elapsedTicks) {
                cooldownIterator.remove();
            } else {
                entry.setValue(entry.getValue() - elapsedTicks);
            }
        }
        List<Entity> nearby = serverLevel.getEntities(this, getBoundingBox().inflate(REPEL_MARGIN),
                entity -> isGiantTarget(entity) && !hitEntityIds.contains(entity.getUUID()));
        if (nearby.isEmpty()) {
            return;
        }
        Entity owner = getOwner();
        DamageSource source = damageSources().trident(this, owner == null ? this : owner);
        for (Entity entity : nearby) {
            UUID uuid = entity.getUUID();
            if (repelCooldowns.containsKey(uuid)) {
                continue;
            }
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            living.invulnerableTime = 0;
            living.hurt(source, REPEL_DAMAGE);
            Vec3 away = living.position().subtract(position());
            Vec3 horizontal = new Vec3(away.x, 0.0D, away.z);
            if (horizontal.lengthSqr() < 1.0E-4D) {
                horizontal = new Vec3(random.nextDouble() - 0.5D, 0.0D, random.nextDouble() - 0.5D);
            }
            horizontal = horizontal.normalize().scale(1.8D);
            living.push(horizontal.x, 0.8D, horizontal.z);
            living.hurtMarked = true;
            repelCooldowns.put(uuid, REPEL_COOLDOWN_TICKS);
        }
    }

    private void stopFlight(ServerLevel serverLevel) {
        if (isStopped()) {
            return;
        }
        setDeltaMovement(Vec3.ZERO);
        entityData.set(DATA_STOPPED, true);
        setNoPhysics(true);
        pickup = getOwner() instanceof Player ? AbstractArrow.Pickup.ALLOWED : AbstractArrow.Pickup.DISALLOWED;
        strikeFinalArea(serverLevel);
        if (isInferno() && giantSpecialSkill) {
            if (destroyQueue.isEmpty()) {
                InfernoTerrain.queueFullConversion(serverLevel, blockPosition(), FINAL_CONVERSION_RADIUS, trailOwnedPositions);
                finalConversionQueued = true;
            } else {
                finalConversionPending = true;
            }
        }
        broadcastShake(serverLevel, 12, 14.0F);
        playStopSound(serverLevel);
    }

    private void playStopSound(ServerLevel serverLevel) {
        float volume = 4.0F;
        float pitch = 0.6F;
        Entity owner = getOwner();
        if (owner instanceof ServerPlayer ownerPlayer) {
            ownerPlayer.playNotifySound(SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, volume, pitch);
        }
        double range = 256.0D;
        double rangeSq = range * range;
        for (ServerPlayer player : serverLevel.players()) {
            if (player == owner) {
                continue;
            }
            if (player.distanceToSqr(getX(), getY(), getZ()) <= rangeSq) {
                player.playNotifySound(SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, volume, pitch);
            }
        }
    }

    private void returnToThrower(ServerPlayer owner) {
        ItemStack stack = getPickupItem();
        if (!stack.isEmpty() && !owner.getInventory().add(stack)) {
            owner.drop(stack, false);
        }
        owner.playNotifySound(SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1.0F, 1.0F);
        pinnedOffsets.clear();
        repelCooldowns.clear();
        trailQueue.clear();
        trailOwnedPositions.clear();
        destroyQueue.clear();
        discard();
    }

    private void strikeFinalArea(ServerLevel serverLevel) {
        Vec3 center = new Vec3(getX(), getY() + getBbHeight() * 0.5D, getZ());
        double radiusSq = FINAL_DAMAGE_RADIUS * FINAL_DAMAGE_RADIUS;
        AABB area = new AABB(
                center.x - FINAL_DAMAGE_RADIUS, center.y - FINAL_DAMAGE_RADIUS, center.z - FINAL_DAMAGE_RADIUS,
                center.x + FINAL_DAMAGE_RADIUS, center.y + FINAL_DAMAGE_RADIUS, center.z + FINAL_DAMAGE_RADIUS);
        Entity owner = getOwner();
        DamageSource source = damageSources().trident(this, owner == null ? this : owner);
        float damage = isInferno() && !giantSpecialSkill ? INFERNO_UNTOGGLED_FINAL_DAMAGE : FINAL_DAMAGE;
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != owner && entity.isAlive() && !(entity instanceof Player player && (player.isCreative() || player.isSpectator()))
                        && entity.distanceToSqr(center) <= radiusSq);
        for (LivingEntity living : targets) {
            living.invulnerableTime = 0;
            living.hurt(source, damage);
        }
    }

    private void broadcastShake(ServerLevel serverLevel, int durationTicks, float amplitude) {
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(this) <= 512.0D * 512.0D) {
                PacketDistributor.sendToPlayer(player, new GiantTridentShakeMessage(durationTicks, amplitude));
            }
        }
    }

    @Override
    public void playerTouch(Player player) {
        tryPickupByOwner(player);
    }

    private void tryPickupByOwner(Player player) {
        if (level().isClientSide() || !isStopped() || player != getOwner() || player.isSpectator()) {
            return;
        }
        ItemStack stack = getPickupItem();
        if (stack.isEmpty()) {
            pinnedOffsets.clear();
            discard();
            return;
        }
        if (player.isCreative()) {
            pinnedOffsets.clear();
            repelCooldowns.clear();
            player.take(this, 1);
            playSound(SoundEvents.TRIDENT_RETURN, 1.0F, 1.0F);
            discard();
            return;
        }
        if (player.getInventory().add(stack)) {
            player.take(this, 1);
            pinnedOffsets.clear();
            repelCooldowns.clear();
            playSound(SoundEvents.TRIDENT_RETURN, 1.0F, 1.0F);
            discard();
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.TRIDENT);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 1024.0D * 1024.0D;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel serverLevel) {
            releaseChunkTicket(serverLevel);
        }
        if (isStopped() && isInferno() && giantSpecialSkill && !finalConversionQueued
                && level() instanceof ServerLevel serverLevel) {
            InfernoTerrain.queueFullConversion(serverLevel, blockPosition(), FINAL_CONVERSION_RADIUS, trailOwnedPositions);
            finalConversionQueued = true;
        }
        pinnedOffsets.clear();
        repelCooldowns.clear();
        trailQueue.clear();
        trailOwnedPositions.clear();
        destroyQueue.clear();
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GiantDestroyed", destroyedBlocks);
        tag.putBoolean("GiantTravelStarted", travelStarted);
        tag.putDouble("GiantTravelDistance", travelDistance);
        tag.putBoolean("GiantStopped", isStopped());
        tag.putBoolean("GiantFlightInitialized", flightInitialized);
        tag.putDouble("GiantDirX", flightDirection.x);
        tag.putDouble("GiantDirY", flightDirection.y);
        tag.putDouble("GiantDirZ", flightDirection.z);
        tag.putDouble("GiantSpeed", flightSpeed);
        tag.putInt("GiantFlightTicks", flightTicks);
        tag.putBoolean("GiantSpecialSkill", giantSpecialSkill);
        tag.putBoolean("GiantCreativeThrown", creativeThrown);
        ListTag hits = new ListTag();
        for (UUID uuid : hitEntityIds) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Id", uuid);
            hits.add(entry);
        }
        tag.put("GiantHitIds", hits);
        ListTag pins = new ListTag();
        for (Map.Entry<UUID, Vec3> entry : pinnedOffsets.entrySet()) {
            CompoundTag pin = new CompoundTag();
            pin.putUUID("Id", entry.getKey());
            pin.putDouble("X", entry.getValue().x);
            pin.putDouble("Y", entry.getValue().y);
            pin.putDouble("Z", entry.getValue().z);
            pins.add(pin);
        }
        tag.put("GiantPinned", pins);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ItemStack stack = getPickupItemStackOrigin();
        entityData.set(DATA_INFERNO, isInferno(stack));
        entityData.set(DATA_FOIL, stack.hasFoil());
        destroyedBlocks = tag.getInt("GiantDestroyed");
        travelStarted = tag.getBoolean("GiantTravelStarted");
        travelDistance = tag.getDouble("GiantTravelDistance");
        entityData.set(DATA_STOPPED, tag.getBoolean("GiantStopped"));
        flightInitialized = tag.getBoolean("GiantFlightInitialized");
        flightDirection = new Vec3(tag.getDouble("GiantDirX"), tag.getDouble("GiantDirY"), tag.getDouble("GiantDirZ"));
        flightSpeed = tag.contains("GiantSpeed") ? tag.getDouble("GiantSpeed") : DEFAULT_FLIGHT_SPEED;
        flightTicks = tag.getInt("GiantFlightTicks");
        giantSpecialSkill = tag.getBoolean("GiantSpecialSkill");
        creativeThrown = tag.getBoolean("GiantCreativeThrown");
        terrainScanInitialized = false;
        trailScanInitialized = false;
        waterDestroyScan.initialized = false;
        waterConversionScan.initialized = false;
        trailQueue.clear();
        trailOwnedPositions.clear();
        terrainScanInitialized = false;
        destroyQueue.clear();
        hitEntityIds.clear();
        ListTag hits = tag.getList("GiantHitIds", 10);
        for (int i = 0; i < hits.size(); i++) {
            CompoundTag entry = hits.getCompound(i);
            if (entry.contains("Id")) {
                hitEntityIds.add(entry.getUUID("Id"));
            }
        }
        pinnedOffsets.clear();
        ListTag pins = tag.getList("GiantPinned", 10);
        for (int i = 0; i < pins.size(); i++) {
            CompoundTag pin = pins.getCompound(i);
            if (pin.contains("Id")) {
                pinnedOffsets.put(pin.getUUID("Id"), new Vec3(pin.getDouble("X"), pin.getDouble("Y"), pin.getDouble("Z")));
            }
        }
    }
}
