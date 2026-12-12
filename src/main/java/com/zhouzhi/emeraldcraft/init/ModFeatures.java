package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class ModFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> VEIN_EMERALD_ORE_CF = cf("vein_emerald_ore_cf");
    public static final ResourceKey<PlacedFeature> VEIN_EMERALD_ORE_PF = pf("vein_emerald_ore_pf");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARVEST_EMERALD_ORE_CF = cf("harvest_emerald_ore_cf");
    public static final ResourceKey<PlacedFeature> HARVEST_EMERALD_ORE_PF = pf("harvest_emerald_ore_pf");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FROST_EMERALD_ORE_CF = cf("frost_emerald_ore_cf");
    public static final ResourceKey<PlacedFeature> FROST_EMERALD_ORE_PF = pf("frost_emerald_ore_pf");
    public static final ResourceKey<ConfiguredFeature<?, ?>> THUNDER_EMERALD_ORE_CF = cf("thunder_emerald_ore_cf");
    public static final ResourceKey<PlacedFeature> THUNDER_EMERALD_ORE_PF = pf("thunder_emerald_ore_pf");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WAYFARER_EMERALD_ORE_CF = cf("wayfarer_emerald_ore_cf");
    public static final ResourceKey<PlacedFeature> WAYFARER_EMERALD_ORE_PF = pf("wayfarer_emerald_ore_pf");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ECHO_EMERALD_ORE_CF = cf("echo_emerald_ore_cf");
    public static final ResourceKey<PlacedFeature> ECHO_EMERALD_ORE_PF = pf("echo_emerald_ore_pf");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ARCHITECT_EMERALD_ORE_CF = cf("architect_emerald_ore_cf");
    public static final ResourceKey<PlacedFeature> ARCHITECT_EMERALD_ORE_PF = pf("architect_emerald_ore_pf");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATTERN_EMERALD_ORE_CF = cf("pattern_emerald_ore_cf");
    public static final ResourceKey<PlacedFeature> PATTERN_EMERALD_ORE_PF = pf("pattern_emerald_ore_pf");

    private static ResourceKey<ConfiguredFeature<?, ?>> cf(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> pf(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, name));
    }

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        ore(context, VEIN_EMERALD_ORE_CF, ModBlocks.VEIN_EMERALD_ORE.get(), ModBlocks.DEEPSLATE_VEIN_EMERALD_ORE.get());
        ore(context, HARVEST_EMERALD_ORE_CF, ModBlocks.HARVEST_EMERALD_ORE.get(), ModBlocks.DEEPSLATE_HARVEST_EMERALD_ORE.get());
        ore(context, FROST_EMERALD_ORE_CF, ModBlocks.FROST_EMERALD_ORE.get(), ModBlocks.DEEPSLATE_FROST_EMERALD_ORE.get());
        ore(context, THUNDER_EMERALD_ORE_CF, ModBlocks.THUNDER_EMERALD_ORE.get(), ModBlocks.DEEPSLATE_THUNDER_EMERALD_ORE.get());
        ore(context, WAYFARER_EMERALD_ORE_CF, ModBlocks.WAYFARER_EMERALD_ORE.get(), ModBlocks.DEEPSLATE_WAYFARER_EMERALD_ORE.get());
        ore(context, ECHO_EMERALD_ORE_CF, ModBlocks.ECHO_EMERALD_ORE.get(), ModBlocks.DEEPSLATE_ECHO_EMERALD_ORE.get());
        ore(context, ARCHITECT_EMERALD_ORE_CF, ModBlocks.ARCHITECT_EMERALD_ORE.get(), ModBlocks.DEEPSLATE_ARCHITECT_EMERALD_ORE.get());
        ore(context, PATTERN_EMERALD_ORE_CF, ModBlocks.PATTERN_EMERALD_ORE.get(), ModBlocks.DEEPSLATE_PATTERN_EMERALD_ORE.get());
    }

    private static void ore(BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key,
                            net.minecraft.world.level.block.Block stone, net.minecraft.world.level.block.Block deepslate) {
        context.register(key, new ConfiguredFeature<>(Feature.ORE,
                new OreConfiguration(List.of(
                        OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), stone.defaultBlockState()),
                        OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), deepslate.defaultBlockState())
                ), 4)));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        var cf = context.lookup(Registries.CONFIGURED_FEATURE);
        placed(context, cf, VEIN_EMERALD_ORE_CF, VEIN_EMERALD_ORE_PF, 4, -64, 48);
        placed(context, cf, HARVEST_EMERALD_ORE_CF, HARVEST_EMERALD_ORE_PF, 4, -16, 96);
        placed(context, cf, FROST_EMERALD_ORE_CF, FROST_EMERALD_ORE_PF, 4, 32, 160);
        placed(context, cf, THUNDER_EMERALD_ORE_CF, THUNDER_EMERALD_ORE_PF, 3, 48, 192);
        placed(context, cf, WAYFARER_EMERALD_ORE_CF, WAYFARER_EMERALD_ORE_PF, 3, -32, 96);
        placed(context, cf, ECHO_EMERALD_ORE_CF, ECHO_EMERALD_ORE_PF, 3, -64, 16);
        placed(context, cf, ARCHITECT_EMERALD_ORE_CF, ARCHITECT_EMERALD_ORE_PF, 3, -48, 64);
        placed(context, cf, PATTERN_EMERALD_ORE_CF, PATTERN_EMERALD_ORE_PF, 3, 0, 128);
    }

    private static void placed(BootstrapContext<PlacedFeature> context,
                               net.minecraft.core.HolderGetter<ConfiguredFeature<?, ?>> cf,
                               ResourceKey<ConfiguredFeature<?, ?>> configured, ResourceKey<PlacedFeature> placed,
                               int count, int minY, int maxY) {
        context.register(placed, new PlacedFeature(cf.getOrThrow(configured),
                List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)),
                        BiomeFilter.biome())));
    }
}
