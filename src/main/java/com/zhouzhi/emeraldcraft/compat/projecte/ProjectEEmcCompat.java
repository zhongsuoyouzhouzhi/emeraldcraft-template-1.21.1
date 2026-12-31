package com.zhouzhi.emeraldcraft.compat.projecte;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.CompatConfig;
import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

import java.lang.reflect.Method;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID)
public final class ProjectEEmcCompat {
    private static final String PARSER_CLASS = "moze_intel.projecte.config.CustomEMCParser";
    private static final String NSS_ITEM_CLASS = "moze_intel.projecte.api.nss.NSSItem";

    private ProjectEEmcCompat() {
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        if (!CompatConfig.PROJECTE_ENABLED.get() || !ModList.get().isLoaded("projecte")) {
            return;
        }
        try {
            register(event.getRegistryAccess());
        } catch (Throwable throwable) {
            EmeraldCraft.LOGGER.warn("[compat/projecte] ProjectE API unavailable, integration disabled: {}", throwable.toString());
        }
    }

    private static void register(HolderLookup.Provider registries) throws ReflectiveOperationException {
        Class<?> parser = Class.forName(PARSER_CLASS);
        parser.getMethod("init", HolderLookup.Provider.class).invoke(null, registries);
        Class<?> nssType = Class.forName(NSS_ITEM_CLASS);
        Method createItem = nssType.getMethod("createItem", ItemLike.class);
        Method addToFile = parser.getMethod("addToFile", nssType, long.class);
        add(createItem, addToFile, ModItems.REFINED_EMERALD_BLOCK_2.get(), 985310L);
        add(createItem, addToFile, ModItems.REFINED_EMERALD_BLOCK_3.get(), 1083841L);
        add(createItem, addToFile, ModItems.CONFLICT_FRAGMENT.get(), 43008L);
        parser.getMethod("flush", HolderLookup.Provider.class).invoke(null, registries);
        EmeraldCraft.LOGGER.info("[compat/projecte] Registered EMC values: refined_emerald_block_2=985310, refined_emerald_block_3=1083841, conflict_fragment=43008");
    }

    private static void add(Method createItem, Method addToFile, Item item, long emc) throws ReflectiveOperationException {
        Object nssItem = createItem.invoke(null, item);
        addToFile.invoke(null, nssItem, emc);
    }
}
