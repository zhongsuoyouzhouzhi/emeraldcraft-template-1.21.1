package com.zhouzhi.emeraldcraft.compat.aether;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.CompatConfig;
import com.zhouzhi.emeraldcraft.init.ModItems;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

import java.util.Locale;

@EventBusSubscriber(modid = EmeraldCraft.MOD_ID)
public final class AetherLootCompat {
    private AetherLootCompat() {
    }

    @SubscribeEvent
    public static void onLootTable(LootTableLoadEvent event) {
        if (!CompatConfig.AETHER_LOOT_ENABLED.get() || !ModList.get().isLoaded("aether")) {
            return;
        }
        String namespace = event.getName().getNamespace();
        String path = event.getName().getPath().toLowerCase(Locale.ROOT);
        if (!namespace.equals("aether") || !path.contains("chest")) {
            return;
        }
        if (!(path.contains("dungeon") || path.contains("gold") || path.contains("silver") || path.contains("bronze"))) {
            return;
        }
        double chance = CompatConfig.AETHER_LOOT_CHANCE.get();
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(ModItems.REFINED_EMERALD_T_3.get()).setWeight(7))
                .add(LootItem.lootTableItem(ModItems.LAVA_EMERALD_T2.get()).setWeight(5))
                .add(LootItem.lootTableItem(ModItems.VOID_EMERALD.get()).setWeight(4))
                .add(LootItem.lootTableItem(ModItems.INFERNO_EMERALD.get()).setWeight(4))
                .add(LootItem.lootTableItem(ModItems.GENESIS_EMERALD.get()).setWeight(3))
                .add(LootItem.lootTableItem(ModItems.OBLIVION_EMERALD.get()).setWeight(3))
                .add(LootItem.lootTableItem(ModItems.MUTATION_EMERALD.get()).setWeight(2))
                .when(LootItemRandomChanceCondition.randomChance((float) Math.max(0.0001D, Math.min(1.0D, chance))));
        event.getTable().addPool(pool.build());
        EmeraldCraft.LOGGER.debug("[compat/aether] Added emeraldcraft loot pool to {}", event.getName());
    }
}
