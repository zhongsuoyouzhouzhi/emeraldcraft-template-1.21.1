package com.zhouzhi.emeraldcraft.util.entity;

import com.zhouzhi.emeraldcraft.util.function.PairOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.Optional;

public final class CuriosUtils {
    private CuriosUtils() {
    }

    public static void getCurios(LivingEntity livingEntity, Item curiosItem,
                                 PairOperation<ItemStack, LivingEntity> operation) {
        CuriosApi.getCuriosInventory(livingEntity).ifPresent(inventory -> inventory.findCurios(stack ->
                stack.is(curiosItem)).forEach(stack -> operation.run(stack.stack(), livingEntity)));
    }

    public static ItemStack getCuriosForOne(LivingEntity livingEntity, Item curiosItem) {
        Optional<ICuriosItemHandler> handler = CuriosApi.getCuriosInventory(livingEntity);
        if (handler.isPresent()) {
            var slotResult = handler.get().findFirstCurio(curiosItem);
            if (slotResult.isPresent()) {
                return slotResult.get().stack();
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean hasCurios(LivingEntity livingEntity, Item curiosItem) {
        Optional<ICuriosItemHandler> handler = CuriosApi.getCuriosInventory(livingEntity);
        return handler.isPresent() && !handler.get().findCurios(curiosItem).isEmpty();
    }
}
