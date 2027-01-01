package com.zhouzhi.emeraldcraft.listening;


import com.zhouzhi.emeraldcraft.entity.ThrownInfernoEmeraldTrident;
import com.zhouzhi.emeraldcraft.feature.combat.SwordEffects;
import com.zhouzhi.emeraldcraft.init.ModDamageTypes;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.item.oblivion_emerald.OblivionEmeraldItem;
import com.zhouzhi.emeraldcraft.item.void_emerald.VoidEmeraldArmorItem;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.effect.ParticleUtils;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import com.zhouzhi.emeraldcraft.util.entity.CuriosUtils;
import com.zhouzhi.emeraldcraft.world.InfernoTerrain;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.concurrent.atomic.AtomicBoolean;

import static com.zhouzhi.emeraldcraft.util.RandomUtils.nextBoolean;
import static com.zhouzhi.emeraldcraft.util.RandomUtils.nextPercent;
import static com.zhouzhi.emeraldcraft.util.entity.CuriosUtils.hasCurios;

public class AttackListening {
    @SubscribeEvent
    public void InfernoBurstDamage(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide())
            return;
        if (event.getSource().typeHolder().is(ModDamageTypes.INFERNO_BURST))
            target.igniteForSeconds(12);
    }

    @SubscribeEvent
    public void LavaEmeraldToolAndInfernoEmeraldToolAttack(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ModItems.LAVA_EMERALD) || weapon.is(ModTags.LAVA_EMERALD_TOOLS) || weapon.is(ModItems.INFERNO_EMERALD) || weapon.is(ModTags.INFERNO_EMERALD_TOOLS)) {
                target.lavaHurt();
                if (weapon.is(ModTags.INFERNO_EMERALD_TOOLS) && hasCurios(attacker, ModItems.INFERNO_EMERALD.get())) {
                    event.setNewDamage(event.getNewDamage() * 1.5f);
                }
            }
        }
    }

    @SubscribeEvent
    public void LavaEmeraldT2ToolAttack(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ModItems.LAVA_EMERALD_T2) || weapon.is(ModTags.LAVA_EMERALD_T2_TOOLS)) {
                target.lavaHurt();
                target.setHealth(target.getHealth() - 1f);
                target.startSleeping(target.getOnPos());
            }
        }
    }

    @SubscribeEvent
    public void InfernoEmeraldSwordAttack(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ModItems.INFERNO_EMERALD_SWORD)) {
                SwordEffects.blood_boilBrand(level, target, attacker, event.getNewDamage() / event.getOriginalDamage());
            }
        }
    }

    @SubscribeEvent
    public void attackWithBlood_boilBrand(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            if (ComponentData.getOrCreateComponent(attacker, "Blood-boil Brand", 0) != 0) {
                SwordEffects.blood_boilBrand(level, attacker, target, event.getNewDamage() / event.getOriginalDamage());
            }
        }
    }

    @SubscribeEvent
    public void ThrownInfernoEmeraldTridentAttack(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        DamageSource source = event.getSource();
        if (source.is(DamageTypes.TRIDENT)) {
            if (source.getDirectEntity() instanceof ThrownInfernoEmeraldTrident trident) {
                Entity attacker = source.getEntity();
                DamageSource damageSource = new DamageSource(
                        level.registryAccess()
                                .registryOrThrow(Registries.DAMAGE_TYPE)
                                .getHolderOrThrow(ModDamageTypes.INFERNO_BURST),
                        trident,
                        attacker
                );
                if (trident.special_skill) {
                    if (level instanceof ServerLevel serverLevel) {
                        AABB aabb = new AABB(target.getX() - 5, target.getY() - 1, target.getZ() - 5, target.getX() + 5, target.getY() + 1, target.getZ() + 5);
                        serverLevel.getEntitiesOfClass(LivingEntity.class, aabb).forEach(entity -> {
                            if (entity.is(target)) {
                                if (attacker instanceof LivingEntity)
                                    SwordEffects.blood_boilBrand(level, target, (LivingEntity) attacker, 1f);
                                return;
                            }
                            if (attacker != null && entity.is(attacker))
                                return;
                            if (attacker instanceof LivingEntity living && hasCurios(living, ModItems.INFERNO_EMERALD.get())) {
                                entity.hurt(damageSource, 45F);
                                SwordEffects.blood_boilBrand(level, entity, living, 1f);
                            } else {
                                entity.hurt(damageSource, 30F);
                            }
                        });
                        // region 特效
                        Vec3 offset = new Vec3(1, 0, 0);
                        ParticleUtils.round_plane(
                                serverLevel,
                                ParticleTypes.FLAME,
                                target.position(),
                                1,
                                60,
                                offset,
                                0.5,
                                true);
                        ParticleUtils.round_plane(
                                serverLevel,
                                ParticleTypes.FLAME,
                                target.position(),
                                0.5,
                                60,
                                offset,
                                0.5,
                                true);
                        ParticleUtils.round_plane(
                                serverLevel,
                                ParticleTypes.FLAME,
                                target.position(),
                                0.25,
                                60,
                                offset,
                                0.5,
                                true);
                        ParticleUtils.round_plane(
                                serverLevel,
                                ParticleTypes.FLAME,
                                target.position(),
                                0.015625,
                                60,
                                offset,
                                0.5,
                                true);
                        // endregion
                        InfernoTerrain.convertSpecial(serverLevel, target.blockPosition());
                    }
                } else {
                    if (attacker instanceof LivingEntity living && hasCurios(living, ModItems.INFERNO_EMERALD.get())) {
                        target.hurt(damageSource, 112.5F);

                    } else {
                        target.hurt(damageSource, 75F);
                    }
                    // region 特效
                    if (level instanceof ServerLevel serverLevel) {
                        Vec3 offset = new Vec3(0, -1, 0);
                        ParticleUtils.round_plane(
                                serverLevel,
                                ParticleTypes.FLAME,
                                target.position().add(0, 2, 0),
                                0.75,
                                60,
                                offset,
                                0.125,
                                false
                        );
                    }
                    // endregion
                }
            }
        }
    }

    @SubscribeEvent
    public void LavaEmeraldArmorT2BeAttacked(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            if (ArmorUtils.LavaArmorT2Number(target) == 4) {
                attacker.hurt(attacker.damageSources().lava(), event.getNewDamage() > event.getOriginalDamage() ? event.getNewDamage() : event.getOriginalDamage() * 0.5f);
                attacker.igniteForSeconds(16);
            }
        }
    }

    @SubscribeEvent
    public void LavaEmeraldArmorT2Attack(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            if (ArmorUtils.LavaArmorT2Number(attacker) == 4)
                target.igniteForSeconds(16);
        }
    }

    @SubscribeEvent
    public void InfernoEmeraldArmorBeAttacked(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            if (ArmorUtils.InfernoArmorNumber(target) == 4) {
                attacker.hurt(attacker.damageSources().lava(), Math.max(event.getNewDamage(), event.getOriginalDamage()));
                attacker.igniteForSeconds(0x100000);
                target.hurt(attacker.damageSources().lava(), 0);
            }
        }
    }

    @SubscribeEvent
    public void InfernoEmeraldArmorAttack(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            if (ArmorUtils.InfernoArmorNumber(attacker) == 4) {
                target.igniteForSeconds(0x100000);
                attacker.hurt(attacker.damageSources().lava(), 0);
            }
        }
    }

    @SubscribeEvent
    public void VoidEmeraldArmorBeAttacked(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        DamageSource damageSource = event.getSource();
        if (target.isDamageSourceBlocked(damageSource)) {
            return;
        }
        float damage = event.getAmount();
        AtomicBoolean _return = new AtomicBoolean(false);

        CuriosApi.getCuriosInventory(target).flatMap(inventory -> inventory.findFirstCurio(stack ->
                stack.getItem() instanceof OblivionEmeraldItem
        )).ifPresent(stack -> {
            event.setCanceled(true);
            boolean noDurabilityCost = level.dimension().equals(Level.END) && ArmorUtils.OblivionArmorNumber(target) == 4;
            if (damage > 10F && !noDurabilityCost) {
                if (target.level() instanceof ServerLevel serverLevel) {
                    stack.stack().hurtAndBreak(1, serverLevel, target, item -> {
                    });
                }
            }
            _return.set(true);
        });
        if (_return.get()) {
            return;
        }

        ItemStack[] armor = {
                target.getItemBySlot(EquipmentSlot.HEAD),
                target.getItemBySlot(EquipmentSlot.CHEST),
                target.getItemBySlot(EquipmentSlot.LEGS),
                target.getItemBySlot(EquipmentSlot.FEET)
        };
        int van = ArmorUtils.VoidArmorNumber(target);
        if (armor[0].getItem() instanceof VoidEmeraldArmorItem &&
                armor[1].getItem() instanceof VoidEmeraldArmorItem &&
                armor[2].getItem() instanceof VoidEmeraldArmorItem &&
                armor[3].getItem() instanceof VoidEmeraldArmorItem) {
            if (level instanceof ServerLevel serverLevel) {
                if (ComponentData.getOrCreateComponent(armor[0], "Void", false)) {
                    event.setCanceled(true);
                    if (event.getSource().getEntity() instanceof LivingEntity attacker) {
                        for (ItemStack itemStack : armor) {
                            itemStack.hurtAndBreak((int) (2.5f * damage), serverLevel, attacker, item -> {
                            });
                        }
                    } else {
                        for (ItemStack itemStack : armor) {
                            itemStack.hurtAndBreak((int) (2.5f * damage), serverLevel, null, item -> {
                            });
                        }
                    }
                } else {
                    if (nextPercent(80)) {
                        event.setCanceled(true);
                        for (ItemStack itemStack : armor) {
                            itemStack.hurtAndBreak(1, serverLevel, null, item -> {
                            });
                        }
                    } else if (nextBoolean()) {
                        event.setAmount(event.getAmount() * 0.2f);
                        for (ItemStack itemStack : armor) {
                            itemStack.hurtAndBreak(4, serverLevel, null, item -> {
                            });
                        }
                    }
                }
            }
        } else if (van > 0) {
            if (nextPercent(van * 17.5)) {
                event.setCanceled(true);
                if (level instanceof ServerLevel serverLevel) {
                    for (ItemStack itemStack : armor) {
                        if (itemStack.getItem() instanceof VoidEmeraldArmorItem) {
                            itemStack.hurtAndBreak(van / 2, serverLevel, null, item -> {
                            });
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void OblivionEmeraldArmorBeAttacked(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource damageSource = event.getSource();
        if (target.isDamageSourceBlocked(damageSource)) {
            return;
        }
        if (ArmorUtils.OblivionArmorNumber(target) == 4) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void SingularityEmeraldArmorBeAttacked(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource damageSource = event.getSource();
        if (target.isDamageSourceBlocked(damageSource)) {
            return;
        }
        if (ArmorUtils.SingularityArmorNumber(target) == 4) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void SingularityEmeraldItemBeAttacked(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        DamageSource damageSource = event.getSource();
        if (target.isDamageSourceBlocked(damageSource)) {
            return;
        }
        float damage = event.getAmount();
        CuriosApi.getCuriosInventory(target).flatMap(inventory -> inventory.findFirstCurio(stack ->
                stack.is(ModItems.SINGULARITY_EMERALD.get())
        )).ifPresent(stack -> {
            event.setCanceled(true);
            boolean noDurabilityCost = level.dimension().equals(Level.END) && ArmorUtils.SingularityArmorNumber(target) == 4;
            if (damage > 10F && !noDurabilityCost) {
                if (target.level() instanceof ServerLevel serverLevel) {
                    stack.stack().hurtAndBreak(1, serverLevel, target, item -> {
                    });
                }
            }
        });
    }

    @SubscribeEvent
    public void GenesisEmeraldSwordAttack(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ModItems.GENESIS_EMERALD_SWORD)) {
                float damage = event.getNewDamage();
                if (damage < 150)
                    damage = 150;
                event.setNewDamage(0);
                target.setHealth(target.getHealth() - damage);
            }
        }
    }

    @SubscribeEvent
    public void OblivionEmeraldSwordAttack(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ModItems.OBLIVION_EMERALD_SWORD)) {
                if (target.getHealth() <= target.getMaxHealth() * 0.2f) {
                    OblivionExecute(event, attacker);
                } else {
                    event.setNewDamage(event.getNewDamage() * 3.5f);
                    if (hasCurios(attacker, ModItems.OBLIVION_EMERALD.get())) {
                        event.setNewDamage(event.getNewDamage() * 1.5f);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void SingularityEmeraldSwordAttack(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ModItems.SINGULARITY_EMERALD_SWORD)) {
                if (target.getHealth() <= target.getMaxHealth() * 0.2f) {
                    OblivionExecute(event, attacker);
                } else {
                    event.setNewDamage(event.getNewDamage() * 3.5f);
                    if (hasCurios(attacker, ModItems.SINGULARITY_EMERALD.get()) || hasCurios(attacker, ModItems.OBLIVION_EMERALD.get())) {
                        event.setNewDamage(event.getNewDamage() * 1.5f);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void OblivionEmeraldToolAttack(LivingDamageEvent.Pre event) {
        var target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ModItems.OBLIVION_EMERALD_AXE) || weapon.is(ModItems.OBLIVION_EMERALD_PICKAXE) || weapon.is(ModItems.OBLIVION_EMERALD_SHOVEL)) {
                if (ArmorUtils.OblivionArmorNumber(attacker) == 4 && level.dimension().equals(Level.END)) {
                    if (target.getHealth() <= target.getMaxHealth() * 0.2f) {
                        OblivionExecute(event, attacker);
                    }
                    return;
                }
                event.setNewDamage(event.getNewDamage() * 1.75f);
                if (hasCurios(attacker, ModItems.OBLIVION_EMERALD.get())) {
                    event.setNewDamage(event.getNewDamage() * 1.5f);
                }
            }
        }
    }

    @SubscribeEvent
    public void SingularityEmeraldToolAttack(LivingDamageEvent.Pre event) {
        var target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ModItems.SINGULARITY_EMERALD_AXE) || weapon.is(ModItems.SINGULARITY_EMERALD_PICKAXE) || weapon.is(ModItems.SINGULARITY_EMERALD_SHOVEL)) {
                if (ArmorUtils.SingularityArmorNumber(attacker) == 4 && level.dimension().equals(Level.END)) {
                    if (target.getHealth() <= target.getMaxHealth() * 0.2f) {
                        OblivionExecute(event, attacker);
                    }
                    return;
                }
                event.setNewDamage(event.getNewDamage() * 1.75f);
                if (hasCurios(attacker, ModItems.SINGULARITY_EMERALD.get()) || hasCurios(attacker, ModItems.OBLIVION_EMERALD.get())) {
                    event.setNewDamage(event.getNewDamage() * 1.5f);
                }
            }
        }
    }

    @SubscribeEvent
    public void OblivionEmeraldArmorExecuteWithoutToolLimit(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide() || !level.dimension().equals(Level.END)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (event.getSource().getDirectEntity() != attacker) {
            return;
        }
        if (ArmorUtils.OblivionArmorNumber(attacker) != 4) {
            return;
        }
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.is(ModItems.OBLIVION_EMERALD_SWORD)
                || weapon.is(ModItems.OBLIVION_EMERALD_AXE)
                || weapon.is(ModItems.OBLIVION_EMERALD_PICKAXE)
                || weapon.is(ModItems.OBLIVION_EMERALD_SHOVEL)) {
            return;
        }
        if (target.getHealth() <= target.getMaxHealth() * 0.2f) {
            OblivionExecute(event, attacker);
        }
    }

    @SubscribeEvent
    public void SingularityEmeraldArmorExecuteWithoutToolLimit(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide() || !level.dimension().equals(Level.END)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (event.getSource().getDirectEntity() != attacker) {
            return;
        }
        if (ArmorUtils.SingularityArmorNumber(attacker) != 4) {
            return;
        }
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.is(ModItems.SINGULARITY_EMERALD_SWORD)
                || weapon.is(ModItems.SINGULARITY_EMERALD_AXE)
                || weapon.is(ModItems.SINGULARITY_EMERALD_PICKAXE)
                || weapon.is(ModItems.SINGULARITY_EMERALD_SHOVEL)) {
            return;
        }
        if (target.getHealth() <= target.getMaxHealth() * 0.2f) {
            OblivionExecute(event, attacker);
        }
    }

    private static void OblivionExecute(LivingDamageEvent.Pre event, LivingEntity attacker) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        event.setNewDamage(Float.MAX_VALUE);
        target.setSilent(true);
        target.setInvisible(true);
        target.setInvulnerable(false);
        target.hurt(target.damageSources().generic(), Float.MAX_VALUE);
        if (!(target instanceof Player))
            target.setHealth(0);
        target.hurt(target.damageSources().generic(), Float.MAX_VALUE);
        if (!(target instanceof Player))
            target.die(target.damageSources().genericKill());
        if (target.getHealth() > 0f) {
            DamageSource source = new DamageSource(
                    level.registryAccess()
                            .registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(ModDamageTypes.EMERALD_RADIATION),
                    attacker
            );
            target.hurt(source, Float.MAX_VALUE);
        }
        if (!(ComponentData.getOrCreateComponent(target, "ShouldBeKilled", false) || target instanceof Player)) {
            ComponentData.saveComponent(target, "ShouldBeKilled", true);
        }
    }

    @SubscribeEvent
    public void ConflictEmeraldAttack(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Level level = target.getCommandSenderWorld();
        if (level.isClientSide()) {
            return;
        }
        if (target.getMainHandItem().is(ModItems.CONFLICT_EMERALD)
                || target.getOffhandItem().is(ModItems.CONFLICT_EMERALD)
                || !CuriosUtils.getCuriosForOne(target, ModItems.CONFLICT_EMERALD.get()).is(ItemStack.EMPTY.getItem())) {
            if (target.getHealth() <= 0) {
                target.setHealth(1);
                var stack = target.getMainHandItem();
                if (!stack.is(ModItems.CONFLICT_EMERALD)) stack = target.getOffhandItem();
                if (!stack.is(ModItems.CONFLICT_EMERALD))
                    stack = CuriosUtils.getCuriosForOne(target, ModItems.CONFLICT_EMERALD.get());
                stack.shrink(1);
                target.removeEffectsCuredBy(net.neoforged.neoforge.common.EffectCures.PROTECTED_BY_TOTEM);
                target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1400, 3));
                target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 2));
                target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 800, 6));
                target.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
                Minecraft.getInstance().gameRenderer.displayItemActivation(stack);
                level.playSound(null, target.blockPosition(), SoundEvents.TOTEM_USE, target.getSoundSource(), 1.0F, 1.0F);
                Minecraft.getInstance().particleEngine.createTrackingEmitter(target, ParticleTypes.TOTEM_OF_UNDYING, 30);
            }
        }
    }

    @SubscribeEvent
    public void CancelAttack(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target instanceof Player) {
            ComponentData.saveComponent(target, "ShouldBeKilled", false);
        }
    }

    @SubscribeEvent
    public void GenesisEmeraldArmorBeAttacked(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (ArmorUtils.GenesisArmorNumber(target) == 4) {
            target.setHealth(target.getHealth() + event.getNewDamage());
        }
    }

    @SubscribeEvent
    public void FrostEmeraldAttack(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (!attacker.getMainHandItem().is(ModItems.FROST_EMERALD.get())) return;
        target.setTicksFrozen(Math.min(target.getTicksFrozen() + 100, target.getTicksRequiredToFreeze() * 2));
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    8, 0.3D, 0.4D, 0.3D, 0.01D);
        }
    }
}
