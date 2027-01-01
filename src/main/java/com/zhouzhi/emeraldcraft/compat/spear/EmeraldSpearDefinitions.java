package com.zhouzhi.emeraldcraft.compat.spear;

import com.zhouzhi.emeraldcraft.init.ModItems;

import java.util.List;

public final class EmeraldSpearDefinitions {
    public static final EmeraldSpearDefinition REFINED = new EmeraldSpearDefinition(
            "refined_emerald_spear", () -> ModItems.REFINED_EMERALD.get(), 4096, 7.0F, 0.90F, 1.15F, 80, "refined");
    public static final EmeraldSpearDefinition REFINED_T2 = new EmeraldSpearDefinition(
            "refined_emerald_spear_t_2", () -> ModItems.REFINED_EMERALD_T_2.get(), 6144, 9.0F, 0.90F, 1.15F, 90, "refined_t2");
    public static final EmeraldSpearDefinition REFINED_T3 = new EmeraldSpearDefinition(
            "refined_emerald_spear_t_3", () -> ModItems.REFINED_EMERALD_T_3.get(), 10240, 69.0F, 0.85F, 1.25F, 100, "refined_t3");
    public static final EmeraldSpearDefinition VOID = new EmeraldSpearDefinition(
            "void_emerald_spear", () -> ModItems.VOID_EMERALD.get(), 6144, 19.0F, 0.85F, 1.25F, 90, "void");
    public static final EmeraldSpearDefinition LAVA = new EmeraldSpearDefinition(
            "lava_emerald_spear", () -> ModItems.LAVA_EMERALD.get(), 4096, 8.0F, 0.90F, 1.20F, 80, "lava");
    public static final EmeraldSpearDefinition LAVA_T2 = new EmeraldSpearDefinition(
            "lava_emerald_spear_t_2", () -> ModItems.LAVA_EMERALD_T2.get(), 6144, 11.0F, 0.85F, 1.25F, 90, "lava_t2");
    public static final EmeraldSpearDefinition GENESIS = new EmeraldSpearDefinition(
            "genesis_emerald_spear", () -> ModItems.GENESIS_EMERALD.get(), 8192, 149.0F, 0.85F, 1.25F, 100, "genesis");
    public static final EmeraldSpearDefinition INFERNO = new EmeraldSpearDefinition(
            "inferno_emerald_spear", () -> ModItems.INFERNO_EMERALD.get(), 7000, 24.0F, 0.80F, 1.35F, 95, "inferno");
    public static final EmeraldSpearDefinition OBLIVION = new EmeraldSpearDefinition(
            "oblivion_emerald_spear", () -> ModItems.OBLIVION_EMERALD.get(), 9000, 24.0F, 0.80F, 1.40F, 110, "oblivion");
    public static final EmeraldSpearDefinition SINGULARITY = new EmeraldSpearDefinition(
            "singularity_emerald_spear", () -> ModItems.SINGULARITY_EMERALD.get(), 12000, 30.0F, 0.75F, 1.50F, 150, "singularity");
    public static final EmeraldSpearDefinition CONFLICT = new EmeraldSpearDefinition(
            "conflict_emerald_spear", () -> ModItems.CONFLICT_EMERALD.get(), 10000, 35.0F, 0.82F, 1.35F, 120, "conflict");
    public static final EmeraldSpearDefinition CHAOS = new EmeraldSpearDefinition(
            "chaos_emerald_spear", () -> ModItems.CHAOS_EMERALD.get(), 11000, 42.0F, 0.78F, 1.45F, 130, "chaos");
    public static final EmeraldSpearDefinition MUTATION = new EmeraldSpearDefinition(
            "mutation_emerald_spear", () -> ModItems.MUTATION_EMERALD.get(), 10500, 38.0F, 0.80F, 1.40F, 120, "mutation");

    public static final List<EmeraldSpearDefinition> ALL = List.of(REFINED, REFINED_T2, REFINED_T3, VOID, LAVA, LAVA_T2, GENESIS, INFERNO, OBLIVION, SINGULARITY, CONFLICT, CHAOS, MUTATION);

    private EmeraldSpearDefinitions() {
    }
}
