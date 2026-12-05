package com.zhouzhi.emeraldcraft.item.inferno_emerald;

import com.google.common.collect.Iterables;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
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
public abstract class InfernoEmeraldArmorItem extends ArmorItem {
    private static final int DURABILITY_FACTOR = 1000;
    public static Holder<ArmorMaterial> ARMOR_MATERIAL = null;

    @SubscribeEvent
    public static void registerArmorMaterial(RegisterEvent event) {
        event.register(Registries.ARMOR_MATERIAL, registerHelper -> {
            ArmorMaterial armorMaterial = new ArmorMaterial(Util.make(new EnumMap<>(Type.class), map -> {
                map.put(Type.BOOTS, 90);
                map.put(Type.LEGGINGS, 80);
                map.put(Type.CHESTPLATE, 120);
                map.put(Type.HELMET, 70);
                map.put(Type.BODY, 120);
            }), 30, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ARMOR_EQUIP_NETHERITE.value()),
                    () -> Ingredient.of(new ItemStack(ModItems.INFERNO_EMERALD.get())),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.parse("emeraldcraft:inferno_emerald"))),
                    7.5f,
                    0.8f);
            registerHelper.register(ResourceLocation.parse("emeraldcraft:inferno_emerald"), armorMaterial);
            ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
        });
    }

    public InfernoEmeraldArmorItem(Type type, Properties properties) {
        super(ARMOR_MATERIAL, type, properties);
    }

    public static class Helmet extends InfernoEmeraldArmorItem {
        public Helmet() {
            super(Type.HELMET, new Properties().durability(Type.HELMET.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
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
                HelmetPerTick(living, itemstack, living.level());
            }
        }
    }

    public static class Chestplate extends InfernoEmeraldArmorItem {
        public Chestplate() {
            super(Type.CHESTPLATE, new Properties().durability(Type.CHESTPLATE.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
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

    public static class Leggings extends InfernoEmeraldArmorItem {
        public Leggings() {
            super(Type.LEGGINGS, new Properties().durability(Type.LEGGINGS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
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

    public static class Boots extends InfernoEmeraldArmorItem {
        public Boots() {
            super(Type.BOOTS, new Properties().durability(Type.BOOTS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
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
        int n = SimpleUse.InfernoArmorNumber(living);
        if (n >= 3) {
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20, 0, false, false));
        }
        if (living.isOnFire() || living.isInLava() || level.getBlockState(living.getOnPos()).is(Blocks.MAGMA_BLOCK)) {
            living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1, (int) (--n * 4.5f), false, false));
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, (int) (n * 3.25f), false, false));
        }
    }

    private static void HelmetPerTick(LivingEntity living, ItemStack itemstack, Level level) {
        if (SimpleUse.InfernoArmorNumber(living) == 4 && TagChange.getOrCreateComponent(itemstack, "Inferno", false)) {
            living.addEffect(new MobEffectInstance(ModMobEffects.THROUGH_FLAME, 10, 1, false, false));
        }
        if (level.dimension().equals(Level.NETHER)) {
            if (SimpleUse.GenesisArmorNumber(living) == 4) {
                ItemStack[] item = new ItemStack[]{
                        living.getMainHandItem(),
                        living.getOffhandItem(),
                        living.getItemBySlot(EquipmentSlot.HEAD),
                        living.getItemBySlot(EquipmentSlot.CHEST),
                        living.getItemBySlot(EquipmentSlot.LEGS),
                        living.getItemBySlot(EquipmentSlot.FEET)
                };
                for (ItemStack stack : item) {
                    if (stack.isDamaged() && (stack.is(ModTags.INFERNO_EMERALD_TOOLS) || stack.is(ModTags.INFERNO_EMERALD_ARMOR)))
                        stack.setDamageValue(0);
                }
            }
        }
    }
}