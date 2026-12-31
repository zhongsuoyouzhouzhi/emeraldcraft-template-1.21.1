package com.zhouzhi.emeraldcraft.util.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class BlockBreaker {
    private BlockBreaker() {
    }

    public static int destroyLog(LevelAccessor world, int x, int y, int z, int radius, boolean drop, ServerPlayer mining) {
        return destroyMatching(world, x, y, z, radius, drop, mining, BlockBreaker::isLog);
    }

    public static boolean isLog(Block block) {
        return block.builtInRegistryHolder().is(BlockTags.LOGS);
    }

    public static int destroyStone(LevelAccessor world, int x, int y, int z, int radius, boolean drop, ServerPlayer mining) {
        return destroyMatching(world, x, y, z, radius, drop, mining, BlockBreaker::isStone);
    }

    public static boolean isStone(Block block) {
        boolean overworld = block.builtInRegistryHolder().is(BlockTags.BASE_STONE_OVERWORLD);
        boolean nether = block.builtInRegistryHolder().is(BlockTags.BASE_STONE_NETHER);
        boolean end = block == Blocks.END_STONE;
        return overworld || nether || end || block == Blocks.COBBLESTONE || block == Blocks.COBBLED_DEEPSLATE;
    }

    public static int destroyDirt(LevelAccessor world, int x, int y, int z, int radius, boolean drop, ServerPlayer mining) {
        return destroyMatching(world, x, y, z, radius, drop, mining, BlockBreaker::isDirt);
    }

    public static boolean isDirt(Block block) {
        return block.builtInRegistryHolder().is(BlockTags.MINEABLE_WITH_SHOVEL);
    }

    private static int destroyMatching(LevelAccessor world, int x, int y, int z, int radius, boolean drop,
                                       ServerPlayer mining, java.util.function.Predicate<Block> filter) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos pos = new BlockPos(x + dx, y + dy, z + dz);
                    if (filter.test(world.getBlockState(pos).getBlock())) {
                        if (mining == null) {
                            Block.dropResources(world.getBlockState(pos), world, pos, null);
                            world.destroyBlock(pos, drop);
                        } else {
                            mining.gameMode.destroyBlock(pos);
                        }
                        count++;
                    }
                }
            }
        }
        return count;
    }
}
