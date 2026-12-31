package com.zhouzhi.emeraldcraft.util;

import java.util.concurrent.ThreadLocalRandom;

public final class RandomUtils {
    private RandomUtils() {
    }

    public static int nextInt(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }

    public static boolean nextBoolean() {
        return ThreadLocalRandom.current().nextBoolean();
    }

    public static boolean nextPercent(double percent) {
        return ThreadLocalRandom.current().nextDouble() < percent / 100;
    }

    public static boolean nextPercent(int percent) {
        return ThreadLocalRandom.current().nextInt(0, 100) < percent;
    }
}
