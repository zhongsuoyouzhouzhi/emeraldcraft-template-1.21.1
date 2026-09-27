package com.zhouzhi.emeraldcraft.client.renderer;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.entity.GenesisEmeraldArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GenesisEmeraldArrowRenderer extends ArrowRenderer<GenesisEmeraldArrow> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "textures/entity/genesis_emerald_arrow.png");

    public GenesisEmeraldArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(GenesisEmeraldArrow entity) {
        return TEXTURE;
    }
}
