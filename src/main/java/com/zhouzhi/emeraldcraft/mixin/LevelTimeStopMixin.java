package com.zhouzhi.emeraldcraft.mixin;

import com.zhouzhi.emeraldcraft.feature.entity.TimeStopManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Level.class)
public abstract class LevelTimeStopMixin {
    @Redirect(method = "tickBlockEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/TickingBlockEntity;tick()V"))
    private void emeraldcraft$timeStopBlockEntity(TickingBlockEntity ticker) {
        if ((Object) this instanceof ServerLevel serverLevel && TimeStopManager.isPositionFrozen(serverLevel, ticker.getPos())) {
            return;
        }
        ticker.tick();
    }
}
