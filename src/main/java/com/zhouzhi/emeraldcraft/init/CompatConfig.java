package com.zhouzhi.emeraldcraft.init;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CompatConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue PUNCHY_RESPECT;
    public static final ModConfigSpec.BooleanValue EPICFIGHT_RESPECT_SHIELD;
    public static final ModConfigSpec.BooleanValue PROJECTE_ENABLED;
    public static final ModConfigSpec.BooleanValue IRONS_ENABLED;
    public static final ModConfigSpec.DoubleValue IRONS_SPELL_POWER_PER_PIECE;
    public static final ModConfigSpec.DoubleValue IRONS_MAX_MANA_PER_PIECE;
    public static final ModConfigSpec.DoubleValue IRONS_VOID_SHIELD_SPELL_RESISTANCE;
    public static final ModConfigSpec.DoubleValue IRONS_OBLIVION_SHIELD_SPELL_RESISTANCE;
    public static final ModConfigSpec.DoubleValue IRONS_GENESIS_CURIO_MAX_MANA_BONUS;
    public static final ModConfigSpec.DoubleValue IRONS_INFERNO_CURIO_SPELL_POWER_BONUS;
    public static final ModConfigSpec.DoubleValue IRONS_INFERNO_CURIO_FIRE_SPELL_POWER_BONUS;
    public static final ModConfigSpec.DoubleValue IRONS_OBLIVION_CURIO_SPELL_RESIST_BONUS;
    public static final ModConfigSpec.BooleanValue MCA_ENABLED;
    public static final ModConfigSpec.DoubleValue MCA_FAVOR_PER_TRUST;
    public static final ModConfigSpec.DoubleValue MCA_TRUST_PER_FAVOR;
    public static final ModConfigSpec.IntValue MCA_FAVOR_NEUTRAL;
    public static final ModConfigSpec.IntValue MCA_FAVOR_MIN;
    public static final ModConfigSpec.IntValue MCA_FAVOR_MAX;
    public static final ModConfigSpec.BooleanValue AETHER_LOOT_ENABLED;
    public static final ModConfigSpec.DoubleValue AETHER_LOOT_CHANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("punchy");
        PUNCHY_RESPECT = builder.comment("When Punchy! renders emeraldcraft shields, skip our custom blocking re-render.").define("respectPunchy", true);
        builder.pop();
        builder.push("epicfight");
        EPICFIGHT_RESPECT_SHIELD = builder.comment("When Epic Fight is installed, skip our custom shield blocking re-render.").define("respectShieldPose", true);
        builder.pop();
        builder.push("projecte");
        PROJECTE_ENABLED = builder.comment("Register EMC values for the two refined emerald blocks and the conflict fragment when ProjectE is installed.").define("enabled", true);
        builder.pop();
        builder.push("irons_spellbooks");
        IRONS_ENABLED = builder.comment("Grant themed spell attributes to high tier emerald gear when Iron's Spellbooks is installed.").define("enabled", true);
        IRONS_SPELL_POWER_PER_PIECE = builder.comment("Themed spell power per armor piece.").defineInRange("spellPowerPerPiece", 0.05D, 0.0D, 10.0D);
        IRONS_MAX_MANA_PER_PIECE = builder.comment("Max mana granted per armor piece.").defineInRange("maxManaPerPiece", 10.0D, 0.0D, 10000.0D);
        IRONS_VOID_SHIELD_SPELL_RESISTANCE = builder.comment("Spell resistance while holding the Void shield.").defineInRange("voidShieldSpellResistance", 0.10D, 0.0D, 10.0D);
        IRONS_OBLIVION_SHIELD_SPELL_RESISTANCE = builder.comment("Spell resistance while holding the Oblivion shield.").defineInRange("oblivionShieldSpellResistance", 0.15D, 0.0D, 10.0D);
        IRONS_GENESIS_CURIO_MAX_MANA_BONUS = builder.comment("Max mana increase while Genesis Emerald is equipped in a Curios slot, as a multiple of base max mana (8.0 = +800%).").defineInRange("genesisCurioMaxManaBonus", 8.0D, 0.0D, 10000.0D);
        IRONS_INFERNO_CURIO_SPELL_POWER_BONUS = builder.comment("Global spell power added while Inferno Emerald is equipped in a Curios slot (12.0 = +1200%).").defineInRange("infernoCurioSpellPowerBonus", 12.0D, 0.0D, 10000.0D);
        IRONS_INFERNO_CURIO_FIRE_SPELL_POWER_BONUS = builder.comment("Additional fire spell power added while Inferno Emerald is equipped in a Curios slot (6.0 = +600%).").defineInRange("infernoCurioFireSpellPowerBonus", 6.0D, 0.0D, 10000.0D);
        IRONS_OBLIVION_CURIO_SPELL_RESIST_BONUS = builder.comment("Spell resistance added while Oblivion Emerald is equipped in a Curios slot (10.0 = +1000%).").defineInRange("oblivionCurioSpellResistBonus", 10.0D, 0.0D, 10000.0D);
        builder.pop();
        builder.push("mca");
        MCA_ENABLED = builder.comment("Let trust and MCA Reborn villager favor influence each other.").define("enabled", true);
        MCA_FAVOR_PER_TRUST = builder.comment("MCA favor change per 1 trust change made by this mod.").defineInRange("favorPerTrust", 1.0D, 0.0D, 10.0D);
        MCA_TRUST_PER_FAVOR = builder.comment("Trust change per 1 external MCA favor change.").defineInRange("trustPerFavor", 1.0D, 0.0D, 10.0D);
        MCA_FAVOR_NEUTRAL = builder.comment("MCA favor value that maps to the default starting trust.").defineInRange("favorNeutral", 0, -1000, 1000);
        MCA_FAVOR_MIN = builder.comment("Minimum valid MCA favor value.").defineInRange("favorMin", 0, -1000, 1000);
        MCA_FAVOR_MAX = builder.comment("Maximum valid MCA favor value.").defineInRange("favorMax", 100, -1000, 1000);
        builder.pop();
        builder.push("aether");
        AETHER_LOOT_ENABLED = builder.comment("Add emerald craft rewards to Aether dungeon chests.").define("lootEnabled", true);
        AETHER_LOOT_CHANCE = builder.comment("Chance per Aether dungeon chest to roll the bonus loot pool.").defineInRange("lootChance", 0.25D, 0.0D, 1.0D);
        builder.pop();
        SPEC = builder.build();
    }

    private CompatConfig() {
    }
}
