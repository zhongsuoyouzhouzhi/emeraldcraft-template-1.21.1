package com.zhouzhi.emeraldcraft.util.block;

import com.zhouzhi.emeraldcraft.util.function.BlockOperation;
import com.zhouzhi.emeraldcraft.util.function.BlockPosOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;

import java.util.function.Predicate;

public final class BlockAreaUtils {
    private BlockAreaUtils() {
    }

    public static int OperateBlock(LevelAccessor world, int x, int y, int z, int radius,
                                   Predicate<Block> condition, BlockOperation operation) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = world.getBlockState(BlockPos.containing(blockX, blockY, blockZ)).getBlock();
                    if (condition.test(block)) {
                        operation.run(block, blockX, blockY, blockZ);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static int OperateBlock(LevelAccessor world, int x, int y, int z, int xzRadius, int yRadius,
                                   BlockOperation operation) {
        int count = 0;
        for (int dx = -xzRadius; dx <= xzRadius; dx++) {
            for (int dy = -yRadius; dy <= yRadius; dy++) {
                for (int dz = -xzRadius; dz <= xzRadius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = world.getBlockState(BlockPos.containing(blockX, blockY, blockZ)).getBlock();
                    operation.run(block, blockX, blockY, blockZ);
                    count++;
                }
            }
        }
        return count;
    }

    public static int OperateBlock(LevelAccessor world, int x, int y, int z, int xRadius, int yRadius, int zRadius,
                                   Predicate<Block> condition, BlockOperation operation) {
        int count = 0;
        for (int dx = -xRadius; dx <= xRadius; dx++) {
            for (int dy = -yRadius; dy <= yRadius; dy++) {
                for (int dz = -zRadius; dz <= zRadius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = world.getBlockState(BlockPos.containing(blockX, blockY, blockZ)).getBlock();
                    if (condition.test(block)) {
                        operation.run(block, blockX, blockY, blockZ);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static int OperateBlockPos(LevelAccessor world, int x, int y, int z, int xRadius, int yRadius, int zRadius,
                                      Predicate<BlockPos> condition, BlockOperation operation) {
        int count = 0;
        for (int dx = -xRadius; dx <= xRadius; dx++) {
            for (int dy = -yRadius; dy <= yRadius; dy++) {
                for (int dz = -zRadius; dz <= zRadius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    BlockPos pos = BlockPos.containing(blockX, blockY, blockZ);
                    Block block = world.getBlockState(pos).getBlock();
                    if (condition.test(pos)) {
                        operation.run(block, blockX, blockY, blockZ);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static int OperateBlock(int x, int y, int z, int radius, BlockPosOperation operation) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    operation.run(BlockPos.containing(blockX, blockY, blockZ), blockX, blockY, blockZ);
                    count++;
                }
            }
        }
        return count;
    }
}
