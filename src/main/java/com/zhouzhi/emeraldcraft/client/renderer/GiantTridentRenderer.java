package com.zhouzhi.emeraldcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.entity.GiantThrownTrident;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class GiantTridentRenderer extends EntityRenderer<GiantThrownTrident> {
    private static final ResourceLocation VANILLA_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/trident.png");
    private static final ResourceLocation INFERNO_TEXTURE = ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "textures/entity/inferno_emerald_trident.png");
    private static final ModelLayerLocation INFERNO_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "inferno_emerald_trident"), "main");
    private final TridentModel vanillaModel;
    private final TridentModel infernoModel;

    public GiantTridentRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.vanillaModel = new TridentModel(context.bakeLayer(ModelLayers.TRIDENT));
        this.infernoModel = new TridentModel(context.bakeLayer(INFERNO_LAYER));
    }

    @Override
    public void render(GiantThrownTrident entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) + 90.0F));
        poseStack.scale(GiantThrownTrident.RENDER_SCALE, GiantThrownTrident.RENDER_SCALE, GiantThrownTrident.RENDER_SCALE);
        TridentModel model = entity.isInferno() ? infernoModel : vanillaModel;
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(
                buffer, model.renderType(this.getTextureLocation(entity)),
                false, entity.hasFoil()
        );
        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull GiantThrownTrident entity) {
        return entity.isInferno() ? INFERNO_TEXTURE : VANILLA_TEXTURE;
    }

}
