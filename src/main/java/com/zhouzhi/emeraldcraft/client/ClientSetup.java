package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SimplePreparableReloadListener<Void>() {
            @Override
            protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
                return null;
            }

            @Override
            protected void apply(Void unused, ResourceManager resourceManager, ProfilerFiller profiler) {
                BlackHoleRenderEvents.resetPostChain();
            }
        });
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModItems.GENESIS_EMERALD_BOW.get(),
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "pulling"),
                    (stack, level, entity, seed) -> {
                        if (entity == null) return 0.0F;
                        return entity.isUsingItem()
                                && entity.getUseItem().getItem() == ModItems.GENESIS_EMERALD_BOW.get()
                                ? 1.0F : 0.0F;
                    }
            );
            ItemProperties.register(
                    ModItems.GENESIS_EMERALD_BOW.get(),
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "pull"),
                    (stack, level, entity, seed) -> {
                        if (entity == null) return 0.0F;
                        if (entity.getUseItem().isEmpty()
                                || entity.getUseItem().getItem() != ModItems.GENESIS_EMERALD_BOW.get()) {
                            return 0.0F;
                        }
                        return (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F;
                    }
            );
            ItemProperties.register(
                    ModItems.INFERNO_EMERALD_TRIDENT.get(),
                    ResourceLocation.withDefaultNamespace("throwing"),
                    (stack, level, entity, seed) -> entity != null
                            && entity.isUsingItem()
                            && entity.getUseItem().getItem() == ModItems.INFERNO_EMERALD_TRIDENT.get()
                            ? 1.0F : 0.0F
            );
        });
    }
}
