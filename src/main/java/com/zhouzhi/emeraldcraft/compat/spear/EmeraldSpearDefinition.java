package com.zhouzhi.emeraldcraft.compat.spear;

import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public record EmeraldSpearDefinition(
        String id,
        Supplier<Item> repairItem,
        int durability,
        float attackDamageBonus,
        float attackDuration,
        float damageMultiplier,
        int enchantmentValue,
        String materialName
) {
}
