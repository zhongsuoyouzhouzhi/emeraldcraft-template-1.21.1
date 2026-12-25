package com.zhouzhi.emeraldcraft.item.remined_emerald;


import com.zhouzhi.emeraldcraft.init.ModBlocks;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.util.block.BlockBreaker;
import com.zhouzhi.emeraldcraft.util.item.ItemUtils;
import net.minecraft.MethodsReturnNonnullByDefault;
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

import javax.annotation.ParametersAreNonnullByDefault;

import static com.zhouzhi.emeraldcraft.util.entity.GameModeUtils.isCreativeOrSpectator;

public class EmeraldPickaxeT3Item extends PickaxeItem {
    private static final Tier TOOL_TIER = new Tier() {
        @Override
        public int getUses() {
            return 10086;
        }

        @Override
        public float getSpeed() {
            return 150f;
        }

        @Override
        public float getAttackDamageBonus() {
            return 0;
        }

        @Override
        @MethodsReturnNonnullByDefault
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 50;
        }

        @Override
        @MethodsReturnNonnullByDefault
        public Ingredient getRepairIngredient() {
            return Ingredient.of(new ItemStack(ModBlocks.REFINED_EMERALD_BLOCK_3.get()), new ItemStack(ModItems.REFINED_EMERALD_T_3.get()));
        }
    };

    public EmeraldPickaxeT3Item() {
        super(TOOL_TIER, new Item.Properties().attributes(DiggerItem.createAttributes(TOOL_TIER, 7f, -2.8f)).fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    @MethodsReturnNonnullByDefault
    public InteractionResultHolder<ItemStack> use(@ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Player entity, @ParametersAreNonnullByDefault InteractionHand hand) {
        InteractionResultHolder<ItemStack> itemStackInteractionResultHolder = super.use(world, entity, hand);
        int item_need_to_destroy;
        item_need_to_destroy = BlockBreaker.destroyStone(world, entity.getBlockX(), entity.getBlockY(), entity.getBlockZ(), 3, false, entity instanceof ServerPlayer serverPlayer ? serverPlayer : null);
        if (isCreativeOrSpectator(entity)) return itemStackInteractionResultHolder;
        if (entity instanceof Player _player && world instanceof ServerLevel _level) {
            itemStackInteractionResultHolder.getObject().hurtAndBreak(item_need_to_destroy, _level, _player, a -> {
            });
        }
        return itemStackInteractionResultHolder;
    }

    @Override
    public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
        super.inventoryTick(itemstack, world, entity, slot, selected);
        if (selected)
            ItemUtils.RefinedEmeraldT3ToolIsBeingDamagedPerTick(world, entity, itemstack);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
        return true;
    }
}