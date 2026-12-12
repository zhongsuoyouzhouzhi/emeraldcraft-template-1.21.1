package com.zhouzhi.emeraldcraft.block;

import com.zhouzhi.emeraldcraft.explosion.EmeraldBlastQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class RefinedEmeraldBlock3Block extends Block {
	public RefinedEmeraldBlock3Block() {
		super(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(15f, 20f).lightLevel(s -> 12).requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK).hasPostProcess((bs, br, bp) -> true).emissiveRendering((bs, br, bp) -> true)
				.instrument(NoteBlockInstrument.IRON_XYLOPHONE));
	}

	@Override
	public int getLightBlock(@NotNull BlockState state, @NotNull BlockGetter worldIn, @NotNull BlockPos pos) {
		return 15;
	}

	@Override
	public void wasExploded(@NotNull Level world, @NotNull BlockPos pos, @NotNull Explosion e) {
		super.wasExploded(world, pos, e);
		if (world.isClientSide() || !(world instanceof ServerLevel level)) return;
		EmeraldBlastQueue.startCascade(level, new Vec3(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D), 144.0F);
	}
}
