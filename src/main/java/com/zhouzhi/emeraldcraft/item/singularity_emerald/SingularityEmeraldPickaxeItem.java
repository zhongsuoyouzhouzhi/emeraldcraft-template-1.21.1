package com.zhouzhi.emeraldcraft.item.singularity_emerald;

import com.zhouzhi.emeraldcraft.feature.combat.SingularityGravityManager;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.block.BlockAreaUtils;
import com.zhouzhi.emeraldcraft.util.block.BlockBreaker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import static com.zhouzhi.emeraldcraft.feature.combat.OblivionEmeraldAbilities.OblivionEmeraldToolDestroySingleBlock;

public class SingularityEmeraldPickaxeItem extends PickaxeItem {
    private static final int BAR_COLOR_BASE = FastColor.ARGB32.color(0, 34, 0, 226);
    private static final int BAR_COLOR_SCOPE = FastColor.ARGB32.color(0, 110, 220, 255);

    public SingularityEmeraldPickaxeItem() {
        super(SingularityEmeraldTier.INSTANCE, createProperties());
    }

    private static Item.Properties createProperties() {
        return new Item.Properties()
                .attributes(DiggerItem.createAttributes(SingularityEmeraldTier.INSTANCE, 10.0F, -2.6F))
                .fireResistant()
                .rarity(Rarity.EPIC);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (isSelected && entity instanceof Player player && !level.isClientSide) {
            SingularityGravityManager.magnetDrops(level, player, 6.0D, 0.25D);
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (level.isClientSide()) {
            return true;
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
        if (state.getDestroySpeed(level, pos) != 0.0F && tool.damagePerBlock() > 0) {
            stack.hurtAndBreak(tool.damagePerBlock(), player, EquipmentSlot.MAINHAND);
            if ((BlockBreaker.isStone(state.getBlock()) || state.getBlock() == Blocks.EMERALD_ORE || state.getBlock() == Blocks.DEEPSLATE_EMERALD_ORE)
                    && ComponentData.getOrCreateComponent(stack, "Scope", false)) {
                level.getServer().execute(() -> BlockAreaUtils.OperateBlock(
                        level,
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        2,
                        (block) -> BlockBreaker.isStone(block) || block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE,
                        (block, x, y, z) -> {
                            BlockPos target = BlockPos.containing(x, y, z);
                            if (target.equals(pos)) return;
                            BlockState targetState = level.getBlockState(target);
                            OblivionEmeraldToolDestroySingleBlock(level, target, targetState, stack, player);
                        })
                );
            }
        }
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return ComponentData.getOrCreateComponent(stack, "Scope", false) ? BAR_COLOR_SCOPE : BAR_COLOR_BASE;
    }
}
