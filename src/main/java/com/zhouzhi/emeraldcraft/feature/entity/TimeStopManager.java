package com.zhouzhi.emeraldcraft.feature.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public final class TimeStopManager {
    private static final List<TimeStopZone> ZONES = new ArrayList<>();

    private TimeStopManager() {
    }

    public static void start(ServerLevel level, Vec3 center, double radius, int durationTicks, UUID owner) {
        ZONES.removeIf(zone -> zone.dimension.equals(level.dimension()) && zone.owner.equals(owner));
        ZONES.add(new TimeStopZone(level.dimension(), center, radius, durationTicks, owner));
    }

    public static void tickServer(MinecraftServer server) {
        if (ZONES.isEmpty()) {
            return;
        }
        Iterator<TimeStopZone> iterator = ZONES.iterator();
        while (iterator.hasNext()) {
            TimeStopZone zone = iterator.next();
            zone.remainingTicks--;
            if (zone.remainingTicks <= 0) {
                iterator.remove();
            }
        }
    }

    public static void clearAll() {
        ZONES.clear();
    }

    public static boolean isEntityFrozen(ServerLevel level, Entity entity) {
        if (entity instanceof Player) {
            return false;
        }
        return isPositionFrozen(level, entity.getBoundingBox().getCenter());
    }

    public static boolean isPositionFrozen(Level level, Vec3 position) {
        if (ZONES.isEmpty() || !(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        ResourceKey<Level> dimension = serverLevel.dimension();
        for (TimeStopZone zone : ZONES) {
            if (zone.dimension.equals(dimension) && zone.center.distanceToSqr(position) <= zone.radiusSq) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPositionFrozen(Level level, BlockPos pos) {
        return isPositionFrozen(level, Vec3.atCenterOf(pos));
    }

    public static boolean isChunkFrozen(ServerLevel level, ChunkPos chunkPos) {
        if (ZONES.isEmpty()) {
            return false;
        }
        ResourceKey<Level> dimension = level.dimension();
        double minX = chunkPos.getMinBlockX();
        double maxX = minX + 16.0D;
        double minZ = chunkPos.getMinBlockZ();
        double maxZ = minZ + 16.0D;
        for (TimeStopZone zone : ZONES) {
            if (!zone.dimension.equals(dimension)) {
                continue;
            }
            double dx = Math.max(0.0D, Math.max(minX - zone.center.x, zone.center.x - maxX));
            double dz = Math.max(0.0D, Math.max(minZ - zone.center.z, zone.center.z - maxZ));
            if (dx * dx + dz * dz <= zone.radiusSq) {
                return true;
            }
        }
        return false;
    }

    private static final class TimeStopZone {
        private final ResourceKey<Level> dimension;
        private final Vec3 center;
        private final double radiusSq;
        private final UUID owner;
        private int remainingTicks;

        private TimeStopZone(ResourceKey<Level> dimension, Vec3 center, double radius, int remainingTicks, UUID owner) {
            this.dimension = dimension;
            this.center = center;
            this.radiusSq = radius * radius;
            this.remainingTicks = remainingTicks;
            this.owner = owner;
        }
    }
}
