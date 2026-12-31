package com.zhouzhi.emeraldcraft.util.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public final class ItemUtils {
    private ItemUtils() {
    }

    public static void subDamageValue(ItemStack stack, int value) {
        if (stack.getDamageValue() > value) {
            stack.setDamageValue(stack.getDamageValue() - value);
        } else {
            stack.setDamageValue(0);
        }
    }

    public static ItemStack getSmeltedResult(Level level, ItemStack input) {
        if (level.isClientSide()) {
            return ItemStack.EMPTY;
        }
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        Optional<? extends AbstractCookingRecipe> recipe = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, recipeInput, level)
                .map(RecipeHolder::value);
        return recipe.map(value -> value.assemble(recipeInput, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    public static boolean isCurrentTool(@NotNull ItemStack stack, @NotNull BlockState state) {
        return (stack.is(ItemTags.AXES) && state.is(BlockTags.MINEABLE_WITH_AXE))
                || (stack.is(ItemTags.PICKAXES) && state.is(BlockTags.MINEABLE_WITH_PICKAXE))
                || (stack.is(ItemTags.SHOVELS) && state.is(BlockTags.MINEABLE_WITH_SHOVEL))
                || (stack.is(ItemTags.HOES) && state.is(BlockTags.MINEABLE_WITH_HOE));
    }

    public static void IronToolBeingDamagedPerTick(LevelAccessor world, Entity entity, ItemStack stack) {
        repairOnCooldown(world, entity, stack, 15, 100);
    }

    public static void RefinedEmeraldT2ToolIsBeingDamagedPerTick(LevelAccessor world, Entity entity, ItemStack stack) {
        repairOnCooldown(world, entity, stack, 30, 60);
    }

    public static void RefinedEmeraldT3ToolIsBeingDamagedPerTick(LevelAccessor world, Entity entity, ItemStack stack) {
        repairOnCooldown(world, entity, stack, 100, 20);
    }

    private static void repairOnCooldown(LevelAccessor world, Entity entity, ItemStack stack, int amount, int cooldown) {
        if (entity instanceof Player player && stack.getDamageValue() != 0 && !world.isClientSide()
                && !player.getCooldowns().isOnCooldown(stack.getItem())) {
            subDamageValue(stack, amount);
            player.getCooldowns().addCooldown(stack.getItem(), cooldown);
        }
    }
}
