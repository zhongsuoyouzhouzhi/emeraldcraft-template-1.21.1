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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ArchitectEmeraldItem extends Item {
    private static final int MAX_VOLUME = 4096;

    public ArchitectEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).durability(8192));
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
            clear(stack);
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.architect_cleared"), true);
            return InteractionResult.CONSUME;
        }
        if (!ComponentData.getOrCreateComponent(stack, "arch_set", false)) {
            ComponentData.saveComponent(stack, "arch_set", true);
            ComponentData.saveComponent(stack, "arch_x1", pos.getX());
            ComponentData.saveComponent(stack, "arch_y1", pos.getY());
            ComponentData.saveComponent(stack, "arch_z1", pos.getZ());
            ComponentData.saveComponent(stack, "arch_state", BuiltInRegistries.BLOCK.getKey(serverLevel.getBlockState(pos).getBlock()).toString());
            if (player != null) {
                MessageUtils.send(player, Component.translatable("message.emeraldcraft.architect_corner_a"), true);
            }
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    16, 0.3D, 0.3D, 0.3D, 0.02D);
            return InteractionResult.CONSUME;
        }
        int x1 = ComponentData.getOrCreateComponent(stack, "arch_x1", 0);
        int y1 = ComponentData.getOrCreateComponent(stack, "arch_y1", 0);
        int z1 = ComponentData.getOrCreateComponent(stack, "arch_z1", 0);
        String stateKey = ComponentData.getOrCreateComponent(stack, "arch_state", "");
        int minX = Math.min(x1, pos.getX());
        int minY = Math.min(y1, pos.getY());
        int minZ = Math.min(z1, pos.getZ());
        int maxX = Math.max(x1, pos.getX());
        int maxY = Math.max(y1, pos.getY());
        int maxZ = Math.max(z1, pos.getZ());
        long volume = (long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
        clear(stack);
        if (volume > MAX_VOLUME) {
            if (player != null) {
                MessageUtils.send(player, Component.translatable("message.emeraldcraft.architect_too_large", MAX_VOLUME), true);
            }
            return InteractionResult.CONSUME;
        }
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(stateKey));
        BlockState fill = block == null ? null : block.defaultBlockState();
        if (fill == null || fill.isAir()) {
            if (player != null) {
                MessageUtils.send(player, Component.translatable("message.emeraldcraft.architect_invalid"), true);
            }
            return InteractionResult.CONSUME;
        }
        int placed = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos target = new BlockPos(x, y, z);
                    BlockEntity blockEntity = serverLevel.getBlockEntity(target);
                    if (blockEntity != null) continue;
                    BlockState current = serverLevel.getBlockState(target);
                    if (current == fill) continue;
                    if (current.getDestroySpeed(serverLevel, target) < 0.0F) continue;
                    serverLevel.setBlockAndUpdate(target, fill);
                    placed++;
                }
            }
        }
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                (minX + maxX) * 0.5D + 0.5D, (minY + maxY) * 0.5D + 0.5D, (minZ + maxZ) * 0.5D + 0.5D,
                40, (maxX - minX) * 0.5D + 0.5D, (maxY - minY) * 0.5D + 0.5D, (maxZ - minZ) * 0.5D + 0.5D, 0.02D);
        serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.7F, 1.6F);
        if (player != null) {
            MessageUtils.send(player, Component.translatable("message.emeraldcraft.architect_filled", placed)
                    .withStyle(ChatFormatting.AQUA), true);
            if (!GameModeUtils.isCreativeOrSpectator(player)) {
                stack.hurtAndBreak(Math.max(1, placed / 64), serverLevel, player, item -> {
                });
            }
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResult.CONSUME;
    }

    private static void clear(ItemStack stack) {
        ComponentData.saveComponent(stack, "arch_set", false);
        ComponentData.saveComponent(stack, "arch_x1", 0);
        ComponentData.saveComponent(stack, "arch_y1", 0);
        ComponentData.saveComponent(stack, "arch_z1", 0);
        ComponentData.saveComponent(stack, "arch_state", "");
    }
}
