package com.zhouzhi.emeraldcraft.mixin;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Mixin(EnchantmentHelper.class)
public abstract class HighEnchantabilityMixin {
    @Inject(method = "selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;",
            at = @At("HEAD"), cancellable = true)
    private static void emeraldcraft$selectEnchantment(RandomSource random, ItemStack stack, int level,
                                                       Stream<Holder<Enchantment>> possibleEnchantments,
                                                       CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> result = new ArrayList<>();
        int enchantability = stack.getEnchantmentValue();
        if (enchantability <= 0) {
            cir.setReturnValue(result);
            return;
        }
        List<Holder<Enchantment>> candidates = possibleEnchantments.toList();
        int effectiveLevel = level;
        effectiveLevel += 1 + random.nextInt(enchantability / 4 + 1) + random.nextInt(enchantability / 4 + 1);
        float variance = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
        effectiveLevel = Mth.clamp(Math.round((float) effectiveLevel + (float) effectiveLevel * variance), 1, Integer.MAX_VALUE);
        int bonusLevel = effectiveLevel;

        List<EnchantmentInstance> available = EnchantmentHelper.getAvailableEnchantmentResults(effectiveLevel, stack, candidates.stream());
        if (available.isEmpty()) {
            int fallbackLevel = effectiveLevel;
            while (available.isEmpty() && fallbackLevel > 1) {
                fallbackLevel--;
                available = EnchantmentHelper.getAvailableEnchantmentResults(fallbackLevel, stack, candidates.stream());
            }
        }

        if (!available.isEmpty()) {
            WeightedRandom.getRandomItem(random, available).ifPresent(result::add);
            while (random.nextInt(50) <= bonusLevel) {
                if (!result.isEmpty()) {
                    EnchantmentHelper.filterCompatibleEnchantments(available, result.get(result.size() - 1));
                }
                if (available.isEmpty()) {
                    break;
                }
                WeightedRandom.getRandomItem(random, available).ifPresent(result::add);
                bonusLevel /= 2;
            }
        }
        cir.setReturnValue(result);
    }
}
