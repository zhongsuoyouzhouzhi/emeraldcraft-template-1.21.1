package com.zhouzhi.emeraldcraft.item.singularity_emerald;

import com.google.common.collect.Iterables;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.EnumMap;
import java.util.List;

@EventBusSubscriber
public abstract class SingularityEmeraldArmorItem extends ArmorItem {
    private static final int DURABILITY_FACTOR = 2500;
    public static Holder<ArmorMaterial> ARMOR_MATERIAL = null;

    @SubscribeEvent
    public static void registerArmorMaterial(RegisterEvent event) {
        event.register(Registries.ARMOR_MATERIAL, registerHelper -> {
            ArmorMaterial armorMaterial = new ArmorMaterial(Util.make(new EnumMap<>(Type.class), map -> {
                map.put(Type.BOOTS, 80);
                map.put(Type.LEGGINGS, 140);
                map.put(Type.CHESTPLATE, 180);
                map.put(Type.HELMET, 100);
                map.put(Type.BODY, 180);
            }), 200, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ARMOR_EQUIP_NETHERITE.value()),
                    () -> Ingredient.of(new ItemStack(ModItems.SINGULARITY_EMERALD.get())),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.parse("emeraldcraft:singularity_emerald"))),
                    12.0F, 1.0F);
            registerHelper.register(ResourceLocation.parse("emeraldcraft:singularity_emerald"), armorMaterial);
            ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
        });
    }

    public SingularityEmeraldArmorItem(Type type, Properties properties) {
        super(ARMOR_MATERIAL, type, properties);
    }

    @Override
    public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity entity) {
        return true;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    public static class Helmet extends SingularityEmeraldArmorItem {
        public Helmet() {
            super(Type.HELMET, new Properties().durability(Type.HELMET.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            super.inventoryTick(stack, level, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), stack) && !level.isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, false, false));
                player.removeEffect(MobEffects.DARKNESS);
                player.removeEffect(MobEffects.BLINDNESS);
                if (player.isUnderWater() && player.getAirSupply() <= 10) {
                    player.setAirSupply(300);
                }
                if (level.dimension().equals(Level.END)) {
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false));
                    if (ArmorUtils.SingularityArmorNumber(player) == 4) {
                        ItemStack[] equipment = {
                                player.getMainHandItem(),
                                player.getOffhandItem(),
                                player.getItemBySlot(EquipmentSlot.HEAD),
                                player.getItemBySlot(EquipmentSlot.CHEST),
                                player.getItemBySlot(EquipmentSlot.LEGS),
                                player.getItemBySlot(EquipmentSlot.FEET)
                        };
                        for (ItemStack itemstack : equipment) {
                            if (itemstack.isDamaged() && (itemstack.is(ModTags.SINGULARITY_EMERALD_TOOLS)
                                    || itemstack.is(ModTags.SINGULARITY_EMERALD_ARMOR)
                                    || (ModItems.SINGULARITY_EMERALD_SPEAR != null && itemstack.is(ModItems.SINGULARITY_EMERALD_SPEAR.get()))
                                    || itemstack.is(ModItems.SINGULARITY_SHIELD.get()))) {
                                itemstack.setDamageValue(0);
                            }
                        }
                    }
                }
            }
        }
    }

    public static class Chestplate extends SingularityEmeraldArmorItem {
        public Chestplate() {
            super(Type.CHESTPLATE, new Properties().durability(Type.CHESTPLATE.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            super.inventoryTick(stack, level, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), stack) && !level.isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, false));
                player.addEffect(new MobEffectInstance(ModMobEffects.VOID, 20, 14, false, false));
            }
        }
    }

    public static class Leggings extends SingularityEmeraldArmorItem {
        public Leggings() {
            super(Type.LEGGINGS, new Properties().durability(Type.LEGGINGS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            super.inventoryTick(stack, level, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), stack) && !level.isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false));
                player.clearFire();
            }
        }
    }

    public static class Boots extends SingularityEmeraldArmorItem {
        public Boots() {
            super(Type.BOOTS, new Properties().durability(Type.BOOTS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            super.inventoryTick(stack, level, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), stack) && !level.isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));
                player.fallDistance = 0.0F;
                if (level instanceof ServerLevel && ArmorUtils.SingularityArmorNumber(player) == 4) {
                    player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 0, false, false));
                }
            }
        }
    }

    public static boolean isFullSet(LivingEntity entity) {
        return ArmorUtils.SingularityArmorNumber(entity) == 4;
    }
}
