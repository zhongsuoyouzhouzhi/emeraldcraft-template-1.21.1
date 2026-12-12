package com.zhouzhi.emeraldcraft.explosion;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

import java.util.*;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID)
public class EmeraldBlastQueue {
    private static final int GRID = 16;
    private static final List<Ray> RAYS = new ArrayList<>();
    private static final List<Wave> WAVES = new ArrayList<>();
    private static final DustParticleOptions EMERALD_DUST = new DustParticleOptions(new Vector3f(0.18F, 1.0F, 0.62F), 2.2F);
    private static final DustParticleOptions EMERALD_DUST_SMALL = new DustParticleOptions(new Vector3f(0.4F, 1.0F, 0.75F), 1.2F);
    private static final int MAX_WAVES = 6;
    private static final int MAX_BLOCKS = 250000;
    private static final int DESTROY_PER_TICK = 24576;

    static {
        for (int j = 0; j < GRID; j++) {
            for (int k = 0; k < GRID; k++) {
                for (int l = 0; l < GRID; l++) {
                    if (j == 0 || j == GRID - 1 || k == 0 || k == GRID - 1 || l == 0 || l == GRID - 1) {
                        double dx = (double) j / (GRID - 1) * 2.0 - 1.0;
                        double dy = (double) k / (GRID - 1) * 2.0 - 1.0;
                        double dz = (double) l / (GRID - 1) * 2.0 - 1.0;
                        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (len > 1.0E-4D) {
                            RAYS.add(new Ray(dx / len, dy / len, dz / len));
                        }
                    }
                }
            }
        }
    }

    private record Ray(double dx, double dy, double dz) {
    }

    private static final class Wave {
        private final ServerLevel level;
        private final double x;
        private final double y;
        private final double z;
        private final float radius;
        private int rayIndex;
        private int age;
        private final Set<BlockPos> toBlow = new LinkedHashSet<>();

        private Wave(ServerLevel level, double x, double y, double z, float radius) {
            this.level = level;
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = radius;
        }
    }

