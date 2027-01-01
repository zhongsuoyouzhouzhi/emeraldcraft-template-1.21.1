package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.client.renderer.*;
import com.zhouzhi.emeraldcraft.entity.FlyingSwordEntity;
import com.zhouzhi.emeraldcraft.entity.GiantSwordEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(Dist.CLIENT)
public class ModEntityRenderers {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.EMERALD_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.MUTATION_EMERALD_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.CHAOS_ARROW.get(), ChaosArrowRenderer::new);
        event.registerEntityRenderer(ModEntities.EMERALD_GUARDIAN.get(), EmeraldGuardianRenderer::new);
        event.registerEntityRenderer(ModEntities.STAR_DEVOURER.get(), StarDevourerRenderer::new);
        event.registerEntityRenderer(ModEntities.GIANT_TRIDENT.get(), GiantTridentRenderer::new);
        event.registerEntityRenderer(ModEntities.FLYING_SWORD.get(), context -> new SwordEntityRenderer<FlyingSwordEntity>(
                context, FlyingSwordEntity::getSwordStack, entity -> 1.8F,
                entity -> entity.tickCount * 32.0F + entity.getSwordIndex() * 40.0F, false));
        event.registerEntityRenderer(ModEntities.GIANT_SWORD.get(), context -> new SwordEntityRenderer<GiantSwordEntity>(
                context, GiantSwordEntity::getSwordStack, GiantSwordEntity::getRenderScale, GiantSwordEntity::getSpinAngle, true));
        event.registerEntityRenderer(ModEntities.BLACK_HOLE.get(), BlackHoleRenderer::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModEntities.INFERNO_EMERALD_TRIDENT.get(),
                context -> new CustomTridentRenderer(
                        context,
                        new ModelLayerLocation(
                                ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "inferno_emerald_trident"),
                                "main"
                        ),
                        ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "textures/entity/inferno_emerald_trident.png")
                )
        );
    }
}
