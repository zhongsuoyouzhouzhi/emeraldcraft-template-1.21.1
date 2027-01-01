package com.zhouzhi.emeraldcraft.init;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.entity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, EmeraldCraft.MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<EmeraldProjectileEntity>> EMERALD_PROJECTILE = register("emerald_projectile",
            EntityType.Builder.<EmeraldProjectileEntity>of(EmeraldProjectileEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5f, 0.5f));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownInfernoEmeraldTrident>> INFERNO_EMERALD_TRIDENT =
            REGISTRY.register("inferno_emerald_trident",
                    () -> EntityType.Builder.<ThrownInfernoEmeraldTrident>of(
                                    ThrownInfernoEmeraldTrident::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("inferno_emerald_trident")
            );
    public static final DeferredHolder<EntityType<?>, EntityType<EmeraldGuardianEntity>> EMERALD_GUARDIAN =
            REGISTRY.register("emerald_guardian",
                    () -> EntityType.Builder.of(EmeraldGuardianEntity::new, MobCategory.MONSTER)
                            .sized(0.75f, 1.6f)
                            .setShouldReceiveVelocityUpdates(true)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .fireImmune()
                            .build("emerald_guardian")
            );
    public static final DeferredHolder<EntityType<?>, EntityType<StarDevourerEntity>> STAR_DEVOURER =
            REGISTRY.register("star_devourer",
                    () -> EntityType.Builder.of(StarDevourerEntity::new, MobCategory.MONSTER)
                            .sized(2.2f, 3.2f)
                            .setShouldReceiveVelocityUpdates(true)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .fireImmune()
                            .build("star_devourer")
            );
    public static final DeferredHolder<EntityType<?>, EntityType<GenesisEmeraldArrow>> GENESIS_EMERALD_ARROW =
            REGISTRY.register("genesis_emerald_arrow",
                    () -> EntityType.Builder.<GenesisEmeraldArrow>of(GenesisEmeraldArrow::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("genesis_emerald_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<ChaosArrow>> CHAOS_ARROW =
            REGISTRY.register("chaos_arrow",
                    () -> EntityType.Builder.<ChaosArrow>of(ChaosArrow::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("chaos_arrow"));


    public static final DeferredHolder<EntityType<?>, EntityType<MutationEmeraldProjectile>> MUTATION_EMERALD_PROJECTILE =
            REGISTRY.register("mutation_emerald_projectile",
                    () -> EntityType.Builder.<MutationEmeraldProjectile>of(MutationEmeraldProjectile::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build("mutation_emerald_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<GiantThrownTrident>> GIANT_TRIDENT =
            REGISTRY.register("giant_trident",
                    () -> EntityType.Builder.<GiantThrownTrident>of(GiantThrownTrident::new, MobCategory.MISC)
                            .sized(GiantThrownTrident.RENDER_SCALE * 0.5F, GiantThrownTrident.RENDER_SCALE * 0.5F)
                            .setShouldReceiveVelocityUpdates(true)
                            .clientTrackingRange(32)
                            .updateInterval(1)
                            .build("giant_trident"));
    public static final DeferredHolder<EntityType<?>, EntityType<FlyingSwordEntity>> FLYING_SWORD =
            REGISTRY.register("flying_sword",
                    () -> EntityType.Builder.<FlyingSwordEntity>of(FlyingSwordEntity::new, MobCategory.MISC)
                            .sized(0.8F, 0.8F)
                            .setShouldReceiveVelocityUpdates(false)
                            .clientTrackingRange(16)
                            .updateInterval(1)
                            .build("flying_sword"));
    public static final DeferredHolder<EntityType<?>, EntityType<GiantSwordEntity>> GIANT_SWORD =
            REGISTRY.register("giant_sword",
                    () -> EntityType.Builder.<GiantSwordEntity>of(GiantSwordEntity::new, MobCategory.MISC)
                            .sized(4.0F, 4.0F)
                            .setShouldReceiveVelocityUpdates(false)
                            .clientTrackingRange(32)
                            .updateInterval(1)
                            .build("giant_sword"));
    public static final DeferredHolder<EntityType<?>, EntityType<BlackHoleEntity>> BLACK_HOLE =
            REGISTRY.register("black_hole",
                    () -> EntityType.Builder.<BlackHoleEntity>of(BlackHoleEntity::new, MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .setShouldReceiveVelocityUpdates(false)
                            .clientTrackingRange(32)
                            .updateInterval(2)
                            .build("black_hole"));
    // Start of user code block custom entities
    // End of user code block custom entities
    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
        return REGISTRY.register(registryname, () -> entityTypeBuilder.build(registryname));
    }
}
