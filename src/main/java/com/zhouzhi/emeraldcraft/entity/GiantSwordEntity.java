package com.zhouzhi.emeraldcraft.entity;

import com.zhouzhi.emeraldcraft.feature.combat.EmeraldSwordCombat;
import com.zhouzhi.emeraldcraft.init.ModEntities;
import com.zhouzhi.emeraldcraft.item.inferno_emerald.InfernoEmeraldSwordItem;
import com.zhouzhi.emeraldcraft.world.InfernoTerrain;
import com.zhouzhi.emeraldcraft.world.TerrainBatch;
import com.zhouzhi.emeraldcraft.world.DirectionalDestroyQueue;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

public class GiantSwordEntity extends Entity {
    public static final float GIANT_SCALE = 24.0F;
    public static final int PHASE_GROW = 0;
    public static final int PHASE_HOVER = 1;
    public static final int PHASE_SLOW = 2;
    public static final int PHASE_RAISE = 3;
    public static final int PHASE_THRUST = 4;
    public static final int PHASE_PLANTED = 5;
    private static final double SWORD_TIP_LOCAL = Math.sqrt(0.5D);
    private static final int GROW_TICKS = 20;
    private static final int HOVER_TICKS = 60;
    private static final int SLOW_TICKS = 30;
    private static final int RAISE_TICKS = 10;
    private static final double THRUST_SPEED = 4.0D;
    private static final double TRAVEL_AFTER_THRESHOLD = 256.0D;
    private static final int DESTROY_THRESHOLD = 32;
    private static final int DESTROY_BLOCKS_PER_TICK = 2500;
    private static final int INFERNO_WATER_DESTROY_MARGIN = 8;
    private static final int FINAL_CONVERSION_RADIUS = 64;
    private static final double FINAL_DAMAGE_RADIUS = 160.0D;
    private static final int MAX_THRUST_TICKS = 2400;
    private static final int CHUNK_TICKET_RADIUS = 3;
    private static final TicketType<ChunkPos> GIANT_SWORD_TICKET = TicketType.create(
            "emeraldcraft_giant_sword", Comparator.comparingLong(ChunkPos::toLong));
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(GiantSwordEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_SCALE = SynchedEntityData.defineId(GiantSwordEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SPIN = SynchedEntityData.defineId(GiantSwordEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(GiantSwordEntity.class, EntityDataSerializers.ITEM_STACK);
    private final DirectionalDestroyQueue destroyQueue = new DirectionalDestroyQueue(DirectionalDestroyQueue.AXIS_Y);
    private final ScanBounds waterDestroyScan = new ScanBounds();
    private UUID ownerId;
    private UUID targetId;
    private ItemStack swordStack = ItemStack.EMPTY;
    private double hoverX;
    private double hoverY;
    private double hoverZ;
    private double tipY;
    private double groundY;
    private float spinAngle;
    private float spinSpeed;
    private int phaseAge;
    private int age;
    private float damage;
    private int pickupCheckCooldown;
    private int destroyedBlocks;
    private boolean travelStarted;
    private double travelDistance;
    private int thrustTicks;
    private boolean finalConversionPending;
    private boolean finalConversionQueued;
    private ChunkPos ticketChunk;
    private boolean terrainScanInitialized;
    private int scanMinX;
    private int scanMaxX;
    private int scanMinY;
    private int scanMaxY;
    private int scanMinZ;
    private int scanMaxZ;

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

    public GiantSwordEntity(EntityType<? extends GiantSwordEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public GiantSwordEntity(ServerLevel level, UUID ownerId, UUID targetId, ItemStack sword, Vec3 targetPos,
                            double groundY, float damage) {
        this(ModEntities.GIANT_SWORD.get(), level);
        this.ownerId = ownerId;
        this.targetId = targetId;
        this.swordStack = sword.copy();
        setSwordStack(sword.copy());
        this.hoverX = targetPos.x;
        this.hoverZ = targetPos.z;
        this.groundY = groundY;
        this.hoverY = Math.max(targetPos.y + 12.0D, groundY + SWORD_TIP_LOCAL * GIANT_SCALE + 8.0D);
        this.tipY = this.hoverY - SWORD_TIP_LOCAL * GIANT_SCALE;
        this.damage = damage;
        this.spinAngle = level.random.nextFloat() * 360.0F;
        this.spinSpeed = 10.0F;
        setPos(hoverX, tipY + SWORD_TIP_LOCAL, hoverZ);
        xo = getX();
        yo = getY();
        zo = getZ();
        setPhase(PHASE_GROW);
        setRenderScale(1.0F);
        setSpinAngle(spinAngle);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_PHASE, PHASE_GROW);
        builder.define(DATA_SCALE, 1.0F);
        builder.define(DATA_SPIN, 0.0F);
        builder.define(DATA_ITEM, ItemStack.EMPTY);
    }

    public ItemStack getSwordStack() {
        ItemStack synced = entityData.get(DATA_ITEM);
        return synced.isEmpty() ? swordStack : synced;
    }

    public void setSwordStack(ItemStack stack) {
        swordStack = stack.copy();
        entityData.set(DATA_ITEM, stack.copy());
    }

    public int getPhase() {
        return entityData.get(DATA_PHASE);
    }

    private void setPhase(int phase) {
        entityData.set(DATA_PHASE, phase);
    }

    public float getRenderScale() {
        return entityData.get(DATA_SCALE);
    }

    private void setRenderScale(float scale) {
        entityData.set(DATA_SCALE, scale);
    }

    public float getSpinAngle() {
        return entityData.get(DATA_SPIN);
    }

    private void setSpinAngle(float angle) {
        entityData.set(DATA_SPIN, angle);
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
        xo = getX();
        yo = getY();
        zo = getZ();
        xRotO = getXRot();
        yRotO = getYRot();
        baseTick();
        if (level().isClientSide() || isRemoved() || !(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        updateChunkTicket(serverLevel);
        int phase = getPhase();
        if (phase == PHASE_PLANTED) {
            processDestroyQueue(serverLevel);
            if (destroyQueue.isEmpty() && finalConversionPending && !finalConversionQueued) {
                infernoConvertAtRest(serverLevel);
            }
            if (--pickupCheckCooldown <= 0) {
                pickupCheckCooldown = 4;
                checkPickup(serverLevel);
            }
            return;
        }
        age++;
        phaseAge++;
        switch (phase) {
            case PHASE_GROW -> tickGrow();
            case PHASE_HOVER -> tickHover();
            case PHASE_SLOW -> tickSlow();
            case PHASE_RAISE -> tickRaise();
            case PHASE_THRUST -> tickThrust(serverLevel);
            default -> {
            }
        }
    }

    private void tickGrow() {
        float t = Math.min(1.0F, phaseAge / (float) GROW_TICKS);
        float eased = 1.0F - (1.0F - t) * (1.0F - t);
        float scale = 1.0F + (GIANT_SCALE - 1.0F) * eased;
        setRenderScale(scale);
        spinSpeed = 10.0F + 10.0F * t;
        spinAngle += spinSpeed;
        setSpinAngle(spinAngle);
        setPos(hoverX, tipY + SWORD_TIP_LOCAL * scale, hoverZ);
        if (phaseAge >= GROW_TICKS) {
            setRenderScale(GIANT_SCALE);
            setPos(hoverX, hoverY, hoverZ);
            enterPhase(PHASE_HOVER);
        }
    }

    private void tickHover() {
        setRenderScale(GIANT_SCALE);
        spinSpeed = 22.0F;
        spinAngle += spinSpeed;
        setSpinAngle(spinAngle);
        setPos(hoverX, hoverY + Math.sin(age * 0.14D) * 0.8D, hoverZ);
        if (phaseAge >= HOVER_TICKS) {
            enterPhase(PHASE_SLOW);
        }
    }

    private void tickSlow() {
        float t = Math.min(1.0F, phaseAge / (float) SLOW_TICKS);
        spinSpeed = 22.0F * (1.0F - t);
        spinAngle += spinSpeed;
        setSpinAngle(spinAngle);
        setRenderScale(GIANT_SCALE);
        setPos(hoverX, hoverY, hoverZ);
        if (phaseAge >= SLOW_TICKS) {
            enterPhase(PHASE_RAISE);
        }
    }

    private void tickRaise() {
        float t = Math.min(1.0F, phaseAge / (float) RAISE_TICKS);
        setPos(hoverX, hoverY + 6.0D * t, hoverZ);
        setRenderScale(GIANT_SCALE);
        if (phaseAge >= RAISE_TICKS) {
            enterPhase(PHASE_THRUST);
        }
    }

    private void tickThrust(ServerLevel serverLevel) {
        thrustTicks++;
        double nextY = getY() - THRUST_SPEED;
        double minCenterY = serverLevel.getMinBuildHeight() + SWORD_TIP_LOCAL * GIANT_SCALE;
        if (nextY <= minCenterY) {
            nextY = minCenterY;
        }
        setPos(hoverX, nextY, hoverZ);
        destroyTerrain(serverLevel);
        if (destroyedBlocks >= DESTROY_THRESHOLD) {
            travelStarted = true;
        }
        if (travelStarted) {
            travelDistance += THRUST_SPEED;
        }
        boolean reachedMin = nextY <= minCenterY;
        boolean reachedTravel = travelStarted && travelDistance >= TRAVEL_AFTER_THRESHOLD;
        if (reachedMin || reachedTravel || thrustTicks >= MAX_THRUST_TICKS) {
            finishPlunge(serverLevel);
        }
    }

    private void finishPlunge(ServerLevel serverLevel) {
        setDeltaMovement(Vec3.ZERO);
        enterPhase(PHASE_PLANTED);
        strikeFinalArea(serverLevel);
        if (swordStack.getItem() instanceof InfernoEmeraldSwordItem) {
            finalConversionPending = true;
            if (destroyQueue.isEmpty()) {
                infernoConvertAtRest(serverLevel);
            }
        }
        Player owner = ownerId == null ? null : serverLevel.getPlayerByUUID(ownerId);
        serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 3, 2.0D, 2.0D, 2.0D, 0.0D);
        serverLevel.sendParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 96, 4.0D, 4.0D, 4.0D, 0.5D);
        if (owner instanceof ServerPlayer ownerPlayer) {
            ownerPlayer.playNotifySound(SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 4.0F, 0.6F);
        }
        for (ServerPlayer player : serverLevel.players()) {
            if (player == owner || player.distanceToSqr(getX(), getY(), getZ()) > 256.0D * 256.0D) {
                continue;
            }
            player.playNotifySound(SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 4.0F, 0.6F);
        }
    }

    private void infernoConvertAtRest(ServerLevel serverLevel) {
        InfernoTerrain.queueFullConversion(serverLevel, blockPosition(), FINAL_CONVERSION_RADIUS);
        finalConversionPending = false;
        finalConversionQueued = true;
    }

    private void strikeFinalArea(ServerLevel serverLevel) {
        Player owner = ownerId == null ? null : serverLevel.getPlayerByUUID(ownerId);
        DamageSource source = owner != null ? serverLevel.damageSources().playerAttack(owner) : serverLevel.damageSources().generic();
        AABB area = new AABB(getX() - FINAL_DAMAGE_RADIUS, getY() - FINAL_DAMAGE_RADIUS, getZ() - FINAL_DAMAGE_RADIUS,
                getX() + FINAL_DAMAGE_RADIUS, getY() + FINAL_DAMAGE_RADIUS, getZ() + FINAL_DAMAGE_RADIUS);
        for (LivingEntity living : serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != owner && entity.isAlive() && !entity.isSpectator()
                        && !(entity instanceof Player player && (player.isCreative() || player.isSpectator())))) {
            EmeraldSwordCombat.hit(serverLevel, living, owner, swordStack, damage, position(), new Vec3(0.0D, -1.0D, 0.0D), false);
        }
    }

    private void updateChunkTicket(ServerLevel serverLevel) {
        ChunkPos current = new ChunkPos(blockPosition());
        if (current.equals(this.ticketChunk)) {
            return;
        }
        if (this.ticketChunk != null) {
            serverLevel.getChunkSource().removeRegionTicket(
                    GIANT_SWORD_TICKET, this.ticketChunk, CHUNK_TICKET_RADIUS, this.ticketChunk);
        }
        this.ticketChunk = current;
        serverLevel.getChunkSource().addRegionTicket(
                GIANT_SWORD_TICKET, current, CHUNK_TICKET_RADIUS, current);
    }

    private void releaseChunkTicket(ServerLevel serverLevel) {
        if (this.ticketChunk != null) {
            serverLevel.getChunkSource().removeRegionTicket(
                    GIANT_SWORD_TICKET, this.ticketChunk, CHUNK_TICKET_RADIUS, this.ticketChunk);
            this.ticketChunk = null;
        }
    }

    private void destroyTerrain(ServerLevel serverLevel) {
        AABB box = new AABB(getX() - 25.0D, getY() - 25.0D, getZ() - 25.0D,
                getX() + 25.0D, getY() + 25.0D, getZ() + 25.0D);
        int minX = (int) Math.floor(box.minX);
        int maxX = (int) Math.floor(box.maxX);
        int minZ = (int) Math.floor(box.minZ);
        int maxZ = (int) Math.floor(box.maxZ);
        int minY = Math.max(serverLevel.getMinBuildHeight(), (int) Math.floor(box.minY));
        int maxY = Math.min(serverLevel.getMaxBuildHeight() - 1, (int) Math.floor(box.maxY));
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
        if (swordStack.getItem() instanceof InfernoEmeraldSwordItem) {
            scanExpansion(serverLevel, box, INFERNO_WATER_DESTROY_MARGIN, waterDestroyScan,
                    (rMinX, rMaxX, rMinY, rMaxY, rMinZ, rMaxZ) ->
                            enqueueWaterDestroyRegion(serverLevel, box, rMinX, rMaxX, rMinY, rMaxY, rMinZ, rMaxZ));
        }
        processDestroyQueue(serverLevel);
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

    private void scanExpansion(ServerLevel serverLevel, AABB baseBox, int margin, ScanBounds bounds, RegionConsumer consumer) {
        int minX = (int) Math.floor(baseBox.minX - margin);
        int maxX = (int) Math.floor(baseBox.maxX + margin);
        int minZ = (int) Math.floor(baseBox.minZ - margin);
        int maxZ = (int) Math.floor(baseBox.maxZ + margin);
        int minY = Math.max(serverLevel.getMinBuildHeight(), (int) Math.floor(baseBox.minY - margin));
        int maxY = Math.min(serverLevel.getMaxBuildHeight() - 1, (int) Math.floor(baseBox.maxY + margin));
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

    private static boolean isWaterFamily(BlockState state) {
        return state.is(Blocks.WATER) || state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE) || state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK);
    }

    private void checkPickup(ServerLevel serverLevel) {
        for (ServerPlayer player : serverLevel.players()) {
            if (player.isSpectator()) {
                continue;
            }
            if (!player.isCreative() && (ownerId == null || !ownerId.equals(player.getUUID()))) {
                continue;
            }
            if (getBoundingBox().inflate(3.0D).intersects(player.getBoundingBox())) {
                player.playNotifySound(SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
                discard();
                return;
            }
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level().isClientSide() || player.isSpectator() || getPhase() != PHASE_PLANTED) {
            return InteractionResult.PASS;
        }
        if (player.isCreative() || (ownerId != null && ownerId.equals(player.getUUID()))) {
            player.playNotifySound(SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            discard();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel serverLevel) {
            releaseChunkTicket(serverLevel);
        }
        destroyQueue.clear();
        super.remove(reason);
    }

    private void enterPhase(int phase) {
        setPhase(phase);
        phaseAge = 0;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            ownerId = tag.getUUID("Owner");
        }
        if (tag.hasUUID("Target")) {
            targetId = tag.getUUID("Target");
        }
        if (tag.contains("Item")) {
            Optional<ItemStack> parsed = ItemStack.parse(level().registryAccess(), tag.getCompound("Item"));
            parsed.ifPresent(this::setSwordStack);
        }
        hoverX = tag.getDouble("HoverX");
        hoverY = tag.getDouble("HoverY");
        hoverZ = tag.getDouble("HoverZ");
        tipY = tag.getDouble("TipY");
        groundY = tag.getDouble("GroundY");
        damage = tag.getFloat("Damage");
        spinAngle = tag.getFloat("SpinAngle");
        spinSpeed = tag.getFloat("SpinSpeed");
        phaseAge = tag.getInt("PhaseAge");
        age = tag.getInt("Age");
        destroyedBlocks = tag.getInt("DestroyedBlocks");
        travelStarted = tag.getBoolean("TravelStarted");
        travelDistance = tag.getDouble("TravelDistance");
        thrustTicks = tag.getInt("ThrustTicks");
        finalConversionPending = tag.getBoolean("FinalConversionPending");
        finalConversionQueued = tag.getBoolean("FinalConversionQueued");
        terrainScanInitialized = false;
        waterDestroyScan.initialized = false;
        destroyQueue.clear();
        setPhase(tag.getInt("Phase"));
        setRenderScale(tag.getFloat("RenderScale"));
        setSpinAngle(spinAngle);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerId != null) {
            tag.putUUID("Owner", ownerId);
        }
        if (targetId != null) {
            tag.putUUID("Target", targetId);
        }
        tag.put("Item", getSwordStack().save(level().registryAccess()));
        tag.putDouble("HoverX", hoverX);
        tag.putDouble("HoverY", hoverY);
        tag.putDouble("HoverZ", hoverZ);
        tag.putDouble("TipY", tipY);
        tag.putDouble("GroundY", groundY);
        tag.putFloat("Damage", damage);
        tag.putFloat("SpinAngle", spinAngle);
        tag.putFloat("SpinSpeed", spinSpeed);
        tag.putInt("PhaseAge", phaseAge);
        tag.putInt("Age", age);
        tag.putInt("DestroyedBlocks", destroyedBlocks);
        tag.putBoolean("TravelStarted", travelStarted);
        tag.putDouble("TravelDistance", travelDistance);
        tag.putInt("ThrustTicks", thrustTicks);
        tag.putBoolean("FinalConversionPending", finalConversionPending);
        tag.putBoolean("FinalConversionQueued", finalConversionQueued);
        tag.putInt("Phase", getPhase());
        tag.putFloat("RenderScale", getRenderScale());
    }
}
