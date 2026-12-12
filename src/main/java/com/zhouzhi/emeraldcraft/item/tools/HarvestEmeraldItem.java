package com.zhouzhi.emeraldcraft.item.tools;

import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

public class HarvestEmeraldItem extends Item {
    private static final int RADIUS = 4;
    private static final int MAX_BLOCKS = 64;

    public HarvestEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).durability(512));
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
        BlockPos origin = context.getClickedPos();
        RandomSource random = serverLevel.getRandom();
        int grown = 0;
        for (int dx = -RADIUS; dx <= RADIUS && grown < MAX_BLOCKS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS && grown < MAX_BLOCKS; dz++) {
                for (int dy = -3; dy <= 3 && grown < MAX_BLOCKS; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    BlockState state = serverLevel.getBlockState(pos);
                    if (!(state.getBlock() instanceof BonemealableBlock bonemealable)) continue;
                    if (!bonemealable.isValidBonemealTarget(serverLevel, pos, state)) continue;
                    bonemealable.performBonemeal(serverLevel, random, pos, state);
                    grown++;
                }
            }
        }
        if (grown <= 0) {
            return InteractionResult.PASS;
        }
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                origin.getX() + 0.5D, origin.getY() + 0.5D, origin.getZ() + 0.5D,
                48, RADIUS, 1.5D, RADIUS, 0.05D);
        serverLevel.sendParticles(ParticleTypes.COMPOSTER,
                origin.getX() + 0.5D, origin.getY() + 0.6D, origin.getZ() + 0.5D,
                24, RADIUS * 0.8D, 1.0D, RADIUS * 0.8D, 0.02D);
        serverLevel.playSound(null, origin, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 0.9F);
        if (player != null) {
            if (!SimpleUse.GameTypeGetter.isCreativeOrSpectator(player)) {
                stack.hurtAndBreak(5, serverLevel, player, item -> {
                });
            }
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResult.CONSUME;
    }
}
