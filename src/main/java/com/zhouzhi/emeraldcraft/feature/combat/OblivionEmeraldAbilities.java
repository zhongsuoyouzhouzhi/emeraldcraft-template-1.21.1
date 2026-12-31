package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.util.RandomUtils;
import com.zhouzhi.emeraldcraft.util.effect.ParticleUtils;
import com.zhouzhi.emeraldcraft.util.item.ItemUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public final class OblivionEmeraldAbilities {
    private OblivionEmeraldAbilities() {
    }

    public static int OblivionEmeraldSwordRight_click(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return 0;
        }
        List<LivingEntity> targets = getEntitiesInCrosshair(player, 64, Math.PI / 6);
        if (targets.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (LivingEntity entity : targets) {
            entity.setSilent(true);
            entity.setInvisible(true);
            entity.setInvulnerable(false);
            VoidEmeraldAbilities.killEntity(entity, player);
            count++;
            if (!entity.getType().equals(EntityType.ENDER_DRAGON)) {
                Laser.strike(serverLevel, player, entity);
                serverLevel.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY(), entity.getZ(),
                        128, 0.5, 0.5, 0.5, 0.25);
                if (!entity.isAlive()) {
                    entity.moveTo(entity.getX(), -200, entity.getZ());
                }
            }
        }
        return count;
    }

    private static List<LivingEntity> getEntitiesInCrosshair(Player player, double maxDistance, double angleThreshold) {
        List<LivingEntity> result = new ArrayList<>();
        Level level = player.getCommandSenderWorld();
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getViewVector(1.0F);
        double cosLimit = Math.cos(angleThreshold);
        Vec3 reach = eyePos.add(lookVec.scale(maxDistance));
        double pad = maxDistance * Math.sin(angleThreshold) + 1.0;
        AABB area = new AABB(
                Math.min(eyePos.x, reach.x) - pad, Math.min(eyePos.y, reach.y) - pad, Math.min(eyePos.z, reach.z) - pad,
                Math.max(eyePos.x, reach.x) + pad, Math.max(eyePos.y, reach.y) + pad, Math.max(eyePos.z, reach.z) + pad);
        Entity vehicle = player.getVehicle();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive())) {
            if (target == vehicle) {
                continue;
            }
            if (!player.getPassengers().isEmpty() && player.getPassengers().contains(target)) {
                continue;
            }
            Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
            Vec3 toTarget = targetPos.subtract(eyePos);
            double distance = toTarget.length();
            if (distance <= 0.0 || distance > maxDistance) {
                continue;
            }
            if (lookVec.dot(toTarget.scale(1.0 / distance)) < cosLimit) {
                continue;
            }
            ClipContext clipContext = new ClipContext(eyePos, targetPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
            HitResult hitResult = level.clip(clipContext);
            if (hitResult.getType() == HitResult.Type.MISS
                    || eyePos.distanceTo(hitResult.getLocation()) >= distance - 0.1) {
                result.add(target);
            }
        }
        return result;
    }

    public static void OblivionEmeraldToolDestroySingleBlock(ServerLevel level, BlockPos pos, BlockState state,
                                                              ItemStack stack, ServerPlayer player) {
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, null, stack);
        for (ItemStack drop : drops) {
            Block.popResource(level, pos, drop);
        }
        int exp = state.getExpDrop(level, pos, null, player, stack);
        if (exp > 0) {
            ExperienceOrb.award(level, Vec3.atCenterOf(pos), exp);
        }
        level.removeBlock(pos, false);
        Vec3 offset = new Vec3(-0.005, 0, 0);
        ParticleUtils.round_plane(level, ParticleTypes.END_ROD, pos.getCenter(), 0.25, 6, offset, 0.2, true);
        level.playSound(null, pos, state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (stack.getDamageValue() > 1000) {
            ItemUtils.subDamageValue(stack, 20);
            return;
        }
        if (stack.getDamageValue() <= 0) {
            return;
        }
        ItemStack offhand = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND);
        ItemStack[] armor = {
                player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD),
                player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST),
                player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS),
                player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET)
        };
        if (RandomUtils.nextBoolean()) {
            ItemUtils.subDamageValue(stack, 2);
        } else {
            stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        }
        if (offhand.is(ModTags.OBLIVION_EMERALD_TOOLS)) {
            ItemUtils.subDamageValue(offhand, 20);
        } else if (offhand.is(ModTags.VOID_EMERALD_TOOLS) || offhand.is(ModTags.VOID_EMERALD_ARMOR)) {
            ItemUtils.subDamageValue(offhand, 100);
        }
        for (ItemStack piece : armor) {
            if (piece.is(ModTags.VOID_EMERALD_ARMOR)) {
                ItemUtils.subDamageValue(piece, 100);
            }
        }
    }

    private static final class Laser {
        private static final int FALL_TICKS = 6;
        private static final double SPAWN_HEIGHT = 12.0;
        private static final double BEAM_HALF = 1.2;
        private static final DustParticleOptions BEAM_DUST = new DustParticleOptions(new Vector3f(0.62F, 0.12F, 0.95F), 1.15F);
        private static final DustParticleOptions CORE_DUST = new DustParticleOptions(new Vector3f(0.86F, 0.74F, 1.0F), 0.85F);

        private Laser() {
        }

        private static void strike(ServerLevel level, Player caster, LivingEntity target) {
            ServerPlayer viewer = caster instanceof ServerPlayer serverPlayer ? serverPlayer : null;
            double x = target.getX();
            double z = target.getZ();
            double topY = target.getY() + target.getBbHeight();
            double startY = topY + SPAWN_HEIGHT;
            for (int step = 1; step <= FALL_TICKS; step++) {
                int current = step;
                EmeraldCraft.queueServerWork(step, () -> {
                    if (level.isClientSide() || !level.isLoaded(BlockPos.containing(x, topY, z))) {
                        return;
                    }
                    double progress = current / (double) FALL_TICKS;
                    double headY = startY - (startY - topY) * progress;
                    double midY = headY + BEAM_HALF;
                    send(level, viewer, BEAM_DUST, x, midY, z, 14, 0.09, BEAM_HALF, 0.09, 0.0);
                    send(level, viewer, CORE_DUST, x, midY, z, 10, 0.035, BEAM_HALF, 0.035, 0.0);
                    send(level, viewer, ParticleTypes.END_ROD, x, headY, z, 4, 0.06, 0.05, 0.06, 0.01);
                    send(level, viewer, ParticleTypes.ELECTRIC_SPARK, x, headY, z, 3, 0.25, 0.08, 0.25, 0.02);
                    if (current == FALL_TICKS) {
                        send(level, viewer, ParticleTypes.FLASH, x, topY, z, 1, 0.0, 0.0, 0.0, 0.0);
                        send(level, viewer, BEAM_DUST, x, topY, z, 20, 0.75, 0.10, 0.75, 0.02);
                        send(level, viewer, ParticleTypes.END_ROD, x, topY, z, 16, 0.55, 0.12, 0.55, 0.20);
                        send(level, viewer, ParticleTypes.REVERSE_PORTAL, x, topY, z, 10, 0.55, 0.40, 0.55, 0.05);
                    }
                });
            }
        }

        private static void send(ServerLevel level, ServerPlayer viewer, ParticleOptions type, double x, double y, double z,
                                 int count, double dx, double dy, double dz, double speed) {
            if (viewer != null) {
                level.sendParticles(viewer, type, true, x, y, z, count, dx, dy, dz, speed);
            } else {
                level.sendParticles(type, x, y, z, count, dx, dy, dz, speed);
            }
        }
    }
}
