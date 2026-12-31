package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class InfernoSwordSkill {
    private InfernoSwordSkill() {
    }

    public static boolean InfernoEmeraldSwordSpecialSkill(Level level, Player player) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(ModItems.INFERNO_EMERALD_SWORD.asItem())) {
            return false;
        }
        Vec3 center = player.position().add(0, 1, 0);
        AABB aabb = AABB.ofSize(center, 8, 2, 8);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, aabb,
                entity -> entity != player && entity.isAlive() && !entity.isInvulnerable());
        for (LivingEntity target : targets) {
            target.igniteForSeconds(6);
            target.invulnerableTime = 0;
            target.hurt(player.damageSources().playerAttack(player), 40.0F);
        }
        for (double r = 0.5; r <= 4.5; r += 0.5) {
            int points = Math.max(10, (int) (2 * Math.PI * r * 2));
            for (int i = 0; i < points; i++) {
                double theta = 2 * Math.PI * i / points;
                double x = center.x + r * Math.cos(theta);
                double z = center.z + r * Math.sin(theta);
                double y = center.y + (level.random.nextDouble() - 0.5) * 0.4;
                double vx = Math.cos(theta) * 0.5;
                double vz = Math.sin(theta) * 0.5;
                double vy = (level.random.nextDouble() - 0.5) * 0.25;
                serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 0, vx, vy, vz, 0.2);
                if (r % 1.0 == 0) {
                    serverLevel.sendParticles(ParticleTypes.SMOKE, x, y - 0.2, z, 0, vx * 0.4, vy * 0.4, vz * 0.4, 0.3);
                }
            }
        }
        return !targets.isEmpty();
    }
}
