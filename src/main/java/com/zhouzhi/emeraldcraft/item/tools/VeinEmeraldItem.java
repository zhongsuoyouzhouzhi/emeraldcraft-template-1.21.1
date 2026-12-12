package com.zhouzhi.emeraldcraft.item.tools;

import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class VeinEmeraldItem extends Item {
    public VeinEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).durability(1024));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        ServerPlayer player = context.getPlayer() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
        if (player != null && player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.CONSUME;
        }
        boolean creative = player != null && SimpleUse.GameTypeGetter.isCreativeOrSpectator(player);
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ServerPlayer miner = creative ? null : player;
        int count;
        if (SimpleUse.isLog(state.getBlock())) {
            count = SimpleUse.destroyLog(level, pos.getX(), pos.getY(), pos.getZ(), 2, true, miner);
        } else if (SimpleUse.isStone(state.getBlock())) {
            count = SimpleUse.destroyStone(level, pos.getX(), pos.getY(), pos.getZ(), 2, true, miner);
        } else if (SimpleUse.isDirt(state.getBlock())) {
            count = SimpleUse.destroyDirt(level, pos.getX(), pos.getY(), pos.getZ(), 2, true, miner);
        } else {
            return InteractionResult.PASS;
        }
        if (count <= 0) {
            return InteractionResult.PASS;
        }
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                24, 1.2D, 1.2D, 1.2D, 0.05D);
        serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.8F);
        if (player != null) {
            if (!creative) {
                stack.hurtAndBreak(Math.max(1, count / 8), serverLevel, player, item -> {
                });
            }
            player.getCooldowns().addCooldown(this, 80);
        }
        return InteractionResult.CONSUME;
    }
}
