package com.zhouzhi.emeraldcraft.mixin;

import com.zhouzhi.emeraldcraft.feature.entity.TimeStopManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelTimeStopMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$timeStopEntity(Entity entity, CallbackInfo ci) {
        if (TimeStopManager.isEntityFrozen((ServerLevel) (Object) this, entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "tickPassenger", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$timeStopPassenger(Entity ridingEntity, Entity passenger, CallbackInfo ci) {
        if (TimeStopManager.isEntityFrozen((ServerLevel) (Object) this, passenger)) {
            ci.cancel();
        }
    }

    @Inject(method = "tickBlock", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$timeStopBlockTick(BlockPos pos, Block block, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (TimeStopManager.isPositionFrozen(level, pos)) {
            level.scheduleTick(pos, block, 1);
            ci.cancel();
        }
    }

    @Inject(method = "tickFluid", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$timeStopFluidTick(BlockPos pos, Fluid fluid, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (TimeStopManager.isPositionFrozen(level, pos)) {
            level.scheduleTick(pos, fluid, 1);
            ci.cancel();
        }
    }

    @Inject(method = "tickChunk", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$timeStopRandomTicks(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
        if (TimeStopManager.isChunkFrozen((ServerLevel) (Object) this, chunk.getPos())) {
            ci.cancel();
        }
    }
}
