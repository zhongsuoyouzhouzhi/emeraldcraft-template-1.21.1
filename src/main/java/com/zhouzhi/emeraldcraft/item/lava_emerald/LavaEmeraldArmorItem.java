package com.zhouzhi.emeraldcraft.item.lava_emerald;

import com.google.common.collect.Iterables;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.EnumMap;
import java.util.List;

@EventBusSubscriber
public abstract class LavaEmeraldArmorItem extends ArmorItem {
    private static final int DURABILITY_FACTOR = 270;
    public static Holder<ArmorMaterial> ARMOR_MATERIAL = null;

    @SubscribeEvent
    public static void registerArmorMaterial(RegisterEvent event) {
        event.register(Registries.ARMOR_MATERIAL, registerHelper -> {
            ArmorMaterial armorMaterial = new ArmorMaterial(Util.make(new EnumMap<>(Type.class), map -> {
                map.put(Type.BOOTS, 9);
                map.put(Type.LEGGINGS, 14);
                map.put(Type.CHESTPLATE, 18);
                map.put(Type.HELMET, 10);
                map.put(Type.BODY, 18);
            }), 16, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ARMOR_EQUIP_DIAMOND.value()),
                    () -> Ingredient.of(new ItemStack(ModItems.LAVA_EMERALD.get())),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.parse("emeraldcraft:lava_emerald"))),
                    3f,
                    0.1f);
            registerHelper.register(ResourceLocation.parse("emeraldcraft:lava_emerald"), armorMaterial);
            ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
        });
    }

    public LavaEmeraldArmorItem(Type type, Properties properties) {
        super(ARMOR_MATERIAL, type, properties);
    }

    public static class Helmet extends LavaEmeraldArmorItem {
        public Helmet() {
            super(Type.HELMET, new Properties().durability(Type.HELMET.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.RARE));
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof LivingEntity living && Iterables.contains(living.getArmorSlots(), itemstack)) {
                PerTick(world, living);
            }
        }
    }

    public static class Chestplate extends LavaEmeraldArmorItem {
        public Chestplate() {
            super(Type.CHESTPLATE, new Properties().durability(Type.CHESTPLATE.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.RARE));
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof LivingEntity living && Iterables.contains(living.getArmorSlots(), itemstack)) {
                PerTick(world, living);
            }
        }
    }

    public static class Leggings extends LavaEmeraldArmorItem {
        public Leggings() {
            super(Type.LEGGINGS, new Properties().durability(Type.LEGGINGS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.RARE));
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof LivingEntity living && Iterables.contains(living.getArmorSlots(), itemstack)) {
                PerTick(world, living);
            }
        }
    }

    public static class Boots extends LavaEmeraldArmorItem {
        public Boots() {
            super(Type.BOOTS, new Properties().durability(Type.BOOTS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.RARE));
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof LivingEntity living && Iterables.contains(living.getArmorSlots(), itemstack)) {
                PerTick(world, living);
            }
        }
    }

    private static void PerTick(Level level, LivingEntity living) {
        int n = SimpleUse.LavaArmorNumber(living);
        if (n == 4) {
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20, 0, false, false));
        }
        if (living.isOnFire() || living.isInLava() || level.getBlockState(living.getOnPos()).is(Blocks.MAGMA_BLOCK)) {
            living.extinguishFire();
            living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1, --n * 2, false, false));
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, (int) (n * 1.5f), false, false));
        }
    }
}