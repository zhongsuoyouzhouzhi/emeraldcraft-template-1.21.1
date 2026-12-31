package com.zhouzhi.emeraldcraft.item.special;

import com.zhouzhi.emeraldcraft.entity.BlackHoleEntity;
import com.zhouzhi.emeraldcraft.init.ModEnchantments;
import com.zhouzhi.emeraldcraft.util.entity.GameModeUtils;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SingularityEmeraldItem extends Item {
    public SingularityEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).durability(512).fireResistant());
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1;
    }

    @Override
    public int getEnchantmentValue() {
        return 20;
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
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(48.0D));
        BlockHitResult hit = serverLevel.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 center;
        if (hit.getType() == HitResult.Type.BLOCK) {
            center = Vec3.atCenterOf(hit.getBlockPos()).add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.6D));
        } else {
            center = end;
        }
        Holder<Enchantment> giantification = serverLevel.registryAccess()
                .lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.GIANTIFICATION);
        boolean giantified = stack.getEnchantmentLevel(giantification) > 0;
        BlackHoleEntity blackHole = new BlackHoleEntity(serverLevel, player, center, giantified);
        serverLevel.addFreshEntity(blackHole);
        serverLevel.playSound(null, center.x, center.y, center.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 2.0F, 0.5F);
        player.getCooldowns().addCooldown(this, 100);
        if (!GameModeUtils.isCreativeOrSpectator(player)) {
            stack.hurtAndBreak(200, serverLevel, player, item -> {
            });
        }
        return InteractionResultHolder.success(stack);
    }
}
