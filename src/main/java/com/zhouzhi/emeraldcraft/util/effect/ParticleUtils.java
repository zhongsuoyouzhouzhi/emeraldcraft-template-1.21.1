package com.zhouzhi.emeraldcraft.util.effect;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ParticleUtils {
    private ParticleUtils() {
    }

    public static void round_plane(ServerLevel level, ParticleOptions type, Vec3 center, double radius,
                                   int particleCount, Vec3 offset, double speed, boolean scatter) {
        double neededTheta = 2 * Math.PI / particleCount;
        for (int i = 0; i < particleCount; i++) {
            double dx = radius * Math.cos(neededTheta * i);
            double dz = radius * Math.sin(neededTheta * i);
            double x = center.x + dx;
            double z = center.z + dz;
            double offsetX = offset.x;
            double offsetZ = offset.z;
            if (scatter) {
                double norm = Math.sqrt(dx * dx + dz * dz);
                if (norm > 0) {
                    double ux = dx / norm;
                    double uz = dz / norm;
                    if (offsetX < 0 || offsetZ < 0) {
                        ux = -ux;
                        uz = -uz;
                    }
                    offsetX = ux * speed;
                    offsetZ = uz * speed;
                }
            }
            level.sendParticles(type, x, center.y, z, 0, offsetX, offset.y, offsetZ, speed);
        }
    }

    public static void spawnRectangleBorder(Entity entity, ParticleOptions type, double width, double height, double depth) {
        Level level = entity.getCommandSenderWorld();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 forward = entity.getLookAngle();
        Vec3 right = forward.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 1e-8) {
            right = new Vec3(1, 0, 0);
        } else {
            right = right.normalize();
        }
        Vec3 up = right.cross(forward).normalize();
        Vec3 eyePos = entity.getEyePosition();
        double halfWidth = width / 2.0;
        double halfHeight = height / 2.0;
        Vec3[] localCorners = {
                new Vec3(halfWidth, halfHeight, 0), new Vec3(-halfWidth, halfHeight, 0),
                new Vec3(-halfWidth, -halfHeight, 0), new Vec3(halfWidth, -halfHeight, 0),
                new Vec3(halfWidth, halfHeight, depth), new Vec3(-halfWidth, halfHeight, depth),
                new Vec3(-halfWidth, -halfHeight, depth), new Vec3(halfWidth, -halfHeight, depth)
        };
        Vec3[] worldCorners = new Vec3[8];
        for (int i = 0; i < 8; i++) {
            Vec3 local = localCorners[i];
            worldCorners[i] = eyePos.add(right.scale(local.x)).add(up.scale(local.y)).add(forward.scale(local.z));
        }
        int[][] edges = {
                {0, 1}, {1, 2}, {2, 3}, {3, 0},
                {4, 5}, {5, 6}, {6, 7}, {7, 4},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };
        double stepSize = 0.4;
        for (int[] edge : edges) {
            Vec3 start = worldCorners[edge[0]];
            Vec3 end = worldCorners[edge[1]];
            Vec3 dir = end.subtract(start);
            double length = dir.length();
            if (length < 0.01) {
                continue;
            }
            for (double t = 0; t <= length; t += stepSize) {
                Vec3 pos = start.add(dir.scale(t / length));
                serverLevel.sendParticles(type, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
            }
        }
    }
}
