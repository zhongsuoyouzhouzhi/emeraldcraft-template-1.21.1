package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.compat.spear.EmeraldSpearDefinition;
import com.zhouzhi.emeraldcraft.compat.spear.EmeraldSpearDefinitions;
import com.zhouzhi.emeraldcraft.compat.spear.EmeraldSpearItems;
import com.zhouzhi.emeraldcraft.item.building.ArchitectEmeraldItem;
import com.zhouzhi.emeraldcraft.item.building.PatternEmeraldItem;
import com.zhouzhi.emeraldcraft.item.chaos_emerald.ChaosCrossbowItem;
import com.zhouzhi.emeraldcraft.item.chaos_emerald.ChaosEmeraldItem;
import com.zhouzhi.emeraldcraft.item.combat.FrostEmeraldItem;
import com.zhouzhi.emeraldcraft.item.combat.ThunderEmeraldItem;
import com.zhouzhi.emeraldcraft.item.conflict_emerald.ConflictEmeraldItem;
import com.zhouzhi.emeraldcraft.item.genesis_emerald.*;
import com.zhouzhi.emeraldcraft.item.inferno_emerald.*;
import com.zhouzhi.emeraldcraft.item.lava_emerald.*;
import com.zhouzhi.emeraldcraft.item.mutation_emerald.MutationEmeraldItem;
import com.zhouzhi.emeraldcraft.item.oblivion_emerald.*;
import com.zhouzhi.emeraldcraft.item.other.ConflictFragmentItem;
import com.zhouzhi.emeraldcraft.item.other.EmeraldUpgradeCore;
import com.zhouzhi.emeraldcraft.item.remined_emerald.*;
import com.zhouzhi.emeraldcraft.item.singularity_emerald.*;
import com.zhouzhi.emeraldcraft.item.special.SingularityEmeraldItem;
import com.zhouzhi.emeraldcraft.item.special.SingularityShieldItem;
import com.zhouzhi.emeraldcraft.item.support.EchoEmeraldItem;
import com.zhouzhi.emeraldcraft.item.support.PassageEmeraldItem;
import com.zhouzhi.emeraldcraft.item.support.WayfarerEmeraldItem;
import com.zhouzhi.emeraldcraft.item.tools.HarvestEmeraldItem;
import com.zhouzhi.emeraldcraft.item.tools.VeinEmeraldItem;
import com.zhouzhi.emeraldcraft.item.trade.AuctionEmeraldItem;
import com.zhouzhi.emeraldcraft.item.trade.BrokerEmeraldItem;
import com.zhouzhi.emeraldcraft.item.trade.EmeraldLedgerItem;
import com.zhouzhi.emeraldcraft.item.trade.EmeraldTokenItem;
import com.zhouzhi.emeraldcraft.item.void_emerald.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(EmeraldCraft.MOD_ID);
    public static final DeferredItem<Item> CONFLICT_EMERALD;
    public static final DeferredItem<Item> REFINED_EMERALD;
    public static final DeferredItem<Item> REFINED_EMERALD_T_2;
    public static final DeferredItem<Item> REFINED_EMERALD_T_3;
    public static final DeferredItem<Item> VOID_EMERALD;
    public static final DeferredItem<Item> LAVA_EMERALD;
    public static final DeferredItem<Item> LAVA_EMERALD_T2;
    public static final DeferredItem<Item> REFINED_EMERALD_PLUS;
    public static final DeferredItem<Item> CHAOS_EMERALD;
    public static final DeferredItem<Item> CHAOS_CROSSBOW;
    public static final DeferredItem<Item> MUTATION_EMERALD;
    public static final DeferredItem<Item> EMERALD_UPGRADE_CORE;
    public static final DeferredItem<Item> GENESIS_EMERALD;
    public static final DeferredItem<Item> INFERNO_EMERALD;
    public static final DeferredItem<Item> OBLIVION_EMERALD;
    public static final DeferredItem<Item> REFINED_EMERALD_BLOCK;
    public static final DeferredItem<Item> REFINED_EMERALD_BLOCK_2;
    public static final DeferredItem<Item> REFINED_EMERALD_BLOCK_3;
    public static final DeferredItem<Item> EMERALD_SWORD;
    public static final DeferredItem<Item> EMERALD_SWORD_T_2;
    public static final DeferredItem<Item> EMERALD_SWORD_T_3;
    public static final DeferredItem<Item> SKYFILLING_BLADE;
    public static final DeferredItem<Item> IRON_SWORD_INLAID_WITH_REFINED_EMERALD;
    public static final DeferredItem<Item> IRON_SWORD_INLAID_WITH_REFINED_EMERALD_T2;
    public static final DeferredItem<Item> VOID_EMERALD_SWORD;
    public static final DeferredItem<Item> LAVA_EMERALD_SWORD;
    public static final DeferredItem<Item> GENESIS_EMERALD_SWORD;
    public static final DeferredItem<Item> INFERNO_EMERALD_SWORD;
    public static final DeferredItem<Item> OBLIVION_EMERALD_SWORD;
    public static final DeferredItem<Item> EMERALD_AXE;
    public static final DeferredItem<Item> EMERALD_AXE_T_2;
    public static final DeferredItem<Item> EMERALD_AXE_T_3;
    public static final DeferredItem<Item> IRON_AXE_INLAID_WITH_REFINED_EMERALD;
    public static final DeferredItem<Item> IRON_AXE_INLAID_WITH_REFINED_EMERALD_T2;
    public static final DeferredItem<Item> VOID_EMERALD_AXE;
    public static final DeferredItem<Item> LAVA_EMERALD_AXE;
    public static final DeferredItem<Item> GENESIS_EMERALD_AXE;
    public static final DeferredItem<Item> INFERNO_EMERALD_AXE;
    public static final DeferredItem<Item> OBLIVION_EMERALD_AXE;
    public static final DeferredItem<Item> EMERALD_PICKAXE;
    public static final DeferredItem<Item> EMERALD_PICKAXE_T_2;
    public static final DeferredItem<Item> EMERALD_PICKAXE_T_3;
    public static final DeferredItem<Item> IRON_PICKAXE_INLAID_WITH_REFINED_EMERALD;
    public static final DeferredItem<Item> IRON_PICKAXE_INLAID_WITH_REFINED_EMERALD_T2;
    public static final DeferredItem<Item> VOID_EMERALD_PICKAXE;
    public static final DeferredItem<Item> LAVA_EMERALD_PICKAXE;
    public static final DeferredItem<Item> GENESIS_EMERALD_PICKAXE;
    public static final DeferredItem<Item> INFERNO_EMERALD_PICKAXE;
    public static final DeferredItem<Item> OBLIVION_EMERALD_PICKAXE;
    public static final DeferredItem<Item> EMERALD_SHOVEL;
    public static final DeferredItem<Item> EMERALD_SHOVEL_T_2;
    public static final DeferredItem<Item> EMERALD_SHOVEL_T_3;
    public static final DeferredItem<Item> IRON_SHOVEL_INLAID_WITH_REFINED_EMERALD;
    public static final DeferredItem<Item> IRON_SHOVEL_INLAID_WITH_REFINED_EMERALD_T2;
    public static final DeferredItem<Item> VOID_EMERALD_SHOVEL;
    public static final DeferredItem<Item> LAVA_EMERALD_SHOVEL;
    public static final DeferredItem<Item> GENESIS_EMERALD_SHOVEL;
    public static final DeferredItem<Item> INFERNO_EMERALD_SHOVEL;
    public static final DeferredItem<Item> OBLIVION_EMERALD_SHOVEL;
    public static final DeferredItem<Item> EMERALD_HOE;
    public static final DeferredItem<Item> EMERALD_HOE_T_2;
    public static final DeferredItem<Item> EMERALD_HOE_T_3;
    public static final DeferredItem<Item> IRON_HOE_INLAID_WITH_REFINED_EMERALD;
    public static final DeferredItem<Item> IRON_HOE_INLAID_WITH_REFINED_EMERALD_T2;
    public static final DeferredItem<Item> VOID_EMERALD_HOE;
    public static final DeferredItem<Item> LAVA_EMERALD_HOE;
    public static final DeferredItem<Item> GENESIS_EMERALD_HOE;
    public static final DeferredItem<Item> INFERNO_EMERALD_HOE;
    public static final DeferredItem<Item> OBLIVION_EMERALD_HOE;
    public static final DeferredItem<Item> EMERALD_ARMOR_HELMET;
    public static final DeferredItem<Item> EMERALD_ARMOR_CHESTPLATE;
    public static final DeferredItem<Item> EMERALD_ARMOR_LEGGINGS;
    public static final DeferredItem<Item> EMERALD_ARMOR_BOOTS;
    public static final DeferredItem<Item> EMERALD_ARMOR_T_2_HELMET;
    public static final DeferredItem<Item> EMERALD_ARMOR_T_2_CHESTPLATE;
    public static final DeferredItem<Item> EMERALD_ARMOR_T_2_LEGGINGS;
    public static final DeferredItem<Item> EMERALD_ARMOR_T_2_BOOTS;
    public static final DeferredItem<Item> EMERALD_ARMOR_T_3_HELMET;
    public static final DeferredItem<Item> EMERALD_ARMOR_T_3_CHESTPLATE;
    public static final DeferredItem<Item> EMERALD_ARMOR_T_3_LEGGINGS;
    public static final DeferredItem<Item> EMERALD_ARMOR_T_3_BOOTS;
    public static final DeferredItem<Item> GENESIS_EMERALD_ARMOR_HELMET;
    public static final DeferredItem<Item> GENESIS_EMERALD_ARMOR_CHESTPLATE;
    public static final DeferredItem<Item> GENESIS_EMERALD_ARMOR_LEGGINGS;
    public static final DeferredItem<Item> GENESIS_EMERALD_ARMOR_BOOTS;
    public static final DeferredItem<Item> VOID_EMERALD_ARMOR_HELMET;
    public static final DeferredItem<Item> VOID_EMERALD_ARMOR_CHESTPLATE;
    public static final DeferredItem<Item> VOID_EMERALD_ARMOR_LEGGINGS;
    public static final DeferredItem<Item> VOID_EMERALD_ARMOR_BOOTS;
    public static final DeferredItem<Item> LAVA_EMERALD_SWORD_T2;
    public static final DeferredItem<Item> LAVA_EMERALD_AXE_T2;
    public static final DeferredItem<Item> LAVA_EMERALD_PICKAXE_T2;
    public static final DeferredItem<Item> LAVA_EMERALD_SHOVEL_T2;
    public static final DeferredItem<Item> LAVA_EMERALD_HOE_T2;
    public static final DeferredItem<Item> LAVA_EMERALD_ARMOR_HELMET;
    public static final DeferredItem<Item> LAVA_EMERALD_ARMOR_CHESTPLATE;
    public static final DeferredItem<Item> LAVA_EMERALD_ARMOR_LEGGINGS;
    public static final DeferredItem<Item> LAVA_EMERALD_ARMOR_BOOTS;
    public static final DeferredItem<Item> LAVA_EMERALD_ARMOR_T2_HELMET;
    public static final DeferredItem<Item> LAVA_EMERALD_ARMOR_T2_CHESTPLATE;
    public static final DeferredItem<Item> LAVA_EMERALD_ARMOR_T2_LEGGINGS;
    public static final DeferredItem<Item> LAVA_EMERALD_ARMOR_T2_BOOTS;
    public static final DeferredItem<Item> INFERNO_EMERALD_ARMOR_HELMET;
    public static final DeferredItem<Item> INFERNO_EMERALD_ARMOR_CHESTPLATE;
    public static final DeferredItem<Item> INFERNO_EMERALD_ARMOR_LEGGINGS;
    public static final DeferredItem<Item> INFERNO_EMERALD_ARMOR_BOOTS;
    public static final DeferredItem<Item> OBLIVION_EMERALD_ARMOR_HELMET;
    public static final DeferredItem<Item> OBLIVION_EMERALD_ARMOR_CHESTPLATE;
    public static final DeferredItem<Item> OBLIVION_EMERALD_ARMOR_LEGGINGS;
    public static final DeferredItem<Item> OBLIVION_EMERALD_ARMOR_BOOTS;
    // region 特殊工具
    public static final DeferredItem<Item> GENESIS_EMERALD_BOW;
    public static final DeferredItem<Item> VOID_EMERALD_SHIELD;
    public static final DeferredItem<Item> INFERNO_EMERALD_TRIDENT;
    public static final DeferredItem<Item> OBLIVION_EMERALD_SHIELD;
    public static final DeferredItem<Item> SINGULARITY_EMERALD;
    public static final DeferredItem<Item> SINGULARITY_SHIELD;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_SWORD;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_AXE;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_PICKAXE;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_SHOVEL;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_HOE;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_ARMOR_HELMET;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_ARMOR_CHESTPLATE;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_ARMOR_LEGGINGS;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_ARMOR_BOOTS;
    public static final DeferredItem<Item> REFINED_EMERALD_SPEAR;
    public static final DeferredItem<Item> REFINED_EMERALD_SPEAR_T_2;
    public static final DeferredItem<Item> REFINED_EMERALD_SPEAR_T_3;
    public static final DeferredItem<Item> VOID_EMERALD_SPEAR;
    public static final DeferredItem<Item> LAVA_EMERALD_SPEAR;
    public static final DeferredItem<Item> LAVA_EMERALD_SPEAR_T_2;
    public static final DeferredItem<Item> GENESIS_EMERALD_SPEAR;
    public static final DeferredItem<Item> INFERNO_EMERALD_SPEAR;
    public static final DeferredItem<Item> OBLIVION_EMERALD_SPEAR;
    public static final DeferredItem<Item> SINGULARITY_EMERALD_SPEAR;
    public static final DeferredItem<Item> CONFLICT_EMERALD_SPEAR;
    public static final DeferredItem<Item> CHAOS_EMERALD_SPEAR;
    public static final DeferredItem<Item> MUTATION_EMERALD_SPEAR;
    // endregion
    // region 特殊物品
    public static final DeferredHolder<Item, SpawnEggItem> EMERALD_GUARDIAN_SPAWN_EGG;
    public static final DeferredHolder<Item, SpawnEggItem> STAR_DEVOURER_SPAWN_EGG;
    public static final DeferredItem<Item> SINGULARITY_ALTAR;
    public static final DeferredItem<Item> CONFLICT_FRAGMENT;

    // endregion
    // region 其它绿宝石
    public static final DeferredItem<Item> LEDGER_EMERALD;
    public static final DeferredItem<Item> BROKER_EMERALD;
    public static final DeferredItem<Item> AUCTION_EMERALD;
    public static final DeferredItem<Item> EMERALD_TOKEN;
    public static final DeferredItem<Item> VEIN_EMERALD;
    public static final DeferredItem<Item> HARVEST_EMERALD;
    public static final DeferredItem<Item> FROST_EMERALD;
    public static final DeferredItem<Item> THUNDER_EMERALD;
    public static final DeferredItem<Item> WAYFARER_EMERALD;
    public static final DeferredItem<Item> ECHO_EMERALD;
    public static final DeferredItem<Item> ARCHITECT_EMERALD;
    public static final DeferredItem<Item> PATTERN_EMERALD;
    public static final DeferredItem<Item> PASSAGE_EMERALD;
    public static final DeferredItem<Item> EMERALD_LAMP;
    public static final DeferredItem<Item> EMERALD_GLASS;

    public static final DeferredItem<Item> VEIN_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> HARVEST_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> FROST_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> THUNDER_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> WAYFARER_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> ECHO_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> ARCHITECT_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> PATTERN_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> DEEPSLATE_VEIN_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> DEEPSLATE_HARVEST_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> DEEPSLATE_FROST_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> DEEPSLATE_THUNDER_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> DEEPSLATE_WAYFARER_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> DEEPSLATE_ECHO_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> DEEPSLATE_ARCHITECT_EMERALD_ORE_ITEM;
    public static final DeferredItem<Item> DEEPSLATE_PATTERN_EMERALD_ORE_ITEM;

    // endregion
    static {
        REFINED_EMERALD = REGISTRY.register("refined_emerald", RefinedEmeraldItem::new);
        REFINED_EMERALD_BLOCK = block(ModBlocks.REFINED_EMERALD_BLOCK, new Item.Properties().rarity(Rarity.RARE));
        EMERALD_PICKAXE = REGISTRY.register("emerald_pickaxe", EmeraldPickaxeItem::new);
        REFINED_EMERALD_BLOCK_2 = block(ModBlocks.REFINED_EMERALD_BLOCK_2, new Item.Properties().rarity(Rarity.RARE));
        REFINED_EMERALD_T_2 = REGISTRY.register("refined_emerald_t_2", RefinedEmeraldT2Item::new);
        EMERALD_PICKAXE_T_2 = REGISTRY.register("emerald_pickaxe_t_2", EmeraldPickaxeT2Item::new);
        EMERALD_SWORD = REGISTRY.register("emerald_sword", EmeraldSwordItem::new);
        EMERALD_AXE = REGISTRY.register("emerald_axe", EmeraldAxeItem::new);
        EMERALD_SWORD_T_2 = REGISTRY.register("emerald_sword_t_2", EmeraldSwordT2Item::new);
        EMERALD_AXE_T_2 = REGISTRY.register("emerald_axe_t_2", EmeraldAxeT2Item::new);
        REFINED_EMERALD_T_3 = REGISTRY.register("refined_emerald_t_3", RefinedEmeraldT3Item::new);
        REFINED_EMERALD_BLOCK_3 = block(ModBlocks.REFINED_EMERALD_BLOCK_3, new Item.Properties().rarity(Rarity.EPIC).fireResistant());
        EMERALD_SWORD_T_3 = REGISTRY.register("emerald_sword_t_3", EmeraldSwordT3Item::new);
        EMERALD_AXE_T_3 = REGISTRY.register("emerald_axe_t_3", EmeraldAxeT3Item::new);
        EMERALD_PICKAXE_T_3 = REGISTRY.register("emerald_pickaxe_t_3", EmeraldPickaxeT3Item::new);
        EMERALD_SHOVEL = REGISTRY.register("emerald_shovel", EmeraldShovelItem::new);
        EMERALD_SHOVEL_T_2 = REGISTRY.register("emerald_shovel_t_2", EmeraldShovelT2Item::new);
        EMERALD_SHOVEL_T_3 = REGISTRY.register("emerald_shovel_t_3", EmeraldShovelT3Item::new);
        EMERALD_HOE = REGISTRY.register("emerald_hoe", EmeraldHoeItem::new);
        EMERALD_HOE_T_2 = REGISTRY.register("emerald_hoe_t_2", EmeraldHoeT2Item::new);
        EMERALD_HOE_T_3 = REGISTRY.register("emerald_hoe_t_3", EmeraldHoeT3Item::new);
        EMERALD_ARMOR_HELMET = REGISTRY.register("emerald_armor_helmet", EmeraldArmorItem.Helmet::new);
        EMERALD_ARMOR_CHESTPLATE = REGISTRY.register("emerald_armor_chestplate", EmeraldArmorItem.Chestplate::new);
        EMERALD_ARMOR_LEGGINGS = REGISTRY.register("emerald_armor_leggings", EmeraldArmorItem.Leggings::new);
        EMERALD_ARMOR_BOOTS = REGISTRY.register("emerald_armor_boots", EmeraldArmorItem.Boots::new);
        EMERALD_ARMOR_T_2_HELMET = REGISTRY.register("emerald_armor_t_2_helmet", EmeraldArmorT2Item.Helmet::new);
        EMERALD_ARMOR_T_2_CHESTPLATE = REGISTRY.register("emerald_armor_t_2_chestplate", EmeraldArmorT2Item.Chestplate::new);
        EMERALD_ARMOR_T_2_LEGGINGS = REGISTRY.register("emerald_armor_t_2_leggings", EmeraldArmorT2Item.Leggings::new);
        EMERALD_ARMOR_T_2_BOOTS = REGISTRY.register("emerald_armor_t_2_boots", EmeraldArmorT2Item.Boots::new);
        EMERALD_ARMOR_T_3_HELMET = REGISTRY.register("emerald_armor_t_3_helmet", EmeraldArmorT3Item.Helmet::new);
        EMERALD_ARMOR_T_3_CHESTPLATE = REGISTRY.register("emerald_armor_t_3_chestplate", EmeraldArmorT3Item.Chestplate::new);
        EMERALD_ARMOR_T_3_LEGGINGS = REGISTRY.register("emerald_armor_t_3_leggings", EmeraldArmorT3Item.Leggings::new);
        EMERALD_ARMOR_T_3_BOOTS = REGISTRY.register("emerald_armor_t_3_boots", EmeraldArmorT3Item.Boots::new);
        VOID_EMERALD_ARMOR_HELMET = REGISTRY.register("void_emerald_helmet", VoidEmeraldArmorItem.Helmet::new);
        VOID_EMERALD_ARMOR_CHESTPLATE = REGISTRY.register("void_emerald_chestplate", VoidEmeraldArmorItem.Chestplate::new);
        VOID_EMERALD_ARMOR_LEGGINGS = REGISTRY.register("void_emerald_leggings", VoidEmeraldArmorItem.Leggings::new);
        VOID_EMERALD_ARMOR_BOOTS = REGISTRY.register("void_emerald_boots", VoidEmeraldArmorItem.Boots::new);
        REFINED_EMERALD_PLUS = REGISTRY.register("refined_emerald_plus", RefinedEmeraldPlusItem::new);
        CHAOS_EMERALD = REGISTRY.register("chaos_emerald", ChaosEmeraldItem::new);
        CHAOS_CROSSBOW = REGISTRY.register("chaos_crossbow", ChaosCrossbowItem::new);
        MUTATION_EMERALD = REGISTRY.register("mutation_emerald", MutationEmeraldItem::new);
        SKYFILLING_BLADE = REGISTRY.register("sky_filling_blade", SkyFillingBladeItem::new);
        IRON_SWORD_INLAID_WITH_REFINED_EMERALD = REGISTRY.register("iron_sword_with_refined_emerald", IronSwordInlaidWithRefinedEmeraldItem::new);
        IRON_SWORD_INLAID_WITH_REFINED_EMERALD_T2 = REGISTRY.register("iron_sword_with_refined_emerald_t2", IronSwordInlaidWithRefinedEmeraldT2Item::new);
        IRON_AXE_INLAID_WITH_REFINED_EMERALD = REGISTRY.register("iron_axe_with_refined_emerald", IronAxeInlaidWithRefinedEmeraldItem::new);
        IRON_AXE_INLAID_WITH_REFINED_EMERALD_T2 = REGISTRY.register("iron_axe_with_refined_emerald_t2", IronAxeInlaidWithRefinedEmeraldItemT2::new);
        IRON_PICKAXE_INLAID_WITH_REFINED_EMERALD = REGISTRY.register("iron_pickaxe_with_refined_emerald", IronPickaxeInlaidWithRefinedEmeraldItem::new);
        IRON_PICKAXE_INLAID_WITH_REFINED_EMERALD_T2 = REGISTRY.register("iron_pickaxe_with_refined_emerald_t2", IronPickaxeInlaidWithRefinedEmeraldItemT2::new);
        IRON_SHOVEL_INLAID_WITH_REFINED_EMERALD = REGISTRY.register("iron_shovel_with_refined_emerald", IronShovelInlaidWithRefinedEmeraldItem::new);
        IRON_SHOVEL_INLAID_WITH_REFINED_EMERALD_T2 = REGISTRY.register("iron_shovel_with_refined_emerald_t2", IronShovelInlaidWithRefinedEmeraldItemT2::new);
        IRON_HOE_INLAID_WITH_REFINED_EMERALD = REGISTRY.register("iron_hoe_with_refined_emerald", IronHoeInlaidWithRefinedEmeraldItem::new);
        IRON_HOE_INLAID_WITH_REFINED_EMERALD_T2 = REGISTRY.register("iron_hoe_with_refined_emerald_t2", IronHoeInlaidWithRefinedEmeraldItemT2::new);
        VOID_EMERALD = REGISTRY.register("void_emerald", VoidEmeraldItem::new);
        VOID_EMERALD_SWORD = REGISTRY.register("void_emerald_sword", VoidEmeraldSwordItem::new);
        VOID_EMERALD_AXE = REGISTRY.register("void_emerald_axe", VoidEmeraldAxeItem::new);
        VOID_EMERALD_PICKAXE = REGISTRY.register("void_emerald_pickaxe", VoidEmeraldPickaxeItem::new);
        VOID_EMERALD_SHOVEL = REGISTRY.register("void_emerald_shovel", VoidEmeraldShovelItem::new);
        VOID_EMERALD_HOE = REGISTRY.register("void_emerald_hoe", VoidEmeraldHoeItem::new);
        VOID_EMERALD_SHIELD = REGISTRY.register("void_emerald_shield", VoidEmeraldShieldItem::new);
        LAVA_EMERALD = REGISTRY.register("lava_emerald", LavaEmeraldItem::new);
        LAVA_EMERALD_SWORD = REGISTRY.register("lava_emerald_sword", LavaEmeraldSwordItem::new);
        LAVA_EMERALD_AXE = REGISTRY.register("lava_emerald_axe", LavaEmeraldAxeItem::new);
        LAVA_EMERALD_PICKAXE = REGISTRY.register("lava_emerald_pickaxe", LavaEmeraldPickaxeItem::new);
        LAVA_EMERALD_SHOVEL = REGISTRY.register("lava_emerald_shovel", LavaEmeraldShovelItem::new);
        LAVA_EMERALD_HOE = REGISTRY.register("lava_emerald_hoe", LavaEmeraldHoeItem::new);
        LAVA_EMERALD_ARMOR_HELMET = REGISTRY.register("lava_emerald_helmet", LavaEmeraldArmorItem.Helmet::new);
        LAVA_EMERALD_ARMOR_CHESTPLATE = REGISTRY.register("lava_emerald_chestplate", LavaEmeraldArmorItem.Chestplate::new);
        LAVA_EMERALD_ARMOR_LEGGINGS = REGISTRY.register("lava_emerald_leggings", LavaEmeraldArmorItem.Leggings::new);
        LAVA_EMERALD_ARMOR_BOOTS = REGISTRY.register("lava_emerald_boots", LavaEmeraldArmorItem.Boots::new);
        LAVA_EMERALD_T2 = REGISTRY.register("lava_emerald_t2", LavaEmeraldT2Item::new);
        LAVA_EMERALD_SWORD_T2 = REGISTRY.register("lava_emerald_sword_t2", LavaEmeraldSwordT2Item::new);
        LAVA_EMERALD_AXE_T2 = REGISTRY.register("lava_emerald_axe_t2", LavaEmeraldAxeT2Item::new);
        LAVA_EMERALD_PICKAXE_T2 = REGISTRY.register("lava_emerald_pickaxe_t2", LavaEmeraldPickaxeT2Item::new);
        LAVA_EMERALD_SHOVEL_T2 = REGISTRY.register("lava_emerald_shovel_t2", LavaEmeraldShovelT2Item::new);
        LAVA_EMERALD_HOE_T2 = REGISTRY.register("lava_emerald_hoe_t2", LavaEmeraldHoeT2Item::new);
        LAVA_EMERALD_ARMOR_T2_HELMET = REGISTRY.register("lava_emerald_t2_helmet", LavaEmeraldArmorT2Item.Helmet::new);
        LAVA_EMERALD_ARMOR_T2_CHESTPLATE = REGISTRY.register("lava_emerald_t2_chestplate", LavaEmeraldArmorT2Item.Chestplate::new);
        LAVA_EMERALD_ARMOR_T2_LEGGINGS = REGISTRY.register("lava_emerald_t2_leggings", LavaEmeraldArmorT2Item.Leggings::new);
        LAVA_EMERALD_ARMOR_T2_BOOTS = REGISTRY.register("lava_emerald_t2_boots", LavaEmeraldArmorT2Item.Boots::new);
        EMERALD_UPGRADE_CORE = REGISTRY.register("emerald_upgrade_core", EmeraldUpgradeCore::new);
        GENESIS_EMERALD = REGISTRY.register("genesis_emerald", GenesisEmeraldItem::new);
        GENESIS_EMERALD_SWORD = REGISTRY.register("genesis_emerald_sword", GenesisEmeraldSwordItem::new);
        GENESIS_EMERALD_AXE = REGISTRY.register("genesis_emerald_axe", GenesisEmeraldAxeItem::new);
        GENESIS_EMERALD_PICKAXE = REGISTRY.register("genesis_emerald_pickaxe", GenesisEmeraldPickaxeItem::new);
        GENESIS_EMERALD_SHOVEL = REGISTRY.register("genesis_emerald_shovel", GenesisEmeraldShovelItem::new);
        GENESIS_EMERALD_HOE = REGISTRY.register("genesis_emerald_hoe", GenesisEmeraldHoeItem::new);
        GENESIS_EMERALD_BOW = REGISTRY.register("genesis_emerald_bow", GenesisEmeraldBowItem::new);
        SINGULARITY_EMERALD = REGISTRY.register("singularity_emerald", SingularityEmeraldItem::new);
        SINGULARITY_SHIELD = REGISTRY.register("singularity_shield", SingularityShieldItem::new);
        SINGULARITY_EMERALD_SWORD = REGISTRY.register("singularity_emerald_sword", SingularityEmeraldSwordItem::new);
        SINGULARITY_EMERALD_AXE = REGISTRY.register("singularity_emerald_axe", SingularityEmeraldAxeItem::new);
        SINGULARITY_EMERALD_PICKAXE = REGISTRY.register("singularity_emerald_pickaxe", SingularityEmeraldPickaxeItem::new);
        SINGULARITY_EMERALD_SHOVEL = REGISTRY.register("singularity_emerald_shovel", SingularityEmeraldShovelItem::new);
        SINGULARITY_EMERALD_HOE = REGISTRY.register("singularity_emerald_hoe", SingularityEmeraldHoeItem::new);
        SINGULARITY_EMERALD_ARMOR_HELMET = REGISTRY.register("singularity_emerald_helmet", SingularityEmeraldArmorItem.Helmet::new);
        SINGULARITY_EMERALD_ARMOR_CHESTPLATE = REGISTRY.register("singularity_emerald_chestplate", SingularityEmeraldArmorItem.Chestplate::new);
        SINGULARITY_EMERALD_ARMOR_LEGGINGS = REGISTRY.register("singularity_emerald_leggings", SingularityEmeraldArmorItem.Leggings::new);
        SINGULARITY_EMERALD_ARMOR_BOOTS = REGISTRY.register("singularity_emerald_boots", SingularityEmeraldArmorItem.Boots::new);
        GENESIS_EMERALD_ARMOR_HELMET = REGISTRY.register("genesis_emerald_helmet", GenesisEmeraldArmorItem.Helmet::new);
        GENESIS_EMERALD_ARMOR_CHESTPLATE = REGISTRY.register("genesis_emerald_chestplate", GenesisEmeraldArmorItem.Chestplate::new);
        GENESIS_EMERALD_ARMOR_LEGGINGS = REGISTRY.register("genesis_emerald_leggings", GenesisEmeraldArmorItem.Leggings::new);
        GENESIS_EMERALD_ARMOR_BOOTS = REGISTRY.register("genesis_emerald_boots", GenesisEmeraldArmorItem.Boots::new);
        INFERNO_EMERALD = REGISTRY.register("inferno_emerald", InfernoEmeraldItem::new);
        INFERNO_EMERALD_SWORD = REGISTRY.register("inferno_emerald_sword", InfernoEmeraldSwordItem::new);
        INFERNO_EMERALD_AXE = REGISTRY.register("inferno_emerald_axe", InfernoEmeraldAxeItem::new);
        INFERNO_EMERALD_PICKAXE = REGISTRY.register("inferno_emerald_pickaxe", InfernoEmeraldPickaxeItem::new);
        INFERNO_EMERALD_SHOVEL = REGISTRY.register("inferno_emerald_shovel", InfernoEmeraldShovelItem::new);
        INFERNO_EMERALD_HOE = REGISTRY.register("inferno_emerald_hoe", InfernoEmeraldHoeItem::new);
        INFERNO_EMERALD_TRIDENT = REGISTRY.register("inferno_emerald_trident", () -> new InfernoEmeraldTridentItem(
                new Item.Properties()
                        .durability(39815)
                        .rarity(Rarity.EPIC)
                        .stacksTo(1)
                        .fireResistant()));
        INFERNO_EMERALD_ARMOR_HELMET = REGISTRY.register("inferno_emerald_helmet", InfernoEmeraldArmorItem.Helmet::new);
        INFERNO_EMERALD_ARMOR_CHESTPLATE = REGISTRY.register("inferno_emerald_chestplate", InfernoEmeraldArmorItem.Chestplate::new);
        INFERNO_EMERALD_ARMOR_LEGGINGS = REGISTRY.register("inferno_emerald_leggings", InfernoEmeraldArmorItem.Leggings::new);
        INFERNO_EMERALD_ARMOR_BOOTS = REGISTRY.register("inferno_emerald_boots", InfernoEmeraldArmorItem.Boots::new);
        OBLIVION_EMERALD = REGISTRY.register("oblivion_emerald", OblivionEmeraldItem::new);
        OBLIVION_EMERALD_SWORD = REGISTRY.register("oblivion_emerald_sword", OblivionEmeraldSwordItem::new);
        OBLIVION_EMERALD_AXE = REGISTRY.register("oblivion_emerald_axe", OblivionEmeraldAxeItem::new);
        OBLIVION_EMERALD_PICKAXE = REGISTRY.register("oblivion_emerald_pickaxe", OblivionEmeraldPickaxeItem::new);
        OBLIVION_EMERALD_SHOVEL = REGISTRY.register("oblivion_emerald_shovel", OblivionEmeraldShovelItem::new);
        OBLIVION_EMERALD_HOE = REGISTRY.register("oblivion_emerald_hoe", OblivionEmeraldHoeItem::new);
        OBLIVION_EMERALD_SHIELD = REGISTRY.register("oblivion_emerald_shield", OblivionEmeraldShieldItem::new);
        OBLIVION_EMERALD_ARMOR_HELMET = REGISTRY.register("oblivion_emerald_helmet", OblivionEmeraldArmorItem.Helmet::new);
        OBLIVION_EMERALD_ARMOR_CHESTPLATE = REGISTRY.register("oblivion_emerald_chestplate", OblivionEmeraldArmorItem.Chestplate::new);
        OBLIVION_EMERALD_ARMOR_LEGGINGS = REGISTRY.register("oblivion_emerald_leggings", OblivionEmeraldArmorItem.Leggings::new);
        OBLIVION_EMERALD_ARMOR_BOOTS = REGISTRY.register("oblivion_emerald_boots", OblivionEmeraldArmorItem.Boots::new);
        EMERALD_GUARDIAN_SPAWN_EGG = REGISTRY.register("emerald_guardian_spawn_egg", () ->
                new SpawnEggItem(ModEntities.EMERALD_GUARDIAN.get(),
                        0x22814C,
                        0x04FF4F,
                        new Item.Properties()
                )
        );
        STAR_DEVOURER_SPAWN_EGG = REGISTRY.register("star_devourer_spawn_egg", () ->
                new SpawnEggItem(ModEntities.STAR_DEVOURER.get(),
                        0x2A0B4A,
                        0x6E30FF,
                        new Item.Properties()
                )
        );
        CONFLICT_FRAGMENT = REGISTRY.register("conflict_fragment", ConflictFragmentItem::new);
        CONFLICT_EMERALD = REGISTRY.register("conflict_emerald", ConflictEmeraldItem::new);
        LEDGER_EMERALD = REGISTRY.register("ledger_emerald", EmeraldLedgerItem::new);
        BROKER_EMERALD = REGISTRY.register("broker_emerald", BrokerEmeraldItem::new);
        AUCTION_EMERALD = REGISTRY.register("auction_emerald", AuctionEmeraldItem::new);
        EMERALD_TOKEN = REGISTRY.register("emerald_token", EmeraldTokenItem::new);
        VEIN_EMERALD = REGISTRY.register("vein_emerald", VeinEmeraldItem::new);
        HARVEST_EMERALD = REGISTRY.register("harvest_emerald", HarvestEmeraldItem::new);
        FROST_EMERALD = REGISTRY.register("frost_emerald", FrostEmeraldItem::new);
        THUNDER_EMERALD = REGISTRY.register("thunder_emerald", ThunderEmeraldItem::new);
        WAYFARER_EMERALD = REGISTRY.register("wayfarer_emerald", WayfarerEmeraldItem::new);
        ECHO_EMERALD = REGISTRY.register("echo_emerald", EchoEmeraldItem::new);
        ARCHITECT_EMERALD = REGISTRY.register("architect_emerald", ArchitectEmeraldItem::new);
        PATTERN_EMERALD = REGISTRY.register("pattern_emerald", PatternEmeraldItem::new);
        PASSAGE_EMERALD = REGISTRY.register("passage_emerald", PassageEmeraldItem::new);
        EMERALD_LAMP = block(ModBlocks.EMERALD_LAMP, new Item.Properties().rarity(Rarity.RARE));
        EMERALD_GLASS = block(ModBlocks.EMERALD_GLASS, new Item.Properties().rarity(Rarity.UNCOMMON));
        SINGULARITY_ALTAR = block(ModBlocks.SINGULARITY_ALTAR, new Item.Properties().rarity(Rarity.EPIC));
        VEIN_EMERALD_ORE_ITEM = block(ModBlocks.VEIN_EMERALD_ORE);
        HARVEST_EMERALD_ORE_ITEM = block(ModBlocks.HARVEST_EMERALD_ORE);
        FROST_EMERALD_ORE_ITEM = block(ModBlocks.FROST_EMERALD_ORE);
        THUNDER_EMERALD_ORE_ITEM = block(ModBlocks.THUNDER_EMERALD_ORE);
        WAYFARER_EMERALD_ORE_ITEM = block(ModBlocks.WAYFARER_EMERALD_ORE);
        ECHO_EMERALD_ORE_ITEM = block(ModBlocks.ECHO_EMERALD_ORE);
        ARCHITECT_EMERALD_ORE_ITEM = block(ModBlocks.ARCHITECT_EMERALD_ORE);
        PATTERN_EMERALD_ORE_ITEM = block(ModBlocks.PATTERN_EMERALD_ORE);
        DEEPSLATE_VEIN_EMERALD_ORE_ITEM = block(ModBlocks.DEEPSLATE_VEIN_EMERALD_ORE);
        DEEPSLATE_HARVEST_EMERALD_ORE_ITEM = block(ModBlocks.DEEPSLATE_HARVEST_EMERALD_ORE);
        DEEPSLATE_FROST_EMERALD_ORE_ITEM = block(ModBlocks.DEEPSLATE_FROST_EMERALD_ORE);
        DEEPSLATE_THUNDER_EMERALD_ORE_ITEM = block(ModBlocks.DEEPSLATE_THUNDER_EMERALD_ORE);
        DEEPSLATE_WAYFARER_EMERALD_ORE_ITEM = block(ModBlocks.DEEPSLATE_WAYFARER_EMERALD_ORE);
        DEEPSLATE_ECHO_EMERALD_ORE_ITEM = block(ModBlocks.DEEPSLATE_ECHO_EMERALD_ORE);
        DEEPSLATE_ARCHITECT_EMERALD_ORE_ITEM = block(ModBlocks.DEEPSLATE_ARCHITECT_EMERALD_ORE);
        DEEPSLATE_PATTERN_EMERALD_ORE_ITEM = block(ModBlocks.DEEPSLATE_PATTERN_EMERALD_ORE);
        REFINED_EMERALD_SPEAR = registerSpear("refined_emerald_spear", EmeraldSpearDefinitions.REFINED);
        REFINED_EMERALD_SPEAR_T_2 = registerSpear("refined_emerald_spear_t_2", EmeraldSpearDefinitions.REFINED_T2);
        REFINED_EMERALD_SPEAR_T_3 = registerSpear("refined_emerald_spear_t_3", EmeraldSpearDefinitions.REFINED_T3);
        VOID_EMERALD_SPEAR = registerSpear("void_emerald_spear", EmeraldSpearDefinitions.VOID);
        LAVA_EMERALD_SPEAR = registerSpear("lava_emerald_spear", EmeraldSpearDefinitions.LAVA);
        LAVA_EMERALD_SPEAR_T_2 = registerSpear("lava_emerald_spear_t_2", EmeraldSpearDefinitions.LAVA_T2);
        GENESIS_EMERALD_SPEAR = registerSpear("genesis_emerald_spear", EmeraldSpearDefinitions.GENESIS);
        INFERNO_EMERALD_SPEAR = registerSpear("inferno_emerald_spear", EmeraldSpearDefinitions.INFERNO);
        OBLIVION_EMERALD_SPEAR = registerSpear("oblivion_emerald_spear", EmeraldSpearDefinitions.OBLIVION);
        SINGULARITY_EMERALD_SPEAR = registerSpear("singularity_emerald_spear", EmeraldSpearDefinitions.SINGULARITY);
        CONFLICT_EMERALD_SPEAR = registerSpear("conflict_emerald_spear", EmeraldSpearDefinitions.CONFLICT);
        CHAOS_EMERALD_SPEAR = registerSpear("chaos_emerald_spear", EmeraldSpearDefinitions.CHAOS);
        MUTATION_EMERALD_SPEAR = registerSpear("mutation_emerald_spear", EmeraldSpearDefinitions.MUTATION);
    }


    private static DeferredItem<Item> block(DeferredHolder<Block, Block> block) {
        return block(block, new Item.Properties());
    }

    private static DeferredItem<Item> block(DeferredHolder<Block, Block> block, Item.Properties properties) {
        return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), properties));
    }

    private static DeferredItem<Item> registerSpear(String name, EmeraldSpearDefinition definition) {
        if (!EmeraldSpearItems.isAvailable()) {
            return null;
        }
        return REGISTRY.register(name, () -> EmeraldSpearItems.create(definition));
    }
}
