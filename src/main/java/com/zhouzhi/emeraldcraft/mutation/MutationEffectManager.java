package com.zhouzhi.emeraldcraft.mutation;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID)
public final class MutationEffectManager {
    private static final int STORM_DURATION = 200;
    private static final int AVALANCHE_DURATION = 280;
    private static final int MELTDOWN_DURATION = 340;
    private static final int BURIAL_DURATION = 400;
    private static final int INUNDATE_DURATION = 480;
    private static final List<ActiveEffect> ACTIVE = new ArrayList<>();
    private static final Map<ServerLevel, Map<BlockPos, TrackedBlock>> TRACKED = new HashMap<>();

    private MutationEffectManager() {
    }

    private static final class TrackedBlock {
        final BlockState original;
        long finalRestoreTime;

        TrackedBlock(BlockState original, long finalRestoreTime) {
            this.original = original;
            this.finalRestoreTime = finalRestoreTime;
        }
    }

    private static final class BlockAction {
        final BlockPos pos;
        final TrackedBlock tracked;
        final BlockState replacement;
        final int applyTick;
        final int restoreTick;

        BlockAction(BlockPos pos, TrackedBlock tracked, BlockState replacement, int applyTick, int restoreTick) {
            this.pos = pos;
            this.tracked = tracked;
            this.replacement = replacement;
            this.applyTick = applyTick;
            this.restoreTick = restoreTick;
        }
    }

    private static final class ActiveEffect {
        final ServerLevel level;
        final ParticleOptions particle;
        final int totalLife;
        final long startTime;
        final List<BlockAction> actions = new ArrayList<>();
        final Map<BlockPos, BlockState> originals = new HashMap<>();
        int age;
        boolean cleanupWater;
        boolean cleaned;
        BlockPos cleanupCenter;
        boolean sinkEntities;
        BlockPos sinkCenter;
        int sinkUntilAge;
        Vec3 stormCenter;
        LivingEntity pullTarget;
        Vec3 pullFrom;
        Vec3 pullTo;
        int pullStartAge;
        int pullEndAge;
        int pullHoldUntilAge = -1;

        ActiveEffect(ServerLevel level, ParticleOptions particle, int totalLife) {
            this.level = level;
            this.particle = particle;
            this.totalLife = totalLife;
            this.startTime = level.getGameTime();
        }

        void add(BlockPos pos, BlockState replacement, int applyTick, int restoreTick) {
            BlockPos immutable = pos.immutable();
            Map<BlockPos, TrackedBlock> trackedMap = TRACKED.computeIfAbsent(this.level, key -> new HashMap<>());
            long absoluteRestore = this.startTime + restoreTick;
            TrackedBlock tracked = trackedMap.get(immutable);
            if (tracked == null) {
                tracked = new TrackedBlock(this.level.getBlockState(immutable), absoluteRestore);
                trackedMap.put(immutable, tracked);
            } else if (absoluteRestore > tracked.finalRestoreTime) {
                tracked.finalRestoreTime = absoluteRestore;
            }
            this.originals.putIfAbsent(immutable, tracked.original);
            this.actions.add(new BlockAction(immutable, tracked, replacement, Math.max(1, applyTick), restoreTick));
        }

