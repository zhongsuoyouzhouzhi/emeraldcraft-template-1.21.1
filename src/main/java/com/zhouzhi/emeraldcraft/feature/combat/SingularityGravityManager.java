package com.zhouzhi.emeraldcraft.feature.combat;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.BalanceConfig;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class SingularityGravityManager {
    private static final List<GravityField> FIELDS = new ArrayList<>();
    private static final double PICK_RADIUS = 6.0D;
    private static final int PICK_LIMIT = 16;

    private SingularityGravityManager() {
    }

    public static void tryActivate(Player player, ItemStack stack) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (player.isShiftKeyDown() && stack.is(ModTags.SINGULARITY_EMERALD_TOOLS)) {
            boolean enabled = !ComponentData.getOrCreateComponent(stack, "Scope", false);
            ComponentData.saveComponent(stack, "Scope", enabled);
            player.getCooldowns().addCooldown(stack.getItem(), 10);
            MessageUtils.sendSkillState(player, enabled);
            return;
        }
        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return;
        }
        boolean activated = false;
        if (stack.is(ModItems.SINGULARITY_EMERALD_SWORD.get())) {
            activated = gravitySlash(level, player);
            finish(level, player, stack, 120, 15, activated);
        } else if (stack.is(ModItems.SINGULARITY_EMERALD_AXE.get())) {
            activated = gravityCrush(level, player);
            finish(level, player, stack, 140, 18, activated);
        } else if (stack.is(ModItems.SINGULARITY_EMERALD_PICKAXE.get())) {
            activated = veinPull(level, player, stack);
            finish(level, player, stack, 160, 10, activated);
        } else if (stack.is(ModItems.SINGULARITY_EMERALD_SHOVEL.get())) {
            activated = sandVortex(level, player);
            finish(level, player, stack, 140, 15, activated);
        } else if (stack.is(ModItems.SINGULARITY_EMERALD_HOE.get())) {
            activated = harvestPull(level, player);
            finish(level, player, stack, 120, 8, activated);
        }
    }

    private static void finish(ServerLevel level, Player player, ItemStack stack, int cooldown, int durabilityCost, boolean activated) {
        if (!activated) {
            return;
        }
        double setFactor = ArmorUtils.SingularityArmorNumber(player) >= 2 ? 0.9D : 1.0D;
        int scaledCooldown = Math.max(1, (int) Math.round(cooldown * BalanceConfig.SINGULARITY_SKILL_COOLDOWN_MULTIPLIER.get() * setFactor));
        player.getCooldowns().addCooldown(stack.getItem(), scaledCooldown);
        if (!player.isCreative() && !player.isSpectator()) {
            int cost = (int) Math.round(durabilityCost * BalanceConfig.SINGULARITY_SKILL_DURABILITY_MULTIPLIER.get());
            if (cost > 0) {
                stack.hurtAndBreak(cost, level, player, item -> {
                });
            }
        }
    }

    private static boolean gravitySlash(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        List<LivingEntity> targets = coneTargets(level, player, eye, look, 12.0D, Math.cos(Math.toRadians(30.0D)));
        for (LivingEntity target : targets) {
            Vec3 center = player.getBoundingBox().getCenter();
            Vec3 delta = center.subtract(target.getBoundingBox().getCenter());
            if (delta.lengthSqr() > 1.0E-4D) {
                Vec3 pull = delta.normalize().scale(Math.min(0.9D, 0.35D + delta.length() * 0.04D));
                target.setDeltaMovement(target.getDeltaMovement().add(pull));
                target.hasImpulse = true;
            }
            target.hurt(level.damageSources().playerAttack(player), 35.0F);
        }
        for (int i = 1; i <= 12; i++) {
            Vec3 p = eye.add(look.scale(i));
            level.sendParticles(ParticleTypes.PORTAL, p.x, p.y, p.z, 3, 0.2D, 0.2D, 0.2D, 0.02D);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.5F, 0.8F);
        return true;
    }

    private static boolean gravityCrush(ServerLevel level, Player player) {
        Vec3 town = lineEnd(level, player, 10.0D);
        pullToward(level, player, town, 7.0D, 0.35D, 1.0D);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, town.x, town.y, town.z, 24, 1.2D, 1.2D, 1.2D, 0.1D);
        level.playSound(null, town.x, town.y, town.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.5F, 0.8F);
        EmeraldCraft.queueServerWork(5, () -> {
            if (!level.isLoaded(BlockPos.containing(town))) {
                return;
            }
            for (LivingEntity target : livingInRadius(level, player, town, 5.5D)) {
                Vec3 away = target.position().subtract(town);
                if (away.lengthSqr() > 1.0E-4D) {
                    target.setDeltaMovement(target.getDeltaMovement().add(away.normalize().scale(0.35D)));
                }
                target.hurt(level.damageSources().playerAttack(player), 45.0F);
            }
            level.sendParticles(ParticleTypes.EXPLOSION, town.x, town.y, town.z, 4, 1.0D, 0.5D, 1.0D, 0.1D);
        });
        return true;
    }

    private static boolean veinPull(ServerLevel level, Player player, ItemStack stack) {
        BlockHitResult hit = level.clip(new ClipContext(player.getEyePosition(), player.getEyePosition().add(player.getLookAngle().scale(9.0D)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockPos origin = hit.getBlockPos();
        BlockState originState = level.getBlockState(origin);
        if (originState.isAir() || originState.getFluidState().isEmpty() == false || originState.getDestroySpeed(level, origin) < 0.0F) {
            return false;
        }
        Block targetBlock = originState.getBlock();
        List<BlockPos> found = new ArrayList<>();
        List<BlockPos> frontier = new ArrayList<>();
        frontier.add(origin);
        while (!frontier.isEmpty() && found.size() < PICK_LIMIT) {
            BlockPos pos = frontier.remove(0);
            if (found.contains(pos) || distanceSqr(pos, origin) > PICK_RADIUS * PICK_RADIUS) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.is(targetBlock) || state.isAir() || !state.getFluidState().isEmpty() || state.getDestroySpeed(level, pos) < 0.0F) {
                continue;
            }
            found.add(pos);
            frontier.add(pos.above());
            frontier.add(pos.below());
            frontier.add(pos.north());
            frontier.add(pos.south());
            frontier.add(pos.east());
            frontier.add(pos.west());
        }
        for (BlockPos pos : found) {
            level.destroyBlock(pos, true, player);
        }
        magnetDrops(level, player, 12.0D, 0.8D);
        level.sendParticles(ParticleTypes.PORTAL, origin.getX() + 0.5D, origin.getY() + 0.5D, origin.getZ() + 0.5D, 20, 1.0D, 1.0D, 1.0D, 0.1D);
        level.playSound(null, origin.getX() + 0.5D, origin.getY() + 0.5D, origin.getZ() + 0.5D, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.2F, 0.8F);
        return !found.isEmpty();
    }

    private static boolean sandVortex(ServerLevel level, Player player) {
        Vec3 center = groundTarget(level, player, 12.0D);
        FIELDS.add(new GravityField(level, player.getUUID(), center, 6.0D, 40, 30.0F));
        level.playSound(null, center.x, center.y, center.z, SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 1.5F, 0.6F);
        return true;
    }

    private static boolean harvestPull(ServerLevel level, Player player) {
        BlockPos center = player.blockPosition();
        int radius = 5;
        int harvested = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -2, -radius), center.offset(radius, 2, radius))) {
            BlockState state = level.getBlockState(pos);
            boolean mature = state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)
                    || state.getBlock() instanceof NetherWartBlock && state.hasProperty(BlockStateProperties.AGE_3) && state.getValue(BlockStateProperties.AGE_3) >= 3;
            if (mature) {
                level.destroyBlock(pos.immutable(), true, player);
                harvested++;
            }
        }
        magnetDrops(level, player, 12.0D, 1.2D);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 0.5D, player.getZ(), 16, 1.5D, 0.5D, 1.5D, 0.1D);
        return harvested > 0 || countDrops(level, player, 12.0D) > 0;
    }

    public static void magnetDrops(net.minecraft.world.level.Level level, Player player, double radius, double speed) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 target = player.getBoundingBox().getCenter();
        AABB area = player.getBoundingBox().inflate(radius);
        for (ItemEntity item : serverLevel.getEntitiesOfClass(ItemEntity.class, area)) {
            pullDrop(item, target, speed);
        }
        for (ExperienceOrb orb : serverLevel.getEntitiesOfClass(ExperienceOrb.class, area)) {
            pullDrop(orb, target, speed);
        }
    }

    private static void pullDrop(Entity entity, Vec3 target, double speed) {
        Vec3 delta = target.subtract(entity.position());
        double distance = delta.length();
        if (distance < 0.01D) {
            return;
        }
        double pull = speed + Math.max(0.0D, 0.15D - distance * 0.02D);
        entity.setDeltaMovement(delta.normalize().scale(pull));
        entity.hasImpulse = true;
    }

    public static int countDrops(net.minecraft.world.level.Level level, Player player, double radius) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        return serverLevel.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(radius)).size()
                + serverLevel.getEntitiesOfClass(ExperienceOrb.class, player.getBoundingBox().inflate(radius)).size();
    }

    public static void tickFields(ServerLevel level) {
        if (FIELDS.isEmpty()) {
            return;
        }
        List<GravityField> remove = new ArrayList<>();
        for (GravityField field : FIELDS) {
            if (field.level != level) {
                continue;
            }
            if (field.remainingTicks-- <= 0) {
                remove.add(field);
                continue;
            }
            Player owner = level.getPlayerByUUID(field.ownerId);
            pullToward(level, owner, field.center, field.radius, 0.25D, 0.75D, field);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, field.center.x, field.center.y, field.center.z,
                    6, field.radius * 0.35D, 0.3D, field.radius * 0.35D, 0.03D);
            if (field.remainingTicks % 10 == 0) {
                for (LivingEntity target : livingInRadius(level, owner, field.center, field.radius)) {
                    if (owner != null) {
                        target.hurt(level.damageSources().playerAttack(owner), field.damage / 4.0F);
                    }
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 30, 0, false, false));
                }
            }
        }
        FIELDS.removeAll(remove);
    }

    private static int pullToward(ServerLevel level, Player owner, Vec3 center, double radius, double minSpeed, double maxSpeed) {
        return pullToward(level, owner, center, radius, minSpeed, maxSpeed, null);
    }

    private static int pullToward(ServerLevel level, Player owner, Vec3 center, double radius, double minSpeed, double maxSpeed, GravityField field) {
        AABB area = new AABB(center.x - radius, center.y - radius, center.z - radius, center.x + radius, center.y + radius, center.z + radius);
        int count = 0;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != owner && e.isAlive() && !e.isSpectator()
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            pullEntity(entity, entity.getBoundingBox().getCenter(), center, radius, minSpeed, maxSpeed);
            count++;
        }
        for (Entity entity : level.getEntitiesOfClass(Entity.class, area,
                e -> e instanceof ItemEntity || e instanceof ExperienceOrb || e instanceof FallingBlockEntity)) {
            pullEntity(entity, entity.position(), center, radius, minSpeed, maxSpeed);
            count++;
        }
        return count;
    }

    private static void pullEntity(Entity entity, Vec3 from, Vec3 center, double radius, double minSpeed, double maxSpeed) {
        Vec3 delta = center.subtract(from);
        double distance = delta.length();
        if (distance > radius || distance < 0.01D) {
            return;
        }
        double closeness = 1.0D - distance / radius;
        double speed = minSpeed + (maxSpeed - minSpeed) * closeness * closeness;
        entity.setDeltaMovement(delta.normalize().scale(speed));
        entity.hasImpulse = true;
    }

    private static List<LivingEntity> livingInRadius(ServerLevel level, Player owner, Vec3 center, double radius) {
        AABB area = new AABB(center.x - radius, center.y - radius, center.z - radius, center.x + radius, center.y + radius, center.z + radius);
        List<LivingEntity> result = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != owner && e.isAlive() && !e.isSpectator()
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))));
        result.sort(Comparator.comparingDouble(e -> e.getBoundingBox().getCenter().distanceToSqr(center)));
        return result;
    }

    private static List<LivingEntity> coneTargets(ServerLevel level, Player owner, Vec3 eye, Vec3 look, double length, double cosHalf) {
        AABB area = new AABB(eye.x - length, eye.y - length, eye.z - length, eye.x + length, eye.y + length, eye.z + length);
        List<LivingEntity> result = new ArrayList<>();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != owner && e.isAlive() && !e.isSpectator()
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            Vec3 delta = entity.getBoundingBox().getCenter().subtract(eye);
            double distance = delta.length();
            if (distance <= length && distance > 1.0E-4D && delta.normalize().dot(look) >= cosHalf) {
                result.add(entity);
            }
        }
        return result;
    }

    private static Vec3 lineEnd(ServerLevel level, Player player, double maxDistance) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(maxDistance));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.BLOCK ? Vec3.atCenterOf(hit.getBlockPos()).add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.6D)) : end;
    }

    private static Vec3 groundTarget(ServerLevel level, Player player, double maxDistance) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(maxDistance));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.BLOCK) {
            return Vec3.atCenterOf(hit.getBlockPos()).add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.6D));
        }
        return end;
    }

    private static double distanceSqr(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();
        double dz = a.getZ() - b.getZ();
        return dx * dx + dy * dy + dz * dz;
    }

    private static final class GravityField {
        private final ServerLevel level;
        private final UUID ownerId;
        private final Vec3 center;
        private final double radius;
        private int remainingTicks;
        private final float damage;

        private GravityField(ServerLevel level, UUID ownerId, Vec3 center, double radius, int duration, float damage) {
            this.level = level;
            this.ownerId = ownerId;
            this.center = center;
            this.radius = radius;
            this.remainingTicks = duration;
            this.damage = damage;
        }
    }
}
