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

import java.util.Random;

public class BlackHoleRenderer extends EntityRenderer<BlackHoleEntity> {
    private static final ResourceLocation SPHERE_TEXTURE = ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "textures/entity/black_hole_3d.png");
    private static final ResourceLocation DISK_TEXTURE = ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "textures/entity/black_hole_accretion_disk.png");
    public static final RenderType SPHERE_TYPE = createType("emeraldcraft_black_hole_sphere", SPHERE_TEXTURE,
            RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER, RenderStateShard.NO_TRANSPARENCY, false, true);
    public static final RenderType DISK_TYPE = createType("emeraldcraft_black_hole_disk", DISK_TEXTURE,
            RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER, RenderStateShard.TRANSLUCENT_TRANSPARENCY, true, false);
    public static final RenderType STREAK_TYPE = createType("emeraldcraft_black_hole_streak", SPHERE_TEXTURE,
            RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER, RenderStateShard.TRANSLUCENT_TRANSPARENCY, true, false);
    public static final RenderType HALO_TYPE = createType("emeraldcraft_black_hole_halo", SPHERE_TEXTURE,
            RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER, RenderStateShard.TRANSLUCENT_TRANSPARENCY, true, false);
    private static final int LATITUDE_SEGMENTS = 24;
    private static final int LONGITUDE_SEGMENTS = 36;
    private static final int DISK_SEGMENTS = 64;
    private static final float DISK_INNER = 1.15F;
    private static final float DISK_OUTER = 2.75F;
    private static final float DISK_THICKNESS = 0.03F;
    private static final float[] DISK_RADII = {1.15F, 1.50F, 1.90F, 2.33F, 2.75F};
    private static final int STREAK_COUNT = 72;
    private static final int STREAK_SEGMENTS = 6;
    private static final float[] STREAK_RADIUS = new float[STREAK_COUNT];
    private static final float[] STREAK_ANGLE = new float[STREAK_COUNT];
    private static final float[] STREAK_LENGTH = new float[STREAK_COUNT];
    private static final float[] STREAK_WIDTH = new float[STREAK_COUNT];
    private static final float[] STREAK_ALPHA = new float[STREAK_COUNT];
    private static final float[] STREAK_DRIFT = new float[STREAK_COUNT];
    private static final float[] STREAK_SPEED = new float[STREAK_COUNT];
    private static final double SHADOW_RADIUS_RS = 2.598076211353316D;
    private static final double DISK_INNER_RS = DISK_INNER * SHADOW_RADIUS_RS;
    private static final double DISK_OUTER_RS = DISK_OUTER * SHADOW_RADIUS_RS;
    private static final double LENS_COS_DEFLECT = Math.cos(0.35D);
    private static final int LENS_RING_COUNT = 12;
    private static final int LENS_ANGLE_COUNT = 72;
    private static final double[] LENS_RING_RADII = {
            2.599D, 2.66D, 2.74D, 2.86D, 3.03D, 3.27D, 3.60D, 4.05D, 4.65D, 5.45D, 6.60D, 8.20D
    };
    private static final int[] LENS_COLORS = new int[LENS_RING_COUNT * LENS_ANGLE_COUNT];

    static {
        Random random = new Random(0x5EEDC0DEL);
        for (int i = 0; i < STREAK_COUNT; i++) {
            float t = (i + random.nextFloat()) / STREAK_COUNT;
            float radial = (float) Math.pow(t, 1.25D);
            STREAK_RADIUS[i] = DISK_INNER + 0.07F + radial * (DISK_OUTER - DISK_INNER - 0.2F);
            STREAK_ANGLE[i] = random.nextFloat() * (float) Math.PI * 2.0F;
            STREAK_LENGTH[i] = 0.16F + random.nextFloat() * 0.82F;
            STREAK_WIDTH[i] = 0.012F + random.nextFloat() * 0.03F;
            STREAK_ALPHA[i] = 0.62F + random.nextFloat() * 0.38F;
            STREAK_DRIFT[i] = (random.nextFloat() - 0.5F) * 0.16F;
            STREAK_SPEED[i] = 0.72F + random.nextFloat() * 0.56F;
        }
    }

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
        int mergeState = entity.getMergeState();
        float pulse = 0.0F;
        if (mergeState != 0) {
            float mergeTime = entity.getMergeTicks() + partialTicks;
            pulse = mergeState == 1 ? 0.045F * Mth.sin(mergeTime * 0.85F) : 0.08F * Mth.sin(mergeTime * 1.5F);
        }
        float renderRadius = radius * (1.0F + pulse);
        float diskPitch = entity.getRenderDiskPitch(partialTicks);
        float diskYaw = entity.getRenderDiskYaw(partialTicks);
        Vec3 cameraBodyDir = cameraPos.subtract(entity.position());
        if (cameraBodyDir.lengthSqr() > 1.0E-6D) {
            cameraBodyDir = cameraBodyDir.normalize();
        }
        Vec3 cameraDiskDir = toDiskLocal(cameraBodyDir, diskPitch, diskYaw);
        poseStack.pushPose();
        poseStack.scale(renderRadius, renderRadius, renderRadius);
        drawSphere(buffer.getBuffer(SPHERE_TYPE), poseStack.last());
        poseStack.popPose();
        if (entity.hasAccretionDisk()) {
            float progress = Mth.clamp((entity.getDiskAppearTicks() + partialTicks) / BlackHoleEntity.DISK_APPEAR_TICKS, 0.0F, 1.0F);
            float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
            float diskScale = 0.35F + 0.65F * eased;
            poseStack.pushPose();
            poseStack.scale(renderRadius, renderRadius, renderRadius);
            poseStack.scale(diskScale, diskScale, diskScale);
            poseStack.mulPose(Axis.YP.rotationDegrees(diskYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(diskPitch));
            drawAccretionDisk(buffer.getBuffer(DISK_TYPE), poseStack.last(), entity, partialTicks, eased, cameraDiskDir);
            drawDiskStreaks(buffer.getBuffer(STREAK_TYPE), poseStack.last(), entity, partialTicks, eased, cameraDiskDir);
            poseStack.popPose();
        }
        if (entity.getJetLevel() > 0) {
            poseStack.pushPose();
            poseStack.scale(renderRadius, renderRadius, renderRadius);
            drawRelativisticJets(buffer.getBuffer(HALO_TYPE), poseStack.last(), entity, partialTicks);
            poseStack.popPose();
        }
        if (entity.hasEventHorizon()) {
            float progress = Mth.clamp((entity.getHorizonAppearTicks() + partialTicks) / BlackHoleEntity.HORIZON_APPEAR_TICKS, 0.0F, 1.0F);
            if (progress > 0.001F) {
                poseStack.pushPose();
                poseStack.scale(radius, radius, radius);
                drawEventHorizon(buffer.getBuffer(HALO_TYPE), poseStack.last(), progress, cameraPos, entity, radius,
                        partialTicks, diskPitch, diskYaw);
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

    private static double diskSpin(BlackHoleEntity entity, float partialTicks) {
        double spin = entity.tickCount * 0.035D + partialTicks * 0.035D;
        int mergeState = entity.getMergeState();
        if (mergeState == 2) {
            double mergeTime = entity.getMergeTicks() + partialTicks;
            spin += mergeTime * mergeTime * 0.0045D;
        } else if (mergeState == 1) {
            spin += (entity.getMergeTicks() + partialTicks) * 0.05D;
        }
        return spin;
    }

    private static float diskWave(double angle, double spin) {
        return (float) (Math.sin(angle * 3.0D + spin * 1.6D) * 0.022D);
    }

    private static Vec3 toDiskLocal(Vec3 v, float pitchDeg, float yawDeg) {
        double yaw = Math.toRadians(yawDeg);
        double pitch = Math.toRadians(pitchDeg);
        double x1 = v.x * Math.cos(yaw) - v.z * Math.sin(yaw);
        double z1 = v.x * Math.sin(yaw) + v.z * Math.cos(yaw);
        double y2 = v.y * Math.cos(pitch) + z1 * Math.sin(pitch);
        double z2 = -v.y * Math.sin(pitch) + z1 * Math.cos(pitch);
        return new Vec3(x1, y2, z2);
    }

    private static int diskRadialColor(float radial) {
        float x = Mth.clamp(radial, 0.0F, 1.0F);
        float r;
        float g;
        float b;
        if (x < 0.34F) {
            float t = x / 0.34F;
            r = Mth.lerp(t, 168.0F, 246.0F);
            g = Mth.lerp(t, 220.0F, 243.0F);
            b = Mth.lerp(t, 255.0F, 236.0F);
        } else if (x < 0.68F) {
            float t = (x - 0.34F) / 0.34F;
            r = Mth.lerp(t, 246.0F, 255.0F);
            g = Mth.lerp(t, 243.0F, 170.0F);
            b = Mth.lerp(t, 236.0F, 92.0F);
        } else {
            float t = (x - 0.68F) / 0.32F;
            r = Mth.lerp(t, 255.0F, 226.0F);
            g = Mth.lerp(t, 170.0F, 78.0F);
            b = Mth.lerp(t, 92.0F, 38.0F);
        }
        return ((int) Mth.clamp(r, 0.0F, 255.0F) << 16) | ((int) Mth.clamp(g, 0.0F, 255.0F) << 8) | (int) Mth.clamp(b, 0.0F, 255.0F);
    }

    private static int shiftDopplerColor(int rgb, float doppler) {
        float r = (rgb >> 16) & 255;
        float g = (rgb >> 8) & 255;
        float b = rgb & 255;
        if (doppler > 0.0F) {
            float t = Math.min(1.0F, doppler * 2.2F);
            r = Mth.lerp(t * 0.30F, r, 228.0F);
            g = Mth.lerp(t * 0.20F, g, 244.0F);
            b = Mth.lerp(t * 0.28F, b, 255.0F);
        } else {
            float t = Math.min(1.0F, -doppler * 2.4F);
            r = Mth.lerp(t * 0.12F, r, 255.0F);
            g = Mth.lerp(t * 0.35F, g, 112.0F);
            b = Mth.lerp(t * 0.50F, b, 48.0F);
        }
        int ir = Math.max(0, Math.min(255, (int) r));
        int ig = Math.max(0, Math.min(255, (int) g));
        int ib = Math.max(0, Math.min(255, (int) b));
        return (ir << 16) | (ig << 8) | ib;
    }

    private static int lerpColorWhite(int rgb, float amount) {
        float r = (rgb >> 16) & 255;
        float g = (rgb >> 8) & 255;
        float b = rgb & 255;
        r += (255.0F - r) * amount;
        g += (255.0F - g) * amount;
        b += (255.0F - b) * amount;
        return ((int) r << 16) | ((int) g << 8) | (int) b;
    }

    private static float dopplerAlphaMul(float doppler) {
        float base = 1.0F + 0.85F * doppler;
        if (base < 0.1F) {
            base = 0.1F;
        }
        float boost = base * base * base;
        return Mth.clamp(0.20F + 0.55F * boost, 0.20F, 1.0F);
    }

    private static float dopplerAt(float radius, double angle, Vec3 cameraDiskDir) {
        double cr = radius * SHADOW_RADIUS_RS;
        double beta = Math.min(0.62D, Math.sqrt(0.5D / Math.max(cr, 1.5D)));
        double tangentDot = -Math.sin(angle) * cameraDiskDir.x + Math.cos(angle) * cameraDiskDir.z;
        return (float) (beta * tangentDot);
    }

    private static int dopplerAlpha(int baseAlpha, float doppler) {
        return Math.max(0, Math.min(255, (int) (baseAlpha * dopplerAlphaMul(doppler))));
    }

    private static void drawAccretionDisk(VertexConsumer consumer, PoseStack.Pose pose, BlackHoleEntity entity, float partialTicks, float alphaFactor, Vec3 cameraDiskDir) {
        double spin = diskSpin(entity, partialTicks);
        float thickness = DISK_THICKNESS;
        int baseAlpha = Math.max(0, Math.min(255, (int) (255.0F * alphaFactor)));
        if (baseAlpha <= 1) {
            return;
        }
        for (int i = 0; i < DISK_SEGMENTS; i++) {
            double a0 = Math.PI * 2.0D * i / DISK_SEGMENTS;
            double a1 = Math.PI * 2.0D * (i + 1) / DISK_SEGMENTS;
            float y0 = diskWave(a0, spin);
            float y1 = diskWave(a1, spin);
            float c0 = (float) Math.cos(a0);
            float s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1);
            float s1 = (float) Math.sin(a1);
            for (int ring = 0; ring < DISK_RADII.length - 1; ring++) {
                float rIn = DISK_RADII[ring];
                float rOut = DISK_RADII[ring + 1];
                float radIn = (rIn - DISK_INNER) / (DISK_OUTER - DISK_INNER);
                float radOut = (rOut - DISK_INNER) / (DISK_OUTER - DISK_INNER);
                int baseIn = diskRadialColor(radIn);
                int baseOut = diskRadialColor(radOut);
                float dI0 = dopplerAt(rIn, a0, cameraDiskDir);
                float dI1 = dopplerAt(rIn, a1, cameraDiskDir);
                float dO0 = dopplerAt(rOut, a0, cameraDiskDir);
                float dO1 = dopplerAt(rOut, a1, cameraDiskDir);
                int cI0 = shiftDopplerColor(baseIn, dI0);
                int cI1 = shiftDopplerColor(baseIn, dI1);
                int cO0 = shiftDopplerColor(baseOut, dO0);
                int cO1 = shiftDopplerColor(baseOut, dO1);
                int aI0 = dopplerAlpha(baseAlpha, dI0);
                int aI1 = dopplerAlpha(baseAlpha, dI1);
                int aO0 = dopplerAlpha(baseAlpha, dO0);
                int aO1 = dopplerAlpha(baseAlpha, dO1);
                float uI0 = diskU(rIn, a0, spin);
                float vI0 = diskV(rIn, a0, spin);
                float uI1 = diskU(rIn, a1, spin);
                float vI1 = diskV(rIn, a1, spin);
                float uO0 = diskU(rOut, a0, spin);
                float vO0 = diskV(rOut, a0, spin);
                float uO1 = diskU(rOut, a1, spin);
                float vO1 = diskV(rOut, a1, spin);
                float xi0 = c0 * rIn;
                float zi0 = s0 * rIn;
                float xi1 = c1 * rIn;
                float zi1 = s1 * rIn;
                float xo0 = c0 * rOut;
                float zo0 = s0 * rOut;
                float xo1 = c1 * rOut;
                float zo1 = s1 * rOut;
                addColoredDiskVertex(consumer, pose, xi0, y0, zi0, uI0, vI0, 0.0F, 1.0F, 0.0F, cI0, aI0);
                addColoredDiskVertex(consumer, pose, xo0, y0, zo0, uO0, vO0, 0.0F, 1.0F, 0.0F, cO0, aO0);
                addColoredDiskVertex(consumer, pose, xo1, y1, zo1, uO1, vO1, 0.0F, 1.0F, 0.0F, cO1, aO1);
                addColoredDiskVertex(consumer, pose, xi1, y1, zi1, uI1, vI1, 0.0F, 1.0F, 0.0F, cI1, aI1);
                addColoredDiskVertex(consumer, pose, xi0, y0 - thickness, zi0, uI0, vI0, 0.0F, -1.0F, 0.0F, cI0, aI0);
                addColoredDiskVertex(consumer, pose, xi1, y1 - thickness, zi1, uI1, vI1, 0.0F, -1.0F, 0.0F, cI1, aI1);
                addColoredDiskVertex(consumer, pose, xo1, y1 - thickness, zo1, uO1, vO1, 0.0F, -1.0F, 0.0F, cO1, aO1);
                addColoredDiskVertex(consumer, pose, xo0, y0 - thickness, zo0, uO0, vO0, 0.0F, -1.0F, 0.0F, cO0, aO0);
                if (ring == DISK_RADII.length - 2) {
                    addColoredDiskVertex(consumer, pose, xo0, y0, zo0, uO0, vO0, c0, 0.0F, s0, cO0, aO0);
                    addColoredDiskVertex(consumer, pose, xo0, y0 - thickness, zo0, uO0, vO0, c0, 0.0F, s0, cO0, aO0);
                    addColoredDiskVertex(consumer, pose, xo1, y1 - thickness, zo1, uO1, vO1, c1, 0.0F, s1, cO1, aO1);
                    addColoredDiskVertex(consumer, pose, xo1, y1, zo1, uO1, vO1, c1, 0.0F, s1, cO1, aO1);
                }
            }
        }
    }

    private static void drawDiskStreaks(VertexConsumer consumer, PoseStack.Pose pose, BlackHoleEntity entity, float partialTicks, float alphaFactor, Vec3 cameraDiskDir) {
        double spin = diskSpin(entity, partialTicks);
        for (int i = 0; i < STREAK_COUNT; i++) {
            int baseAlpha = Math.max(0, Math.min(255, (int) (255.0F * STREAK_ALPHA[i] * alphaFactor)));
            if (baseAlpha <= 2) {
                continue;
            }
            double start = STREAK_ANGLE[i] + spin * STREAK_SPEED[i];
            float arc = STREAK_LENGTH[i];
            float baseRadius = STREAK_RADIUS[i];
            float halfWidth = STREAK_WIDTH[i] * 0.5F;
            for (int seg = 0; seg < STREAK_SEGMENTS; seg++) {
                float t0 = seg / (float) STREAK_SEGMENTS;
                float t1 = (seg + 1) / (float) STREAK_SEGMENTS;
                float taper0 = (float) Math.sin(t0 * Math.PI);
                float taper1 = (float) Math.sin(t1 * Math.PI);
                double a0 = start + arc * t0;
                double a1 = start + arc * t1;
                float r0 = baseRadius + STREAK_DRIFT[i] * t0;
                float r1 = baseRadius + STREAK_DRIFT[i] * t1;
                float w0 = Math.max(0.005F, halfWidth * (0.3F + 0.7F * taper0));
                float w1 = Math.max(0.005F, halfWidth * (0.3F + 0.7F * taper1));
                float y0 = diskWave(a0, spin);
                float y1 = diskWave(a1, spin);
                float radial0 = (r0 - DISK_INNER) / (DISK_OUTER - DISK_INNER);
                float radial1 = (r1 - DISK_INNER) / (DISK_OUTER - DISK_INNER);
                float d0 = dopplerAt(r0, a0, cameraDiskDir);
                float d1 = dopplerAt(r1, a1, cameraDiskDir);
                int color0 = shiftDopplerColor(lerpColorWhite(diskRadialColor(radial0), 0.55F), d0);
                int color1 = shiftDopplerColor(lerpColorWhite(diskRadialColor(radial1), 0.55F), d1);
                int alpha0 = dopplerAlpha(baseAlpha, d0);
                int alpha1 = dopplerAlpha(baseAlpha, d1);
                addDiskStreakSegment(consumer, pose, a0, a1, r0, r1, w0, w1, y0, y1, color0, alpha0, color1, alpha1, true);
                addDiskStreakSegment(consumer, pose, a0, a1, r0, r1, w0, w1, y0, y1, color0, alpha0, color1, alpha1, false);
            }
        }
    }

    private static void addDiskStreakSegment(VertexConsumer consumer, PoseStack.Pose pose, double a0, double a1,
                                             float r0, float r1, float w0, float w1, float y0, float y1,
                                             int color0, int alpha0, int color1, int alpha1, boolean top) {
        float c0 = (float) Math.cos(a0);
        float s0 = (float) Math.sin(a0);
        float c1 = (float) Math.cos(a1);
        float s1 = (float) Math.sin(a1);
        float yA = top ? y0 + 0.011F : y0 - DISK_THICKNESS - 0.011F;
        float yB = top ? y1 + 0.011F : y1 - DISK_THICKNESS - 0.011F;
        float ny = top ? 1.0F : -1.0F;
        float x00 = c0 * (r0 - w0);
        float z00 = s0 * (r0 - w0);
        float x01 = c0 * (r0 + w0);
        float z01 = s0 * (r0 + w0);
        float x10 = c1 * (r1 - w1);
        float z10 = s1 * (r1 - w1);
        float x11 = c1 * (r1 + w1);
        float z11 = s1 * (r1 + w1);
        addColoredDiskVertex(consumer, pose, x00, yA, z00, 0.5F, 0.5F, 0.0F, ny, 0.0F, color0, alpha0);
        addColoredDiskVertex(consumer, pose, x01, yA, z01, 0.5F, 0.5F, 0.0F, ny, 0.0F, color0, alpha0);
        addColoredDiskVertex(consumer, pose, x11, yB, z11, 0.5F, 0.5F, 0.0F, ny, 0.0F, color1, alpha1);
        addColoredDiskVertex(consumer, pose, x10, yB, z10, 0.5F, 0.5F, 0.0F, ny, 0.0F, color1, alpha1);
    }

    private static void drawEventHorizon(VertexConsumer consumer, PoseStack.Pose pose, float progress, Vec3 cameraPos,
                                         BlackHoleEntity entity, float bodyRadius, float partialTicks,
                                         float diskPitch, float diskYaw) {
        float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
        Vec3 cameraLocal = cameraPos.subtract(entity.position()).scale(1.0D / bodyRadius);
        double camLength = cameraLocal.length();
        Vec3 viewDirection = camLength > 1.0E-5D ? cameraLocal.scale(1.0D / camLength) : new Vec3(0.0D, 0.0D, 1.0D);
        Vec3 right;
        Vec3 up;
        if (Math.abs(viewDirection.y) > 0.98D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
            up = new Vec3(0.0D, 0.0D, viewDirection.y > 0.0D ? 1.0D : -1.0D);
        } else {
            right = new Vec3(0.0D, 1.0D, 0.0D).cross(viewDirection).normalize();
            up = viewDirection.cross(right).normalize();
        }
        double time = (entity.tickCount + partialTicks) * 0.05D;
        drawPhotonRing(consumer, pose, right, up, eased, time);
        if (entity.hasAccretionDisk() && camLength < 160.0D) {
            drawLensedDisk(consumer, pose, cameraLocal, viewDirection, right, up, eased, diskPitch, diskYaw);
        }
    }

    private static void drawPhotonRing(VertexConsumer consumer, PoseStack.Pose pose, Vec3 right, Vec3 up, float eased, double time) {
        int segments = 144;
        addSoftAnnulus(consumer, pose, right, up, 1.0F, 1.15F, segments, 128, 178, 255, 0.10F * eased);
        addThinRing(consumer, pose, right, up, 1.036F, 0.0035F, segments, 170, 214, 255, (int) (52.0F * eased), time, 0.35F);
        addThinRing(consumer, pose, right, up, 1.008F, 0.010F, segments, 236, 246, 255, (int) (238.0F * eased), time, 0.22F);
        addThinRing(consumer, pose, right, up, 1.0015F, 0.0035F, segments, 255, 255, 255, (int) (255.0F * eased), time, 0.12F);
    }

    private static void addSoftAnnulus(VertexConsumer consumer, PoseStack.Pose pose, Vec3 right, Vec3 up,
                                       float innerRadius, float outerRadius, int segments,
                                       int red, int green, int blue, float innerStrength) {
        int innerAlpha = Math.max(0, Math.min(255, (int) (255.0F * innerStrength)));
        if (innerAlpha <= 1) {
            return;
        }
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2.0D * i / segments;
            double a1 = Math.PI * 2.0D * (i + 1) / segments;
            float c0 = (float) Math.cos(a0);
            float s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1);
            float s1 = (float) Math.sin(a1);
            addRingVertex(consumer, pose, right, up, c0 * innerRadius, s0 * innerRadius, red, green, blue, innerAlpha);
            addRingVertex(consumer, pose, right, up, c0 * outerRadius, s0 * outerRadius, red, green, blue, 0);
            addRingVertex(consumer, pose, right, up, c1 * outerRadius, s1 * outerRadius, red, green, blue, 0);
            addRingVertex(consumer, pose, right, up, c1 * innerRadius, s1 * innerRadius, red, green, blue, innerAlpha);
        }
    }

    private static void addThinRing(VertexConsumer consumer, PoseStack.Pose pose, Vec3 right, Vec3 up,
                                    float radius, float halfWidth, int segments,
                                    int red, int green, int blue, int alpha, double time, float shimmerAmount) {
        if (alpha <= 1) {
            return;
        }
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2.0D * i / segments;
            double a1 = Math.PI * 2.0D * (i + 1) / segments;
            float c0 = (float) Math.cos(a0);
            float s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1);
            float s1 = (float) Math.sin(a1);
            float wave0 = 1.0F - shimmerAmount * 0.5F + shimmerAmount * 0.5F * Mth.sin((float) (a0 * 2.0D + time * 2.4D));
            float wave1 = 1.0F - shimmerAmount * 0.5F + shimmerAmount * 0.5F * Mth.sin((float) (a1 * 2.0D + time * 2.4D));
            int alpha0 = Math.max(0, Math.min(255, (int) (alpha * wave0)));
            int alpha1 = Math.max(0, Math.min(255, (int) (alpha * wave1)));
            addRingVertex(consumer, pose, right, up, c0 * (radius - halfWidth), s0 * (radius - halfWidth), red, green, blue, 0);
            addRingVertex(consumer, pose, right, up, c0 * (radius + halfWidth), s0 * (radius + halfWidth), red, green, blue, alpha0);
            addRingVertex(consumer, pose, right, up, c1 * (radius + halfWidth), s1 * (radius + halfWidth), red, green, blue, alpha1);
            addRingVertex(consumer, pose, right, up, c1 * (radius - halfWidth), s1 * (radius - halfWidth), red, green, blue, 0);
        }
    }

    private static void addRingVertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 right, Vec3 up,
                                      float c, float s, int red, int green, int blue, int alpha) {
        double x = right.x * c + up.x * s;
        double y = right.y * c + up.y * s;
        double z = right.z * c + up.z * s;
        consumer.addVertex(pose, (float) x, (float) y, (float) z)
                .setColor(red, green, blue, alpha)
                .setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    private static void drawLensedDisk(VertexConsumer consumer, PoseStack.Pose pose, Vec3 cameraLocal, Vec3 viewDirection,
                                       Vec3 right, Vec3 up, float eased, float diskPitch, float diskYaw) {
        double ox = cameraLocal.x * SHADOW_RADIUS_RS;
        double oy = cameraLocal.y * SHADOW_RADIUS_RS;
        double oz = cameraLocal.z * SHADOW_RADIUS_RS;
        double vdx = viewDirection.x;
        double vdy = viewDirection.y;
        double vdz = viewDirection.z;
        double p = Math.toRadians(diskPitch);
        double yawRad = Math.toRadians(diskYaw);
        double sp = Math.sin(p);
        double nx = sp * Math.sin(yawRad);
        double ny = Math.cos(p);
        double nz = sp * Math.cos(yawRad);
        double invShadow = 1.0D / SHADOW_RADIUS_RS;
        for (int ring = 0; ring < LENS_RING_COUNT; ring++) {
            double rho = LENS_RING_RADII[ring];
            int rowOffset = ring * LENS_ANGLE_COUNT;
            for (int a = 0; a < LENS_ANGLE_COUNT; a++) {
                double angle = Math.PI * 2.0D * a / LENS_ANGLE_COUNT;
                double ca = Math.cos(angle);
                double sa = Math.sin(angle);
                double vx = (right.x * ca + up.x * sa) * rho;
                double vy = (right.y * ca + up.y * sa) * rho;
                double vz = (right.z * ca + up.z * sa) * rho;
                double dx = vx - ox;
                double dy = vy - oy;
                double dz = vz - oz;
                double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dl < 1.0E-9D) {
                    LENS_COLORS[rowOffset + a] = 0;
                    continue;
                }
                dx /= dl;
                dy /= dl;
                dz /= dl;
                LENS_COLORS[rowOffset + a] = traceLensedDisk(ox, oy, oz, dx, dy, dz, nx, ny, nz, vdx, vdy, vdz);
            }
        }
        for (int ring = 0; ring < LENS_RING_COUNT - 1; ring++) {
            double rho0Local = LENS_RING_RADII[ring] * invShadow;
            double rho1Local = LENS_RING_RADII[ring + 1] * invShadow;
            for (int a = 0; a < LENS_ANGLE_COUNT; a++) {
                int b = (a + 1) % LENS_ANGLE_COUNT;
                int c00 = LENS_COLORS[ring * LENS_ANGLE_COUNT + a];
                int c01 = LENS_COLORS[ring * LENS_ANGLE_COUNT + b];
                int c10 = LENS_COLORS[(ring + 1) * LENS_ANGLE_COUNT + a];
                int c11 = LENS_COLORS[(ring + 1) * LENS_ANGLE_COUNT + b];
                if (((c00 | c01 | c10 | c11) & 0xFF000000) == 0) {
                    continue;
                }
                double a0 = Math.PI * 2.0D * a / LENS_ANGLE_COUNT;
                double a1 = Math.PI * 2.0D * b / LENS_ANGLE_COUNT;
                float c0 = (float) Math.cos(a0);
                float s0 = (float) Math.sin(a0);
                float c1 = (float) Math.cos(a1);
                float s1 = (float) Math.sin(a1);
                addLensVertex(consumer, pose, right, up, c0, s0, rho0Local, c00, eased);
                addLensVertex(consumer, pose, right, up, c1, s1, rho0Local, c01, eased);
                addLensVertex(consumer, pose, right, up, c1, s1, rho1Local, c11, eased);
                addLensVertex(consumer, pose, right, up, c0, s0, rho1Local, c10, eased);
            }
        }
    }

    private static void addLensVertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 right, Vec3 up,
                                      float c, float s, double radius, int color, float eased) {
        int alpha = Math.min(255, (int) (((color >>> 24) & 255) * eased));
        double x = (right.x * c + up.x * s) * radius;
        double y = (right.y * c + up.y * s) * radius;
        double z = (right.z * c + up.z * s) * radius;
        consumer.addVertex(pose, (float) x, (float) y, (float) z)
                .setColor((color >> 16) & 255, (color >> 8) & 255, color & 255, alpha)
                .setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    private static int traceLensedDisk(double ox, double oy, double oz, double dx, double dy, double dz,
                                       double nx, double ny, double nz, double vdx, double vdy, double vdz) {
        double hx = oy * dz - oz * dy;
        double hy = oz * dx - ox * dz;
        double hz = ox * dy - oy * dx;
        double h2 = hx * hx + hy * hy + hz * hz;
        double x = ox;
        double y = oy;
        double z = oz;
        double vx = dx;
        double vy = dy;
        double vz = dz;
        double sOld = x * nx + y * ny + z * nz;
        float totalWeight = 0.0F;
        float totalRed = 0.0F;
        float totalGreen = 0.0F;
        float totalBlue = 0.0F;
        int hits = 0;
        for (int step = 0; step < 100; step++) {
            double r2 = x * x + y * y + z * z;
            double r = Math.sqrt(r2);
            if (r < 1.02D) {
                break;
            }
            if (r > 44.0D && (x * vx + y * vy + z * vz) > 0.0D) {
                break;
            }
            double dt = Math.max(0.035D, Math.min(0.8D, 0.06D * r));
            double invR2 = 1.0D / r2;
            double invR = 1.0D / r;
            double factor = -1.5D * h2 * invR2 * invR2 * invR;
            double hvx = vx + factor * x * dt * 0.5D;
            double hvy = vy + factor * y * dt * 0.5D;
            double hvz = vz + factor * z * dt * 0.5D;
            double px = x + hvx * dt;
            double py = y + hvy * dt;
            double pz = z + hvz * dt;
            double r2b = px * px + py * py + pz * pz;
            double rb = Math.sqrt(r2b);
            double invR2b = 1.0D / Math.max(r2b, 1.0E-6D);
            double invRb = 1.0D / Math.max(rb, 1.0E-3D);
            double factorB = -1.5D * h2 * invR2b * invR2b * invRb;
            double nvx = hvx + factorB * px * dt * 0.5D;
            double nvy = hvy + factorB * py * dt * 0.5D;
            double nvz = hvz + factorB * pz * dt * 0.5D;
            double sNew = px * nx + py * ny + pz * nz;
            if (sOld * sNew < 0.0D && hits < 3) {
                double t = sOld / (sOld - sNew);
                double cx = x + (px - x) * t;
                double cy = y + (py - y) * t;
                double cz = z + (pz - z) * t;
                double cr = Math.sqrt(cx * cx + cy * cy + cz * cz);
                if (cr > DISK_INNER_RS && cr < DISK_OUTER_RS) {
                    double vlen = Math.sqrt(nvx * nvx + nvy * nvy + nvz * nvz);
                    if (vlen > 1.0E-9D) {
                        double invV = 1.0D / vlen;
                        double tvx = nvx * invV;
                        double tvy = nvy * invV;
                        double tvz = nvz * invV;
                        double side = (cx * vdx + cy * vdy + cz * vdz) / Math.max(cr, 1.0E-3D);
                        float farSide = smoothstep(0.05F, 0.40F, (float) (-side));
                        if (farSide > 0.01F) {
                            float radial = (float) ((cr - DISK_INNER_RS) / (DISK_OUTER_RS - DISK_INNER_RS));
                            float edgeIn = smoothstep(0.0F, 0.12F, radial);
                            float edgeOut = 1.0F - smoothstep(0.72F, 1.0F, radial);
                            float profile = edgeIn * edgeOut * (0.22F + 0.78F * (float) Math.pow(1.0D - radial, 1.7D));
                            double invCr = 1.0D / Math.max(cr, 1.0E-3D);
                            double ux = cx * invCr;
                            double uy = cy * invCr;
                            double uz = cz * invCr;
                            double ovx = ny * uz - nz * uy;
                            double ovy = nz * ux - nx * uz;
                            double ovz = nx * uy - ny * ux;
                            double beta = Math.min(0.62D, Math.sqrt(0.5D / Math.max(cr, 1.5D)));
                            double doppler = ovx * (-tvx) + ovy * (-tvy) + ovz * (-tvz);
                            double boost = 1.0D + 0.9D * beta * doppler;
                            if (boost < 0.15D) {
                                boost = 0.15D;
                            }
                            boost = boost * boost * boost;
                            float anglePhase = (float) Math.atan2(uz, ux);
                            float streak = 0.82F + 0.18F * Mth.sin(radial * 26.0F + anglePhase * 5.0F + (float) (cr * 3.0D));
                            float weight = (float) (profile * boost * streak) * farSide * 0.85F;
                            if (weight > 0.0F) {
                                if (weight > 1.6F) {
                                    weight = 1.6F;
                                }
                                int baseColor = shiftDopplerColor(diskRadialColor(radial), (float) doppler);
                                totalRed += ((baseColor >> 16) & 255) * weight;
                                totalGreen += ((baseColor >> 8) & 255) * weight;
                                totalBlue += (baseColor & 255) * weight;
                                totalWeight += weight;
                                hits++;
                            }
                        }
                    }
                }
            }
            x = px;
            y = py;
            z = pz;
            vx = nvx;
            vy = nvy;
            vz = nvz;
            sOld = sNew;
        }
        if (totalWeight <= 0.0001F) {
            return 0;
        }
        float invW = 1.0F / totalWeight;
        int red = Math.min(255, (int) (totalRed * invW));
        int green = Math.min(255, (int) (totalGreen * invW));
        int blue = Math.min(255, (int) (totalBlue * invW));
        float lum = Math.min(1.0F, totalWeight * 0.85F);
        int alpha = Math.max(0, Math.min(255, (int) (lum * 255.0F)));
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = Mth.clamp((x - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static float jetFade(float t) {
        float fadeIn = smoothstep(0.0F, 0.07F, t);
        float fadeOut = 1.0F - smoothstep(0.55F, 1.0F, t);
        return fadeIn * fadeOut * (1.0F - t * 0.35F);
    }

    private static int clampAlpha(float value) {
        return Math.max(0, Math.min(255, (int) (value * 255.0F)));
    }

    private static float jetRadius(float t, float endRadius) {
        return 0.11F + (endRadius - 0.11F) * (float) Math.pow(Math.max(0.0F, t), 0.82D);
    }

    private static void drawRelativisticJets(VertexConsumer consumer, PoseStack.Pose pose, BlackHoleEntity entity, float partialTicks) {
        int level = entity.getJetLevel();
        if (level <= 0) {
            return;
        }
        double p = Math.toRadians(entity.getRenderDiskPitch(partialTicks));
        double y = Math.toRadians(entity.getRenderDiskYaw(partialTicks));
        double sp = Math.sin(p);
        Vec3 axis = new Vec3(sp * Math.sin(y), Math.cos(p), sp * Math.cos(y)).normalize();
        Vec3 helper = Math.abs(axis.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 u = helper.cross(axis).normalize();
        Vec3 v = axis.cross(u).normalize();
        double time = (entity.tickCount + partialTicks) * 0.05D;
        float energy = 1.0F;
        if (entity.getMergeState() == 2) {
            energy = 1.0F - 0.6F * Mth.clamp(entity.getMergeTicks() / 40.0F, 0.0F, 1.0F);
            energy = Math.max(0.25F, energy);
        }
        float length = 6.2F + 2.2F * level;
        float endRadius = 0.30F + 0.085F * level;
        float startOffset = 1.02F;
        for (int dir = -1; dir <= 1; dir += 2) {
            Vec3 d = axis.scale(dir);
            drawJetLayer(consumer, pose, d, u, v, startOffset, length, endRadius, 2.4F, 70, 122, 255, 0.135F * energy, time, level);
            drawJetLayer(consumer, pose, d, u, v, startOffset, length, endRadius, 1.0F, 128, 198, 255, 0.32F * energy, time, level);
            drawJetLayer(consumer, pose, d, u, v, startOffset, length, endRadius, 0.42F, 238, 248, 255, 0.72F * energy, time, level);
            drawJetHelices(consumer, pose, d, u, v, startOffset, length, endRadius, time, level, energy);
            drawJetPulseRings(consumer, pose, d, u, v, startOffset, length, endRadius, time, level, energy);
        }
    }

    private static void drawJetLayer(VertexConsumer consumer, PoseStack.Pose pose, Vec3 dir, Vec3 u, Vec3 v,
                                     float startOffset, float length, float endRadius, float widthMul,
                                     int red, int green, int blue, float alphaScale, double time, int level) {
        int around = 18;
        int along = 9;
        for (int j = 0; j < along; j++) {
            float t0 = j / (float) along;
            float t1 = (j + 1) / (float) along;
            float wave0 = 0.76F + 0.24F * Mth.sin(t0 * 17.0F - (float) time * 9.0F + level * 1.3F);
            float wave1 = 0.76F + 0.24F * Mth.sin(t1 * 17.0F - (float) time * 9.0F + level * 1.3F);
            int a0 = clampAlpha(alphaScale * jetFade(t0) * wave0);
            int a1 = clampAlpha(alphaScale * jetFade(t1) * wave1);
            if (a0 <= 1 && a1 <= 1) {
                continue;
            }
            double axis0 = startOffset + t0 * length;
            double axis1 = startOffset + t1 * length;
            double r0 = jetRadius(t0, endRadius) * widthMul;
            double r1 = jetRadius(t1, endRadius) * widthMul;
            for (int k = 0; k < around; k++) {
                double ang0 = Math.PI * 2.0D * k / around;
                double ang1 = Math.PI * 2.0D * (k + 1) / around;
                double c0 = Math.cos(ang0);
                double s0 = Math.sin(ang0);
                double c1 = Math.cos(ang1);
                double s1 = Math.sin(ang1);
                double ox0 = u.x * c0 + v.x * s0;
                double oy0 = u.y * c0 + v.y * s0;
                double oz0 = u.z * c0 + v.z * s0;
                double ox1 = u.x * c1 + v.x * s1;
                double oy1 = u.y * c1 + v.y * s1;
                double oz1 = u.z * c1 + v.z * s1;
                double dx0 = dir.x * axis0;
                double dy0 = dir.y * axis0;
                double dz0 = dir.z * axis0;
                double dx1 = dir.x * axis1;
                double dy1 = dir.y * axis1;
                double dz1 = dir.z * axis1;
                addJetVertex(consumer, pose, dx0 + ox0 * r0, dy0 + oy0 * r0, dz0 + oz0 * r0, red, green, blue, a0);
                addJetVertex(consumer, pose, dx0 + ox1 * r0, dy0 + oy1 * r0, dz0 + oz1 * r0, red, green, blue, a0);
                addJetVertex(consumer, pose, dx1 + ox1 * r1, dy1 + oy1 * r1, dz1 + oz1 * r1, red, green, blue, a1);
                addJetVertex(consumer, pose, dx1 + ox0 * r1, dy1 + oy0 * r1, dz1 + oz0 * r1, red, green, blue, a1);
            }
        }
    }

    private static void drawJetHelices(VertexConsumer consumer, PoseStack.Pose pose, Vec3 dir, Vec3 u, Vec3 v,
                                       float startOffset, float length, float endRadius, double time, int level, float energy) {
        int strands = 3;
        int segments = 26;
        for (int strand = 0; strand < strands; strand++) {
            double phase = strand * Math.PI * 2.0D / strands;
            for (int i = 0; i < segments; i++) {
                float t0 = i / (float) segments;
                float t1 = (i + 1) / (float) segments;
                float fade0 = jetFade(t0);
                float fade1 = jetFade(t1);
                int a0 = clampAlpha(fade0 * 0.52F * energy);
                int a1 = clampAlpha(fade1 * 0.52F * energy);
                if (a0 <= 1 && a1 <= 1) {
                    continue;
                }
                double ang0 = t0 * 9.0D + time * 6.0D + phase;
                double ang1 = t1 * 9.0D + time * 6.0D + phase;
                double rad0 = jetRadius(t0, endRadius) * 1.45D + 0.05D;
                double rad1 = jetRadius(t1, endRadius) * 1.45D + 0.05D;
                double w0 = 0.022D + 0.03D * t0;
                double w1 = 0.022D + 0.03D * t1;
                double c0 = Math.cos(ang0);
                double s0 = Math.sin(ang0);
                double c1 = Math.cos(ang1);
                double s1 = Math.sin(ang1);
                double ox0 = u.x * c0 + v.x * s0;
                double oy0 = u.y * c0 + v.y * s0;
                double oz0 = u.z * c0 + v.z * s0;
                double ox1 = u.x * c1 + v.x * s1;
                double oy1 = u.y * c1 + v.y * s1;
                double oz1 = u.z * c1 + v.z * s1;
                double axis0 = startOffset + t0 * length;
                double axis1 = startOffset + t1 * length;
                double dx0 = dir.x * axis0;
                double dy0 = dir.y * axis0;
                double dz0 = dir.z * axis0;
                double dx1 = dir.x * axis1;
                double dy1 = dir.y * axis1;
                double dz1 = dir.z * axis1;
                addJetVertex(consumer, pose, dx0 + ox0 * (rad0 - w0), dy0 + oy0 * (rad0 - w0), dz0 + oz0 * (rad0 - w0), 148, 214, 255, a0);
                addJetVertex(consumer, pose, dx0 + ox0 * (rad0 + w0), dy0 + oy0 * (rad0 + w0), dz0 + oz0 * (rad0 + w0), 148, 214, 255, a0);
                addJetVertex(consumer, pose, dx1 + ox1 * (rad1 + w1), dy1 + oy1 * (rad1 + w1), dz1 + oz1 * (rad1 + w1), 148, 214, 255, a1);
                addJetVertex(consumer, pose, dx1 + ox1 * (rad1 - w1), dy1 + oy1 * (rad1 - w1), dz1 + oz1 * (rad1 - w1), 148, 214, 255, a1);
            }
        }
    }

    private static void drawJetPulseRings(VertexConsumer consumer, PoseStack.Pose pose, Vec3 dir, Vec3 u, Vec3 v,
                                          float startOffset, float length, float endRadius, double time, int level, float energy) {
        int rings = 4;
        int around = 20;
        for (int ring = 0; ring < rings; ring++) {
            double cycle = (time * 0.55D + ring / (double) rings) % 1.0D;
            float envelope = (float) Math.sin(cycle * Math.PI);
            int alpha = clampAlpha(envelope * 0.42F * energy);
            if (alpha <= 1) {
                continue;
            }
            float t = (float) cycle;
            double axis = startOffset + t * length;
            double radius = jetRadius(t, endRadius) * 1.25D + 0.03D;
            double halfWidth = 0.03D + 0.045D * t;
            double dx = dir.x * axis;
            double dy = dir.y * axis;
            double dz = dir.z * axis;
            for (int k = 0; k < around; k++) {
                double ang0 = Math.PI * 2.0D * k / around;
                double ang1 = Math.PI * 2.0D * (k + 1) / around;
                double c0 = Math.cos(ang0);
                double s0 = Math.sin(ang0);
                double c1 = Math.cos(ang1);
                double s1 = Math.sin(ang1);
                double ox0 = u.x * c0 + v.x * s0;
                double oy0 = u.y * c0 + v.y * s0;
                double oz0 = u.z * c0 + v.z * s0;
                double ox1 = u.x * c1 + v.x * s1;
                double oy1 = u.y * c1 + v.y * s1;
                double oz1 = u.z * c1 + v.z * s1;
                addJetVertex(consumer, pose, dx + ox0 * (radius - halfWidth), dy + oy0 * (radius - halfWidth), dz + oz0 * (radius - halfWidth), 190, 236, 255, alpha);
                addJetVertex(consumer, pose, dx + ox0 * (radius + halfWidth), dy + oy0 * (radius + halfWidth), dz + oz0 * (radius + halfWidth), 190, 236, 255, alpha);
                addJetVertex(consumer, pose, dx + ox1 * (radius + halfWidth), dy + oy1 * (radius + halfWidth), dz + oz1 * (radius + halfWidth), 190, 236, 255, alpha);
                addJetVertex(consumer, pose, dx + ox1 * (radius - halfWidth), dy + oy1 * (radius - halfWidth), dz + oz1 * (radius - halfWidth), 190, 236, 255, alpha);
            }
        }
    }

    private static void addJetVertex(VertexConsumer consumer, PoseStack.Pose pose, double x, double y, double z,
                                     int red, int green, int blue, int alpha) {
        consumer.addVertex(pose, (float) x, (float) y, (float) z)
                .setColor(red, green, blue, alpha)
                .setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static float diskU(float radius, double angle, double spin) {
        return (float) (0.5D + Math.cos(angle + spin) * 0.5D * radius / DISK_OUTER);
    }

    private static float diskV(float radius, double angle, double spin) {
        return (float) (0.5D + Math.sin(angle + spin) * 0.5D * radius / DISK_OUTER);
    }

    private static void addColoredDiskVertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                                             float u, float v, float nx, float ny, float nz, int rgb, int alpha) {
        consumer.addVertex(pose, x, y, z)
                .setColor((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, alpha)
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
