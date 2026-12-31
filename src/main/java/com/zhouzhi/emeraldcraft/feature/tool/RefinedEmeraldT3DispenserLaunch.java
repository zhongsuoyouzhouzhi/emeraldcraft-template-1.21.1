package com.zhouzhi.emeraldcraft.feature.tool;

import com.zhouzhi.emeraldcraft.entity.EmeraldProjectileEntity;
import com.zhouzhi.emeraldcraft.init.ModAttributes;
import com.zhouzhi.emeraldcraft.init.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public final class RefinedEmeraldT3DispenserLaunch {
	private RefinedEmeraldT3DispenserLaunch() {
	}

	public static void execute(LevelAccessor world, double x, double y, double z, Direction direction) {
		if (direction == null)
			return;
		Entity a = null;
		if (world instanceof ServerLevel projectileLevel) {
			Projectile _entityToSpawn = initArrowProjectile(new EmeraldProjectileEntity(ModEntities.EMERALD_PROJECTILE.get(), 0, 0, 0, projectileLevel, createArrowWeaponItemStack(projectileLevel))
			);
			a = _entityToSpawn;
			_entityToSpawn.setPos((x + direction.getStepX()), (y + direction.getStepY()), (z + direction.getStepZ()));
			_entityToSpawn.shoot((direction.getStepX()), (direction.getStepY()), (direction.getStepZ()), (float) 1.5, 0);
			projectileLevel.addFreshEntity(_entityToSpawn);
		}
		if (a instanceof LivingEntity _livingEntity8 && _livingEntity8.getAttributes().hasAttribute(ModAttributes.LAUNCHED))
			_livingEntity8.getAttribute(ModAttributes.LAUNCHED).setBaseValue(1);
	}

	private static AbstractArrow initArrowProjectile(AbstractArrow entityToSpawn) {
		entityToSpawn.setOwner(null);
		entityToSpawn.setBaseDamage((float) 0);
        entityToSpawn.setSilent(true);
        entityToSpawn.pickup = AbstractArrow.Pickup.DISALLOWED;
		return entityToSpawn;
	}

	private static ItemStack createArrowWeaponItemStack(Level level) {
		ItemStack weapon = new ItemStack(Items.ARROW);
        weapon.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.KNOCKBACK), 1);
        weapon.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PIERCING), (byte) 127);
		return weapon;
	}
}
