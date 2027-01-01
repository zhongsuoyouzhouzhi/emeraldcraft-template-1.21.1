package com.zhouzhi.emeraldcraft.compat.spear.spearcore;

import com.zhouzhi.emeraldcraft.compat.spear.EmeraldSpearDefinition;
import net.minecraft.spearcore.init.SpearSounds;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.spearcore.item.ConfiguredSpearItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;

public final class SpearCoreFactory {
    private SpearCoreFactory() {
    }

    public static Item create(EmeraldSpearDefinition def) {
        SpearStats.Stats base = SpearStats.DIAMOND;
        SpearStats.Stats stats = SpearStats.Stats.of(
                def.durability(),
                def.attackDuration(),
                def.damageMultiplier(),
                def.attackDamageBonus(),
                def.enchantmentValue(),
                Rarity.EPIC,
                Ingredient.of(def.repairItem().get()),
                true,
                def.materialName(),
                SpearSounds.ITEM_SPEAR_USE.get(),
                SpearSounds.ITEM_SPEAR_HIT.get(),
                SpearSounds.ITEM_SPEAR_ATTACK.get(),
                base.swingTimes(),
                base.hitboxMargin() + 1.5F,
                base.contactCooldownTicks(),
                base.delayTicks(),
                base.dismountConditions(),
                base.knockbackConditions(),
                base.damageConditions(),
                base.forwardMovement(),
                base.minRange(),
                base.maxRange(),
                base.minCreativeRange(),
                base.maxCreativeRange(),
                base.hitboxMargin2() + 1.0F,
                base.mobFactor(),
                true,
                true
        );
        return new ConfiguredSpearItem(stats);
    }
}
