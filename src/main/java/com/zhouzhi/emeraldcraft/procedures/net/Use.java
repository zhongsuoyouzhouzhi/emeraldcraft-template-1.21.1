package com.zhouzhi.emeraldcraft.procedures.net;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.*;
import com.zhouzhi.emeraldcraft.procedures.compress.MobEffectALL;
import com.zhouzhi.emeraldcraft.procedures.compress.PushAway;
import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

import static com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse.CuriosAPI.hasCurios;
import static com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse.Effect.round_plane;

public class Use {

    /**
     * 该方法用于减少物品损耗值。
     *
     * @param stack 目标物品
     * @param value 减少值
     */
    public static void subDamageValue(ItemStack stack, int value) {
        if (stack.getDamageValue() > value) stack.setDamageValue(stack.getDamageValue() - value);
        else stack.setDamageValue(0);
    }

    public static class Render {
        public static boolean isBlocking(@NotNull Player player, ItemStack renderItem, Holder<Item> item) {
            KeyMapping useKey = Minecraft.getInstance().options.keyUse;
            if (useKey.isDown()) {
                ItemStack main = player.getMainHandItem();
                ItemStack off = player.getOffhandItem();
                return (main == renderItem && main.is(item) && renderItem == player.getUseItem())
                        || (off == renderItem && off.is(item) && renderItem == player.getUseItem());
            }
            return false;
        }

