package com.zhouzhi.emeraldcraft.item.support;

import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

import java.util.Set;

public class EchoEmeraldItem extends Item {
    private static final String X = "echo_x";
    private static final String Y = "echo_y";
    private static final String Z = "echo_z";
    private static final String DIM = "echo_dim";

    public EchoEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).durability(256));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.success(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }
        if (!player.isShiftKeyDown()) {
            TagChange.saveComponent(stack, X, player.getX());
            TagChange.saveComponent(stack, Y, player.getY());
            TagChange.saveComponent(stack, Z, player.getZ());
            TagChange.saveComponent(stack, DIM, serverLevel.dimension().location().toString());
            SimpleUse.Message.send(player, Component.translatable(
                    "message.emeraldcraft.echo_set",
                    String.format("%.1f", player.getX()),
                    String.format("%.1f", player.getY()),
                    String.format("%.1f", player.getZ())
            ).withStyle(ChatFormatting.AQUA), true);
            serverLevel.sendParticles(ParticleTypes.SCULK_SOUL,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    16, 0.4D, 0.6D, 0.4D, 0.02D);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 0.8F, 1.2F);
            return InteractionResultHolder.success(stack);
        }
        String dim = TagChange.getOrCreateComponent(stack, DIM, "");
        if (dim.isEmpty()) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.echo_not_set"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!dim.equals(serverLevel.dimension().location().toString())) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.echo_dimension"), true);
            return InteractionResultHolder.fail(stack);
        }
        double x = TagChange.getOrCreateComponent(stack, X, 0.0D);
        double y = TagChange.getOrCreateComponent(stack, Y, 0.0D);
        double z = TagChange.getOrCreateComponent(stack, Z, 0.0D);
        if (!serverLevel.isLoaded(BlockPos.containing(x, y, z))) {
            SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.echo_unloaded"), true);
            return InteractionResultHolder.fail(stack);
        }
        serverLevel.sendParticles(ParticleTypes.SCULK_SOUL,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                24, 0.4D, 0.8D, 0.4D, 0.05D);
        player.teleportTo(serverLevel, x, y, z, Set.<RelativeMovement>of(), player.getYRot(), player.getXRot());
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                x, y + 1.0D, z,
                32, 0.4D, 0.8D, 0.4D, 0.1D);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 0.8F);
        SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.echo_teleport").withStyle(ChatFormatting.LIGHT_PURPLE), true);
        if (!SimpleUse.GameTypeGetter.isCreativeOrSpectator(player)) {
            stack.hurtAndBreak(32, serverLevel, player, item -> {
            });
        }
        player.getCooldowns().addCooldown(this, 200);
        return InteractionResultHolder.success(stack);
    }
}
