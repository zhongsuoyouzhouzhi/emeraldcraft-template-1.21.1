package com.zhouzhi.emeraldcraft.item.oblivion_emerald;

import com.google.common.collect.Iterables;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import com.zhouzhi.emeraldcraft.init.ModTags;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.EnumMap;
import java.util.List;

@EventBusSubscriber
public abstract class OblivionEmeraldArmorItem extends ArmorItem {
    private static final int DURABILITY_FACTOR = 2000;
    public static Holder<ArmorMaterial> ARMOR_MATERIAL = null;

    @SubscribeEvent
    public static void registerArmorMaterial(RegisterEvent event) {
        event.register(Registries.ARMOR_MATERIAL, registerHelper -> {
            ArmorMaterial armorMaterial = new ArmorMaterial(Util.make(new EnumMap<>(Type.class), map -> {
                map.put(Type.BOOTS, 100);
                map.put(Type.LEGGINGS, 100);
                map.put(Type.CHESTPLATE, 100);
                map.put(Type.HELMET, 100);
                map.put(Type.BODY, 100);
            }), 160, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ARMOR_EQUIP_NETHERITE.value()),
                    () -> Ingredient.of(new ItemStack(ModItems.OBLIVION_EMERALD.get())),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.parse("emeraldcraft:oblivion_emerald"))),
                    10f,
                    1f);
            registerHelper.register(ResourceLocation.parse("emeraldcraft:oblivion_emerald"), armorMaterial);
            ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
        });
    }

    public OblivionEmeraldArmorItem(Type type, Properties properties) {
        super(ARMOR_MATERIAL, type, properties);
    }

    public static class Helmet extends OblivionEmeraldArmorItem {
        public Helmet() {
            super(Type.HELMET, new Properties().durability(Type.HELMET.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
            return false;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
                HelmetPerTick(world, player);
            }
        }
    }

    public static class Chestplate extends OblivionEmeraldArmorItem {
        public Chestplate() {
            super(Type.CHESTPLATE, new Properties().durability(Type.CHESTPLATE.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
            return false;
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
                ChestplatePerTick(player);
            }
        }
    }

    public static class Leggings extends OblivionEmeraldArmorItem {
        public Leggings() {
            super(Type.LEGGINGS, new Properties().durability(Type.LEGGINGS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
            return false;
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }
    }

    public static class Boots extends OblivionEmeraldArmorItem {
        public Boots() {
            super(Type.BOOTS, new Properties().durability(Type.BOOTS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
            return false;
        }
    }

    private static void HelmetPerTick(Level level, Player player) {
        if (level.dimension().equals(Level.END)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false));
            if (SimpleUse.OblivionArmorNumber(player) == 4) {
                ItemStack[] item = new ItemStack[]{
                        player.getMainHandItem(),
                        player.getOffhandItem(),
                        player.getItemBySlot(EquipmentSlot.HEAD),
                        player.getItemBySlot(EquipmentSlot.CHEST),
                        player.getItemBySlot(EquipmentSlot.LEGS),
                        player.getItemBySlot(EquipmentSlot.FEET)
                };
                for (ItemStack itemstack : item) {
                    if (itemstack.isDamaged() && (itemstack.is(ModTags.OBLIVION_EMERALD_TOOLS) || itemstack.is(ModTags.OBLIVION_EMERALD_ARMOR)))
                        itemstack.setDamageValue(0);
                }
            }
        }
    }

    private static void ChestplatePerTick(Player player) {
        player.addEffect(new MobEffectInstance(ModMobEffects.VOID, 20, 14, false, false));
    }
}
