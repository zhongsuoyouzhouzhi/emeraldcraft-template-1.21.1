package com.zhouzhi.emeraldcraft.util.function;

import net.minecraft.world.level.block.Block;

@FunctionalInterface
public interface BlockOperation {
    void run(Block block, int x, int y, int z);
}
