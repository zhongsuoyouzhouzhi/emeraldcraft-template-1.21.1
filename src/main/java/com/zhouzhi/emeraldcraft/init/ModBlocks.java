package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.block.*;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(EmeraldCraft.MOD_ID);
    public static final DeferredBlock<Block> REFINED_EMERALD_BLOCK;
    public static final DeferredBlock<Block> REFINED_EMERALD_BLOCK_2;
    public static final DeferredBlock<Block> REFINED_EMERALD_BLOCK_3;
    public static final DeferredBlock<Block> EMERALD_LAMP;
    public static final DeferredBlock<Block> EMERALD_GLASS;
    public static final DeferredBlock<Block> SINGULARITY_ALTAR;

    public static final DeferredBlock<Block> VEIN_EMERALD_ORE;
    public static final DeferredBlock<Block> HARVEST_EMERALD_ORE;
    public static final DeferredBlock<Block> FROST_EMERALD_ORE;
    public static final DeferredBlock<Block> THUNDER_EMERALD_ORE;
    public static final DeferredBlock<Block> WAYFARER_EMERALD_ORE;
    public static final DeferredBlock<Block> ECHO_EMERALD_ORE;
    public static final DeferredBlock<Block> ARCHITECT_EMERALD_ORE;
    public static final DeferredBlock<Block> PATTERN_EMERALD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_VEIN_EMERALD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_HARVEST_EMERALD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_FROST_EMERALD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_THUNDER_EMERALD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_WAYFARER_EMERALD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_ECHO_EMERALD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_ARCHITECT_EMERALD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_PATTERN_EMERALD_ORE;

    static {
        REFINED_EMERALD_BLOCK = REGISTRY.register("refined_emerald_block", RefinedEmeraldBlockBlock::new);
        REFINED_EMERALD_BLOCK_2 = REGISTRY.register("refined_emerald_block_2", RefinedEmeraldBlock2Block::new);
        REFINED_EMERALD_BLOCK_3 = REGISTRY.register("refined_emerald_block_3", RefinedEmeraldBlock3Block::new);
        EMERALD_LAMP = REGISTRY.register("emerald_lamp", EmeraldLampBlock::new);
        EMERALD_GLASS = REGISTRY.register("emerald_glass", EmeraldGlassBlock::new);
        SINGULARITY_ALTAR = REGISTRY.register("singularity_altar", SingularityAltarBlock::new);

        VEIN_EMERALD_ORE = ore("vein_emerald_ore");
        HARVEST_EMERALD_ORE = ore("harvest_emerald_ore");
        FROST_EMERALD_ORE = ore("frost_emerald_ore");
        THUNDER_EMERALD_ORE = ore("thunder_emerald_ore");
        WAYFARER_EMERALD_ORE = ore("wayfarer_emerald_ore");
        ECHO_EMERALD_ORE = ore("echo_emerald_ore");
        ARCHITECT_EMERALD_ORE = ore("architect_emerald_ore");
        PATTERN_EMERALD_ORE = ore("pattern_emerald_ore");
        DEEPSLATE_VEIN_EMERALD_ORE = ore("deepslate_vein_emerald_ore", true);
        DEEPSLATE_HARVEST_EMERALD_ORE = ore("deepslate_harvest_emerald_ore", true);
        DEEPSLATE_FROST_EMERALD_ORE = ore("deepslate_frost_emerald_ore", true);
        DEEPSLATE_THUNDER_EMERALD_ORE = ore("deepslate_thunder_emerald_ore", true);
        DEEPSLATE_WAYFARER_EMERALD_ORE = ore("deepslate_wayfarer_emerald_ore", true);
        DEEPSLATE_ECHO_EMERALD_ORE = ore("deepslate_echo_emerald_ore", true);
        DEEPSLATE_ARCHITECT_EMERALD_ORE = ore("deepslate_architect_emerald_ore", true);
        DEEPSLATE_PATTERN_EMERALD_ORE = ore("deepslate_pattern_emerald_ore", true);
    }

    private static DeferredBlock<Block> ore(String name) {
        return ore(name, false);
    }

    private static DeferredBlock<Block> ore(String name, boolean deepslate) {
        return REGISTRY.register(name, () -> new DropExperienceBlock(ConstantInt.of(2),
                BlockBehaviour.Properties.of().mapColor(deepslate ? MapColor.DEEPSLATE : MapColor.STONE)
                        .strength(deepslate ? 4.5F : 3.0F, 3.0F)
                        .sound(deepslate ? SoundType.DEEPSLATE : SoundType.STONE).requiresCorrectToolForDrops()));
    }

    // Start of user code block custom blocks
    // End of user code block custom blocks
}
