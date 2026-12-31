package com.zhouzhi.emeraldcraft.skill;


import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import com.zhouzhi.emeraldcraft.util.entity.EntityPushUtils;
import com.zhouzhi.emeraldcraft.util.effect.AreaEffectUtils;
import com.zhouzhi.emeraldcraft.util.entity.GazeAttraction;
import com.zhouzhi.emeraldcraft.util.combat.DelayedMagicAttack;
import com.zhouzhi.emeraldcraft.feature.combat.SkyFillingBladeSkill;
import com.zhouzhi.emeraldcraft.feature.combat.InfernoSwordSkill;
import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

import static com.zhouzhi.emeraldcraft.util.message.MessageUtils.sendSkillState;
import static com.zhouzhi.emeraldcraft.util.ComponentData.getOrCreateComponent;
import static com.zhouzhi.emeraldcraft.util.ComponentData.saveComponent;


public final class SpecialSkillDispatcher {
    private SpecialSkillDispatcher() {
    }

    public static void execute(Entity entity) {
        if (entity instanceof LivingEntity livingEntity) {
            ItemStack itemstack = livingEntity.getItemBySlot(EquipmentSlot.MAINHAND);
            ItemStack armor = livingEntity.getItemBySlot(EquipmentSlot.HEAD);
            if (ArmorUtils.VoidArmorNumber(livingEntity) == 4 && livingEntity.isShiftKeyDown()) {
                boolean tag = ComponentData.getOrCreateComponent(armor, "Void", false);
                ComponentData.saveComponent(armor, "Void", !tag);
                if (entity instanceof Player player) {
                    if (!tag)
                        MessageUtils.send(player, Component.translatable("message.emeraldcraft.skill_void_armor").append(Component.translatable("message.emeraldcraft.true")), true);
                    else
                        MessageUtils.send(player, Component.translatable("message.emeraldcraft.skill_void_armor").append(Component.translatable("message.emeraldcraft.false")), true);
                }
            } else if (ArmorUtils.GenesisArmorNumber(livingEntity) == 4 && livingEntity.isShiftKeyDown()) {
                boolean tag = ComponentData.getOrCreateComponent(armor, "PushAway", false);
                ComponentData.saveComponent(armor, "PushAway", !tag);
                if (entity instanceof Player player) {
                    if (!tag)
                        MessageUtils.send(player, Component.translatable("message.emeraldcraft.skill_genesis_armor").append(Component.translatable("message.emeraldcraft.true")), true);
                    else
                        MessageUtils.send(player, Component.translatable("message.emeraldcraft.skill_genesis_armor").append(Component.translatable("message.emeraldcraft.false")), true);
                }
            } else if (ArmorUtils.LavaArmorT2Number(livingEntity) == 4 && livingEntity.isShiftKeyDown()) {
                boolean tag = ComponentData.getOrCreateComponent(armor, "Lava", false);
                ComponentData.saveComponent(armor, "Lava", !tag);
                if (entity instanceof Player player) {
                    if (!tag)
                        MessageUtils.send(player, Component.translatable("message.emeraldcraft.skill_lava_armor").append(Component.translatable("message.emeraldcraft.true")), true);
                    else
                        MessageUtils.send(player, Component.translatable("message.emeraldcraft.skill_lava_armor").append(Component.translatable("message.emeraldcraft.false")), true);
                }
            } else if (ArmorUtils.InfernoArmorNumber(livingEntity) == 4 && livingEntity.isShiftKeyDown()) {
                boolean tag = ComponentData.getOrCreateComponent(armor, "Inferno", false);
                ComponentData.saveComponent(armor, "Inferno", !tag);
                if (entity instanceof Player player) {
                    if (!tag)
                        MessageUtils.send(player, Component.translatable("message.emeraldcraft.skill_inferno_armor").append(Component.translatable("message.emeraldcraft.true")), true);
                    else
                        MessageUtils.send(player, Component.translatable("message.emeraldcraft.skill_inferno_armor").append(Component.translatable("message.emeraldcraft.false")), true);
                }
            } else if (itemstack.is(ModItems.EMERALD_SWORD_T_3.get())) {
                if (entity instanceof Player _player) {
                    if (!_player.getCooldowns().isOnCooldown(itemstack.getItem())) {
                        _player.getCooldowns().addCooldown(itemstack.getItem(), 40);
                        Level world = entity.level();
                        double x = entity.getX();
                        double y = entity.getY();
                        double z = entity.getZ();
                        double radius = 22.5;
                        float damage = 20.0f;
                        EntityPushUtils.execute(world, entity, x, y, z, radius, damage);
                    }
                }
            } else if (itemstack.is(ModItems.REFINED_EMERALD_PLUS)) {
                if (entity instanceof Player _player && !(GameModeUtils.isCreativeOrSpectator(_player))) {
                    itemstack.setCount(itemstack.getCount() - 1);
                    _player.getCooldowns().addCooldown(itemstack.getItem(), 20);
                }
                Level level = entity.level();
                livingEntity.moveTo(entity.getX(), entity.getY() + 4, entity.getZ());
                if (entity instanceof Player _player) {
                    EmeraldCraft.queueServerWork(20, () ->
                            EntityPushUtils.execute(level, _player, _player.getX(), _player.getY(), _player.getZ(), 64, 64));
                    level.playSound(_player, _player.getX(), _player.getY(), _player.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0f, 1.0f);
                }
            } else if (itemstack.is(ModItems.EMERALD_PICKAXE_T_3)) {
                Level world = livingEntity.level();
                if (world instanceof ServerLevel _level) {
                    itemstack.hurtAndBreak(1, _level, null, a -> {
                    });
                }
                if (entity instanceof Player _player)
                    _player.getCooldowns().addCooldown(itemstack.getItem(), 100);
                MobEffectInstance[] effects = new MobEffectInstance[]{
                        new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 5, false, false)
                };
                double x = entity.getX();
                double y = entity.getY();
                double z = entity.getZ();
                AreaEffectUtils.execute(world, x, y, z, effects, 12, 5, 12);
            } else if (itemstack.is(ModItems.SKYFILLING_BLADE)) {
                Level world = livingEntity.level();
                if (world instanceof ServerLevel _level) {
                    itemstack.hurtAndBreak(1, _level, null, a -> {
                    });
                }
                if (entity instanceof Player _player) {
                    if (_player.getCooldowns().isOnCooldown(itemstack.getItem()))
                        return;
                    int tag = getOrCreateComponent(itemstack, "special_skill_type", 0);
                    tag++;
                    switch (tag) {
                        case 1:
                            if (world instanceof ServerLevel _level) {
                                itemstack.hurtAndBreak(9, _level, null, a -> {
                                });
                            }
                            DelayedMagicAttack.execute(entity, 64.0f, 200.0f, 320);
                            _player.getCooldowns().addCooldown(itemstack.getItem(), 150);
                            MessageUtils.send(_player, Component.translatable("message.emeraldcraft.skill").append("2"), true);
                            break;
                        case 2:
                            SkyFillingBladeSkill.SkyFillingBladeSpecialSkill2(_player, 120.0f, 32);
                            _player.getCooldowns().addCooldown(itemstack.getItem(), 120);
                            MessageUtils.send(_player, Component.translatable("message.emeraldcraft.skill").append("3"), true);
                            break;
                        default:
                            MobEffectInstance[] effects = new MobEffectInstance[]{
                                    new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 4),
                                    new MobEffectInstance(MobEffects.WEAKNESS, 80, 5),
                                    new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3),
                                    new MobEffectInstance(MobEffects.REGENERATION, 180, 5),
                                    new MobEffectInstance(MobEffects.WATER_BREATHING, 180, 5)
                            };
                            AreaEffectUtils.execute(_player.level(), effects, _player);
                            _player.getCooldowns().addCooldown(itemstack.getItem(), 60);
                            tag = 0;
                            MessageUtils.send(_player, Component.translatable("message.emeraldcraft.skill").append("1"), true);
                    }
                    saveComponent(itemstack, "special_skill_type", tag);
                }
            } else if (itemstack.is(ModItems.VOID_EMERALD_SWORD)) {
                if (livingEntity.level() instanceof ServerLevel serverLevel) {
                    if (entity.isShiftKeyDown()) {
                        for (Entity _entity : serverLevel.getAllEntities()) {
                            String[] b = {};
                            for (String a : _entity.getTags().toArray(b)) {
                                if (a.equals("void")) {
                                    _entity.removeTag("void");
                                }
                            }
                        }
                    } else {
                        if (entity instanceof Player _player) {
                            saveComponent(itemstack, "Void_Open", !getOrCreateComponent(itemstack, "Void_Open", true));
                            MessageUtils.sendSkillState(_player, getOrCreateComponent(itemstack, "Void_Open", true));
                        }
                    }
                }
            } else if (itemstack.is(ModItems.VOID_EMERALD_AXE) || itemstack.is(ModItems.VOID_EMERALD_PICKAXE) || itemstack.is(ModItems.VOID_EMERALD_SHOVEL) || itemstack.is(ModItems.VOID_EMERALD_HOE)) {
                boolean tag = getOrCreateComponent(itemstack, "Scope", false);
                saveComponent(itemstack, "Scope", !tag);
                if (entity instanceof Player _player) {
                    _player.getCooldowns().addCooldown(itemstack.getItem(), 10);
                        MessageUtils.sendSkillState(_player, getOrCreateComponent(itemstack, "Scope", true));
                }
            } else if (itemstack.is(ModItems.INFERNO_EMERALD_SWORD)) {
                if (entity instanceof Player player) {
                    Level level = player.level();
                    if (InfernoSwordSkill.InfernoEmeraldSwordSpecialSkill(level, player)) {
                        if (!GameModeUtils.isCreativeOrSpectator(player) && level instanceof ServerLevel serverLevel) {
                            itemstack.hurtAndBreak(75, serverLevel, player, ignore -> {
                            });
                            player.getCooldowns().addCooldown(ModItems.INFERNO_EMERALD_SWORD.asItem(), 100);
                        }
                    }
                }
            } else if (itemstack.is(ModItems.INFERNO_EMERALD_AXE) || itemstack.is(ModItems.INFERNO_EMERALD_PICKAXE) || itemstack.is(ModItems.INFERNO_EMERALD_SHOVEL) || itemstack.is(ModItems.INFERNO_EMERALD_TRIDENT)) {
                boolean tag = getOrCreateComponent(itemstack, "Inferno", false);
                saveComponent(itemstack, "Inferno", !tag);
                if (entity instanceof Player player) {
                    player.getCooldowns().addCooldown(itemstack.getItem(), 10);
                        MessageUtils.sendSkillState(player, getOrCreateComponent(itemstack, "Inferno", true));
                }
            } else if (itemstack.is(ModItems.OBLIVION_EMERALD_AXE) || itemstack.is(ModItems.OBLIVION_EMERALD_PICKAXE) || itemstack.is(ModItems.OBLIVION_EMERALD_SHOVEL) || itemstack.is(ModItems.OBLIVION_EMERALD_HOE)) {
                boolean tag = getOrCreateComponent(itemstack, "Scope", false);
                saveComponent(itemstack, "Scope", !tag);
                if (entity instanceof Player _player) {
                    _player.getCooldowns().addCooldown(itemstack.getItem(), 10);
                        MessageUtils.sendSkillState(_player, getOrCreateComponent(itemstack, "Scope", true));
                }
            } else if (itemstack.is(ModItems.GENESIS_EMERALD_HOE)) {
                var level = entity.level();
                GazeAttraction.execute(level, entity, 75.0);
            }
        }
    }
}
