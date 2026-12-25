package com.zhouzhi.emeraldcraft.item.remined_emerald;


import com.zhouzhi.emeraldcraft.init.ModBlocks;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.util.block.BlockBreaker;
import com.zhouzhi.emeraldcraft.util.item.ItemUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import static com.zhouzhi.emeraldcraft.util.entity.GameModeUtils.isCreativeOrSpectator;

public class EmeraldShovelT3Item extends ShovelItem {
    private static final Tier TOOL_TIER = new Tier() {
        @Override
        public int getUses() {
            return 9401;
        }

        @Override
        public float getSpeed() {
            return 120f;
        }

        @Override
        public float getAttackDamageBonus() {
            return 0;
        }

        @Override
        public @NotNull TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 50;
        }

        @Override
        public @NotNull Ingredient getRepairIngredient() {
            return Ingredient.of(new ItemStack(ModBlocks.REFINED_EMERALD_BLOCK_3.get()), new ItemStack(ModItems.REFINED_EMERALD_T_3.get()));
        }
    };

    public EmeraldShovelT3Item() {
        super(TOOL_TIER, new Item.Properties().attributes(DiggerItem.createAttributes(TOOL_TIER, 14.5f, -3f)).fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level world, @NotNull Player entity, @NotNull InteractionHand hand) {
        InteractionResultHolder<ItemStack> itemStackInteractionResultHolder = super.use(world, entity, hand);
        int radius = 4;
        int dirt_num;
        dirt_num = BlockBreaker.destroyDirt(world, entity.getBlockX(), entity.getBlockY(), entity.getBlockZ(), radius, false, entity instanceof ServerPlayer serverPlayer ? serverPlayer : null);
        if (!(isCreativeOrSpectator(entity))) {
            if (world instanceof ServerLevel _level && entity instanceof Player _player) {
                itemStackInteractionResultHolder.getObject().hurtAndBreak(dirt_num, _level, _player, a -> {
                });
            }
        }
        return itemStackInteractionResultHolder;
    }

    @Override
    public void inventoryTick(@NotNull ItemStack itemstack, @NotNull Level world, @NotNull Entity entity, int slot, boolean selected) {
        super.inventoryTick(itemstack, world, entity, slot, selected);
        if (selected)
            ItemUtils.RefinedEmeraldT3ToolIsBeingDamagedPerTick(world, entity, itemstack);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean isFoil(@NotNull ItemStack itemstack) {
        return true;
    }
}