        void tick() {
            this.age++;
            if (this.stormCenter != null && this.age <= this.totalLife) {
                if (this.age % 4 == 0) {
                    applyStormWind(this.level, this.stormCenter, this.age / 4);
                }
                if (this.age % 10 == 0) {
                    this.level.sendParticles(ParticleTypes.CLOUD, this.stormCenter.x, this.stormCenter.y + 1.0D,
                            this.stormCenter.z, 16, 2.6D, 1.0D, 2.6D, 0.06D);
                }
            }
            if (this.pullTarget != null && this.pullHoldUntilAge >= 0
                    && this.age >= this.pullStartAge && this.age <= this.pullHoldUntilAge
                    && this.pullTarget.isAlive()) {
                double progress = (double) (this.age - this.pullStartAge) / (double) (this.pullEndAge - this.pullStartAge);
                progress = Mth.clamp(progress, 0.0D, 1.0D);
                double y = Mth.lerp(progress, this.pullFrom.y, this.pullTo.y);
                moveEntity(this.pullTarget, this.pullFrom.x, y, this.pullFrom.z);
                this.pullTarget.setDeltaMovement(Vec3.ZERO);
                this.pullTarget.resetFallDistance();
            }
            if (this.sinkEntities && this.sinkCenter != null && this.age <= this.sinkUntilAge) {
                sinkEntities(this.level, this.sinkCenter);
            }
            for (BlockAction action : this.actions) {
                if (this.age == action.applyTick) {
                    this.level.setBlock(action.pos, action.replacement, flagFor(action.replacement));
                    if (this.particle != null) {
                        this.level.sendParticles(this.particle, action.pos.getX() + 0.5D, action.pos.getY() + 0.9D,
                                action.pos.getZ() + 0.5D, 4, 0.25D, 0.25D, 0.25D, 0.02D);
                    }
                }
                if (this.age == action.restoreTick) {
                    long now = this.startTime + action.restoreTick;
                    if (now >= action.tracked.finalRestoreTime) {
                        this.level.setBlock(action.pos, action.tracked.original, Block.UPDATE_ALL);
                        Map<BlockPos, TrackedBlock> map = TRACKED.get(this.level);
                        if (map != null) {
                            map.remove(action.pos);
                            if (map.isEmpty()) {
                                TRACKED.remove(this.level);
                            }
                        }
                        if (this.particle != null) {
                            this.level.sendParticles(this.particle, action.pos.getX() + 0.5D, action.pos.getY() + 0.9D,
                                    action.pos.getZ() + 0.5D, 2, 0.2D, 0.2D, 0.2D, 0.01D);
                        }
                    }
                }
            }
            if (this.cleanupWater && !this.cleaned && this.age >= this.totalLife && this.cleanupCenter != null) {
                this.cleaned = true;
                for (BlockPos pos : BlockPos.betweenClosed(this.cleanupCenter.offset(-4, -2, -4),
                        this.cleanupCenter.offset(4, 3, 4))) {
                    BlockPos immutable = pos.immutable();
                    if (this.originals.containsKey(immutable)) {
                        continue;
                    }
                    if (this.level.getBlockState(immutable).is(Blocks.WATER)) {
                        this.level.setBlock(immutable, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }
    }

    private static int flagFor(BlockState state) {
        return state.getFluidState().isEmpty() ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS;
    }

    private static void moveEntity(LivingEntity entity, double x, double y, double z) {
        if (entity instanceof ServerPlayer player) {
            player.connection.teleport(x, y, z, player.getYRot(), player.getXRot());
        } else {
            entity.teleportTo(x, y, z);
        }
    }

    public static MutationType trigger(ServerLevel level, Vec3 center, LivingEntity target) {
        MutationType type = MutationType.values()[level.random.nextInt(MutationType.values().length)];
        switch (type) {
            case STORM -> storm(level, center, target);
            case AVALANCHE -> avalanche(level, center, target);
            case MELTDOWN -> meltdown(level, center, target);
            case INUNDATE -> inundate(level, center, target);
            case BURIAL -> burial(level, center, target);
        }
        return type;
    }

    private static LivingEntity nearestLiving(ServerLevel level, Vec3 center, double radius) {
        LivingEntity best = null;
        double bestDistance = radius * radius;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class,
                AABB.ofSize(center, radius * 2.0D, radius * 2.0D, radius * 2.0D),
                entity -> entity.isAlive() && !entity.isSpectator())) {
            double distance = candidate.distanceToSqr(center);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private static void applyStormWind(ServerLevel level, Vec3 center, int gust) {
        AABB area = AABB.ofSize(center, 14.0D, 10.0D, 14.0D);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && !entity.isSpectator())) {
            Vec3 direction = new Vec3(living.getX() - center.x, 0.0D, living.getZ() - center.z);
            if (direction.lengthSqr() < 0.01D) {
                double angle = (gust * 0.7D + living.getId() * 0.13D);
                direction = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
            } else {
                direction = direction.normalize();
            }
            Vec3 velocity = living.getDeltaMovement();
            double vx = velocity.x * 0.82D + direction.x * 0.16D;
            double vz = velocity.z * 0.82D + direction.z * 0.16D;
            double horizontal = Math.sqrt(vx * vx + vz * vz);
            if (horizontal > 2.4D) {
                double scale = 2.4D / horizontal;
                vx *= scale;
                vz *= scale;
            }
            double vy = Math.max(velocity.y * 0.75D, 0.02D);
            vy = Math.min(vy + 0.04D, 0.22D);
            living.setDeltaMovement(vx, vy, vz);
            living.hasImpulse = true;
            living.hurtMarked = true;
            if (living instanceof ServerPlayer player) {
                player.connection.send(new ClientboundSetEntityMotionPacket(player));
            }
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 1.0D, center.z, 8, 2.4D, 1.0D, 2.4D, 0.05D);
    }

    private static void storm(ServerLevel level, Vec3 center, LivingEntity target) {
        LivingEntity focus = target != null ? target : nearestLiving(level, center, 4.0D);
        Vec3 primaryDirection = null;
        if (focus != null) {
            primaryDirection = new Vec3(focus.getX() - center.x, 0.0D, focus.getZ() - center.z);
            if (primaryDirection.lengthSqr() < 0.01D) {
                primaryDirection = null;
            } else {
                primaryDirection = primaryDirection.normalize();
            }
        }
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class,
                AABB.ofSize(center, 10.0D, 8.0D, 10.0D), entity -> entity.isAlive() && !entity.isSpectator())) {
            Vec3 direction = living == focus && primaryDirection != null ? primaryDirection
                    : new Vec3(living.getX() - center.x, 0.0D, living.getZ() - center.z);
            if (direction.lengthSqr() < 0.01D) {
                double angle = level.random.nextDouble() * Math.PI * 2.0D;
                direction = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
            } else {
                direction = direction.normalize();
            }
            double strength = living == focus ? 2.2D : 1.2D;
            living.setDeltaMovement(direction.x * strength, 1.1D, direction.z * strength);
            living.hasImpulse = true;
            living.hurtMarked = true;
            if (living instanceof ServerPlayer player) {
                player.connection.send(new ClientboundSetEntityMotionPacket(player));
            }
        }
        level.playSound(null, center.x, center.y, center.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 1.4F);
        level.sendParticles(ParticleTypes.CLOUD, center.x, center.y + 1.0D, center.z, 50, 1.8D, 0.9D, 1.8D, 0.1D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 1.0D, center.z, 30, 1.5D, 1.0D, 1.5D, 0.08D);
        ActiveEffect effect = new ActiveEffect(level, ParticleTypes.CLOUD, STORM_DURATION);
        effect.stormCenter = center;
        ACTIVE.add(effect);
    }

