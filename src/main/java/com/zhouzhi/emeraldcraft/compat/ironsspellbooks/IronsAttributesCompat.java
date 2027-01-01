package com.zhouzhi.emeraldcraft.compat.ironsspellbooks;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.CompatConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID)
public final class IronsAttributesCompat {
    private IronsAttributesCompat() {
    }

    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        if (!CompatConfig.IRONS_ENABLED.get() || !ModList.get().isLoaded("irons_spellbooks")) {
            return;
        }
        ResourceLocation id = event.getItemStack().getItem().builtInRegistryHolder().key().location();
        if (!id.getNamespace().equals(EmeraldCraft.MOD_ID)) {
            return;
        }
        String path = id.getPath();
        if (path.equals("void_emerald_shield") || path.equals("oblivion_emerald_shield")) {
            String attr = "spell_resist";
            double amount = path.equals("void_emerald_shield")
                    ? CompatConfig.IRONS_VOID_SHIELD_SPELL_RESISTANCE.get()
                    : CompatConfig.IRONS_OBLIVION_SHIELD_SPELL_RESISTANCE.get();
            add(event, path, attr, amount, EquipmentSlotGroup.HAND);
            return;
        }
        String school = null;
        if (path.startsWith("genesis_emerald_")) {
            school = "holy_spell_power";
        } else if (path.startsWith("inferno_emerald_")) {
            school = "fire_spell_power";
        } else if (path.startsWith("void_emerald_")) {
            school = "ender_spell_power";
        } else if (path.startsWith("oblivion_emerald_")) {
            school = "blood_spell_power";
        } else if (path.startsWith("singularity_emerald_")) {
            school = "blood_spell_power";
        }
        if (school == null) {
            return;
        }
        boolean armor = path.endsWith("_helmet") || path.endsWith("_chestplate") || path.endsWith("_leggings") || path.endsWith("_boots");
        if (!armor) {
            return;
        }
        add(event, path, school, CompatConfig.IRONS_SPELL_POWER_PER_PIECE.get(), EquipmentSlotGroup.ARMOR);
        double mana = CompatConfig.IRONS_MAX_MANA_PER_PIECE.get();
        if (mana > 0.0D) {
            add(event, path, "max_mana", mana, EquipmentSlotGroup.ARMOR);
        }
    }

    public static Multimap<Holder<Attribute>, AttributeModifier> curioModifiers(String path, ResourceLocation slotId) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
        if (!CompatConfig.IRONS_ENABLED.get() || !ModList.get().isLoaded("irons_spellbooks")) {
            return modifiers;
        }
        switch (path) {
            case "genesis_emerald" -> addCurio(modifiers, slotId, "max_mana",
                    CompatConfig.IRONS_GENESIS_CURIO_MAX_MANA_BONUS.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            case "inferno_emerald" -> {
                addCurio(modifiers, slotId, "spell_power",
                        CompatConfig.IRONS_INFERNO_CURIO_SPELL_POWER_BONUS.get(), AttributeModifier.Operation.ADD_VALUE);
                addCurio(modifiers, slotId, "fire_spell_power",
                        CompatConfig.IRONS_INFERNO_CURIO_FIRE_SPELL_POWER_BONUS.get(), AttributeModifier.Operation.ADD_VALUE);
            }
            case "oblivion_emerald" -> addCurio(modifiers, slotId, "spell_resist",
                    CompatConfig.IRONS_OBLIVION_CURIO_SPELL_RESIST_BONUS.get(), AttributeModifier.Operation.ADD_VALUE);
            case "singularity_emerald" -> addCurio(modifiers, slotId, "spell_resist",
                    CompatConfig.IRONS_OBLIVION_CURIO_SPELL_RESIST_BONUS.get(), AttributeModifier.Operation.ADD_VALUE);
            default -> {
            }
        }
        return modifiers;
    }

    private static void addCurio(Multimap<Holder<Attribute>, AttributeModifier> modifiers, ResourceLocation slotId, String attributeId, double amount, AttributeModifier.Operation operation) {
        if (amount == 0.0D) {
            return;
        }
        Holder<Attribute> holder = BuiltinRegistryHolder.get(ResourceKey.create(Registries.ATTRIBUTE,
                ResourceLocation.fromNamespaceAndPath("irons_spellbooks", attributeId)));
        if (holder == null) {
            return;
        }
        String path = "compat_irons_curio_" + attributeId + "_" + slotId.getNamespace() + "_" + slotId.getPath().replace('/', '_');
        modifiers.put(holder, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, path), amount, operation));
    }

    private static void add(ItemAttributeModifierEvent event, String path, String attributeId, double amount, EquipmentSlotGroup slot) {
        if (amount == 0.0D) {
            return;
        }
        ResourceKey<Attribute> key = ResourceKey.create(Registries.ATTRIBUTE,
                ResourceLocation.fromNamespaceAndPath("irons_spellbooks", attributeId));
        Holder<Attribute> holder = BuiltinRegistryHolder.get(key);
        if (holder == null) {
            return;
        }
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID,
                "compat_irons_" + attributeId + "_" + path);
        event.addModifier(holder, new AttributeModifier(modifierId, amount, AttributeModifier.Operation.ADD_VALUE), slot);
    }

    private static final class BuiltinRegistryHolder {
        static Holder<Attribute> get(ResourceKey<Attribute> key) {
            Registry<Attribute> registry = net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE;
            return registry.getHolder(key).orElse(null);
        }
    }
}
