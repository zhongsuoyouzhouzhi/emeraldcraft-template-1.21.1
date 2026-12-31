package com.zhouzhi.emeraldcraft.world;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DirectionalDestroyQueue {
    public static final int AXIS_X = 0;
    public static final int AXIS_Y = 1;
    public static final int AXIS_Z = 2;
    private int axis;
    private final Map<Integer, LongArrayFIFOQueue> faces = new LinkedHashMap<>();

    public DirectionalDestroyQueue(int axis) {
        this.axis = axis;
    }

    public static int axisForDirection(Vec3 direction) {
        double ax = Math.abs(direction.x);
        double ay = Math.abs(direction.y);
        double az = Math.abs(direction.z);
        if (ay >= ax && ay >= az) {
            return AXIS_Y;
        }
        return ax >= az ? AXIS_X : AXIS_Z;
    }

    public void setAxisIfEmpty(int axis) {
        if (faces.isEmpty()) {
            this.axis = axis;
        }
    }

    public boolean isEmpty() {
        return faces.isEmpty();
    }

    public void clear() {
        faces.clear();
    }

    public void enqueue(long packedPos) {
        BlockPos pos = BlockPos.of(packedPos);
        int key = axis == AXIS_X ? pos.getX() : axis == AXIS_Y ? pos.getY() : pos.getZ();
        faces.computeIfAbsent(key, ignored -> new LongArrayFIFOQueue()).enqueue(packedPos);
    }

    public int process(ServerLevel level, int budget, TerrainBatch batch) {
        if (faces.isEmpty()) {
            return 0;
        }
        BlockState air = Blocks.AIR.defaultBlockState();
        int remaining = budget;
        int destroyed = 0;
        boolean processedFace = false;
        Iterator<Map.Entry<Integer, LongArrayFIFOQueue>> iterator = faces.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, LongArrayFIFOQueue> entry = iterator.next();
            LongArrayFIFOQueue queue = entry.getValue();
            int faceSize = queue.size();
            if (processedFace && faceSize > remaining) {
                break;
            }
            while (!queue.isEmpty()) {
                BlockPos pos = BlockPos.of(queue.dequeueLong());
                BlockState state = level.getBlockState(pos);
                if (state.isAir()) {
                    continue;
                }
                if (!state.getFluidState().isEmpty() && !state.getFluidState().is(FluidTags.WATER)) {
                    continue;
                }
                if (state.getDestroySpeed(level, pos) < 0.0F) {
                    continue;
                }
                if (batch.set(pos, air)) {
                    destroyed++;
                }
            }
            iterator.remove();
            processedFace = true;
            remaining -= faceSize;
            if (remaining <= 0) {
                break;
            }
        }
        return destroyed;
    }
}
