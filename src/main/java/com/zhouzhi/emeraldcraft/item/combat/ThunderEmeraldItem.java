package com.zhouzhi.emeraldcraft.item.combat;

import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public class ThunderEmeraldItem extends Item {
    private static final double RANGE = 24.0D;
    private static final int MAX_TARGETS = 3;

    public ThunderEmeraldItem() {
        super(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).durability(1024));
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
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(RANGE), entity -> isValidTarget(entity, player))
                .stream()
                .sorted(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
                .limit(MAX_TARGETS)
                .toList();
        if (targets.isEmpty()) {
            Vec3 from = player.getEyePosition();
            Vec3 to = from.add(player.getViewVector(1.0F).scale(RANGE));
            BlockHitResult hit = serverLevel.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            double x = hit.getType() == HitResult.Type.MISS ? to.x : hit.getLocation().x;
            double y = hit.getType() == HitResult.Type.MISS ? to.y : hit.getLocation().y;
            double z = hit.getType() == HitResult.Type.MISS ? to.z : hit.getLocation().z;
            strike(serverLevel, player, x, y, z);
        } else {
            for (LivingEntity target : targets) {
                strike(serverLevel, player, target.getX(), target.getY(), target.getZ());
            }
        }
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                40, 1.0D, 1.5D, 1.0D, 0.2D);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.2F, 1.2F);
        if (!SimpleUse.GameTypeGetter.isCreativeOrSpectator(player)) {
            stack.hurtAndBreak(40, serverLevel, player, item -> {
            });
        }
        player.getCooldowns().addCooldown(this, 200);
        return InteractionResultHolder.success(stack);
    }

    private static boolean isValidTarget(LivingEntity entity, Player player) {
        if (entity == player || !entity.isAlive()) return false;
        if (entity instanceof Player) return false;
        return !(entity instanceof TamableAnimal tamable && tamable.isOwnedBy(player));
    }

    private static void strike(ServerLevel level, Player player, double x, double y, double z) {
        LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
        bolt.moveTo(x, y, z);
        bolt.setVisualOnly(false);
        bolt.setCause(player instanceof ServerPlayer serverPlayer ? serverPlayer : null);
        level.addFreshEntity(bolt);
    }
}
