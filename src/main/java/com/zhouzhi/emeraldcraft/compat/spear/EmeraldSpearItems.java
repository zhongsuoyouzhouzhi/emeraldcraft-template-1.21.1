package com.zhouzhi.emeraldcraft.compat.spear;

import com.zhouzhi.emeraldcraft.compat.spear.spearcore.SpearCoreFactory;
import com.zhouzhi.emeraldcraft.compat.spear.vanillabackport.VanillaBackportFactory;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

public final class EmeraldSpearItems {
    private EmeraldSpearItems() {
    }

    public static boolean isAvailable() {
        ModList modList = ModList.get();
        return modList.isLoaded("spearcore") || modList.isLoaded("vanillabackport");
    }

    public static Item create(EmeraldSpearDefinition definition) {
        if (ModList.get().isLoaded("spearcore")) {
            return SpearCoreFactory.create(definition);
        }
        if (ModList.get().isLoaded("vanillabackport")) {
            return VanillaBackportFactory.create(definition);
        }
        throw new IllegalStateException("Emerald spears require Spear Core or Vanilla Backport");
    }
}
