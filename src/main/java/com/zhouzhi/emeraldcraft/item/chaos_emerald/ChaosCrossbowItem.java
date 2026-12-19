package com.zhouzhi.emeraldcraft.item.chaos_emerald;

import com.zhouzhi.emeraldcraft.entity.ChaosArrow;
import com.zhouzhi.emeraldcraft.init.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;

public class ChaosCrossbowItem extends CrossbowItem {
    private static final int BASE_DURABILITY = 465;
    private static final float MIN_BASE_DAMAGE = 6.0F;
    private static final float MAX_BASE_DAMAGE = 12.0F;
    private static final int MIN_DURABILITY_BONUS = 400;
    private static final int MAX_DURABILITY_BONUS = 600;

    public ChaosCrossbowItem() {
        super(new Item.Properties().stacksTo(1).durability(BASE_DURABILITY).rarity(Rarity.EPIC)
                .component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY));
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        ChaosCrossbowData data = stack.get(ModDataComponents.CHAOS_CROSSBOW_DATA);
        return BASE_DURABILITY + (data != null ? data.durabilityBonus() : 0);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && !stack.has(ModDataComponents.CHAOS_CROSSBOW_DATA)) {
            RandomSource random = level.random;
            float baseDamage = MIN_BASE_DAMAGE + random.nextFloat() * (MAX_BASE_DAMAGE - MIN_BASE_DAMAGE);
            int durabilityBonus = MIN_DURABILITY_BONUS
                    + random.nextInt(MAX_DURABILITY_BONUS - MIN_DURABILITY_BONUS + 1);
            stack.set(ModDataComponents.CHAOS_CROSSBOW_DATA, new ChaosCrossbowData(baseDamage, durabilityBonus));
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        ChaosCrossbowData data = stack.get(ModDataComponents.CHAOS_CROSSBOW_DATA);
        if (data != null) {
            tooltip.add(Component.translatable("tooltip.emeraldcraft.chaos_crossbow.base_damage",
                    String.format(Locale.ROOT, "%.1f", data.baseDamage())).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        if (ammo.is(Items.FIREWORK_ROCKET)) {
            return super.createProjectile(level, shooter, weapon, ammo, isCrit);
        }
        ChaosCrossbowData data = weapon.get(ModDataComponents.CHAOS_CROSSBOW_DATA);
        float baseDamage = data != null ? data.baseDamage() : 8.0F;
        float rolledDamage = baseDamage * (0.8F + shooter.getRandom().nextFloat() * 0.4F);
        ChaosArrow arrow = new ChaosArrow(level, shooter, ammo.copyWithCount(1), weapon, rolledDamage);
        arrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        return arrow;
    }
}
