package com.zhouzhi.emeraldcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class ShieldRenderUtils {
    private ShieldRenderUtils() {
    }

    public static boolean isBlocking(@NotNull Player player, ItemStack renderItem, Item item) {
        KeyMapping useKey = Minecraft.getInstance().options.keyUse;
        if (!useKey.isDown()) {
            return false;
        }
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return (main == renderItem && main.is(item) && renderItem == player.getUseItem())
                || (off == renderItem && off.is(item) && renderItem == player.getUseItem());
    }

    public static void render(ItemDisplayContext context, PoseStack poseStack) {
        if (context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(10F));
            poseStack.translate(0.1F, -0.25F, -0.05F);
        } else if (context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            poseStack.mulPose(Axis.ZN.rotationDegrees(10F));
            poseStack.translate(-0.1F, -0.25F, -0.05F);
        } else if (context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(30.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(60.0F));
            poseStack.translate(-0.2F, 0.2F, -0.1F);
            poseStack.scale(1.05F, 1.05F, 1.05F);
        } else if (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            poseStack.mulPose(Axis.ZN.rotationDegrees(30.0F));
            poseStack.mulPose(Axis.YN.rotationDegrees(60.0F));
            poseStack.translate(0.2F, 0.2F, -0.1F);
            poseStack.scale(1.05F, 1.05F, 1.05F);
        }
    }
}
