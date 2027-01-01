package com.zhouzhi.emeraldcraft.init;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class BalanceConfig {
    public static final ModConfigSpec.DoubleValue SPEAR_SKILL_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue SPEAR_SKILL_COOLDOWN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue SPEAR_SKILL_DURABILITY_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GENESIS_SPEAR_MIN_DAMAGE;
    public static final ModConfigSpec.DoubleValue SINGULARITY_SKILL_COOLDOWN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue SINGULARITY_SKILL_DURABILITY_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue SINGULARITY_SET_FLIGHT_ENABLED;
    public static final ModConfigSpec.IntValue BLACK_HOLE_DURATION_TICKS;
    public static final ModConfigSpec.DoubleValue BLACK_HOLE_ENTITY_CAPACITY_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue BLACK_HOLE_BLOCKS_PER_TICK_MULTIPLIER;
    public static final ModConfigSpec.IntValue BLACK_HOLE_MAX_TRACKED_FALLING_BLOCKS;
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("spears");
        SPEAR_SKILL_DAMAGE_MULTIPLIER = builder.comment("Damage multiplier for all spear active skills.")
                .defineInRange("skillDamageMultiplier", 1.0D, 0.0D, 100.0D);
        SPEAR_SKILL_COOLDOWN_MULTIPLIER = builder.comment("Cooldown multiplier for all spear active skills.")
                .defineInRange("skillCooldownMultiplier", 1.0D, 0.05D, 10.0D);
        SPEAR_SKILL_DURABILITY_MULTIPLIER = builder.comment("Durability cost multiplier for all spear active skills.")
                .defineInRange("skillDurabilityMultiplier", 1.0D, 0.0D, 100.0D);
        GENESIS_SPEAR_MIN_DAMAGE = builder.comment("Minimum damage of every hit dealt while holding the Genesis Emerald Spear.")
                .defineInRange("genesisSpearMinDamage", 140.0D, 0.0D, 10000.0D);
        builder.pop();
        builder.push("singularity");
        SINGULARITY_SKILL_COOLDOWN_MULTIPLIER = builder.comment("Cooldown multiplier for Singularity tool/weapon active skills.")
                .defineInRange("skillCooldownMultiplier", 1.0D, 0.05D, 10.0D);
        SINGULARITY_SKILL_DURABILITY_MULTIPLIER = builder.comment("Durability cost multiplier for Singularity tool/weapon active skills.")
                .defineInRange("skillDurabilityMultiplier", 1.0D, 0.0D, 100.0D);
        SINGULARITY_SET_FLIGHT_ENABLED = builder.comment("Whether wearing the full 4-piece Singularity armor set grants flight.")
                .define("fullSetFlightEnabled", true);
        builder.pop();
        builder.push("black_hole");
        BLACK_HOLE_DURATION_TICKS = builder.comment("Default lifetime in ticks of a regular black hole.")
                .defineInRange("durationTicks", 1200, 20, 72000);
        BLACK_HOLE_ENTITY_CAPACITY_MULTIPLIER = builder.comment("Multiplier applied to how many living entities a black hole can pull per tick.")
                .defineInRange("entityCapacityMultiplier", 1.0D, 0.05D, 100.0D);
        BLACK_HOLE_BLOCKS_PER_TICK_MULTIPLIER = builder.comment("Multiplier applied to how many blocks a black hole absorbs per tick.")
                .defineInRange("blocksPerTickMultiplier", 1.0D, 0.05D, 100.0D);
        BLACK_HOLE_MAX_TRACKED_FALLING_BLOCKS = builder.comment("Maximum falling block entities a single black hole keeps tracked.")
                .defineInRange("maxTrackedFallingBlocks", 512, 16, 10000);
        builder.pop();
        SPEC = builder.build();
    }

    private BalanceConfig() {
    }
}
