package com.zhouzhi.emeraldcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.client.renderer.BlackHoleRenderer;
import com.zhouzhi.emeraldcraft.entity.BlackHoleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID, value = Dist.CLIENT)
public final class BlackHoleRenderEvents {
    private BlackHoleRenderEvents() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        PoseStack poseStack = event.getPoseStack();
        if (poseStack == null) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Vec3 cameraPos = event.getCamera().getPosition();
        float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        boolean rendered = false;
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof BlackHoleEntity blackHole) || blackHole.getBodyRadius() <= 0.02F) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(blackHole.getX() - cameraPos.x, blackHole.getY() - cameraPos.y, blackHole.getZ() - cameraPos.z);
            BlackHoleRenderer.renderAt(blackHole, poseStack, buffer, partialTicks, cameraPos);
            poseStack.popPose();
            rendered = true;
        }
        if (rendered) {
            buffer.endBatch(BlackHoleRenderer.SPHERE_TYPE);
            buffer.endBatch(BlackHoleRenderer.DISK_TYPE);
            buffer.endBatch(BlackHoleRenderer.HALO_TYPE);
        }
    }
}
