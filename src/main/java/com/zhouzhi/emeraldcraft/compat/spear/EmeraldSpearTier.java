package com.zhouzhi.emeraldcraft.compat.spear;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class EmeraldSpearTier implements Tier {
    private final EmeraldSpearDefinition definition;

    public EmeraldSpearTier(EmeraldSpearDefinition definition) {
        this.definition = definition;
    }

    @Override
    public int getUses() {
        return definition.durability();
    }

    @Override
    public float getSpeed() {
        return 100.0F;
    }

    @Override
    public float getAttackDamageBonus() {
        return definition.attackDamageBonus();
    }

    @Override
    public @NotNull TagKey<Block> getIncorrectBlocksForDrops() {
        return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
    }

    @Override
    public int getEnchantmentValue() {
        return definition.enchantmentValue();
    }

    @Override
    public @NotNull Ingredient getRepairIngredient() {
        return Ingredient.of(definition.repairItem().get());
    }
}
