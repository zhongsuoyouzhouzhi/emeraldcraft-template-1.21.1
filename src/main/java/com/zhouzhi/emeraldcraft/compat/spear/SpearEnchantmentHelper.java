package com.zhouzhi.emeraldcraft.compat.spear;

import com.zhouzhi.emeraldcraft.init.ModEnchantments;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class SpearEnchantmentHelper {
    private SpearEnchantmentHelper() {
    }

    public static int level(ItemStack stack, ResourceKey<Enchantment> key) {
        if (stack.isEmpty()) {
            return 0;
        }
        for (var entry : stack.getEnchantments().entrySet()) {
            if (entry.getKey().is(key)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    public static int pierce(ItemStack stack) {
        return level(stack, ModEnchantments.PIERCE);
    }

    public static int chargeReduction(ItemStack stack) {
        return level(stack, ModEnchantments.CHARGE_REDUCTION);
    }

    public static int recovery(ItemStack stack) {
        return level(stack, ModEnchantments.RECOVERY);
    }

    public static int devour(ItemStack stack) {
        return level(stack, ModEnchantments.DEVOUR);
    }
}