    private static List<BlockPos> surfaceCandidates(ServerLevel level, BlockPos center, int radius) {
        List<BlockPos> positions = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) {
                    continue;
                }
                for (int dy = 2; dy >= -4; dy--) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (!isMutableSolid(state)) {
                        continue;
                    }
                    BlockState above = level.getBlockState(pos.above());
                    if (above.isAir() || above.canBeReplaced()) {
                        positions.add(pos);
                    }
                    break;
                }
            }
        }
        return positions;
    }

    private static boolean isMutableSolid(BlockState state) {
        return !state.isAir() && state.getFluidState().isEmpty() && !state.hasBlockEntity() && !isProtected(state.getBlock());
    }

    private static boolean isProtected(Block block) {
        return block == Blocks.BEDROCK || block == Blocks.BARRIER || block == Blocks.COMMAND_BLOCK
                || block == Blocks.REPEATING_COMMAND_BLOCK || block == Blocks.CHAIN_COMMAND_BLOCK
                || block == Blocks.STRUCTURE_BLOCK || block == Blocks.JIGSAW || block == Blocks.END_PORTAL_FRAME
                || block == Blocks.END_PORTAL || block == Blocks.END_GATEWAY || block == Blocks.NETHER_PORTAL;
    }

    private static int waveDelay(int dx, int dz) {
        return 1 + (int) Math.floor(Math.sqrt(dx * dx + dz * dz) * 2.0D);
    }

    private static void sinkEntities(ServerLevel level, BlockPos base) {
        AABB box = new AABB(base.getX() - 2.4D, base.getY() - 1.0D, base.getZ() - 2.4D,
                base.getX() + 3.4D, base.getY() + 3.4D, base.getZ() + 3.4D);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity.isAlive() && !entity.isSpectator()
                        && !(entity instanceof Player player && player.getAbilities().flying))) {
            if (!living.isInWater() && living.getY() > base.getY() + 2.4D) {
                continue;
            }
            Vec3 velocity = living.getDeltaMovement();
            double vy = Math.min(velocity.y, 0.0D) - 0.12D;
            vy = Math.max(vy, -0.35D);
            living.setDeltaMovement(velocity.x, vy, velocity.z);
            living.hasImpulse = true;
            living.hurtMarked = true;
            if (living instanceof ServerPlayer player) {
                player.connection.send(new ClientboundSetEntityMotionPacket(player));
            }
        }
    }

    private static void avalanche(ServerLevel level, Vec3 center, LivingEntity target) {
        BlockPos base = target != null ? target.blockPosition() : BlockPos.containing(center);
        ActiveEffect effect = new ActiveEffect(level, ParticleTypes.SNOWFLAKE, AVALANCHE_DURATION + 16);
        for (BlockPos pos : surfaceCandidates(level, base, 3)) {
            BlockState original = level.getBlockState(pos);
            if (original.is(Blocks.POWDER_SNOW)) {
                continue;
            }
            int dx = pos.getX() - base.getX();
            int dz = pos.getZ() - base.getZ();
            int delay = waveDelay(dx, dz);
            effect.add(pos, Blocks.POWDER_SNOW.defaultBlockState(), delay, AVALANCHE_DURATION + delay);
        }
        if (!effect.actions.isEmpty()) {
            ACTIVE.add(effect);
            level.playSound(null, base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D,
                    SoundEvents.GRAVEL_BREAK, SoundSource.PLAYERS, 1.2F, 0.7F);
        }
    }

    private static void meltdown(ServerLevel level, Vec3 center, LivingEntity target) {
        BlockPos base = target != null ? target.blockPosition() : BlockPos.containing(center);
        ActiveEffect effect = new ActiveEffect(level, ParticleTypes.FLAME, MELTDOWN_DURATION + 16);
        for (BlockPos pos : surfaceCandidates(level, base, 3)) {
            BlockState original = level.getBlockState(pos);
            if (original.is(Blocks.MAGMA_BLOCK) || original.is(Blocks.LAVA)) {
                continue;
            }
            int dx = pos.getX() - base.getX();
            int dz = pos.getZ() - base.getZ();
            int delay = waveDelay(dx, dz);
            boolean lava = dx * dx + dz * dz <= 4;
            BlockState replacement = lava ? Blocks.LAVA.defaultBlockState() : Blocks.MAGMA_BLOCK.defaultBlockState();
            effect.add(pos, replacement, delay, MELTDOWN_DURATION + delay);
        }
        if (!effect.actions.isEmpty()) {
            ACTIVE.add(effect);
            level.playSound(null, base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D,
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8F, 1.4F);
            level.sendParticles(ParticleTypes.LAVA, base.getX() + 0.5D, base.getY() + 0.5D, base.getZ() + 0.5D,
                    20, 1.0D, 0.5D, 1.0D, 0.0D);
        }
    }

    private static void inundate(ServerLevel level, Vec3 center, LivingEntity target) {
        BlockPos base = target != null ? target.blockPosition() : BlockPos.containing(center);
        ActiveEffect effect = new ActiveEffect(level, ParticleTypes.SPLASH, INUNDATE_DURATION + 24);
        effect.cleanupWater = true;
        effect.cleanupCenter = base;
        effect.sinkEntities = true;
        effect.sinkCenter = base;
        effect.sinkUntilAge = INUNDATE_DURATION;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) {
                    continue;
                }
                for (int dy = -1; dy <= 2; dy++) {
                    BlockPos pos = base.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || state.canBeReplaced()) {
                        int delay = (dy + 1) * 4 + waveDelay(dx, dz);
                        effect.add(pos, Blocks.WATER.defaultBlockState(), delay, INUNDATE_DURATION + delay);
                    }
                }
            }
        }
        if (!effect.actions.isEmpty()) {
            ACTIVE.add(effect);
            level.playSound(null, base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D,
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 0.6F);
        }
    }

    private static void burial(ServerLevel level, Vec3 center, LivingEntity target) {
        LivingEntity victim = target != null ? target : nearestLiving(level, center, 4.0D);
        if (victim == null) {
            return;
        }
        BlockPos base = victim.blockPosition();
        ActiveEffect effect = new ActiveEffect(level, ParticleTypes.POOF, BURIAL_DURATION + 36);
        effect.pullTarget = victim;
        effect.pullFrom = victim.position();
        effect.pullTo = new Vec3(victim.getX(), victim.getY() - 1.9D, victim.getZ());
        effect.pullStartAge = 14;
        effect.pullEndAge = 30;
        effect.pullHoldUntilAge = BURIAL_DURATION;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                double distance = Math.sqrt(dx * dx + dz * dz);
                for (int levelIndex = 0; levelIndex <= 2; levelIndex++) {
                    BlockPos pos = base.offset(dx, levelIndex - 1, dz);
                    BlockState state = level.getBlockState(pos);
                    boolean valid = levelIndex == 0 ? isMutableSolid(state) : (state.isAir() || state.canBeReplaced());
                    if (!valid) {
                        continue;
                    }
                    int apply = 1 + (int) Math.round(distance) + levelIndex * 4;
                    int restore = BURIAL_DURATION + 12 + (2 - levelIndex) * 2;
                    effect.add(pos, Blocks.DIRT.defaultBlockState(), apply, restore);
                }
            }
        }
        BlockState coverState = level.getBlockState(base);
        if (coverState.isAir() || coverState.canBeReplaced()) {
            effect.add(base, Blocks.DIRT.defaultBlockState(), 32, BURIAL_DURATION + 1);
        }
        ACTIVE.add(effect);
        level.playSound(null, base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D,
                SoundEvents.HOE_TILL, SoundSource.PLAYERS, 1.2F, 0.6F);
        level.sendParticles(ParticleTypes.POOF, base.getX() + 0.5D, base.getY() + 0.2D, base.getZ() + 0.5D,
                20, 1.2D, 0.2D, 1.2D, 0.02D);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        Iterator<ActiveEffect> iterator = ACTIVE.iterator();
        while (iterator.hasNext()) {
            ActiveEffect effect = iterator.next();
            effect.tick();
            if (effect.age >= effect.totalLife) {
                iterator.remove();
            }
        }
    }
}
