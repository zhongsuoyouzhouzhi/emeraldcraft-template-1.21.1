package com.zhouzhi.emeraldcraft.entity;

import com.zhouzhi.emeraldcraft.init.ModEntities;
import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class ChaosArrow extends AbstractArrow {
    private float rolledDamage;

    public ChaosArrow(EntityType<? extends ChaosArrow> type, Level level) {
        super(type, level);
    }

    public ChaosArrow(Level level, LivingEntity shooter, ItemStack pickupItemStack, ItemStack weaponStack, float rolledDamage) {
        super(ModEntities.CHAOS_ARROW.get(), shooter, level, pickupItemStack, weaponStack);
        this.rolledDamage = rolledDamage;
        this.setBaseDamage(rolledDamage);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        double speed = this.getDeltaMovement().length();
        if (speed > 1.0E-4D && this.rolledDamage > 0.0F) {
            this.setBaseDamage(this.rolledDamage / speed);
        }
        super.onHitEntity(result);
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(ModMobEffects.CHAOS, 200, 0, false, true));
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("RolledDamage", rolledDamage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        rolledDamage = tag.getFloat("RolledDamage");
    }
}
