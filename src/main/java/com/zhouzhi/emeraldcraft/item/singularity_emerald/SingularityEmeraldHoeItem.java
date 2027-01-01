package com.zhouzhi.emeraldcraft.item.singularity_emerald;

import com.zhouzhi.emeraldcraft.util.ComponentData;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import static com.zhouzhi.emeraldcraft.util.block.BlockAreaUtils.OperateBlockPos;

public class SingularityEmeraldHoeItem extends HoeItem {
    private static final int BAR_COLOR_BASE = FastColor.ARGB32.color(0, 34, 0, 226);
    private static final int BAR_COLOR_SCOPE = FastColor.ARGB32.color(0, 110, 220, 255);

    public SingularityEmeraldHoeItem() {
        super(SingularityEmeraldTier.INSTANCE, createProperties());
    }

    private static Item.Properties createProperties() {
        return new Item.Properties()
                .attributes(DiggerItem.createAttributes(SingularityEmeraldTier.INSTANCE, 6.0F, -2.4F))
                .fireResistant()
                .rarity(Rarity.EPIC);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        InteractionResult result = super.useOn(context);
        Level level = context.getLevel();
        if (result == InteractionResult.sidedSuccess(level.isClientSide)
                && ComponentData.getOrCreateComponent(context.getItemInHand(), "Scope", false)) {
            BlockPos clicked = context.getClickedPos();
            OperateBlockPos(
                    context.getLevel(),
                    clicked.getX(),
                    clicked.getY(),
                    clicked.getZ(),
                    4,
                    0,
                    4,
                    (blockpos) -> true,
                    (block, x, y, z) -> {
                        BlockState clickedState = level.getBlockState(clicked);
                        if (clickedState.getBlock() != Blocks.GRASS_BLOCK && clickedState.getBlock() != Blocks.DIRT && clickedState.getBlock() != Blocks.FARMLAND)
                            return;
                        if (x == clicked.getX() && y == clicked.getY() && z == clicked.getZ()) return;
                        if (block == Blocks.GRASS_BLOCK || block == Blocks.DIRT) {
                            BlockPos pos = BlockPos.containing(x, y, z);
                            BlockState newState = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 5);
                            level.setBlockAndUpdate(pos, newState);
                            level.setBlock(pos, newState, 4);
                            level.getChunk(pos).setBlockState(pos, newState, true);
                        }
                    });
        }
        return result;
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return ComponentData.getOrCreateComponent(stack, "Scope", false) ? BAR_COLOR_SCOPE : BAR_COLOR_BASE;
    }
}
