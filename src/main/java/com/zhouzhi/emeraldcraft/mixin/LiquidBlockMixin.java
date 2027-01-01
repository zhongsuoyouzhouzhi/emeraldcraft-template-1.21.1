package com.zhouzhi.emeraldcraft.mixin;


import com.zhouzhi.emeraldcraft.item.inferno_emerald.InfernoEmeraldArmorItem;
import com.zhouzhi.emeraldcraft.item.lava_emerald.LavaEmeraldArmorItem;
import com.zhouzhi.emeraldcraft.item.lava_emerald.LavaEmeraldArmorT2Item;
import com.zhouzhi.emeraldcraft.item.oblivion_emerald.OblivionEmeraldArmorItem;
import com.zhouzhi.emeraldcraft.item.singularity_emerald.SingularityEmeraldArmorItem;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LiquidBlock.class)
public class LiquidBlockMixin {
    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void onGetCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if (context instanceof EntityCollisionContext entityContext) {
            Entity entity = entityContext.getEntity();
            if (state.getFluidState().is(FluidTags.LAVA)) {
                if (entity instanceof LivingEntity living) {
                    if (living.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof LavaEmeraldArmorItem.Boots) {
                        cir.setReturnValue(Shapes.block());
                    } else if (living.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof LavaEmeraldArmorT2Item.Boots && ComponentData.getOrCreateComponent(living.getItemBySlot(EquipmentSlot.HEAD), "Lava", false)) {
                        cir.setReturnValue(Shapes.block());
                    } else if (living.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof InfernoEmeraldArmorItem.Boots && ComponentData.getOrCreateComponent(living.getItemBySlot(EquipmentSlot.HEAD), "Inferno", false)) {
                        cir.setReturnValue(Shapes.block());
                    }
                }
            } else if (state.is(Blocks.VOID_AIR)) {
                if (entity instanceof LivingEntity living) {
                    if (living.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof OblivionEmeraldArmorItem.Boots) {
                        cir.setReturnValue(Shapes.block());
                    } else if (living.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof SingularityEmeraldArmorItem.Boots) {
                        cir.setReturnValue(Shapes.block());
                    }
                }
            }
        }
    }
}
