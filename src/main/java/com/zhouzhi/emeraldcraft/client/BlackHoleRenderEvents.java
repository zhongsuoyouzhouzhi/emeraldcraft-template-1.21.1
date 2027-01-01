package com.zhouzhi.emeraldcraft.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.client.renderer.BlackHoleRenderer;
import com.zhouzhi.emeraldcraft.entity.BlackHoleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID, value = Dist.CLIENT)
public final class BlackHoleRenderEvents {
    private static final Logger LOGGER = LoggerFactory.getLogger("emeraldcraft-blackhole-post");
    private static final ResourceLocation POST_CHAIN_ID = ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "shaders/post/black_hole.json");
    private static final int MAX_HOLES = 4;
    private static final int MAX_CANDIDATES = 12;
    private static final float[] HOLE_VALUES = new float[MAX_HOLES * 6];
    private static final float[] CANDIDATE_DATA = new float[MAX_CANDIDATES * 6];
    private static final double[] CANDIDATE_DISTANCE = new double[MAX_CANDIDATES];
    private static final String[][] HOLE_UNIFORMS = new String[MAX_HOLES][6];
    private static int candidateCount;
    private static int holeCount;
    private static PostChain postChain;
    private static boolean postDisabled;
    private static int postWidth = -1;
    private static int postHeight = -1;

    static {
        for (int i = 0; i < MAX_HOLES; i++) {
            HOLE_UNIFORMS[i][0] = "H" + i + "X";
            HOLE_UNIFORMS[i][1] = "H" + i + "Y";
            HOLE_UNIFORMS[i][2] = "H" + i + "R";
            HOLE_UNIFORMS[i][3] = "H" + i + "L";
            HOLE_UNIFORMS[i][4] = "H" + i + "B";
            HOLE_UNIFORMS[i][5] = "H" + i + "D";
        }
    }

    private BlackHoleRenderEvents() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        RenderLevelStageEvent.Stage stage = event.getStage();
        if (stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            renderBlackHoles(event);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            processPostEffects(event);
        }
    }

    private static void renderBlackHoles(RenderLevelStageEvent event) {
        PoseStack poseStack = event.getPoseStack();
        if (poseStack == null) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        candidateCount = 0;
        holeCount = 0;
        Vec3 cameraPos = event.getCamera().getPosition();
        float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        boolean rendered = false;
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof BlackHoleEntity blackHole) || blackHole.getBodyRadius() <= 0.02F) {
                continue;
            }
            collectCandidate(event, blackHole);
            poseStack.pushPose();
            poseStack.translate(blackHole.getX() - cameraPos.x, blackHole.getY() - cameraPos.y, blackHole.getZ() - cameraPos.z);
            BlackHoleRenderer.renderAt(blackHole, poseStack, buffer, partialTicks, cameraPos);
            poseStack.popPose();
            rendered = true;
        }
        if (rendered) {
            buffer.endBatch(BlackHoleRenderer.SPHERE_TYPE);
            buffer.endBatch(BlackHoleRenderer.DISK_TYPE);
            buffer.endBatch(BlackHoleRenderer.STREAK_TYPE);
            buffer.endBatch(BlackHoleRenderer.HALO_TYPE);
        }
        selectCandidates();
    }

    private static void collectCandidate(RenderLevelStageEvent event, BlackHoleEntity hole) {
        if (candidateCount >= MAX_CANDIDATES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget target = minecraft.getMainRenderTarget();
        if (target == null) {
            return;
        }
        Vec3 cameraPos = event.getCamera().getPosition();
        double rx = hole.getX() - cameraPos.x;
        double ry = hole.getY() - cameraPos.y;
        double rz = hole.getZ() - cameraPos.z;
        Vector4f view = new Vector4f((float) rx, (float) ry, (float) rz, 1.0F);
        event.getModelViewMatrix().transform(view);
        if (view.z >= -0.05F) {
            collectBehindCameraCandidate(hole, view, target);
            return;
        }
        Vector4f clip = new Vector4f(view.x, view.y, view.z, 1.0F);
        event.getProjectionMatrix().transform(clip);
        if (clip.w <= 0.0001F) {
            return;
        }
        float uvX = (clip.x / clip.w) * 0.5F + 0.5F;
        float uvY = (clip.y / clip.w) * 0.5F + 0.5F;
        float m11 = event.getProjectionMatrix().m11();
        float radiusPx = hole.getBodyRadius() * m11 / (-view.z) * 0.5F * target.height;
        float maxRadiusPx = Math.max(target.width, target.height) * 1.5F;
        if (radiusPx > maxRadiusPx) {
            radiusPx = maxRadiusPx;
        }
        if (radiusPx < 1.2F) {
            return;
        }
        float margin = radiusPx * 5.0F / Math.max(1, target.height) + 0.15F;
        if (uvX < -margin || uvX > 1.0F + margin || uvY < -margin || uvY > 1.0F + margin) {
            return;
        }
        int slot = candidateCount++;
        int base = slot * 6;
        CANDIDATE_DATA[base] = uvX;
        CANDIDATE_DATA[base + 1] = uvY;
        CANDIDATE_DATA[base + 2] = radiusPx;
        CANDIDATE_DATA[base + 3] = 1.0F;
        CANDIDATE_DATA[base + 4] = 1.0F + 0.16F * hole.getJetLevel() + (hole.getMergeState() == 2 ? 0.25F : 0.0F);
        CANDIDATE_DATA[base + 5] = 1.0F + 0.22F * hole.getJetLevel();
        CANDIDATE_DISTANCE[slot] = view.x * view.x + view.y * view.y + view.z * view.z;
    }

    private static void collectBehindCameraCandidate(BlackHoleEntity hole, Vector4f view, RenderTarget target) {
        if (candidateCount >= MAX_CANDIDATES) {
            return;
        }
        float dx = view.x;
        float dy = view.y;
        float directionLength = (float) Math.hypot(dx, dy);
        float dirX;
        float dirY;
        if (directionLength < 1.0E-3F) {
            double angle = (hole.getId() * 1.618D) % (Math.PI * 2.0D);
            dirX = (float) Math.cos(angle);
            dirY = (float) Math.sin(angle);
        } else {
            dirX = dx / directionLength;
            dirY = dy / directionLength;
        }
        float width = target.width;
        float height = target.height;
        float edgeX = Math.abs(dirX) > 1.0E-4F ? (width * 0.5F) / Math.abs(dirX) : Float.MAX_VALUE;
        float edgeY = Math.abs(dirY) > 1.0E-4F ? (height * 0.5F) / Math.abs(dirY) : Float.MAX_VALUE;
        float edgeDistance = Math.min(edgeX, edgeY);
        float virtualRadius = Math.max(width, height) * 0.42F;
        float offset = edgeDistance + virtualRadius * 3.55F;
        float centerX = width * 0.5F + dirX * offset;
        float centerY = height * 0.5F + dirY * offset;
        double distance = Math.sqrt(view.x * view.x + view.y * view.y + view.z * view.z);
        float proximity = (float) Math.min(1.0D, (hole.getBodyRadius() * 6.0D) / Math.max(1.0D, distance));
        int slot = candidateCount++;
        int base = slot * 6;
        CANDIDATE_DATA[base] = centerX / width;
        CANDIDATE_DATA[base + 1] = centerY / height;
        CANDIDATE_DATA[base + 2] = virtualRadius;
        CANDIDATE_DATA[base + 3] = 0.55F + 0.35F * proximity;
        CANDIDATE_DATA[base + 4] = 0.30F + 0.25F * proximity;
        CANDIDATE_DATA[base + 5] = 1.1F + 0.2F * proximity;
        CANDIDATE_DISTANCE[slot] = view.x * view.x + view.y * view.y + view.z * view.z;
    }

    private static void selectCandidates() {
        boolean[] used = new boolean[MAX_CANDIDATES];
        holeCount = 0;
        while (holeCount < MAX_HOLES) {
            int best = -1;
            double bestDistance = Double.MAX_VALUE;
            for (int i = 0; i < candidateCount; i++) {
                if (!used[i] && CANDIDATE_DISTANCE[i] < bestDistance) {
                    bestDistance = CANDIDATE_DISTANCE[i];
                    best = i;
                }
            }
            if (best < 0) {
                break;
            }
            used[best] = true;
            System.arraycopy(CANDIDATE_DATA, best * 6, HOLE_VALUES, holeCount * 6, 6);
            holeCount++;
        }
    }

    private static void processPostEffects(RenderLevelStageEvent event) {
        int active = holeCount;
        if (postDisabled) {
            holeCount = 0;
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget target = minecraft.getMainRenderTarget();
        if (target == null) {
            holeCount = 0;
            return;
        }
        if (postChain == null) {
            try {
                PostChain chain = new PostChain(minecraft.getTextureManager(), minecraft.getResourceManager(), target, POST_CHAIN_ID);
                chain.resize(target.width, target.height);
                postChain = chain;
                postWidth = target.width;
                postHeight = target.height;
            } catch (Exception exception) {
                postDisabled = true;
                postChain = null;
                LOGGER.error("Failed to initialize black hole post-processing chain {}", POST_CHAIN_ID, exception);
                holeCount = 0;
                return;
            }
        }
        if (postWidth != target.width || postHeight != target.height) {
            postChain.resize(target.width, target.height);
            postWidth = target.width;
            postHeight = target.height;
        }
        if (active <= 0) {
            holeCount = 0;
            return;
        }
        float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        postChain.setUniform("ActiveCount", active);
        for (int i = 0; i < active; i++) {
            for (int field = 0; field < 6; field++) {
                postChain.setUniform(HOLE_UNIFORMS[i][field], HOLE_VALUES[i * 6 + field]);
            }
        }
        postChain.process(partialTicks);
        holeCount = 0;
    }

    public static void resetPostChain() {
        if (postChain != null) {
            try {
                postChain.close();
            } catch (Exception ignored) {
            }
            postChain = null;
        }
        postDisabled = false;
        postWidth = -1;
        postHeight = -1;
        holeCount = 0;
        candidateCount = 0;
    }
}
