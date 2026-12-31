package com.zhouzhi.emeraldcraft.util.function;

import net.minecraft.core.BlockPos;

@FunctionalInterface
public interface BlockPosOperation {
    void run(BlockPos blockpos, int x, int y, int z);
}
