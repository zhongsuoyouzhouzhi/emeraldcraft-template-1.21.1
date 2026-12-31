package com.zhouzhi.emeraldcraft.util.function;

import net.minecraft.world.entity.Entity;

@FunctionalInterface
public interface EntityOperation {
    void run(Entity entity);
}
