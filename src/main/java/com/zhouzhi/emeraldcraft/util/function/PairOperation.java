package com.zhouzhi.emeraldcraft.util.function;

@FunctionalInterface
public interface PairOperation<T, U> {
    void run(T first, U second);
}
