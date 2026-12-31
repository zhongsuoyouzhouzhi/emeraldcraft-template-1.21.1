package com.zhouzhi.emeraldcraft.util.entity;

import com.zhouzhi.emeraldcraft.util.function.EntityOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class EntityAreaUtils {
    private EntityAreaUtils() {
    }

    public static void OperateEntity(Level world, Entity source, int xRadius, int yRadius, int zRadius,
                                     EntityOperation operation) {
        if (world instanceof ServerLevel serverLevel) {
            BlockPos minPos = new BlockPos((int) (source.getX() - xRadius), (int) (source.getY() - yRadius), (int) (source.getZ() - zRadius));
            BlockPos maxPos = new BlockPos((int) (source.getX() + xRadius), (int) (source.getY() + yRadius), (int) (source.getZ() + zRadius));
            for (Entity entity : serverLevel.getEntities().getAll()) {
                if (isEntityInRange(entity, minPos, maxPos)) {
                    operation.run(entity);
                }
            }
        }
    }

    public static boolean isEntityInRange(Entity entity, BlockPos minPos, BlockPos maxPos) {
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        return x >= minPos.getX() && x <= maxPos.getX()
                && y >= minPos.getY() && y <= maxPos.getY()
                && z >= minPos.getZ() && z <= maxPos.getZ();
    }

    public static List<LivingEntity> getEntitiesInRectangle(Entity source, double width, double height, double depth) {
        Level level = source.level();
        Vec3 forward = source.getLookAngle();
        Vec3 worldUp = new Vec3(0, 1, 0);
        Vec3 right = forward.cross(worldUp);
        if (right.lengthSqr() < 1e-8) {
            right = new Vec3(1, 0, 0);
        } else {
            right = right.normalize();
        }
        Vec3 up = right.cross(forward).normalize();
        AABB searchBox = source.getBoundingBox().inflate(depth);
        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, searchBox,
                entity -> entity != source && entity.isAlive());
        List<LivingEntity> result = new ArrayList<>();
        Vec3 eyePos = source.getEyePosition();
        for (LivingEntity target : candidates) {
            Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
            Vec3 delta = targetPos.subtract(eyePos);
            double localZ = delta.dot(forward);
            double localX = delta.dot(right);
            double localY = delta.dot(up);
            if (localZ > 0 && localZ <= depth
                    && Math.abs(localX) <= width / 2.0
                    && Math.abs(localY) <= height / 2.0) {
                result.add(target);
            }
        }
        return result;
    }
}
