package com.zhouzhi.emeraldcraft.item.building;


import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class PatternEmeraldItem extends Item {
    private static final String STATE = "pattern_state";

    public PatternEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).durability(1024));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        Player player = context.getPlayer();
        if (player != null && player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.CONSUME;
        }
        BlockPos pos = context.getClickedPos();
        if (player != null && player.isShiftKeyDown()) {
            BlockState state = serverLevel.getBlockState(pos);
            String key = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
            ComponentData.saveComponent(stack, STATE, key);
            MessageUtils.send(player, Component.translatable(
                    "message.emeraldcraft.pattern_copied",
                    state.getBlock().getName()
            ).withStyle(ChatFormatting.AQUA), true);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    12, 0.3D, 0.3D, 0.3D, 0.01D);
            return InteractionResult.CONSUME;
        }
        String key = ComponentData.getOrCreateComponent(stack, STATE, "");
        if (key.isEmpty()) {
            if (player != null) {
                MessageUtils.send(player, Component.translatable("message.emeraldcraft.pattern_empty"), true);
            }
            return InteractionResult.CONSUME;
        }
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(key));
        BlockState fill = block == null ? null : block.defaultBlockState();
        if (fill == null || fill.isAir()) {
            if (player != null) {
                MessageUtils.send(player, Component.translatable("message.emeraldcraft.pattern_empty"), true);
            }
            return InteractionResult.CONSUME;
        }
        BlockState clicked = serverLevel.getBlockState(pos);
        BlockPos target = clicked.canBeReplaced() ? pos : pos.relative(context.getClickedFace());
        if (!serverLevel.getBlockState(target).canBeReplaced()) {
            return InteractionResult.CONSUME;
        }
        serverLevel.setBlockAndUpdate(target, fill);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D,
                10, 0.3D, 0.3D, 0.3D, 0.01D);
        serverLevel.playSound(null, target, SoundEvents.ITEM_FRAME_PLACE, SoundSource.BLOCKS, 0.6F, 1.4F);
        if (player != null) {
            if (!GameModeUtils.isCreativeOrSpectator(player)) {
                stack.hurtAndBreak(1, serverLevel, player, item -> {
                });
            }
            player.getCooldowns().addCooldown(this, 2);
        }
        return InteractionResult.CONSUME;
    }
}
