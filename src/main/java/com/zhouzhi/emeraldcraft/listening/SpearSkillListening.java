package com.zhouzhi.emeraldcraft.listening;

import com.zhouzhi.emeraldcraft.compat.spear.SpearEnchantmentHelper;
import com.zhouzhi.emeraldcraft.init.BalanceConfig;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class SpearSkillListening {
    private static final String REFINED_STACKS = "SpearRefinedStacks";
    private static final String REFINED_UNTIL = "SpearRefinedUntil";
    private static final String VOID_MARK_UNTIL = "VoidSpearMarkUntil";
    private static final String VOID_MARK_OWNER = "VoidSpearMarkOwner";
    private static final String GENESIS_HEAL_UNTIL = "SpearGenesisHealUntil";

    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.isCanceled()) {
            return;
        }
        Player player = attacker(event.getSource().getEntity());
        if (player == null) {
            player = attacker(event.getSource().getDirectEntity());
        }
        if (player == null) {
            return;
        }
        ItemStack spear = heldSpear(player);
        if (spear.isEmpty()) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(spear.getItem()).getPath();
        long now = target.level().getGameTime();
        float amount = event.getAmount();
        switch (id) {
            case "refined_emerald_spear", "refined_emerald_spear_t_2", "refined_emerald_spear_t_3" -> {
                int stacks = player.getPersistentData().getInt(REFINED_STACKS);
                if (stacks > 0 && now <= player.getPersistentData().getLong(REFINED_UNTIL)) {
                    event.setAmount(amount * (1.0F + Math.min(5, stacks) * 0.04F));
                }
            }
            case "void_emerald_spear" -> {
                if (now <= target.getPersistentData().getLong(VOID_MARK_UNTIL)
                        && player.getUUID().toString().equals(target.getPersistentData().getString(VOID_MARK_OWNER))) {
                    event.setAmount(amount * 1.15F);
                }
            }
            case "inferno_emerald_spear" -> {
                if (target.isOnFire()) {
                    event.setAmount(amount + 6.0F);
                }
            }
            case "oblivion_emerald_spear" -> {
                if (target.getHealth() / Math.max(1.0F, target.getMaxHealth()) < 0.3F) {
                    event.setAmount(amount * 1.2F);
                }
            }
            default -> {
            }
        }
    }

    @SubscribeEvent
    public void onDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        Player player = attacker(event.getSource().getEntity());
        if (player == null) {
            player = attacker(event.getSource().getDirectEntity());
        }
        if (player == null) {
            return;
        }
        if (ModItems.GENESIS_EMERALD_SPEAR == null || !player.getMainHandItem().is(ModItems.GENESIS_EMERALD_SPEAR.get())) {
            return;
        }
        float damage = event.getNewDamage();
        float minimum = BalanceConfig.GENESIS_SPEAR_MIN_DAMAGE.get().floatValue();
        if (damage < minimum) {
            damage = minimum;
        }
        event.setNewDamage(0);
        target.setHealth(target.getHealth() - damage);
    }

    @SubscribeEvent
    public void onDamagePost(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        Player player = attacker(event.getSource().getEntity());
        if (player == null) {
            player = attacker(event.getSource().getDirectEntity());
        }
        if (player == null) {
            return;
        }
        ItemStack spear = heldSpear(player);
        if (spear.isEmpty()) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(spear.getItem()).getPath();
        long now = target.level().getGameTime();
        int recovery = SpearEnchantmentHelper.recovery(spear);
        if (recovery > 0 && spear.isDamaged()) {
            spear.setDamageValue(Math.max(0, spear.getDamageValue() - recovery));
        }
        if (target != player) {
            int devour = SpearEnchantmentHelper.devour(spear);
            if (devour > 0 && target.getHealth() <= 0.0F) {
                player.heal(2.0F * devour);
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, Math.min(devour - 1, 3), false, true));
            }
        }
        switch (id) {
            case "refined_emerald_spear", "refined_emerald_spear_t_2", "refined_emerald_spear_t_3" -> {
                int stacks = player.getPersistentData().getInt(REFINED_STACKS);
                if (now > player.getPersistentData().getLong(REFINED_UNTIL)) {
                    stacks = 0;
                }
                player.getPersistentData().putInt(REFINED_STACKS, Math.min(5, stacks + 1));
                player.getPersistentData().putLong(REFINED_UNTIL, now + 100L);
            }
            case "void_emerald_spear" -> {
                target.getPersistentData().putLong(VOID_MARK_UNTIL, now + 80L);
                target.getPersistentData().putString(VOID_MARK_OWNER, player.getUUID().toString());
            }
            case "lava_emerald_spear", "lava_emerald_spear_t_2" -> target.igniteForSeconds(4.0F);
            case "genesis_emerald_spear" -> {
                if (now >= player.getPersistentData().getLong(GENESIS_HEAL_UNTIL)) {
                    player.heal(1.0F);
                    player.getPersistentData().putLong(GENESIS_HEAL_UNTIL, now + 20L);
                }
            }
            case "inferno_emerald_spear" -> target.igniteForSeconds(6.0F);
            case "oblivion_emerald_spear" ->
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0, false, true));
            case "singularity_emerald_spear" -> {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true));
                Vec3 toward = player.position().subtract(target.position());
                if (toward.lengthSqr() > 1.0E-4D) {
                    target.setDeltaMovement(target.getDeltaMovement().add(toward.normalize().scale(0.4D)));
                    target.hasImpulse = true;
                }
            }
            case "conflict_emerald_spear" ->
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, true));
            case "chaos_emerald_spear" -> {
                int roll = target.getRandom().nextInt(3);
                if (roll == 0) {
                    target.igniteForSeconds(2.0F);
                } else if (roll == 1) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, true));
                } else {
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, true));
                }
            }
            case "mutation_emerald_spear" ->
                    target.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0, false, true));
            default -> {
            }
        }
    }

    private static Player attacker(net.minecraft.world.entity.Entity entity) {
        return entity instanceof Player player ? player : null;
    }

    private static ItemStack heldSpear(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.is(ModTags.EMERALD_SPEARS)) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        return off.is(ModTags.EMERALD_SPEARS) ? off : ItemStack.EMPTY;
    }
}
