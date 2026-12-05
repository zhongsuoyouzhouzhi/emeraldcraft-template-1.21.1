package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModDamageTypes {
    public static final Map<ResourceKey<DamageType>, DamageType> DEFINITIONS = new LinkedHashMap<>();
    public static final ResourceKey<DamageType> EMERALD_RADIATION = key("emerald_radiation");
    public static final ResourceKey<DamageType> INFERNO_BURST = key("inferno_burst");

    static {
        DEFINITIONS.put(EMERALD_RADIATION, new DamageType(
                "emeraldcraft.emerald_radiation",
                DamageScaling.ALWAYS,
                0.5F
        ));
        DEFINITIONS.put(INFERNO_BURST, new DamageType(
                "emeraldcraft.inferno_burst",
                DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER,
                0.1F));
    }

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(
                Registries.DAMAGE_TYPE,
                ResourceLocation.fromNamespaceAndPath(EmeraldCraft.MOD_ID, name));
    }

    public static void bootstrap(BootstrapContext<DamageType> ctx) {
        DEFINITIONS.forEach(ctx::register);
    }
}
