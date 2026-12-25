package com.zhouzhi.emeraldcraft.item.void_emerald;


import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.block.BlockAreaUtils;
import com.zhouzhi.emeraldcraft.util.block.BlockBreaker;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

public class VoidEmeraldAxeItem extends AxeItem {
    private static final int BAR_COLOR = FastColor.ARGB32.color(0, 77, 177, 106);
    private static final Tier TOOL_TIER = new Tier() {
        @Override
        public int getUses() {
            return 10077;
        }

        @Override
        public float getSpeed() {
            return 471f;
        }

        @Override
        public float getAttackDamageBonus() {
            return 1;
        }

        @Override
        @MethodsReturnNonnullByDefault
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 90;
        }

        @Override
        @MethodsReturnNonnullByDefault
        public Ingredient getRepairIngredient() {
            return Ingredient.of(new ItemStack(ModItems.VOID_EMERALD.get()));
        }
    };

    public VoidEmeraldAxeItem() {
        super(TOOL_TIER, new Properties()
                .attributes(DiggerItem.createAttributes(TOOL_TIER, 10f, -3f))
                .component(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
                .fireResistant()
                .rarity(Rarity.EPIC));
    }

    @Override
    public boolean mineBlock(@ParametersAreNonnullByDefault ItemStack stack, @ParametersAreNonnullByDefault Level level, @ParametersAreNonnullByDefault BlockState state, @ParametersAreNonnullByDefault BlockPos pos, @ParametersAreNonnullByDefault LivingEntity miningEntity) {
        if (level.isClientSide()) {
            return false;
        }
        if (!(miningEntity instanceof ServerPlayer player)) {
            return false;
        }
        Tool tool = stack.get(DataComponents.TOOL);
        if (tool != null) {
            breakBlockAt(player, pos, stack, state, tool);
        }
        return true;
    }

    private void breakBlockAt(ServerPlayer player, BlockPos pos, ItemStack stack, BlockState state, Tool tool) {
        ServerLevel level = player.serverLevel();
        if (state.getDestroySpeed(level, pos) <= 0.0F) {
            return;
        }
        destroySingleBlock(level, pos, state, stack, player);
        if (BlockBreaker.isLog(state.getBlock()) && ComponentData.getOrCreateComponent(stack, "Scope", false)) {
            level.getServer().execute(() -> BlockAreaUtils.OperateBlock(
                    level,
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    2,
                    BlockBreaker::isLog,
                    (block, x, y, z) -> {
                        BlockPos _pos = BlockPos.containing(x, y, z);
                        if (_pos.equals(pos)) return;
                        BlockState _state = level.getBlockState(_pos);
                        if (BlockBreaker.isLog(_state.getBlock())) {
                            destroySingleBlock(level, _pos, _state, stack, player);
                        }
                    }
            ));
        }

        if (tool.damagePerBlock() > 0) {
            stack.hurtAndBreak(tool.damagePerBlock(), player, EquipmentSlot.MAINHAND);
        }
    }

    private void destroySingleBlock(ServerLevel level, BlockPos pos, BlockState state, ItemStack stack, ServerPlayer player) {
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, null, stack);
        for (ItemStack drop : drops) {
            Block.popResource(level, pos, drop);
        }

        int exp = state.getExpDrop(level, pos, null, player, stack);
        if (exp > 0) {
            ExperienceOrb.award(level, Vec3.atCenterOf(pos), exp);
        }

        level.removeBlock(pos, false);

        level.levelEvent(null, LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        level.playSound(null, pos, state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return BAR_COLOR;
    }
}
