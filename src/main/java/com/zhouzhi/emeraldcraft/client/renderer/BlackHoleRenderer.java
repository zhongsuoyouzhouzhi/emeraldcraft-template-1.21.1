package com.zhouzhi.emeraldcraft.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.entity.BlackHoleEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class BlackHoleRenderer extends EntityRenderer<BlackHoleEntity> {
    private static final ResourceLocation SPHERE_TEXTURE = ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "textures/entity/black_hole_3d.png");
    private static final ResourceLocation DISK_TEXTURE = ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "textures/entity/black_hole_accretion_disk.png");
    public static final RenderType SPHERE_TYPE = createType("emeraldcraft_black_hole_sphere", SPHERE_TEXTURE,
            RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER, RenderStateShard.NO_TRANSPARENCY, false, true);
    public static final RenderType DISK_TYPE = createType("emeraldcraft_black_hole_disk", DISK_TEXTURE,
            RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER, RenderStateShard.TRANSLUCENT_TRANSPARENCY, true, true);
    public static final RenderType HALO_TYPE = createType("emeraldcraft_black_hole_halo", SPHERE_TEXTURE,
            RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER, RenderStateShard.TRANSLUCENT_TRANSPARENCY, true, false);
    private static final int LATITUDE_SEGMENTS = 24;
    private static final int LONGITUDE_SEGMENTS = 36;
    private static final int DISK_SEGMENTS = 64;
    private static final float DISK_INNER = 1.15F;
    private static final float DISK_OUTER = 2.75F;

    public BlackHoleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(@NotNull BlackHoleEntity entity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight) {
    }

    public static void renderAt(BlackHoleEntity entity, PoseStack poseStack, MultiBufferSource buffer, float partialTicks, Vec3 cameraPos) {
        float radius = entity.getBodyRadius();
        if (radius <= 0.02F) {
            return;
        }
        poseStack.pushPose();
        poseStack.scale(radius, radius, radius);
        drawSphere(buffer.getBuffer(SPHERE_TYPE), poseStack.last());
        poseStack.popPose();
        if (entity.hasAccretionDisk()) {
            float progress = Mth.clamp((entity.getDiskAppearTicks() + partialTicks) / BlackHoleEntity.DISK_APPEAR_TICKS, 0.0F, 1.0F);
            float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
            float diskScale = 0.35F + 0.65F * eased;
            poseStack.pushPose();
            poseStack.scale(radius, radius, radius);
            poseStack.scale(diskScale, diskScale, diskScale);
            poseStack.mulPose(Axis.XP.rotationDegrees(25.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-8.0F));
            drawAccretionDisk(buffer.getBuffer(DISK_TYPE), poseStack.last(), entity, partialTicks, eased);
            poseStack.popPose();
        }
        if (entity.hasEventHorizon()) {
            float progress = Mth.clamp((entity.getHorizonAppearTicks() + partialTicks) / BlackHoleEntity.HORIZON_APPEAR_TICKS, 0.0F, 1.0F);
            if (progress > 0.001F) {
                poseStack.pushPose();
                poseStack.scale(radius, radius, radius);
                drawEventHorizon(buffer.getBuffer(HALO_TYPE), poseStack.last(), progress, cameraPos, entity, radius);
                poseStack.popPose();
            }
        }
    }

    private static RenderType createType(String name, ResourceLocation texture, RenderStateShard.ShaderStateShard shader,
                                         RenderStateShard.TransparencyStateShard transparency, boolean translucent, boolean writeDepth) {
        return RenderType.create(
                name,
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                translucent,
                false,
                RenderType.CompositeState.builder()
                        .setShaderState(shader)
                        .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                        .setTransparencyState(transparency)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(writeDepth ? RenderStateShard.COLOR_DEPTH_WRITE : RenderStateShard.COLOR_WRITE)
                        .createCompositeState(translucent)
        );
    }

    private static void drawSphere(VertexConsumer consumer, PoseStack.Pose pose) {
        for (int lat = 0; lat < LATITUDE_SEGMENTS; lat++) {
            float theta0 = (float) Math.PI * lat / LATITUDE_SEGMENTS;
            float theta1 = (float) Math.PI * (lat + 1) / LATITUDE_SEGMENTS;
            for (int lon = 0; lon < LONGITUDE_SEGMENTS; lon++) {
                float phi0 = (float) (Math.PI * 2.0D * lon / LONGITUDE_SEGMENTS);
                float phi1 = (float) (Math.PI * 2.0D * (lon + 1) / LONGITUDE_SEGMENTS);
                addSphereVertex(consumer, pose, theta0, phi0);
                addSphereVertex(consumer, pose, theta1, phi0);
                addSphereVertex(consumer, pose, theta1, phi1);
                addSphereVertex(consumer, pose, theta0, phi1);
            }
        }
    }

    private static void addSphereVertex(VertexConsumer consumer, PoseStack.Pose pose, float theta, float phi) {
        float sinTheta = Mth.sin(theta);
        float x = sinTheta * Mth.cos(phi);
        float y = Mth.cos(theta);
        float z = sinTheta * Mth.sin(phi);
        consumer.addVertex(pose, x, y, z)
                .setColor(0, 0, 0, 255)
                .setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose, x, y, z);
    }

    private static void drawAccretionDisk(VertexConsumer consumer, PoseStack.Pose pose, BlackHoleEntity entity, float partialTicks, float alphaFactor) {
        double spin = entity.tickCount * 0.035D + partialTicks * 0.035D;
        float thickness = 0.055F;
        int alpha = Math.max(0, Math.min(255, (int) (255.0F * alphaFactor)));
        for (int i = 0; i < DISK_SEGMENTS; i++) {
            double a0 = Math.PI * 2.0D * i / DISK_SEGMENTS;
            double a1 = Math.PI * 2.0D * (i + 1) / DISK_SEGMENTS;
            double wave0 = Math.sin(a0 * 3.0D + spin * 1.6D) * 0.06D;
            double wave1 = Math.sin(a1 * 3.0D + spin * 1.6D) * 0.06D;
            float x00 = (float) (Math.cos(a0) * DISK_INNER);
            float z00 = (float) (Math.sin(a0) * DISK_INNER);
            float x01 = (float) (Math.cos(a1) * DISK_INNER);
            float z01 = (float) (Math.sin(a1) * DISK_INNER);
            float x10 = (float) (Math.cos(a0) * DISK_OUTER);
            float z10 = (float) (Math.sin(a0) * DISK_OUTER);
            float x11 = (float) (Math.cos(a1) * DISK_OUTER);
            float z11 = (float) (Math.sin(a1) * DISK_OUTER);
            float y0 = (float) wave0;
            float y1 = (float) wave1;
            float u00 = diskU(DISK_INNER, a0, spin);
            float v00 = diskV(DISK_INNER, a0, spin);
            float u01 = diskU(DISK_INNER, a1, spin);
            float v01 = diskV(DISK_INNER, a1, spin);
            float u10 = diskU(DISK_OUTER, a0, spin);
            float v10 = diskV(DISK_OUTER, a0, spin);
            float u11 = diskU(DISK_OUTER, a1, spin);
            float v11 = diskV(DISK_OUTER, a1, spin);
            addDiskVertex(consumer, pose, x00, y0, z00, u00, v00, 0.0F, 1.0F, 0.0F, alpha);
            addDiskVertex(consumer, pose, x10, y0, z10, u10, v10, 0.0F, 1.0F, 0.0F, alpha);
            addDiskVertex(consumer, pose, x11, y1, z11, u11, v11, 0.0F, 1.0F, 0.0F, alpha);
            addDiskVertex(consumer, pose, x01, y1, z01, u01, v01, 0.0F, 1.0F, 0.0F, alpha);
            addDiskVertex(consumer, pose, x00, y0 - thickness, z00, u00, v00, 0.0F, -1.0F, 0.0F, alpha);
            addDiskVertex(consumer, pose, x01, y1 - thickness, z01, u01, v01, 0.0F, -1.0F, 0.0F, alpha);
            addDiskVertex(consumer, pose, x11, y1 - thickness, z11, u11, v11, 0.0F, -1.0F, 0.0F, alpha);
            addDiskVertex(consumer, pose, x10, y0 - thickness, z10, u10, v10, 0.0F, -1.0F, 0.0F, alpha);
            addDiskVertex(consumer, pose, x10, y0, z10, u10, v10, x10, 0.0F, z10, alpha);
            addDiskVertex(consumer, pose, x10, y0 - thickness, z10, u10, v10, x10, 0.0F, z10, alpha);
            addDiskVertex(consumer, pose, x11, y1 - thickness, z11, u11, v11, x11, 0.0F, z11, alpha);
            addDiskVertex(consumer, pose, x11, y1, z11, u11, v11, x11, 0.0F, z11, alpha);
        }
    }

    private static void drawEventHorizon(VertexConsumer consumer, PoseStack.Pose pose, float progress, Vec3 cameraPos, BlackHoleEntity entity, float bodyRadius) {
        float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
        float shellRadius = 1.04F + 0.28F * eased;
        Vec3 cameraLocal = cameraPos.subtract(entity.position()).scale(1.0D / bodyRadius);
        double length = cameraLocal.length();
        Vec3 viewDirection = length > 1.0E-5D ? cameraLocal.scale(1.0D / length) : new Vec3(0.0D, 0.0D, 1.0D);
        int latSegments = 18;
        int lonSegments = 32;
        for (int lat = 0; lat < latSegments; lat++) {
            float theta0 = (float) Math.PI * lat / latSegments;
            float theta1 = (float) Math.PI * (lat + 1) / latSegments;
            for (int lon = 0; lon < lonSegments; lon++) {
                float phi0 = (float) (Math.PI * 2.0D * lon / lonSegments);
                float phi1 = (float) (Math.PI * 2.0D * (lon + 1) / lonSegments);
                addHaloVertex(consumer, pose, theta0, phi0, shellRadius, viewDirection, eased);
                addHaloVertex(consumer, pose, theta1, phi0, shellRadius, viewDirection, eased);
                addHaloVertex(consumer, pose, theta1, phi1, shellRadius, viewDirection, eased);
                addHaloVertex(consumer, pose, theta0, phi1, shellRadius, viewDirection, eased);
            }
        }
    }

    private static void addHaloVertex(VertexConsumer consumer, PoseStack.Pose pose, float theta, float phi, float shellRadius, Vec3 viewDirection, float progress) {
        float sinTheta = Mth.sin(theta);
        float nx = sinTheta * Mth.cos(phi);
        float ny = Mth.cos(theta);
        float nz = sinTheta * Mth.sin(phi);
        double facing = Math.abs(nx * viewDirection.x + ny * viewDirection.y + nz * viewDirection.z);
        float rim = (float) (1.0D - Math.min(1.0D, facing));
        rim = rim * rim;
        float intensity = 0.18F + 0.82F * rim;
        int alpha = Math.max(0, Math.min(255, (int) (intensity * progress * 215.0F)));
        int red = (int) (150.0F + 95.0F * rim);
        int green = (int) (225.0F + 30.0F * rim);
        int blue = 255;
        consumer.addVertex(pose, nx * shellRadius, ny * shellRadius, nz * shellRadius)
                .setColor(red, green, blue, alpha)
                .setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose, nx, ny, nz);
    }

    private static float diskU(float radius, double angle, double spin) {
        return (float) (0.5D + Math.cos(angle + spin) * 0.5D * radius / DISK_OUTER);
    }

    private static float diskV(float radius, double angle, double spin) {
        return (float) (0.5D + Math.sin(angle + spin) * 0.5D * radius / DISK_OUTER);
    }

    private static void addDiskVertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                                      float u, float v, float nx, float ny, float nz, int alpha) {
        consumer.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose, nx, ny, nz);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull BlackHoleEntity entity) {
        return SPHERE_TEXTURE;
    }
}
