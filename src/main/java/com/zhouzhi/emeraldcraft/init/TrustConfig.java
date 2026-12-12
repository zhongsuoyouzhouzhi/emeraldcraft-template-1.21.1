package com.zhouzhi.emeraldcraft.init;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TrustConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue TRUST_MAX;
    public static final ModConfigSpec.IntValue TRUST_START;
    public static final ModConfigSpec.IntValue TRADE_MIN;
    public static final ModConfigSpec.IntValue FLEE_BELOW;
    public static final ModConfigSpec.IntValue INFERNO_FLEE_BELOW;
    public static final ModConfigSpec.DoubleValue WITNESS_RADIUS;
    public static final ModConfigSpec.IntValue WITNESS_CAP;
    public static final ModConfigSpec.IntValue ATTACK_VICTIM_PENALTY;
    public static final ModConfigSpec.IntValue ATTACK_WITNESS_PENALTY;
    public static final ModConfigSpec.IntValue KILL_WITNESS_PENALTY;
    public static final ModConfigSpec.IntValue COMMISSION_MIN;
    public static final ModConfigSpec.DoubleValue COMMISSION_CHANCE;
    public static final ModConfigSpec.IntValue HERO_GAIN;
    public static final ModConfigSpec.DoubleValue HERO_RADIUS;
    public static final ModConfigSpec.IntValue AURA_INTERVAL;
    public static final ModConfigSpec.IntValue GENESIS_GAIN;
    public static final ModConfigSpec.IntValue OBLIVION_MIN;
    public static final ModConfigSpec.IntValue OBLIVION_MAX;
    public static final ModConfigSpec.IntValue PRICE_CHEAP_THRESHOLD;
    public static final ModConfigSpec.IntValue PRICE_EXPENSIVE_THRESHOLD;
    public static final ModConfigSpec.IntValue PRICE_CHEAP_DELTA;
    public static final ModConfigSpec.IntValue PRICE_EXPENSIVE_DELTA;
    public static final ModConfigSpec.IntValue PRICE_SUPER_THRESHOLD;
    public static final ModConfigSpec.IntValue PRICE_SUPER_DELTA;
    public static final ModConfigSpec.IntValue PRICE_ELITE_DELTA;
    public static final ModConfigSpec.IntValue BARTER_TRUST_MIN;
    public static final ModConfigSpec.IntValue BARTER_COST_COUNT;
    public static final ModConfigSpec.IntValue BARTER_DAILY_LIMIT;
    public static final ModConfigSpec.IntValue HAGGLE_LIMIT_HIGH;
    public static final ModConfigSpec.IntValue HAGGLE_LIMIT_MID;
    public static final ModConfigSpec.IntValue HAGGLE_LIMIT_LOW;
    public static final ModConfigSpec.IntValue HAGGLE_DISCOUNT;
    public static final ModConfigSpec.IntValue HAGGLE_SUPER_LIMIT;
    public static final ModConfigSpec.IntValue HAGGLE_SUPER_DISCOUNT;
    public static final ModConfigSpec.IntValue RAID_TRUST_BELOW;
    public static final ModConfigSpec.DoubleValue RAID_CHANCE;
    public static final ModConfigSpec.IntValue RAID_CHECK_INTERVAL;
    public static final ModConfigSpec.IntValue RAID_COOLDOWN_DAYS;
    public static final ModConfigSpec.IntValue GOLEM_AGGRO_BELOW;
    public static final ModConfigSpec.DoubleValue GOLEM_RADIUS;
    public static final ModConfigSpec.IntValue BREEDING_TRUST_ABOVE;
    public static final ModConfigSpec.IntValue BREEDING_INTERVAL;
    public static final ModConfigSpec.DoubleValue BREEDING_CHANCE;
    public static final ModConfigSpec.IntValue TRUST_HARD_MAX;
    public static final ModConfigSpec.IntValue TRUST_ELITE_THRESHOLD;
    public static final ModConfigSpec.IntValue ELITE_PENALTY_DIVISOR;
    public static final ModConfigSpec.IntValue ELITE_PENALTY_FLOOR;
    public static final ModConfigSpec.BooleanValue NAMEPLATE_ENABLED;
    public static final ModConfigSpec.DoubleValue NAMEPLATE_RANGE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("trust");
        TRUST_MAX = builder.comment("Displayed trust maximum, shown as the right side of the nameplate.").defineInRange("max", 100, 1, 1000);
        TRUST_HARD_MAX = builder.comment("Hard cap of trust; values may exceed the displayed maximum.").defineInRange("hardMax", 200, 100, 1000);
        TRUST_ELITE_THRESHOLD = builder.comment("Trust at or above which the villager treats the player as elite.").defineInRange("eliteThreshold", 100, 1, 1000);
        ELITE_PENALTY_DIVISOR = builder.comment("Attack/kill trust penalties are divided by this for elite trust.").defineInRange("elitePenaltyDivisor", 8, 1, 100);
        ELITE_PENALTY_FLOOR = builder.comment("Minimum trust penalty still applied at elite trust.").defineInRange("elitePenaltyFloor", 1, 0, 100);
        TRUST_START = builder.comment("Trust used when no record exists.").defineInRange("start", 50, 0, 1000);
        TRADE_MIN = builder.comment("Minimum trust required to trade or haggle.").defineInRange("tradeMin", 40, 0, 1000);
        FLEE_BELOW = builder.comment("Trust below which a villager runs away.").defineInRange("fleeBelow", 20, 0, 1000);
        INFERNO_FLEE_BELOW = builder.comment("Flee threshold while the player wears Inferno gear.").defineInRange("infernoFleeBelow", 45, 0, 1000);
        WITNESS_RADIUS = builder.comment("Radius in which villagers witness violence.").defineInRange("witnessRadius", 16.0D, 0.0D, 64.0D);
        WITNESS_CAP = builder.comment("Maximum number of witnesses counted.").defineInRange("witnessCap", 5, 0, 32);
        ATTACK_VICTIM_PENALTY = builder.comment("Trust lost by the villager that was hit.").defineInRange("attackVictimPenalty", 8, 0, 100);
        ATTACK_WITNESS_PENALTY = builder.comment("Trust lost by each nearby witness of a hit.").defineInRange("attackWitnessPenalty", 3, 0, 100);
        KILL_WITNESS_PENALTY = builder.comment("Trust lost by each nearby witness of a kill.").defineInRange("killWitnessPenalty", 6, 0, 100);
        COMMISSION_MIN = builder.comment("Minimum trust required to receive a commission.").defineInRange("commissionMin", 40, 0, 1000);
        COMMISSION_CHANCE = builder.comment("Chance that asking a villager yields a commission.").defineInRange("commissionChance", 0.6D, 0.0D, 1.0D);
        HERO_GAIN = builder.comment("Trust gained by villagers when the player becomes a village hero.").defineInRange("heroGain", 20, 0, 1000);
        HERO_RADIUS = builder.comment("Radius of the village hero trust gain.").defineInRange("heroRadius", 64.0D, 0.0D, 256.0D);
        builder.pop();

        builder.push("aura");
        AURA_INTERVAL = builder.comment("Ticks between equipment aura pulses.").defineInRange("interval", 100, 1, 24000);
        GENESIS_GAIN = builder.comment("Trust gained per genesis aura pulse.").defineInRange("genesisGain", 1, 0, 100);
        OBLIVION_MIN = builder.comment("Minimum hallucination swing.").defineInRange("oblivionMin", 2, 0, 100);
        OBLIVION_MAX = builder.comment("Maximum hallucination swing.").defineInRange("oblivionMax", 4, 0, 100);
        builder.pop();

        builder.push("price");
        PRICE_CHEAP_THRESHOLD = builder.comment("Trust at or above which trades get cheaper.").defineInRange("cheapThreshold", 80, 0, 1000);
        PRICE_EXPENSIVE_THRESHOLD = builder.comment("Trust below which trades get more expensive.").defineInRange("expensiveThreshold", 60, 0, 1000);
        PRICE_CHEAP_DELTA = builder.comment("Special price diff applied for high trust (negative is cheaper).").defineInRange("cheapDelta", -2, -10, 10);
        PRICE_EXPENSIVE_DELTA = builder.comment("Special price diff applied for low trust.").defineInRange("expensiveDelta", 2, -10, 10);
        PRICE_SUPER_THRESHOLD = builder.comment("Trust at or above which the huge discount kicks in.").defineInRange("superThreshold", 90, 0, 1000);
        PRICE_SUPER_DELTA = builder.comment("Special price diff applied at super trust (large negative, prices clamp at 1).").defineInRange("superDelta", -64, -999, 10);
        PRICE_ELITE_DELTA = builder.comment("Special price diff applied at elite trust (extremely cheap, never increases).").defineInRange("eliteDelta", -999, -100000, 10);
        builder.pop();

        builder.push("barter");
        BARTER_TRUST_MIN = builder.comment("Trust needed for the exclusive dirt barter.").defineInRange("trustMin", 90, 0, 1000);
        BARTER_COST_COUNT = builder.comment("Dirt required per barter.").defineInRange("costCount", 16, 1, 640);
        BARTER_DAILY_LIMIT = builder.comment("Barters allowed per player per day.").defineInRange("dailyLimit", 1, 0, 64);
        builder.pop();

        builder.push("haggle");
        HAGGLE_LIMIT_HIGH = builder.comment("Daily haggles at high trust.").defineInRange("limitHigh", 8, 0, 64);
        HAGGLE_LIMIT_MID = builder.comment("Daily haggles at mid trust.").defineInRange("limitMid", 5, 0, 64);
        HAGGLE_LIMIT_LOW = builder.comment("Daily haggles at low trust.").defineInRange("limitLow", 2, 0, 64);
        HAGGLE_DISCOUNT = builder.comment("Discount per successful haggle.").defineInRange("discount", 1, 0, 16);
        HAGGLE_SUPER_LIMIT = builder.comment("Daily haggles at elite trust.").defineInRange("superLimit", 24, 0, 256);
        HAGGLE_SUPER_DISCOUNT = builder.comment("Discount per successful haggle at elite trust.").defineInRange("superDiscount", 4, 0, 64);
        builder.pop();

        builder.push("raid");
        RAID_TRUST_BELOW = builder.comment("Trust below which a raid may start near the player.").defineInRange("trustBelow", 15, 0, 1000);
        RAID_CHANCE = builder.comment("Chance per check to trigger a raid.").defineInRange("chance", 0.02D, 0.0D, 1.0D);
        RAID_CHECK_INTERVAL = builder.comment("Ticks between raid checks.").defineInRange("checkInterval", 600, 20, 24000);
        RAID_COOLDOWN_DAYS = builder.comment("Days before a player can trigger another raid.").defineInRange("cooldownDays", 3, 0, 100);
        builder.pop();

        builder.push("golem");
        GOLEM_AGGRO_BELOW = builder.comment("Trust below which iron golems attack the player.").defineInRange("aggroBelow", 10, 0, 1000);
        GOLEM_RADIUS = builder.comment("Radius for iron golem reactions.").defineInRange("radius", 20.0D, 1.0D, 128.0D);
        builder.pop();

        builder.push("breeding");
        BREEDING_TRUST_ABOVE = builder.comment("Trust at or above which villagers are encouraged to breed.").defineInRange("trustAbove", 80, 0, 1000);
        BREEDING_INTERVAL = builder.comment("Ticks between breeding encouragement pulses.").defineInRange("interval", 200, 20, 24000);
        BREEDING_CHANCE = builder.comment("Chance per pulse to pair two villagers.").defineInRange("chance", 0.35D, 0.0D, 1.0D);
        builder.pop();

        builder.push("nameplate");
        NAMEPLATE_ENABLED = builder.comment("Show each villager's trust above its head.").define("enabled", true);
        NAMEPLATE_RANGE = builder.comment("Radius in which villager trust nameplates are synced and shown.").defineInRange("range", 32.0D, 4.0D, 128.0D);
        builder.pop();

        SPEC = builder.build();
    }

    private TrustConfig() {
    }
}
