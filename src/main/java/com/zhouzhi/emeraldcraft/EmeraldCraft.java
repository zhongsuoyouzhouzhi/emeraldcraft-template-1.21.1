package com.zhouzhi.emeraldcraft;

import com.zhouzhi.emeraldcraft.init.*;
import com.zhouzhi.emeraldcraft.listening.*;
import com.zhouzhi.emeraldcraft.procedures.enchantment.EnchantmentEffect;
import net.kyrptonaught.customportalapi.api.CustomPortalBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.Tuple;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod(EmeraldCraft.MOD_ID)
public class EmeraldCraft {
    public static final Logger LOGGER = LogManager.getLogger(EmeraldCraft.class);
    public static final String MOD_ID = "emeraldcraft";

    public EmeraldCraft(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(this);
        ModBlocks.REGISTRY.register(modEventBus);
        ModItems.REGISTRY.register(modEventBus);
        ModEntities.REGISTRY.register(modEventBus);
        ModTabs.REGISTRY.register(modEventBus);
        ModPotions.REGISTRY.register(modEventBus);
        ModMobEffects.REGISTRY.register(modEventBus);
        ModAttributes.REGISTRY.register(modEventBus);
        NeoForge.EVENT_BUS.register(new ShieldBlockListening());
        NeoForge.EVENT_BUS.register(new EnchantmentEffect());
        NeoForge.EVENT_BUS.register(new AttackListening());
        NeoForge.EVENT_BUS.register(new MiningListening());
        NeoForge.EVENT_BUS.register(new TickListening());
        NeoForge.EVENT_BUS.register(new TargetListening());
        modEventBus.addListener(this::registerPortal);
        modEventBus.addListener(this::registerNetworking);
        modEventBus.addListener(this::onGatherData);
    }

    private static boolean networkingRegistered = false;
    private static final Map<CustomPacketPayload.Type<?>, NetworkMessage<?>> MESSAGES = new HashMap<>();

    private record NetworkMessage<T extends CustomPacketPayload>(StreamCodec<? extends FriendlyByteBuf, T> reader,
                                                                 IPayloadHandler<T> handler) {
    }

    public static <T extends CustomPacketPayload> void addNetworkMessage(CustomPacketPayload.Type<T> id, StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        if (networkingRegistered)
            throw new IllegalStateException("Cannot register new network messages after networking has been registered");
        MESSAGES.put(id, new NetworkMessage<>(reader, handler));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void registerNetworking(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(MOD_ID);
        MESSAGES.forEach((id, networkMessage) -> registrar.playBidirectional(id, ((NetworkMessage) networkMessage).reader(), ((NetworkMessage) networkMessage).handler()));
        networkingRegistered = true;
    }

    private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER)
            workQueue.add(new Tuple<>(action, tick));
    }

    @SubscribeEvent
    public void tick(ServerTickEvent.Post event) {
        // 性能：队列为空时直接返回，不再每 tick 无条件 new 一个 ArrayList
        if (workQueue.isEmpty()) return;
        List<Tuple<Runnable, Integer>> actions = null;
        for (Tuple<Runnable, Integer> work : workQueue) {
            work.setB(work.getB() - 1);
            if (work.getB() == 0) {
                if (actions == null) actions = new ArrayList<>();
                actions.add(work);
            }
        }
        if (actions == null) return;
        for (Tuple<Runnable, Integer> action : actions) action.getA().run();
        workQueue.removeAll(actions);
    }

    public void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        RegistrySetBuilder registryBuilder = new RegistrySetBuilder()
                .add(Registries.ENCHANTMENT, ModEnchantments::bootstrap)
                .add(Registries.DIMENSION_TYPE, ModDimensions::bootstrap)
                .add(Registries.LEVEL_STEM, ModDimensions::bootstrapLevelStem)
                .add(Registries.BIOME, ModBiomes::bootstrap)
                .add(Registries.CONFIGURED_FEATURE, ModFeatures::bootstrapConfigured)
                .add(Registries.PLACED_FEATURE, ModFeatures::bootstrapPlaced)
                .add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap);

        DatapackBuiltinEntriesProvider datapackProvider = new DatapackBuiltinEntriesProvider(
                output, lookupProvider, registryBuilder, Set.of(MOD_ID));
        generator.addProvider(event.includeServer(), datapackProvider);

        CompletableFuture<HolderLookup.Provider> newLookup = datapackProvider.getRegistryProvider();

        BlockTagsProvider blockTagsProvider = event.createProvider(ModBlockTagsProvider::new);
        generator.addProvider(event.includeServer(),
                new ModItemTagsProvider(output, newLookup,
                        CompletableFuture.completedFuture(blockTagsProvider)));

        generator.addProvider(event.includeServer(),
                new ModDamageTypeTagsProvider(output, newLookup, existingFileHelper));
    }

    private void registerPortal(FMLCommonSetupEvent event) {
        CustomPortalBuilder builder = CustomPortalBuilder.beginPortal()
                .frameBlock(ModBlocks.REFINED_EMERALD_BLOCK.get())
                .destDimID(ModDimensions.EMERALD_WORLD.location())
                .onlyLightInOverworld()
                .lightWithItem(ModItems.CONFLICT_EMERALD.get())
                .tintColor(0x04FF4F);
        builder.registerPortal();
    }
}