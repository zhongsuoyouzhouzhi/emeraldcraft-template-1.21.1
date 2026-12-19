package com.zhouzhi.emeraldcraft.client.renderer;

import com.zhouzhi.emeraldcraft.entity.ChaosArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ChaosArrowRenderer extends ArrowRenderer<ChaosArrow> {
    public static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/arrow.png");

    public ChaosArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(ChaosArrow entity) {
        return TEXTURE;
    }
}