    public static void detonate(Level level, Vec3 center, float radius) {
        if (!(level instanceof ServerLevel serverLevel) || radius <= 0.0F) return;
        if (radius <= 256.0F) {
            serverLevel.explode(null, center.x, center.y, center.z, radius, Level.ExplosionInteraction.BLOCK);
            serverLevel.sendParticles(EMERALD_DUST, center.x, center.y, center.z, 40,
                    radius * 0.15D, radius * 0.15D, radius * 0.15D, 0.05D);
            serverLevel.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 24,
                    radius * 0.12D, radius * 0.12D, radius * 0.12D, 0.1D);
            serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, center.x, center.y + 0.5D, center.z, 30,
                    radius * 0.12D, 0.8D, radius * 0.12D, 0.2D);
            serverLevel.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_ACTIVATE,
                    SoundSource.BLOCKS, 1.2F, 0.7F);
            return;
        }
        start(serverLevel, center, radius);
    }

    public static void start(ServerLevel level, Vec3 center, float radius) {
        if (radius <= 0.0F) return;
        if (WAVES.size() >= MAX_WAVES) {
            WAVES.remove(0);
        }
        Wave wave = new Wave(level, center.x, center.y, center.z, radius);
        WAVES.add(wave);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.BLOCKS, 4.0F, 0.7F);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_ACTIVATE,
                SoundSource.BLOCKS, 1.4F, 0.6F);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 2, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 3, 0.4D, 0.4D, 0.4D, 0.0D);
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 20, 1.0D, 1.0D, 1.0D, 0.3D);
        damageEntities(wave);
    }

    public static void startCascade(ServerLevel level, Vec3 center, float radius) {
        for (Wave wave : WAVES) {
            if (wave.level == level && wave.age < 20 && wave.radius * 1.2D >= center.distanceTo(new Vec3(wave.x, wave.y, wave.z))) {
                return;
            }
        }
        start(level, center, radius);
    }

    public static boolean isActiveNear(ServerLevel level, Vec3 center, double distance) {
        for (Wave wave : WAVES) {
            if (wave.level == level && center.distanceTo(new Vec3(wave.x, wave.y, wave.z)) <= distance) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (WAVES.isEmpty()) return;
        List<Wave> finished = new ArrayList<>();
        for (Wave wave : WAVES) {
            if (wave.level.getServer() == null || !wave.level.getServer().isRunning()) {
                finished.add(wave);
                continue;
            }
            int budget;
            if (wave.radius <= 256.0F) {
                budget = RAYS.size();
            } else if (wave.radius <= 512.0F) {
                budget = 128;
            } else {
                budget = 56;
            }
            int processed = 0;
            while (processed < budget && wave.rayIndex < RAYS.size()) {
                processRay(wave, RAYS.get(wave.rayIndex));
                wave.rayIndex++;
                processed++;
            }
            wave.age++;
            spawnShell(wave);
            int destroyed = 0;
            Iterator<BlockPos> iterator = wave.toBlow.iterator();
            while (destroyed < DESTROY_PER_TICK && iterator.hasNext()) {
                BlockPos pos = iterator.next();
                iterator.remove();
                if (wave.level.hasChunkAt(pos)) {
                    wave.level.removeBlock(pos, false);
                }
                destroyed++;
            }
            if (wave.rayIndex >= RAYS.size() && wave.toBlow.isEmpty()) {
                finish(wave);
                finished.add(wave);
            } else if (wave.age > 300) {
                finish(wave);
                finished.add(wave);
            }
        }
        WAVES.removeAll(finished);
    }

    private static void processRay(Wave wave, Ray ray) {
        double px = wave.x;
        double py = wave.y;
        double pz = wave.z;
        float power = wave.radius * (0.7F + wave.level.random.nextFloat() * 0.6F);
        while (power > 0.0F) {
            BlockPos pos = BlockPos.containing(px, py, pz);
            if (!wave.level.isInWorldBounds(pos)) break;
            BlockState state = wave.level.getBlockState(pos);
            if (!state.isAir()) {
                float resistance = state.getBlock().getExplosionResistance();
                power -= (resistance + 0.3F) * 0.3F;
                if (power > 0.0F && wave.level.hasChunkAt(pos)) {
                    if (wave.toBlow.size() < MAX_BLOCKS) {
                        wave.toBlow.add(pos.immutable());
                    } else {
                        wave.level.removeBlock(pos, false);
                    }
                }
            }
            px += ray.dx * 0.3D;
            py += ray.dy * 0.3D;
            pz += ray.dz * 0.3D;
            power -= 0.225F;
        }
    }

    private static void damageEntities(Wave wave) {
        double range = wave.radius * 2.0D;
        AABB box = new AABB(wave.x - range - 1.0D, wave.y - range - 1.0D, wave.z - range - 1.0D,
                wave.x + range + 1.0D, wave.y + range + 1.0D, wave.z + range + 1.0D);
        Vec3 center = new Vec3(wave.x, wave.y, wave.z);
        for (Entity entity : wave.level.getEntities(null, box)) {
            if (!(entity instanceof LivingEntity living)) continue;
            double distance = Math.sqrt(entity.distanceToSqr(center)) / range;
            if (distance > 1.0D) continue;
            double dx = entity.getX() - wave.x;
            double dy = entity.getEyeY() - wave.y;
            double dz = entity.getZ() - wave.z;
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length > 1.0E-4D) {
                dx /= length;
                dy /= length;
                dz /= length;
            }
            double impact = 1.0D - distance;
            float damage = (float) ((distance * distance + distance) / 2.0D * 7.0D * wave.radius + 1.0D);
            living.hurt(wave.level.damageSources().explosion(null, null), damage);
            living.push(dx * impact, dy * impact, dz * impact);
        }
    }

    private static void spawnShell(Wave wave) {
        double progress = Math.min(1.0D, (double) wave.rayIndex / (double) RAYS.size());
        double shell = wave.radius * (1.0D - (1.0D - progress) * (1.0D - progress));
        if (shell <= 0.0D) return;
        RandomSource random = wave.level.random;
        for (int i = 0; i < 16; i++) {
            double theta = random.nextDouble() * Math.PI * 2.0D;
            double phi = Math.acos(2.0D * random.nextDouble() - 1.0D);
            double sx = Math.sin(phi) * Math.cos(theta);
            double sy = Math.cos(phi);
            double sz = Math.sin(phi) * Math.sin(theta);
            double x = wave.x + sx * shell;
            double y = wave.y + sy * shell;
            double z = wave.z + sz * shell;
            if (i % 4 == 0) {
                wave.level.sendParticles(ParticleTypes.END_ROD, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.02D);
            } else if (i % 3 == 0) {
                wave.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.05D);
            } else {
                wave.level.sendParticles(i % 2 == 0 ? EMERALD_DUST : EMERALD_DUST_SMALL, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        double ring = shell * 0.9D;
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * 2.0D * i / 12.0D;
            wave.level.sendParticles(EMERALD_DUST, wave.x + Math.cos(angle) * ring, wave.y + 0.1D,
                    wave.z + Math.sin(angle) * ring, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (random.nextInt(4) == 0) {
            wave.level.sendParticles(ParticleTypes.HAPPY_VILLAGER, wave.x, wave.y + 0.5D, wave.z, 6, 1.5D, 0.5D, 1.5D, 0.02D);
        }
    }

    private static void finish(Wave wave) {
        wave.level.playSound(null, wave.x, wave.y, wave.z, SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.BLOCKS, 3.0F, 1.2F);
        wave.level.playSound(null, wave.x, wave.y, wave.z, SoundEvents.TOTEM_USE,
                SoundSource.BLOCKS, 1.6F, 0.9F);
        wave.level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, wave.x, wave.y, wave.z, 3, 0.0D, 0.0D, 0.0D, 0.0D);
        wave.level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, wave.x, wave.y + 0.5D, wave.z, 60,
                Math.max(1.0D, wave.radius * 0.15D), 1.0D, Math.max(1.0D, wave.radius * 0.15D), 0.3D);
        wave.level.sendParticles(EMERALD_DUST, wave.x, wave.y + 0.5D, wave.z, 40,
                Math.max(1.0D, wave.radius * 0.2D), 1.0D, Math.max(1.0D, wave.radius * 0.2D), 0.05D);
    }
}
