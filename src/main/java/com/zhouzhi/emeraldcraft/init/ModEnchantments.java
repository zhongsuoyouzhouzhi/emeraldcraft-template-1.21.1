package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.Tags;

public class ModEnchantments {
    public static final TagKey<Item> GIANTIFICATION_SUPPORTED = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "giantification_supported"));
    public static final ResourceKey<Enchantment> VOID_EMERALD_ATTACH =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "void_emerald_attach")
            );

    public static final ResourceKey<Enchantment> LIGHTING =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "lighting")
            );

    public static final ResourceKey<Enchantment> REBOUND =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "rebound")
            );

    public static final ResourceKey<Enchantment> HEAVY =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "heavy")
            );

    public static final ResourceKey<Enchantment> GIANTIFICATION =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "giantification")
            );

    public static final ResourceKey<Enchantment> PIERCE =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "pierce")
            );

    public static final ResourceKey<Enchantment> CHARGE_REDUCTION =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "charge_reduction")
            );

    public static final ResourceKey<Enchantment> RECOVERY =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "recovery")
            );

    public static final ResourceKey<Enchantment> DEVOUR =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, "devour")
            );

    public static void bootstrap(BootstrapContext<Enchantment> context) {
        HolderGetter<Item> itemGetter = context.lookup(Registries.ITEM);
        HolderSet<Enchantment> exclusiveSet = HolderSet.empty();
        DataComponentMap effects = DataComponentMap.EMPTY;
        Enchantment.EnchantmentDefinition void_emerald_attach_definition = Enchantment.definition(
                itemGetter.getOrThrow(ItemTags.SWORDS),
                itemGetter.getOrThrow(ItemTags.SWORDS),
                4,
                5,
                Enchantment.dynamicCost(5,2),
                Enchantment.dynamicCost(20,4),
                6,
                EquipmentSlotGroup.MAINHAND
        );
        Enchantment void_emerald_attach_enchantment = new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".void_emerald_attach"),
                void_emerald_attach_definition,
                exclusiveSet,
                effects
        );

        Enchantment.EnchantmentDefinition lighting_definition = Enchantment.definition(
                itemGetter.getOrThrow(ItemTags.SWORDS),
                itemGetter.getOrThrow(ItemTags.SWORDS),
                10,
                2,
                Enchantment.dynamicCost(5,5),
                Enchantment.dynamicCost(30,5),
                2,
                EquipmentSlotGroup.MAINHAND
        );
        Enchantment lighting_enchantment = new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".lighting"),
                lighting_definition,
                exclusiveSet,
                effects
        );

        Enchantment.EnchantmentDefinition rebound_definition = Enchantment.definition(
                itemGetter.getOrThrow(Tags.Items.TOOLS_SHIELD),
                itemGetter.getOrThrow(Tags.Items.TOOLS_SHIELD),
                15,
                6,
                Enchantment.dynamicCost(5,3),
                Enchantment.dynamicCost(30,1),
                4,
                EquipmentSlotGroup.HAND
        );
        Enchantment rebound_enchantment = new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".rebound"),
                rebound_definition,
                exclusiveSet,
                effects
        );

        Enchantment.EnchantmentDefinition heavy_definition = Enchantment.definition(
                itemGetter.getOrThrow(ItemTags.SWORDS),
                itemGetter.getOrThrow(ItemTags.SWORDS),
                10,
                2,
                Enchantment.dynamicCost(5,5),
                Enchantment.dynamicCost(30,5),
                7,
                EquipmentSlotGroup.MAINHAND
        );

        Enchantment heavy_enchantment = new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".heavy"),
                heavy_definition,
                exclusiveSet,
                effects
        );

        Enchantment.EnchantmentDefinition giantification_definition = Enchantment.definition(
                itemGetter.getOrThrow(GIANTIFICATION_SUPPORTED),
                itemGetter.getOrThrow(GIANTIFICATION_SUPPORTED),
                1,
                1,
                Enchantment.dynamicCost(30, 50),
                Enchantment.dynamicCost(80, 50),
                8,
                EquipmentSlotGroup.MAINHAND
        );
        Enchantment giantification_enchantment = new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".giantification"),
                giantification_definition,
                exclusiveSet,
                effects
        );

        context.register(VOID_EMERALD_ATTACH, void_emerald_attach_enchantment);
        context.register(LIGHTING, lighting_enchantment);
        context.register(REBOUND, rebound_enchantment);
        context.register(HEAVY, heavy_enchantment);
        context.register(GIANTIFICATION, giantification_enchantment);

        Enchantment.EnchantmentDefinition pierce_definition = Enchantment.definition(
                itemGetter.getOrThrow(ModTags.EMERALD_SPEARS),
                itemGetter.getOrThrow(ModTags.EMERALD_SPEARS),
                5,
                3,
                Enchantment.dynamicCost(5, 8),
                Enchantment.dynamicCost(25, 8),
                4,
                EquipmentSlotGroup.MAINHAND
        );
        context.register(PIERCE, new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".pierce"),
                pierce_definition,
                exclusiveSet,
                effects
        ));

        Enchantment.EnchantmentDefinition charge_reduction_definition = Enchantment.definition(
                itemGetter.getOrThrow(ModTags.EMERALD_SPEARS),
                itemGetter.getOrThrow(ModTags.EMERALD_SPEARS),
                4,
                3,
                Enchantment.dynamicCost(8, 6),
                Enchantment.dynamicCost(30, 6),
                4,
                EquipmentSlotGroup.MAINHAND
        );
        context.register(CHARGE_REDUCTION, new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".charge_reduction"),
                charge_reduction_definition,
                exclusiveSet,
                effects
        ));

        Enchantment.EnchantmentDefinition recovery_definition = Enchantment.definition(
                itemGetter.getOrThrow(ModTags.EMERALD_SPEARS),
                itemGetter.getOrThrow(ModTags.EMERALD_SPEARS),
                4,
                3,
                Enchantment.dynamicCost(6, 6),
                Enchantment.dynamicCost(24, 6),
                3,
                EquipmentSlotGroup.MAINHAND
        );
        context.register(RECOVERY, new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".recovery"),
                recovery_definition,
                exclusiveSet,
                effects
        ));

        Enchantment.EnchantmentDefinition devour_definition = Enchantment.definition(
                itemGetter.getOrThrow(ModTags.EMERALD_SPEARS),
                itemGetter.getOrThrow(ModTags.EMERALD_SPEARS),
                3,
                3,
                Enchantment.dynamicCost(10, 10),
                Enchantment.dynamicCost(35, 10),
                5,
                EquipmentSlotGroup.MAINHAND
        );
        context.register(DEVOUR, new Enchantment(
                Component.translatable("enchantment." + EmeraldCraft.MOD_ID + ".devour"),
                devour_definition,
                exclusiveSet,
                effects
        ));
    }

}
