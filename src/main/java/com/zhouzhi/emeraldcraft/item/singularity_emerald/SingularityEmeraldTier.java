package com.zhouzhi.emeraldcraft.item.singularity_emerald;

import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class SingularityEmeraldTier implements Tier {
    public static final SingularityEmeraldTier INSTANCE = new SingularityEmeraldTier();

    @Override
    public int getUses() {
        return 60000;
    }

    @Override
    public float getSpeed() {
        return 250.0F;
    }

    @Override
    public float getAttackDamageBonus() {
        return 10.0F;
    }

    @Override
    public @NotNull TagKey<Block> getIncorrectBlocksForDrops() {
        return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
    }

    @Override
    public int getEnchantmentValue() {
        return 200;
    }

    @Override
    public @NotNull Ingredient getRepairIngredient() {
        return Ingredient.of(ModItems.SINGULARITY_EMERALD.get());
    }
}
