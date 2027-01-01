package com.zhouzhi.emeraldcraft.compat.spear.vanillabackport;

import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import com.zhouzhi.emeraldcraft.compat.spear.EmeraldSpearDefinition;
import com.zhouzhi.emeraldcraft.compat.spear.EmeraldSpearTier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class VanillaBackportFactory {
    private VanillaBackportFactory() {
    }

    public static Item create(EmeraldSpearDefinition def) {
        EmeraldSpearTier tier = new EmeraldSpearTier(def);
        return new SpearItem(
                tier,
                def.attackDuration(),
                def.damageMultiplier(),
                0.4F,
                2.5F,
                7.0F,
                5.5F,
                5.1F,
                8.75F,
                4.6F,
                new Item.Properties().fireResistant().rarity(Rarity.EPIC)
        );
    }
}
