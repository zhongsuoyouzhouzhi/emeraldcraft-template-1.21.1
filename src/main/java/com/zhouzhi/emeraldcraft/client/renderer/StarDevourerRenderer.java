package com.zhouzhi.emeraldcraft.client.renderer;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.entity.StarDevourerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class StarDevourerRenderer extends GeoEntityRenderer<StarDevourerEntity> {
    public StarDevourerRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(StarDevourerEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "geo/star_devourer.geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(StarDevourerEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "textures/entity/star_devourer.png");
            }

            @Override
            public ResourceLocation getAnimationResource(StarDevourerEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "animations/emerald_guardian.animation.json");
            }
        });
    }
}
