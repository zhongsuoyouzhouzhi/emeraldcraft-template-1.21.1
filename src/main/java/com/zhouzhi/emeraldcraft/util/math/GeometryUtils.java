package com.zhouzhi.emeraldcraft.util.math;

import net.minecraft.world.phys.Vec3;

public final class GeometryUtils {
    private GeometryUtils() {
    }

    public static Vec3 getPointAtDistance(double x1, double y1, double z1, double x2, double y2, double z2, double distance) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        double totalDistance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (totalDistance == 0) {
            return new Vec3(x1, y1, z1);
        }
        double ratio = distance / totalDistance;
        return new Vec3(x1 + dx * ratio, y1 + dy * ratio, z1 + dz * ratio);
    }
}
