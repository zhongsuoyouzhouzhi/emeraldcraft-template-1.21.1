package com.zhouzhi.emeraldcraft.mixin;

import com.zhouzhi.emeraldcraft.entity.GiantThrownTrident;
import com.zhouzhi.emeraldcraft.entity.GiantTridentFactory;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
    @Redirect(method = "releaseUsing",
            at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/projectile/ThrownTrident;"))
    private ThrownTrident emeraldcraft$createGiantTrident(Level level, LivingEntity shooter, ItemStack stack) {
        return GiantTridentFactory.create(level, shooter, stack);
    }

    @Inject(method = "asProjectile", at = @At("HEAD"), cancellable = true)
    private void emeraldcraft$giantProjectile(Level level, Position position, ItemStack stack, Direction direction,
                                              CallbackInfoReturnable<Projectile> cir) {
        if (GiantTridentFactory.isGiantTrident(level, stack)) {
            GiantThrownTrident trident = new GiantThrownTrident(level, position.x(), position.y(), position.z(), stack.copyWithCount(1));
            trident.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
            cir.setReturnValue(trident);
        }
    }
}
