package com.zhouzhi.emeraldcraft.world;

import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.HashMap;
import java.util.Map;

public final class TerrainBatch {
    private final ServerLevel level;
    private final Map<Long, ShortOpenHashSet> changed = new HashMap<>();

    public TerrainBatch(ServerLevel level) {
        this.level = level;
    }

    public boolean set(BlockPos pos, BlockState state) {
        if (!level.setBlock(pos, state, 0)) {
            return false;
        }
        long sectionKey = SectionPos.asLong(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
        changed.computeIfAbsent(sectionKey, key -> new ShortOpenHashSet()).add(SectionPos.sectionRelativePos(pos));
        return true;
    }

    public void flush() {
        if (changed.isEmpty()) {
            return;
        }
        int minSection = level.getMinBuildHeight() >> 4;
        for (Map.Entry<Long, ShortOpenHashSet> entry : changed.entrySet()) {
            SectionPos sectionPos = SectionPos.of(entry.getKey());
            LevelChunk chunk = level.getChunk(sectionPos.x(), sectionPos.z());
            int sectionIndex = sectionPos.y() - minSection;
            if (sectionIndex < 0 || sectionIndex >= chunk.getSections().length) {
                continue;
            }
            ClientboundSectionBlocksUpdatePacket packet = new ClientboundSectionBlocksUpdatePacket(
                    sectionPos, entry.getValue(), chunk.getSection(sectionIndex));
            for (ServerPlayer player : level.players()) {
                if (player.distanceToSqr(sectionPos.minBlockX(), sectionPos.minBlockY(), sectionPos.minBlockZ()) <= 1024.0D * 1024.0D) {
                    player.connection.send(packet);
                }
            }
        }
        changed.clear();
    }
}
