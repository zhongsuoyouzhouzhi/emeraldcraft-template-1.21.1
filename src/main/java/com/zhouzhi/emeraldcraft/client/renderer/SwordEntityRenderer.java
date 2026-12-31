package com.zhouzhi.emeraldcraft.client.renderer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.zhouzhi.emeraldcraft.EmeraldCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class SwordEntityRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final Map<Item, Optional<VoxelSwordData>> MODEL_CACHE = new HashMap<>();
    private final Function<T, ItemStack> stackGetter;
    private final Function<T, Float> scaleGetter;
    private final Function<T, Float> spinGetter;
    private final boolean giantSword;

    public SwordEntityRenderer(EntityRendererProvider.Context context, Function<T, ItemStack> stackGetter,
                               Function<T, Float> scaleGetter, Function<T, Float> spinGetter, boolean giantSword) {
        super(context);
        this.stackGetter = stackGetter;
        this.scaleGetter = scaleGetter;
        this.spinGetter = spinGetter;
        this.giantSword = giantSword;
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(@NotNull T entity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight) {
        ItemStack stack = this.stackGetter.apply(entity);
        if (stack.isEmpty()) {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
            return;
        }
        Optional<VoxelSwordData> cached = MODEL_CACHE.computeIfAbsent(stack.getItem(), item -> loadModel(stack));
        if (cached.isEmpty()) {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
            return;
        }
        VoxelSwordData data = cached.get();
        float scale = this.scaleGetter.apply(entity);
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        if (this.giantSword) {
            poseStack.mulPose(Axis.YP.rotationDegrees(this.spinGetter.apply(entity)));
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        } else {
            poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F + entity.getXRot()));
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(buffer, data.renderType, false, stack.hasFoil());
        PoseStack.Pose pose = poseStack.last();
        for (VoxelFace face : data.faces) {
            for (int i = 0; i < 4; i++) {
                int p = i * 3;
                consumer.addVertex(pose, face.positions[p], face.positions[p + 1], face.positions[p + 2])
                        .setColor(255, 255, 255, 255)
                        .setUv(face.u, face.v)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(packedLight)
                        .setNormal(pose, face.nx, face.ny, face.nz);
            }
        }
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static Optional<VoxelSwordData> loadModel(ItemStack stack) {
        try {
            Minecraft minecraft = Minecraft.getInstance();
            Item item = stack.getItem();
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
            ResourceLocation modelLocation = ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(),
                    "models/item/" + itemId.getPath() + ".json");
            String texturePath = itemId.getNamespace() + ":item/" + itemId.getPath();
            Optional<Resource> modelResource = minecraft.getResourceManager().getResource(modelLocation);
            if (modelResource.isPresent()) {
                try (InputStream input = modelResource.get().open(); Reader reader = new InputStreamReader(input)) {
                    JsonElement root = JsonParser.parseReader(reader);
                    if (root.isJsonObject()) {
                        JsonObject object = root.getAsJsonObject();
                        if (object.has("textures") && object.get("textures").isJsonObject()) {
                            JsonObject textures = object.getAsJsonObject("textures");
                            if (textures.has("layer0")) {
                                String layer = textures.get("layer0").getAsString();
                                if (layer.startsWith("#") && textures.has(layer.substring(1))) {
                                    texturePath = textures.get(layer.substring(1)).getAsString();
                                } else if (!layer.startsWith("#")) {
                                    texturePath = layer;
                                }
                            }
                        }
                    }
                }
            }
            ResourceLocation textureId = ResourceLocation.parse(texturePath);
            ResourceLocation fullTexture = ResourceLocation.fromNamespaceAndPath(textureId.getNamespace(),
                    "textures/" + textureId.getPath() + ".png");
            Optional<Resource> textureResource = minecraft.getResourceManager().getResource(fullTexture);
            if (textureResource.isEmpty()) {
                return Optional.empty();
            }
            NativeImage image;
            try (InputStream input = textureResource.get().open()) {
                image = NativeImage.read(input);
            }
            try (image) {
                int width = image.getWidth();
                int height = image.getHeight();
                boolean[][] solid = new boolean[width][height];
                for (int x = 0; x < width; x++) {
                    for (int y = 0; y < height; y++) {
                        solid[x][y] = ((image.getPixelRGBA(x, y) >>> 24) & 0xFF) > 8;
                    }
                }
                List<VoxelFace> faces = new ArrayList<>();
                for (int x = 0; x < width; x++) {
                    for (int y = 0; y < height; y++) {
                        if (!solid[x][y]) {
                            continue;
                        }
                        float x0 = (x - width / 2.0F) / 16.0F;
                        float x1 = (x + 1 - width / 2.0F) / 16.0F;
                        float yTop = (height / 2.0F - y) / 16.0F;
                        float yBottom = (height / 2.0F - y - 1) / 16.0F;
                        float z0 = -0.5F / 16.0F;
                        float z1 = 0.5F / 16.0F;
                        float u = (x + 0.5F) / width;
                        float v = (y + 0.5F) / height;
                        addFace(faces, u, v, 0, 0, 1, x0, yBottom, z1, x1, yBottom, z1, x1, yTop, z1, x0, yTop, z1);
                        addFace(faces, u, v, 0, 0, -1, x1, yBottom, z0, x0, yBottom, z0, x0, yTop, z0, x1, yTop, z0);
                        if (x + 1 >= width || !solid[x + 1][y]) {
                            addFace(faces, u, v, 1, 0, 0, x1, yBottom, z0, x1, yBottom, z1, x1, yTop, z1, x1, yTop, z0);
                        }
                        if (x - 1 < 0 || !solid[x - 1][y]) {
                            addFace(faces, u, v, -1, 0, 0, x0, yBottom, z1, x0, yBottom, z0, x0, yTop, z0, x0, yTop, z1);
                        }
                        if (y - 1 < 0 || !solid[x][y - 1]) {
                            addFace(faces, u, v, 0, 1, 0, x0, yTop, z1, x1, yTop, z1, x1, yTop, z0, x0, yTop, z0);
                        }
                        if (y + 1 >= height || !solid[x][y + 1]) {
                            addFace(faces, u, v, 0, -1, 0, x0, yBottom, z0, x1, yBottom, z0, x1, yBottom, z1, x0, yBottom, z1);
                        }
                    }
                }
                return Optional.of(new VoxelSwordData(RenderType.entityCutoutNoCull(fullTexture), faces));
            }
        } catch (Exception exception) {
            EmeraldCraft.LOGGER.warn("Failed to build voxel sword model", exception);
            return Optional.empty();
        }
    }

    private static void addFace(List<VoxelFace> faces, float u, float v, float nx, float ny, float nz,
                                float ax, float ay, float az, float bx, float by, float bz,
                                float cx, float cy, float cz, float dx, float dy, float dz) {
        faces.add(new VoxelFace(new float[]{ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz}, u, v, nx, ny, nz));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull T entity) {
        return ResourceLocation.withDefaultNamespace("textures/entity/trident.png");
    }

    private record VoxelSwordData(RenderType renderType, List<VoxelFace> faces) {
    }

    private record VoxelFace(float[] positions, float u, float v, float nx, float ny, float nz) {
    }
}
