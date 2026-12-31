package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.client.renderer.CustomShieldRenderer;
import com.zhouzhi.emeraldcraft.client.renderer.GenesisEmeraldArrowRenderer;
import com.zhouzhi.emeraldcraft.client.renderer.InfernoTridentItemRenderer;
import com.zhouzhi.emeraldcraft.init.ModEntities;
import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private InfernoTridentItemRenderer renderer;

            @Override
            public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new InfernoTridentItemRenderer();
                }
                return this.renderer;
            }
        }, ModItems.INFERNO_EMERALD_TRIDENT.get());

        registerShield(event, ModItems.VOID_EMERALD_SHIELD.get(), "textures/entity/void_emerald_shield.png");
        registerShield(event, ModItems.OBLIVION_EMERALD_SHIELD.get(), "textures/entity/oblivion_emerald_shield.png");
        registerShield(event, ModItems.SINGULARITY_SHIELD.get(), "textures/entity/singularity_shield.png");
    }

    private static void registerShield(RegisterClientExtensionsEvent event, Item item, String texturePath) {
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, texturePath);
        event.registerItem(new IClientItemExtensions() {
            private CustomShieldRenderer renderer;

            @Override
            public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new CustomShieldRenderer(item, texture);
                }
                return this.renderer;
            }
        }, item);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModEntities.GENESIS_EMERALD_ARROW.get(),
                GenesisEmeraldArrowRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(
                new ModelLayerLocation(
                        ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "inferno_emerald_trident"),
                        "main"
                ),
                TridentModel::createLayer
        );
    }
}
