package com.zhouzhi.emeraldcraft.item.support;


import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class WayfarerEmeraldItem extends Item {
    private static final double DISTANCE = 8.0D;

    public WayfarerEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).durability(512));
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
        Vec3 look = player.getViewVector(1.0F);
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(look.scale(DISTANCE));
        BlockHitResult hit = serverLevel.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 target = hit.getType() == HitResult.Type.MISS ? to : hit.getLocation().subtract(look.scale(0.5D));
        if (!serverLevel.noCollision(player, player.getBoundingBox().move(target.subtract(player.position())))) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.wayfarer_blocked"), true);
            return InteractionResultHolder.fail(stack);
        }
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                32, 0.4D, 0.8D, 0.4D, 0.1D);
        player.teleportTo(serverLevel, target.x, target.y, target.z, Set.<RelativeMovement>of(), player.getYRot(), player.getXRot());
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                target.x, target.y + 1.0D, target.z,
                24, 0.3D, 0.6D, 0.3D, 0.05D);
        serverLevel.playSound(null, target.x, target.y, target.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.2F);
        if (!GameModeUtils.isCreativeOrSpectator(player)) {
            stack.hurtAndBreak(10, serverLevel, player, item -> {
            });
        }
        player.getCooldowns().addCooldown(this, 80);
        return InteractionResultHolder.success(stack);
    }
}
