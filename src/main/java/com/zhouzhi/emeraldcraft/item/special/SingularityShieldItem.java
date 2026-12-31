package com.zhouzhi.emeraldcraft.item.special;

import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;

public class SingularityShieldItem extends ShieldItem {
    public static final int DEVOUR_THRESHOLD = 200;
    private static final String ABSORBED_DAMAGE_KEY = "AbsorbedDamage";
    private static final String DEVOURED_COUNT_KEY = "DevouredCount";
    private static final int BAR_COLOR_BASE = FastColor.ARGB32.color(0, 92, 58, 180);
    private static final int BAR_COLOR_FINAL = FastColor.ARGB32.color(0, 232, 214, 255);
    private static final int MAX_USES = 8192;
    private static final int ENCHANTMENT_VALUE = 150;

    public SingularityShieldItem() {
        super(new Item.Properties()
                .durability(MAX_USES)
                .setNoRepair()
                .component(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
                .fireResistant()
                .rarity(Rarity.EPIC));
    }

    @Override
    public int getEnchantmentValue() {
        return ENCHANTMENT_VALUE;
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.SINGULARITY_EMERALD.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
        tooltipComponents.add(Component.translatable("tooltip.emeraldcraft.singularity_shield.desc",
                String.format(Locale.ROOT, "%.1f", getAbsorbedDamage(stack)),
                getDevouredCount(stack),
                DEVOUR_THRESHOLD));
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        int rest = stack.getMaxDamage() - stack.getDamageValue();
        return rest > 1 ? BAR_COLOR_BASE : BAR_COLOR_FINAL;
    }

    public static double getAbsorbedDamage(ItemStack stack) {
        return ComponentData.getOrCreateComponent(stack, ABSORBED_DAMAGE_KEY, 0.0D);
    }

    public static void addAbsorbedDamage(ItemStack stack, double amount) {
        ComponentData.saveComponent(stack, ABSORBED_DAMAGE_KEY, getAbsorbedDamage(stack) + amount);
    }

    public static void setAbsorbedDamage(ItemStack stack, double amount) {
        ComponentData.saveComponent(stack, ABSORBED_DAMAGE_KEY, amount);
    }

    public static int getDevouredCount(ItemStack stack) {
        return ComponentData.getOrCreateComponent(stack, DEVOURED_COUNT_KEY, 0);
    }

    public static void addDevouredCount(ItemStack stack, int amount) {
        ComponentData.saveComponent(stack, DEVOURED_COUNT_KEY, getDevouredCount(stack) + amount);
    }

    public static void setDevouredCount(ItemStack stack, int amount) {
        ComponentData.saveComponent(stack, DEVOURED_COUNT_KEY, amount);
    }
}