        public static void render(ItemDisplayContext context, PoseStack poseStack) {
            if (context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(10F));
                poseStack.translate(0.1F, -0.25F, -0.05F);
            } else if (context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
                poseStack.mulPose(Axis.ZN.rotationDegrees(10F));
                poseStack.translate(-0.1F, -0.25F, -0.05F);
            } else if (context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(30.0F));
                poseStack.mulPose(Axis.YP.rotationDegrees(60.0F));
                poseStack.translate(-0.2F, 0.2F, -0.1F);
                poseStack.scale(1.05F, 1.05F, 1.05F);
            } else if (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
                poseStack.mulPose(Axis.ZN.rotationDegrees(30.0F));
                poseStack.mulPose(Axis.YN.rotationDegrees(60.0F));
                poseStack.translate(0.2F, 0.2F, -0.1F);
                poseStack.scale(1.05F, 1.05F, 1.05F);
            }
        }
    }

    public static class ChooseEntity {
        /**
         * 获取眼前固定矩形范围内的所有生物
         *
         * @param source 源实体
         * @param width  宽度（左右）
         * @param height 高度（上下）
         * @param depth  矩度（前后）
         * @return 范围内的生物列表
         */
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
                    e -> e != source && e.isAlive());
            List<LivingEntity> result = new ArrayList<>();
            Vec3 eyePos = source.getEyePosition();
            for (LivingEntity target : candidates) {
                Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
                Vec3 delta = targetPos.subtract(eyePos);
                double localZ = delta.dot(forward);
                double localX = delta.dot(right);
                double localY = delta.dot(up);
                if (localZ > 0 && localZ <= depth) {
                    if (Math.abs(localX) <= width / 2.0) {
                        if (Math.abs(localY) <= height / 2.0) {
                            result.add(target);
                        }
                    }
                }
            }
            return result;
        }
    }

    public static void EmeraldSwordHitLivingThings(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 40, 1, false, true));
    }

    public static void EmeraldSwordT2HitLivingThings(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 50, 2, false, true));
    }

    public static void EmeraldSwordT3HitLivingThings(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 60, 3, false, true));
    }

    public static void IronSwordHitLivingThings(LivingEntity entity, LivingEntity source) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 20, 0, false, true));
        if (source.getHealth() < source.getMaxHealth()) {
            source.setHealth(source.getHealth() + 1f);
        } else {
            source.setHealth(source.getMaxHealth());
        }
    }

    public static void IronSwordT2HitLivingThings(LivingEntity entity, LivingEntity source) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.SUPPRESS, 40, 1, false, true));
        if (source.getHealth() < source.getMaxHealth()) {
            source.setHealth(source.getHealth() + 2f);
        } else {
            source.setHealth(source.getMaxHealth());
        }
    }

    public static void IronToolBeingDamagedPerTick(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (entity != null) {
            if (itemstack.getDamageValue() != 0 && !world.isClientSide()) {
                if (entity instanceof Player _player && !(_player.getCooldowns().isOnCooldown(itemstack.getItem()))) {
                    subDamageValue(itemstack, 15);
                    _player.getCooldowns().addCooldown(itemstack.getItem(), 100);
                }
            }
        }
    }

    public static void RefinedEmeraldT3ToolIsBeingDamagedPerTick(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (entity != null) {
            if (itemstack.getDamageValue() != 0 && !world.isClientSide()) {
                if (entity instanceof Player _player && !(_player.getCooldowns().isOnCooldown(itemstack.getItem()))) {
                    subDamageValue(itemstack, 100);
                    _player.getCooldowns().addCooldown(itemstack.getItem(), 20);
                }
            }
        }
    }

    public static void SkyFillingBladeSpecialSkill2(Entity sourceEntity, float damage, double radius) {
        if (sourceEntity == null || sourceEntity.getCommandSenderWorld().isClientSide()) {
            return;
        }
        Level level = sourceEntity.getCommandSenderWorld();
        AABB area = new AABB(
                sourceEntity.getX() - radius, sourceEntity.getY() - radius, sourceEntity.getZ() - radius,
                sourceEntity.getX() + radius, sourceEntity.getY() + radius, sourceEntity.getZ() + radius
        );
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (target == sourceEntity) {
                continue;
            }
            spawnLightningAtEntity(target);
            if (damage > 0) {
                target.hurt(level.damageSources().magic(), damage);
                if (sourceEntity instanceof Player) {
                    target.hurt(level.damageSources().playerAttack((Player) sourceEntity), damage);
                } else if (sourceEntity instanceof LivingEntity) {
                    target.hurt(level.damageSources().mobAttack((LivingEntity) sourceEntity), damage);
                }
            }
        }
        spawnLightningAtPosition(level, sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ());
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null,
                    sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ(),
                    net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER,
                    net.minecraft.sounds.SoundSource.WEATHER,
                    5.0F, 1.0F
            );

            serverLevel.playSound(null,
                    sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ(),
                    net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_IMPACT,
                    net.minecraft.sounds.SoundSource.WEATHER,
                    1.0F, 1.0F
            );
        }
    }

    private static void spawnLightningAtEntity(LivingEntity entity) {
        if (entity.getCommandSenderWorld() instanceof ServerLevel serverLevel) {
            LightningBolt lightning = new LightningBolt(
                    net.minecraft.world.entity.EntityType.LIGHTNING_BOLT,
                    serverLevel
            );
            lightning.moveTo(entity.getX(), entity.getY(), entity.getZ());
            lightning.setVisualOnly(false);
            lightning.setCause(entity instanceof Player ? (ServerPlayer) entity : null);
            serverLevel.addFreshEntity(lightning);
        }
    }

    private static void spawnLightningAtPosition(Level level, double x, double y, double z) {
        if (level instanceof ServerLevel serverLevel) {
            LightningBolt lightning = new LightningBolt(
                    net.minecraft.world.entity.EntityType.LIGHTNING_BOLT,
                    serverLevel
            );

            lightning.moveTo(x, y, z);
            lightning.setVisualOnly(true); // 中心雷电设为仅视觉效果

            serverLevel.addFreshEntity(lightning);
        }
    }

    public static void VoidEmeraldSwordHitLivingThings(ItemStack itemstack, LivingEntity entity, LivingEntity source) {
        if (source instanceof Player _player && !(_player.getCooldowns().isOnCooldown(itemstack.getItem()))) {
            // 性能：直接用 Set.contains，不再把标签集合复制成数组
            if (entity.getTags().contains("void")) {
                return;
            }
            entity.addTag("void");
        }
    }

    public static void VoidEmeraldSwordRight_clickOnAir(ItemStack stack, Player source, Level world) {
        if (TagChange.getOrCreateComponent(stack, "Void_Open", true)) {
            if (world instanceof ServerLevel serverLevel) {
                for (Entity entity : serverLevel.getAllEntities()) {
                    if (entity == source || entity.getUUID().equals(source.getUUID())) continue;
                    if (entity == source.getVehicle() || source.getPassengers().contains(entity)) continue;
                    if (entity.getTags().contains("void")) {
                        boolean A, B, C;
                        A = entity.isSilent();
                        B = entity.isInvisible();
                        C = entity.isInvulnerable();
                        entity.setInvisible(true);//隐身嗷
                        entity.setInvulnerable(false);//别给我无敌嗷
                        entity.setSilent(true);
                        killEntity(entity, source);
                        entity.removeTag("void");
                        if (entity.getType().equals(EntityType.ENDER_DRAGON)) {
                            entity.setSilent(A);
                            entity.setInvisible(B);
                            entity.setInvulnerable(C);
                            continue;
                        }
                        serverLevel.sendParticles(
                                ParticleTypes.END_ROD,
                                entity.getX(), entity.getY(), entity.getZ(),
                                64,
                                0.5, 0.5, 0.5,
                                0
                        );
                        entity.setSilent(A);
                        entity.setInvisible(B);
                        entity.setInvulnerable(C);
                    }
                }
                if (!SimpleUse.GameTypeGetter.isCreativeOrSpectator(source)) {
                    stack.hurtAndBreak(2, serverLevel, null, _k -> {
                    });
                }
                source.getCooldowns().addCooldown(stack.getItem(), 200);
            }
        }
    }

    public static void killEntity(Entity entity, LivingEntity source) {
        if (entity.level().isClientSide()) return;
        if (entity == source || entity.getUUID().equals(source.getUUID())) return;
        float damage = Float.MAX_VALUE;
        if (entity instanceof LivingEntity livingEntity) {
            DamageSource mobAttack = livingEntity.damageSources().mobAttack(source);
            boolean notPlayer = !(livingEntity instanceof Player);
            livingEntity.hurt(mobAttack, damage);
            if (notPlayer)
                livingEntity.setHealth(0);
            livingEntity.hurt(mobAttack, damage);
            if (notPlayer)
                livingEntity.die(mobAttack);
            if (livingEntity.getHealth() > 0f)
                livingEntity.hurt(new DamageSource(
                        source.level().registryAccess()
                                .registryOrThrow(Registries.DAMAGE_TYPE)
                                .getHolderOrThrow(ModDamageTypes.EMERALD_RADIATION),
                        source
                ), damage);
            if (notPlayer && !TagChange.getOrCreateComponent(livingEntity, "ShouldBeKilled", false)) {
                TagChange.saveComponent(livingEntity, "ShouldBeKilled", true);
            }
            if (notPlayer && livingEntity.isAlive()) {
                EntityTeleportEvent teleportEvent = new EntityTeleportEvent(
                        livingEntity,
                        livingEntity.getX(),
                        livingEntity.level().getMinBuildHeight() - 200.0,
                        livingEntity.getZ()
                );
                if (!NeoForge.EVENT_BUS.post(teleportEvent).isCanceled()) {
                    livingEntity.teleportTo(
                            teleportEvent.getTargetX(),
                            teleportEvent.getTargetY(),
                            teleportEvent.getTargetZ()
                    );
                }
            }
        } else entity.kill();
    }

    public static void VoidEmeraldArmorPerTick(Level world, Player player, ItemStack stack) {
        int van = SimpleUse.VoidArmorNumber(player);
        if (van == 4) {
            if (TagChange.getOrCreateComponent(stack, "Void", false)) {
                MobEffectInstance[] effectInstances = new MobEffectInstance[]{
                        new MobEffectInstance(ModMobEffects.VOID, 5, 5, false, false),
                };
                MobEffectALL.execute(world, effectInstances, player);

                PushAway.executeWhen(world, player, player.getX(), player.getY(), player.getZ(), 3.5, entity ->
                        entity.getType().equals(EntityType.ARROW) ||
                                entity.getType().equals(EntityType.ENDER_PEARL) ||
                                entity.getType().equals(EntityType.SHULKER_BULLET) ||
                                entity.getType().equals(EntityType.POTION) ||
                                entity.getType().is(EntityTypeTags.IMPACT_PROJECTILES) ||
                                entity.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE) ||
                                entity.getType().equals(ModEntities.EMERALD_PROJECTILE.get())
                );
            } else if (player.isInWaterRainOrBubble()) {
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (EquipmentSlot slot : slots) {
                    ItemStack itemstack = player.getItemBySlot(slot);
                    subDamageValue(itemstack, 1);
                }
            }
        }
    }

    public static class EntityPause {
        /**
         * 暂停生物
         *
         * @param level  中心所在level
         * @param center 中心位置
         * @param radius 正方形半径
         * @param time   需要暂停的时间
         */
        public static void pauseEntities(Level level, Vec3 center, double radius, int time) {
            if (level.isClientSide()) return;
            long currentTick = level.getGameTime();
            AABB aabb = new AABB(center.x - radius, center.y - radius, center.z - radius,
                    center.x + radius, center.y + radius, center.z + radius);
            List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, aabb);
            for (LivingEntity entity : entities) {
                if (entity instanceof Player) continue;
                if (level instanceof ServerLevel serverLevel) {
                    Brain<?> brain = entity.getBrain();
                    ((Brain<LivingEntity>) brain).stopAll(serverLevel, entity);
                    brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
                    brain.eraseMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
                    brain.eraseMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
                    brain.eraseMemory(MemoryModuleType.ANGRY_AT);

                    // 整个特效哈哈哈哈哈
                    serverLevel.sendParticles(ParticleTypes.ITEM_SLIME,
                            entity.getX(), entity.getY() + 0.5, entity.getZ(),
                            16,
                            0.5, 1, 0.5,
                            0.5);
                }

                entity.setNoActionTime(time * 20);
                entity.setDeltaMovement(Vec3.ZERO);
                entity.setNoGravity(true);
                TagChange.getOrCreateComponent(entity, "PausedByGenesisEmeraldSword", true);
                TagChange.saveComponent(entity, "PausedByGenesisEmeraldSword", true);
                TagChange.getOrCreateComponent(entity, "PausedStartTickByGenesisEmeraldSword", currentTick);
                TagChange.saveComponent(entity, "PausedStartTickByGenesisEmeraldSword", currentTick);
            }
        }

        /**
         * 推进单个被暂停生物的暂停状态
         *
         * @param level        该生物所在level
         * @param livingEntity 需要处理的生物
         * @param currentTick  当前游戏刻
         * @param time         需要暂停的时间（秒）
         */
        public static void tickPausedEntity(ServerLevel level, LivingEntity livingEntity, long currentTick, int time) {
            if (livingEntity instanceof Player) return;
            long startTick = TagChange.getOrCreateComponent(livingEntity, "PausedStartTickByGenesisEmeraldSword", currentTick);
            if (currentTick - startTick >= (long) time * 20) {
                livingEntity.setNoActionTime(0);
                livingEntity.setNoGravity(false);
                TagChange.saveComponent(livingEntity, "PausedByGenesisEmeraldSword", false);
                TagChange.saveComponent(livingEntity, "PausedStartTickByGenesisEmeraldSword", 0);
                return;
            }
            livingEntity.setDeltaMovement(Vec3.ZERO);
            Brain<?> brain = livingEntity.getBrain();
            ((Brain<LivingEntity>) brain).stopAll(level, livingEntity);
            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            brain.eraseMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
            brain.eraseMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
            brain.eraseMemory(MemoryModuleType.ANGRY_AT);
        }

        /**
         * 检查生物是否被暂停
         *
         * @param entity 需要检测的生物
         */
        public static boolean isPaused(LivingEntity entity) {
            return TagChange.getOrCreateComponent(entity, "PausedByGenesisEmeraldSword", false);
        }
    }

    public static int OblivionEmeraldSwordRight_click(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return 0;
        List<LivingEntity> targets = getEntitiesInCrosshair(player, 64, Math.PI / 6);
        if (targets.isEmpty()) return 0;
        int count = 0;
        for (LivingEntity entity : targets) {
            boolean a, b, c;
            a = entity.isSilent();
            b = entity.isInvisible();
            c = entity.isInvulnerable();
            entity.setSilent(true);//你得禁音不然吵
            entity.setInvisible(true);//得隐身啊
            entity.setInvulnerable(false);//不能无敌啊，无敌那不白写下面一段了
            killEntity(entity, player);
            count++;
            if (!entity.getType().equals(EntityType.ENDER_DRAGON)) {
                Laser.strike(serverLevel, player, entity);
                serverLevel.sendParticles(
                        ParticleTypes.END_ROD,
                        entity.getX(), entity.getY(), entity.getZ(),
                        128,
                        0.5, 0.5, 0.5,
                        0.25
                );
            }
            entity.setSilent(a);
            entity.setInvisible(b);
            entity.setInvulnerable(c);
        }
        return count;
    }

    private static List<LivingEntity> getEntitiesInCrosshair(Player player, double maxDistance, double angleThreshold) { //获取视野内生物
        List<LivingEntity> result = new ArrayList<>();
        Level level = player.getCommandSenderWorld();
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getViewVector(1.0F);
        double cosLimit = Math.cos(angleThreshold);
        Vec3 reach = eyePos.add(lookVec.scale(maxDistance));
        double pad = maxDistance * Math.sin(angleThreshold) + 1.0;
        AABB area = new AABB(
                Math.min(eyePos.x, reach.x) - pad, Math.min(eyePos.y, reach.y) - pad, Math.min(eyePos.z, reach.z) - pad,
                Math.max(eyePos.x, reach.x) + pad, Math.max(eyePos.y, reach.y) + pad, Math.max(eyePos.z, reach.z) + pad
        );
        Entity vehicle = player.getVehicle();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
            if (target == vehicle) continue;
            if (!player.getPassengers().isEmpty() && player.getPassengers().contains(target)) continue;
            Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
            Vec3 toTarget = targetPos.subtract(eyePos);
            double distance = toTarget.length();
            if (distance <= 0.0 || distance > maxDistance) continue;
            if (lookVec.dot(toTarget.scale(1.0 / distance)) < cosLimit) continue;
            ClipContext clipContext = new ClipContext(eyePos, targetPos,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
            var hitResult = level.clip(clipContext);
            if (hitResult.getType() == HitResult.Type.MISS) {
                result.add(target);
            } else {
                double hitDist = eyePos.distanceTo(hitResult.getLocation());
                if (hitDist >= distance - 0.1) {
                    result.add(target);
                }
            }
        }
        return result;
    }

    public static final class Laser {
        private static final int FALL_TICKS = 6;
        private static final double SPAWN_HEIGHT = 12.0;
        private static final double BEAM_HALF = 1.2;
        private static final DustParticleOptions BEAM_DUST =
                new DustParticleOptions(new Vector3f(0.62F, 0.12F, 0.95F), 1.15F);
        private static final DustParticleOptions CORE_DUST =
                new DustParticleOptions(new Vector3f(0.86F, 0.74F, 1.0F), 0.85F);

        private Laser() {
        }

        public static void strike(ServerLevel level, Player caster, LivingEntity target) {
            final ServerPlayer viewer = caster instanceof ServerPlayer serverPlayer ? serverPlayer : null;
            final double x = target.getX();
            final double z = target.getZ();
            final double topY = target.getY() + target.getBbHeight();
            final double startY = topY + SPAWN_HEIGHT;
            for (int step = 1; step <= FALL_TICKS; step++) {
                final int current = step;
                EmeraldCraft.queueServerWork(step, () -> {
                    if (level.isClientSide() || !level.isLoaded(BlockPos.containing(x, topY, z))) return;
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

        private static void send(ServerLevel level, ServerPlayer viewer, ParticleOptions type,
                                 double x, double y, double z, int count,
                                 double dx, double dy, double dz, double speed) {
            if (viewer != null) {
                level.sendParticles(viewer, type, true, x, y, z, count, dx, dy, dz, speed);
            } else {
                level.sendParticles(type, x, y, z, count, dx, dy, dz, speed);
            }
        }
    }

    public static boolean InfernoEmeraldSwordSpecialSkill(Level level, Player player) {
        if (level.isClientSide()) { //一堆杂七杂八的判断
            return false;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(ModItems.INFERNO_EMERALD_SWORD.asItem())) {
            return false;
        }

        Vec3 center = player.position().add(0, 1, 0); //中心获取
        AABB aabb = AABB.ofSize(center, 8, 2, 8);

        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, aabb, e -> e != player && !e.isInvulnerable()); //伤害部分
        for (LivingEntity target : targets) {
            target.igniteForSeconds(6);
            target.hurt(target.damageSources().inFire(), 40);
        }

        for (double r = 0.5; r <= 4.5; r += 0.5) { //特效部分
            int points = (int) (2 * Math.PI * r * 2);
            if (points < 10) points = 10;

            for (int i = 0; i < points; i++) {
                double theta = 2 * Math.PI * i / points;
                double x = center.x + r * Math.cos(theta);
                double z = center.z + r * Math.sin(theta);
                double y = center.y + (level.random.nextDouble() - 0.5) * 0.4;

                double vx = Math.cos(theta) * 0.5;
                double vz = Math.sin(theta) * 0.5;
                double vy = (level.random.nextDouble() - 0.5) * 0.25;

                serverLevel.sendParticles(
                        ParticleTypes.FLAME,
                        x, y, z,
                        0,
                        vx, vy, vz,
                        0.2); //火焰
                if (r % 1.0 == 0) {
                    serverLevel.sendParticles(
                            ParticleTypes.SMOKE,
                            x, y - 0.2, z,
                            0,
                            vx * 0.4, vy * 0.4, vz * 0.4,
                            0.3
                    ); //烟雾(这不仔细看特马压根看不见啊)
                }
            }
        }

        return !targets.isEmpty();
    }

    public static void OblivionEmeraldToolDestroySingleBlock(ServerLevel level, BlockPos pos, BlockState state, ItemStack stack, ServerPlayer player) {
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
        round_plane(
                level,
                ParticleTypes.END_ROD,
                pos.getCenter(),
                0.25,
                6,
                offset,
                0.2,
                true
        );
        level.playSound(null, pos, state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1.0F, 1.0F);

        if (stack.getDamageValue() > 1000) {
            subDamageValue(stack, 20);
        } else if (stack.getDamageValue() > 0) {
            ItemStack offhand_itemstack = player.getItemBySlot(EquipmentSlot.OFFHAND);
            ItemStack[] aaaa = {
                    player.getItemBySlot(EquipmentSlot.HEAD),
                    player.getItemBySlot(EquipmentSlot.CHEST),
                    player.getItemBySlot(EquipmentSlot.LEGS),
                    player.getItemBySlot(EquipmentSlot.FEET)
            };
            if (SimpleUse.Random_static.nextBoolean()) {
                subDamageValue(stack, 2);
            } else {
                stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
            if (offhand_itemstack.is(ModTags.OBLIVION_EMERALD_TOOLS)) {
                subDamageValue(offhand_itemstack, 20);
            } else if (offhand_itemstack.is(ModTags.VOID_EMERALD_TOOLS) || offhand_itemstack.is(ModTags.VOID_EMERALD_ARMOR)) {
                subDamageValue(offhand_itemstack, 100);
            }
            for (ItemStack a : aaaa) {
                if (a.is(ModTags.VOID_EMERALD_ARMOR)) {
                    subDamageValue(a, 100);
                }
            }
        }
    }

    public static void blood_boilBrand(Level level, LivingEntity target, LivingEntity sourceEntity, float damageRatio) {
        int Blood_boil_Brand = TagChange.getOrCreateComponent(target, "Blood-boil Brand", 0);
        TagChange.saveComponent(target, "Blood-boil Brand", ++Blood_boil_Brand);
        if (Blood_boil_Brand >= 3) {
            TagChange.saveComponent(target, "Blood-boil Brand", 0);
            float k = damageRatio;
            if (k < 1F)
                k = 1F;
            if (hasCurios(sourceEntity, ModItems.INFERNO_EMERALD.get())) {
                k += 0.5F;
            }
            target.hurt(new DamageSource(
                    level.registryAccess()
                            .registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(ModDamageTypes.EMERALD_RADIATION),
                    sourceEntity
            ), 0.5F * k * (target.getMaxHealth() - target.getHealth()));
            MobEffectInstance[] effects = new MobEffectInstance[]{
                    new MobEffectInstance(MobEffects.WEAKNESS, 80, 7, false, true),
                    new MobEffectInstance(MobEffects.BLINDNESS, 80, 4, false, true),
            };
            MobEffectALL.execute(target.getCommandSenderWorld(), effects, target);
            if (level instanceof ServerLevel serverLevel && !serverLevel.isClientSide()) {
                double x = target.getX();
                double y = target.getY();
                double z = target.getZ();
                serverLevel.sendParticles(ParticleTypes.LAVA, x, y, z, 256, 0, 0.2, 0, 3);
            }
        }
    }
}
