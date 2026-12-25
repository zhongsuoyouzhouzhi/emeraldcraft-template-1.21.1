package com.zhouzhi.emeraldcraft.init;


import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.potion.*;
import com.zhouzhi.emeraldcraft.util.ComponentData;
import com.zhouzhi.emeraldcraft.util.entity.EntityEffectUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber
public class ModMobEffects {
    public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(Registries.MOB_EFFECT, EmeraldCraft.MOD_ID);
    public static final DeferredHolder<MobEffect, MobEffect> EMERALD_ATTACH = REGISTRY.register("emerald_attach", EmeraldAttachMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> EMERALD_BONUS = REGISTRY.register("emerald_bonus", EmeraldBonusMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> SUPPRESS = REGISTRY.register("suppress", SuppressMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> THROUGH_FLAME = REGISTRY.register("through_flame", ThroughFlameMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> VOID = REGISTRY.register("void", VoidMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> CHAOS = REGISTRY.register("chaos", ChaosMobEffect::new);

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (effectInstance != null && event.getEntity() instanceof Player player) {
            FlightAbilityManager.onAdded(player, effectInstance.getEffect().value());
        }
    }

    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (effectInstance != null) {
            if (event.getEntity() instanceof Player player) {
                FlightAbilityManager.onRemoved(player, effectInstance.getEffect().value());
            }
            expireEffects(event.getEntity(), effectInstance);
        }
    }

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (effectInstance != null) {
            if (event.getEntity() instanceof Player player) {
                FlightAbilityManager.onRemoved(player, effectInstance.getEffect().value());
            }
            expireEffects(event.getEntity(), effectInstance);
        }
    }

    private static void expireEffects(Entity entity, MobEffectInstance effectInstance) {
        if (effectInstance.getEffect().is(SUPPRESS)) {
            if (!entity.getCommandSenderWorld().isClientSide()) {
                DamageSource magicDamage = entity.getCommandSenderWorld().damageSources().magic();
                int num = ComponentData.getOrCreateComponent(entity, "suppress", 0);
                if (num >= 3) {
                    float damage = 0.72f * ((EntityEffectUtils.getEffectLevel(entity, ModMobEffects.SUPPRESS) + 7.5f) * 2);
                    num = ComponentData.getOrCreateComponent(entity, "suppress_end", 0);
                    ComponentData.saveComponent(entity, "suppress_end", num);
                    if (num >= 6) {
                        entity.hurt(magicDamage, damage * 0.35f);
                        ComponentData.saveComponent(entity, "suppress_end", 0);
                    } else {
                        entity.hurt(magicDamage, damage);
                        ComponentData.saveComponent(entity, "suppress_end", ++num);
                    }
                } else {
                    entity.hurt(magicDamage, 0.05f * ((EntityEffectUtils.getEffectLevel(entity, ModMobEffects.SUPPRESS) + 8) * 9));
                }
            }
        }
    }
}
