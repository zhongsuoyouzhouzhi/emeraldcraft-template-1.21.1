package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.item.chaos_emerald.ChaosCrossbowData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> REGISTRY = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, EmeraldCraft.MOD_ID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChaosCrossbowData>> CHAOS_CROSSBOW_DATA =
            REGISTRY.register("chaos_crossbow_data", () -> DataComponentType.<ChaosCrossbowData>builder()
                    .persistent(ChaosCrossbowData.CODEC)
                    .networkSynchronized(ChaosCrossbowData.STREAM_CODEC)
                    .build());
}
