package com.zhouzhi.emeraldcraft.mixin.client;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$useInfernoTridentHandModel(ItemStack stack, Level level, LivingEntity entity, int seed,
                                                          CallbackInfoReturnable<BakedModel> cir) {
        if (!stack.is(ModItems.INFERNO_EMERALD_TRIDENT.get())) {
            return;
        }
        BakedModel handModel = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getModelManager()
                .getModel(ItemRenderer.TRIDENT_IN_HAND_MODEL);
        ClientLevel clientLevel = level instanceof ClientLevel client ? client : null;
        BakedModel resolved = handModel.getOverrides().resolve(handModel, stack, clientLevel, entity, seed);
        cir.setReturnValue(resolved != null ? resolved : Minecraft.getInstance().getItemRenderer()
                .getItemModelShaper().getModelManager().getMissingModel());
    }

    @ModifyVariable(
            method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private BakedModel emeraldcraft$useInfernoTridentHandModel(BakedModel model, ItemStack stack, ItemDisplayContext context) {
        if (!stack.is(ModItems.INFERNO_EMERALD_TRIDENT.get())) {
            return model;
        }
        if (context == ItemDisplayContext.GUI || context == ItemDisplayContext.GROUND || context == ItemDisplayContext.FIXED) {
            ModelResourceLocation itemModel = ModelResourceLocation.inventory(
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "inferno_emerald_trident"));
            return Minecraft.getInstance().getItemRenderer().getItemModelShaper().getModelManager().getModel(itemModel);
        }
        return model;
    }
}
