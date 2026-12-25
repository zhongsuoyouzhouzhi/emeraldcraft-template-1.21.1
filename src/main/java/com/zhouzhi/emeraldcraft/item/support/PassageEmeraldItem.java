package com.zhouzhi.emeraldcraft.item.support;


import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import com.zhouzhi.emeraldcraft.util.message.MessageUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class PassageEmeraldItem extends Item {
    private static final int MIN_DISTANCE = 96;
    private static final int MAX_DISTANCE = 640;
    private static final int ATTEMPTS = 8;

    public PassageEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.EPIC).stacksTo(16));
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
        Vec3 destination = findDestination(serverLevel, player);
        if (destination == null) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.passage_failed"), true);
            return InteractionResultHolder.fail(stack);
        }
        Vec3 origin = player.position();
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                origin.x, origin.y + 1.0D, origin.z,
                60, 0.5D, 1.0D, 0.5D, 0.4D);
        serverLevel.playSound(null, origin.x, origin.y, origin.z, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (player.isPassenger()) {
            player.stopRiding();
        }
        player.teleportTo(serverLevel, destination.x, destination.y, destination.z, Set.<RelativeMovement>of(), player.getYRot(), player.getXRot());
        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                destination.x, destination.y + 1.0D, destination.z,
                60, 0.5D, 1.0D, 0.5D, 0.3D);
        serverLevel.playSound(null, destination.x, destination.y, destination.z, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!GameModeUtils.isCreativeOrSpectator(player)) {
            stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, 40);
        MessageUtils.send(player, Component.translatable(
                "message.emeraldcraft.passage_teleport",
                (int) Math.floor(destination.x),
                (int) Math.floor(destination.z)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return InteractionResultHolder.success(stack);
    }

    private static Vec3 findDestination(ServerLevel level, Player player) {
        RandomSource random = level.getRandom();
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            int distance = MIN_DISTANCE + random.nextInt(MAX_DISTANCE - MIN_DISTANCE);
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * distance);
            if (level.getChunk(x >> 4, z >> 4, ChunkStatus.FULL, true) == null) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y <= level.getMinBuildHeight() + 1) {
                continue;
            }
            BlockPos ground = new BlockPos(x, y - 1, z);
            if (!level.getFluidState(ground).isEmpty()) {
                continue;
            }
            if (!level.getWorldBorder().isWithinBounds(new BlockPos(x, y, z))) {
                continue;
            }
            Vec3 target = new Vec3(x + 0.5D, y, z + 0.5D);
            AABB box = player.getBoundingBox().move(target.subtract(player.position()));
            if (!level.noCollision(player, box)) {
                continue;
            }
            return target;
        }
        return null;
    }
}
