package com.zhouzhi.emeraldcraft.world;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class InfernoTerrain {
    public static final int SPECIAL_XZ_RADIUS = 15;
    public static final int SPECIAL_Y_RADIUS = 3;
    private static final Map<ResourceKey<Level>, FullConversionTask> FULL_CONVERSION_QUEUES = new HashMap<>();

    private static final class ConversionBatch {
        private final BlockPos center;
        private final long[] entries;
        private int cursor;

        private ConversionBatch(BlockPos center, long[] entries) {
            this.center = center;
            this.entries = entries;
        }

        private boolean isEmpty() {
            return this.cursor >= this.entries.length;
        }
    }

    private static final class FullConversionTask {
        private final ArrayDeque<ConversionBatch> batches = new ArrayDeque<>();
        private BlockPos center;
        private int radius;

        private boolean isEmpty() {
            return this.batches.isEmpty();
        }
    }

    private InfernoTerrain() {
    }

    public static int convertSpecial(ServerLevel level, BlockPos center) {
        TerrainBatch batch = new TerrainBatch(level);
        int count = 0;
        for (int dx = -SPECIAL_XZ_RADIUS; dx <= SPECIAL_XZ_RADIUS; dx++) {
            for (int dy = -SPECIAL_Y_RADIUS; dy <= SPECIAL_Y_RADIUS; dy++) {
                for (int dz = -SPECIAL_XZ_RADIUS; dz <= SPECIAL_XZ_RADIUS; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    if (!level.random.nextBoolean()) {
                        continue;
                    }
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) {
                        continue;
                    }
                    BlockState replacement = replacementFor(state);
                    if (replacement == null) {
                        continue;
                    }
                    if (batch.set(pos, replacement)) {
                        count++;
                    }
                }
            }
        }
        batch.flush();
        return count;
    }

    public static void queueFullConversion(ServerLevel level, BlockPos center, int radius) {
        queueFullConversion(level, center, radius, null);
    }

    public static void queueFullConversion(ServerLevel level, BlockPos center, int radius, LongSet excludedPositions) {
        FullConversionTask task = FULL_CONVERSION_QUEUES.computeIfAbsent(level.dimension(), key -> new FullConversionTask());
        task.center = center;
        task.radius = radius;
        LongArrayList entries = new LongArrayList();
        int radiusSq = radius * radius;
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int horizontalSq = dx * dx + dz * dz;
                if (horizontalSq > radiusSq) {
                    continue;
                }
                int vertical = (int) Math.sqrt(radiusSq - horizontalSq);
                for (int dy = -vertical; dy <= vertical; dy++) {
                    int y = center.getY() + dy;
                    if (y < minY || y >= maxY) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(center.getX() + dx, y, center.getZ() + dz);
                    if (excludedPositions != null && excludedPositions.contains(pos.asLong())) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || replacementFor(state) == null) {
                        continue;
                    }
                    int distanceSq = dx * dx + dy * dy + dz * dz;
                    long code = (dx + 64) | ((long) (dy + 64) << 8) | ((long) (dz + 64) << 16);
                    entries.add(((long) distanceSq << 24) | code);
                }
            }
        }
        if (!entries.isEmpty()) {
            long[] sorted = entries.toLongArray();
            Arrays.sort(sorted);
            task.batches.addLast(new ConversionBatch(center, sorted));
        }
    }

    public static int processQueuedConversion(ServerLevel level, int budget) {
        FullConversionTask task = FULL_CONVERSION_QUEUES.get(level.dimension());
        if (task == null || task.isEmpty()) {
            return 0;
        }
        TerrainBatch batch = new TerrainBatch(level);
        int converted = 0;
        int remaining = budget;
        List<BlockPos> exposed = new ArrayList<>();
        while (remaining-- > 0 && !task.isEmpty()) {
            ConversionBatch conversion = task.batches.peekFirst();
            if (conversion == null) {
                break;
            }
            if (conversion.isEmpty()) {
                task.batches.removeFirst();
                continue;
            }
            long entry = conversion.entries[conversion.cursor++];
            int code = (int) (entry & 0xFFFFFFL);
            int dx = (code & 0xFF) - 64;
            int dy = ((code >> 8) & 0xFF) - 64;
            int dz = ((code >> 16) & 0xFF) - 64;
            BlockPos pos = conversion.center.offset(dx, dy, dz);
            BlockState state = level.getBlockState(pos);
            BlockState replacement = replacementFor(state);
            if (replacement != null && batch.set(pos, replacement)) {
                converted++;
                if ((converted & 63) == 0 && level.getBlockState(pos.above()).isAir()) {
                    exposed.add(pos);
                }
            }
        }
        batch.flush();
        spawnConversionEffects(level, task, exposed);
        if (task.isEmpty()) {
            FULL_CONVERSION_QUEUES.remove(level.dimension());
        }
        return converted;
    }

    private static void spawnConversionEffects(ServerLevel level, FullConversionTask task, List<BlockPos> exposed) {
        for (BlockPos pos : exposed) {
            double x = pos.getX() + 0.5D;
            double y = pos.getY() + 1.05D;
            double z = pos.getZ() + 0.5D;
            level.sendParticles(ParticleTypes.FLAME, x, y, z, 4, 0.3D, 0.2D, 0.3D, 0.02D);
            level.sendParticles(ParticleTypes.LAVA, x, y, z, 1, 0.15D, 0.15D, 0.15D, 0.0D);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.15D, z, 2, 0.25D, 0.35D, 0.25D, 0.01D);
        }
        int radius = Math.max(1, task.radius);
        for (int i = 0; i < 20; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(level.random.nextDouble()) * radius;
            int x = task.center.getX() + (int) (Math.cos(angle) * distance);
            int z = task.center.getZ() + (int) (Math.sin(angle) * distance);
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos(x, task.center.getY(), z));
            double sx = surface.getX() + 0.5D;
            double sy = surface.getY() + 0.1D;
            double sz = surface.getZ() + 0.5D;
            level.sendParticles(ParticleTypes.FLAME, sx, sy, sz, 4, 0.35D, 0.3D, 0.35D, 0.02D);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, sx, sy + 0.4D, sz, 3, 0.3D, 0.45D, 0.3D, 0.01D);
            if (level.random.nextBoolean()) {
                level.sendParticles(ParticleTypes.LAVA, sx, sy, sz, 1, 0.2D, 0.2D, 0.2D, 0.0D);
            }
        }
    }

    public static boolean convertSingle(ServerLevel level, BlockPos pos) {
        BlockState replacement = replacementFor(level.getBlockState(pos));
        if (replacement == null) {
            return false;
        }
        level.setBlockAndUpdate(pos, replacement);
        return true;
    }

    public static BlockState replacementFor(BlockState state) {
        if (state.is(Blocks.LAVA) || state.getFluidState().is(FluidTags.LAVA)) {
            return null;
        }
        if (state.is(Blocks.WATER)) {
            return Blocks.LAVA.defaultBlockState();
        }
        if (state.is(Blocks.ICE)) {
            return Blocks.WATER.defaultBlockState();
        }
        if (state.is(Blocks.PACKED_ICE)) {
            return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        }
        if (state.is(Blocks.BLUE_ICE)) {
            return Blocks.OBSIDIAN.defaultBlockState();
        }
        if (state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)) {
            return ThreadLocalRandom.current().nextBoolean()
                    ? Blocks.AIR.defaultBlockState()
                    : Blocks.MAGMA_BLOCK.defaultBlockState();
        }
        if (state.is(Blocks.CRYING_OBSIDIAN) || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.COAL_BLOCK)
                || state.is(Blocks.MUD) || state.is(Blocks.SOUL_SAND)) {
            return null;
        }
        if (state.is(Tags.Blocks.ORES)) {
            return null;
        }
        if (state.is(Blocks.OBSIDIAN)) {
            return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        }
        if (state.is(BlockTags.LOGS)) {
            return Blocks.COAL_BLOCK.defaultBlockState();
        }
        if (state.is(Blocks.DIRT)) {
            return Blocks.MUD.defaultBlockState();
        }
        if (state.is(Blocks.SAND)) {
            return Blocks.SOUL_SAND.defaultBlockState();
        }
        return Blocks.MAGMA_BLOCK.defaultBlockState();
    }
}
