package com.zhouzhi.emeraldcraft.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zhouzhi.emeraldcraft.client.MutationDisguiseClientData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityDisguiseRenderMixin {
    @Shadow
    public abstract void render(Entity entity, double x, double y, double z, float rotationYaw, float partialTicks,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight);

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$renderMutationDisguise(Entity entity, double x, double y, double z, float rotationYaw,
                                                     float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
                                                     int packedLight, CallbackInfo ci) {
        if (!(entity instanceof Player player)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        EntityType<?> type = MutationDisguiseClientData.getDisguiseType(player.getId());
        if (type == null) {
            return;
        }
        Entity fake = MutationDisguiseClientData.getOrCreateFake(player.getId(), type, minecraft.level);
        if (fake == null) {
            return;
        }
        fake.setPos(player.getX(), player.getY(), player.getZ());
        fake.xo = player.xo;
        fake.yo = player.yo;
        fake.zo = player.zo;
        fake.setYRot(player.getYRot());
        fake.setXRot(player.getXRot());
        fake.yRotO = player.yRotO;
        fake.xRotO = player.xRotO;
        fake.tickCount = player.tickCount;
        fake.setDeltaMovement(player.getDeltaMovement());
        fake.setInvisible(player.isInvisible());
        fake.setCustomName(player.getDisplayName());
        fake.setCustomNameVisible(true);
        if (fake instanceof LivingEntity living) {
            living.yHeadRot = player.yHeadRot;
            living.yHeadRotO = player.yHeadRotO;
            living.yBodyRot = player.yBodyRot;
            living.yBodyRotO = player.yBodyRotO;
            living.setSprinting(player.isSprinting());
            living.setSwimming(player.isSwimming());
            living.walkAnimation.setSpeed(player.walkAnimation.speed());
            living.walkAnimation.update(player.walkAnimation.speed(), 1.0F);
        }
        ci.cancel();
        this.render(fake, x, y, z, rotationYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
