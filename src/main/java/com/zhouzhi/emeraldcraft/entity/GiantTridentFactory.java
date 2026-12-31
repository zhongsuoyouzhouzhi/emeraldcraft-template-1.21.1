package com.zhouzhi.emeraldcraft.entity;

import com.zhouzhi.emeraldcraft.init.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public final class GiantTridentFactory {
    private GiantTridentFactory() {
    }

    public static boolean isGiantTrident(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return EnchantmentHelper.getItemEnchantmentLevel(
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ModEnchantments.GIANTIFICATION),
                stack
        ) > 0;
    }

    public static ThrownTrident create(Level level, LivingEntity shooter, ItemStack stack) {
        if (isGiantTrident(level, stack)) {
            return new GiantThrownTrident(level, shooter, stack);
        }
        return new ThrownTrident(level, shooter, stack);
    }

    public static ThrownTrident create(Level level, double x, double y, double z, ItemStack stack) {
        if (isGiantTrident(level, stack)) {
            return new GiantThrownTrident(level, x, y, z, stack);
        }
        return new ThrownTrident(level, x, y, z, stack);
    }
}
