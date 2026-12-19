package com.zhouzhi.emeraldcraft.potion;

import com.zhouzhi.emeraldcraft.entity.EmeraldGuardianEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ChaosMobEffect extends MobEffect {
    public ChaosMobEffect() {
        super(MobEffectCategory.HARMFUL, 0x9B30FF);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 4 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide() || !(entity instanceof Mob mob)) {
            return true;
        }
        RandomSource random = mob.getRandom();
        Vec3 position = mob.position();
        int action = random.nextInt(100);
        if (action < 45) {
            double x = position.x + (random.nextDouble() * 2.0D - 1.0D) * 10.0D;
            double y = position.y + (random.nextDouble() * 2.0D - 1.0D) * 4.0D;
            double z = position.z + (random.nextDouble() * 2.0D - 1.0D) * 10.0D;
            float speed = 0.8F + random.nextFloat() * 0.7F;
            mob.getNavigation().moveTo(x, y, z, speed);
            Brain<?> brain = mob.getBrain();
            if (brain != null) {
                setWalkTarget(brain, new Vec3(x, y, z), speed);
            }
        } else if (action < 60) {
            mob.getJumpControl().jump();
        } else if (action < 75) {
            mob.getLookControl().setLookAt(
                    position.x + (random.nextDouble() * 2.0D - 1.0D) * 12.0D,
                    position.y + random.nextDouble() * 4.0D,
                    position.z + (random.nextDouble() * 2.0D - 1.0D) * 12.0D);
        } else if (action < 90) {
            LivingEntity target = randomTarget(mob);
            if (target != null) {
                mob.setTarget(target);
                Brain<?> brain = mob.getBrain();
                if (brain != null) {
                    setAttackTarget(brain, target);
                }
            }
        } else {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }
        applySpecialChaos(mob, random);
        if (entity.level() instanceof ServerLevel serverLevel && random.nextInt(3) == 0) {
            serverLevel.sendParticles(ParticleTypes.WITCH, mob.getX(), mob.getY() + 0.8D, mob.getZ(),
                    3, 0.3D, 0.3D, 0.3D, 0.0D);
        }
        return true;
    }

    private static void applySpecialChaos(Mob mob, RandomSource random) {
        if (mob instanceof Vex vex) {
            if (vex.getOwner() instanceof Evoker evoker) {
                vex.setTarget(evoker);
                Brain<?> brain = vex.getBrain();
                if (brain != null) {
                    setAttackTarget(brain, evoker);
                }
            }
            return;
        }
        if (mob instanceof Creeper creeper) {
            int roll = random.nextInt(100);
            if (roll < 10) {
                creeper.setSwellDir(1);
            } else if (roll < 15) {
                creeper.setSwellDir(-1);
            }
        } else if (mob instanceof Slime slime) {
            if (random.nextInt(100) < 15) {
                slime.setSize(1 + random.nextInt(3), true);
            }
        } else if (mob instanceof Sheep sheep) {
            if (random.nextInt(100) < 10) {
                DyeColor[] colors = DyeColor.values();
                sheep.setColor(colors[random.nextInt(colors.length)]);
            }
        } else if (mob instanceof Witch witch) {
            if (random.nextInt(100) < 10) {
                witch.setUsingItem(true);
            }
            if (random.nextInt(100) < 8) {
                witch.addEffect(randomWitchEffect(random));
            }
        } else if (mob instanceof TamableAnimal tameable) {
            if (tameable.isTame() && random.nextInt(100) < 8) {
                tameable.setOrderedToSit(!tameable.isOrderedToSit());
            }
        } else if (mob instanceof Spider spider) {
            if (random.nextInt(100) < 10) {
                spider.setDeltaMovement((random.nextDouble() * 2.0D - 1.0D) * 0.5D, 0.4D,
                        (random.nextDouble() * 2.0D - 1.0D) * 0.5D);
            }
        } else if (mob instanceof Warden warden) {
            LivingEntity target = randomTarget(warden);
            if (target != null) {
                if (random.nextInt(100) < 15) {
                    warden.getAngerManagement().increaseAnger(target, 60);
                } else if (random.nextInt(100) < 5) {
                    warden.getAngerManagement().clearAnger(target);
                }
            }
        } else if (mob instanceof IronGolem golem) {
            if (random.nextInt(100) < 10) {
                LivingEntity target = randomTarget(golem);
                if (target != null) {
                    golem.setTarget(target);
                }
            }
        } else if (mob instanceof EmeraldGuardianEntity guardian) {
            if (random.nextInt(100) < 10) {
                LivingEntity target = randomTarget(guardian);
                if (target != null) {
                    guardian.setTarget(target);
                    Vec3 direction = target.position().subtract(guardian.position()).normalize().scale(0.8D);
                    guardian.setDeltaMovement(direction.x, 0.35D, direction.z);
                }
            }
        } else if (mob instanceof Pillager pillager) {
            if (random.nextInt(100) < 10) {
                pillager.setChargingCrossbow(!pillager.isChargingCrossbow());
            }
            if (random.nextInt(100) < 8) {
                LivingEntity target = randomTarget(pillager);
                if (target != null) {
                    pillager.setTarget(target);
                }
            }
        } else if (mob instanceof Breeze breeze) {
            if (random.nextInt(100) < 6) {
                spawnWindCharge(breeze, random);
            }
            if (random.nextInt(100) < 10) {
                LivingEntity target = randomTarget(breeze);
                if (target != null) {
                    breeze.setTarget(target);
                    Brain<?> brain = breeze.getBrain();
                    if (brain != null) {
                        setAttackTarget(brain, target);
                    }
                }
            }
        } else if (mob instanceof Blaze blaze) {
            if (random.nextInt(100) < 6) {
                spawnSmallFireball(blaze, random);
            }
            if (random.nextInt(100) < 8) {
                LivingEntity target = randomTarget(blaze);
                if (target != null) {
                    blaze.setTarget(target);
                }
            }
        } else if (mob instanceof Ghast ghast) {
            if (random.nextInt(100) < 6) {
                spawnLargeFireball(ghast, random);
            }
            if (random.nextInt(100) < 8) {
                ghast.setCharging(!ghast.isCharging());
            }
        } else if (mob instanceof Evoker evoker) {
            if (random.nextInt(100) < 5) {
                summonVex(evoker, random);
            }
            if (random.nextInt(100) < 10) {
                LivingEntity target = randomTarget(evoker);
                if (target != null) {
                    evoker.setTarget(target);
                }
            }
        } else if (mob instanceof Silverfish silverfish) {
            if (random.nextInt(100) < 8) {
                Vec3 position = silverfish.position();
                silverfish.randomTeleport(position.x + (random.nextDouble() * 2.0D - 1.0D) * 6.0D,
                        position.y + (random.nextDouble() * 2.0D - 1.0D) * 3.0D,
                        position.z + (random.nextDouble() * 2.0D - 1.0D) * 6.0D, true);
            }
        } else if (mob instanceof Shulker shulker) {
            if (random.nextInt(100) < 8) {
                Vec3 position = shulker.position();
                shulker.randomTeleport(position.x + (random.nextDouble() * 2.0D - 1.0D) * 6.0D,
                        position.y + (random.nextDouble() * 2.0D - 1.0D) * 3.0D,
                        position.z + (random.nextDouble() * 2.0D - 1.0D) * 6.0D, true);
            }
            if (random.nextInt(100) < 5) {
                LivingEntity target = randomTarget(shulker);
                if (target != null && shulker.level() instanceof ServerLevel serverLevel) {
                    ShulkerBullet bullet = new ShulkerBullet(serverLevel, shulker, target, Direction.Axis.Y);
                    serverLevel.addFreshEntity(bullet);
                }
            }
        }
    }

    private static MobEffectInstance randomWitchEffect(RandomSource random) {
        return switch (random.nextInt(6)) {
            case 0 -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, false, true);
            case 1 -> new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, true);
            case 2 -> new MobEffectInstance(MobEffects.POISON, 100, 0, false, true);
            case 3 -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0, false, true);
            case 4 -> new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, true);
            default -> new MobEffectInstance(MobEffects.HEAL, 1, 0, false, true);
        };
    }

    private static void spawnWindCharge(Breeze breeze, RandomSource random) {
        if (!(breeze.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 direction = new Vec3(random.nextDouble() * 2.0D - 1.0D, random.nextDouble() * 0.6D + 0.2D,
                random.nextDouble() * 2.0D - 1.0D).normalize();
        WindCharge charge = new WindCharge(serverLevel, breeze.getX(), breeze.getY() + 1.0D, breeze.getZ(), direction);
        charge.setOwner(breeze);
        serverLevel.addFreshEntity(charge);
    }

    private static void spawnSmallFireball(Blaze blaze, RandomSource random) {
        if (!(blaze.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 direction = new Vec3(random.nextDouble() * 2.0D - 1.0D, random.nextDouble() * 0.5D,
                random.nextDouble() * 2.0D - 1.0D).normalize();
        SmallFireball fireball = new SmallFireball(serverLevel, blaze, direction);
        fireball.setPos(blaze.getX(), blaze.getY() + 1.0D, blaze.getZ());
        serverLevel.addFreshEntity(fireball);
    }

    private static void spawnLargeFireball(Ghast ghast, RandomSource random) {
        if (!(ghast.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 direction = new Vec3(random.nextDouble() * 2.0D - 1.0D, random.nextDouble() * 0.3D - 0.1D,
                random.nextDouble() * 2.0D - 1.0D).normalize();
        LargeFireball fireball = new LargeFireball(serverLevel, ghast, direction, 1);
        fireball.setPos(ghast.getX(), ghast.getY() + 1.5D, ghast.getZ());
        serverLevel.addFreshEntity(fireball);
    }

    private static void summonVex(Evoker evoker, RandomSource random) {
        if (!(evoker.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vex vex = new Vex(EntityType.VEX, serverLevel);
        vex.setOwner(evoker);
        vex.moveTo(evoker.getX() + (random.nextDouble() * 2.0D - 1.0D) * 2.0D,
                evoker.getY() + 1.0D + random.nextDouble(),
                evoker.getZ() + (random.nextDouble() * 2.0D - 1.0D) * 2.0D,
                evoker.getYRot(), 0.0F);
        serverLevel.addFreshEntity(vex);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void setWalkTarget(Brain<?> brain, Vec3 target, float speed) {
        ((Brain) brain).setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, speed, 0));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void setAttackTarget(Brain<?> brain, LivingEntity target) {
        ((Brain) brain).setMemory(MemoryModuleType.ATTACK_TARGET, target);
    }

    private static LivingEntity randomTarget(Mob mob) {
        List<LivingEntity> candidates = mob.level().getEntitiesOfClass(LivingEntity.class,
                mob.getBoundingBox().inflate(10.0D), candidate -> candidate != mob && candidate.isAlive());
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(mob.getRandom().nextInt(candidates.size()));
    }
}
