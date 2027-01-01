package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.compat.spear.SpearEnchantmentHelper;
import com.zhouzhi.emeraldcraft.init.ModTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID)
public class SpearEnchantmentListening {
    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModTags.EMERALD_SPEARS)) {
            return;
        }
        int level = SpearEnchantmentHelper.chargeReduction(stack);
        if (level <= 0) {
            return;
        }
        event.addModifier(Attributes.ATTACK_SPEED,
                new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "spear_charge_reduction"),
                        0.12D * level, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }
}
