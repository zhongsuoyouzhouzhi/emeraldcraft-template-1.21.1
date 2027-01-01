package com.zhouzhi.emeraldcraft.util.entity;

import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ArmorUtils {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private ArmorUtils() {
    }

    private static int count(LivingEntity entity, Item helmet, Item chestplate, Item leggings, Item boots) {
        Item[] pieces = {helmet, chestplate, leggings, boots};
        int count = 0;
        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            ItemStack stack = entity.getItemBySlot(ARMOR_SLOTS[i]);
            if (stack.is(pieces[i])) {
                count++;
            }
        }
        return count;
    }

    public static int VoidArmorNumber(LivingEntity entity) {
        return count(entity, ModItems.VOID_EMERALD_ARMOR_HELMET.asItem(), ModItems.VOID_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.VOID_EMERALD_ARMOR_LEGGINGS.asItem(), ModItems.VOID_EMERALD_ARMOR_BOOTS.asItem());
    }

    public static int LavaArmorNumber(LivingEntity entity) {
        return count(entity, ModItems.LAVA_EMERALD_ARMOR_HELMET.asItem(), ModItems.LAVA_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.LAVA_EMERALD_ARMOR_LEGGINGS.asItem(), ModItems.LAVA_EMERALD_ARMOR_BOOTS.asItem());
    }

    public static int LavaArmorT2Number(LivingEntity entity) {
        return count(entity, ModItems.LAVA_EMERALD_ARMOR_T2_HELMET.asItem(), ModItems.LAVA_EMERALD_ARMOR_T2_CHESTPLATE.asItem(),
                ModItems.LAVA_EMERALD_ARMOR_T2_LEGGINGS.asItem(), ModItems.LAVA_EMERALD_ARMOR_T2_BOOTS.asItem());
    }

    public static int GenesisArmorNumber(LivingEntity entity) {
        return count(entity, ModItems.GENESIS_EMERALD_ARMOR_HELMET.asItem(), ModItems.GENESIS_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.GENESIS_EMERALD_ARMOR_LEGGINGS.asItem(), ModItems.GENESIS_EMERALD_ARMOR_BOOTS.asItem());
    }

    public static int InfernoArmorNumber(LivingEntity entity) {
        return count(entity, ModItems.INFERNO_EMERALD_ARMOR_HELMET.asItem(), ModItems.INFERNO_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.INFERNO_EMERALD_ARMOR_LEGGINGS.asItem(), ModItems.INFERNO_EMERALD_ARMOR_BOOTS.asItem());
    }

    public static int OblivionArmorNumber(LivingEntity entity) {
        return count(entity, ModItems.OBLIVION_EMERALD_ARMOR_HELMET.asItem(), ModItems.OBLIVION_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.OBLIVION_EMERALD_ARMOR_LEGGINGS.asItem(), ModItems.OBLIVION_EMERALD_ARMOR_BOOTS.asItem());
    }

    public static int SingularityArmorNumber(LivingEntity entity) {
        return count(entity, ModItems.SINGULARITY_EMERALD_ARMOR_HELMET.asItem(), ModItems.SINGULARITY_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.SINGULARITY_EMERALD_ARMOR_LEGGINGS.asItem(), ModItems.SINGULARITY_EMERALD_ARMOR_BOOTS.asItem());
    }
}
