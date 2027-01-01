package com.zhouzhi.emeraldcraft.compat.curios;


import com.google.common.collect.Multimap;
import com.zhouzhi.emeraldcraft.compat.ironsspellbooks.IronsAttributesCompat;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.util.entity.ArmorUtils;
import com.zhouzhi.emeraldcraft.util.item.ItemUtils;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;

@SuppressWarnings("removal")
@EventBusSubscriber(modid = "emeraldcraft")
public class EmeraldcraftCuriosIntegration {
    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
                CuriosCapability.ITEM,
                (stack, context) -> new ICurio() {
                    @Override
                    public ItemStack getStack() {
                        return stack;
                    }

                    @Override
                    public void curioTick(SlotContext slotContext) {
                        if (slotContext.entity() instanceof LivingEntity living) {
                            living.addEffect(new MobEffectInstance(ModMobEffects.EMERALD_ATTACH, 40, 39, false, false));
                            living.addEffect(new MobEffectInstance(ModMobEffects.EMERALD_BONUS, 20, 19, false, false));
                            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));
                            living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false));
                            if (living instanceof Player player) {
                                if (player.getFoodData().getFoodLevel() < 20) {
                                    player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() + 1);
                                }
                                if (player.getFoodData().getSaturationLevel() < 20) {
                                    player.getFoodData().setSaturation(player.getFoodData().getSaturationLevel() + 1);
                                }
                            }
                            if (living.tickCount % 20 == 0) {
                                var item_main = living.getMainHandItem();
                                var item_off = living.getOffhandItem();
                                if (item_main.is(ModTags.GENESIS_EMERALD_TOOLS) && item_main.isDamaged()) {
                                    ItemUtils.subDamageValue(item_main, 100);
                                }
                                if (item_off.is(ModTags.GENESIS_EMERALD_TOOLS) && item_off.isDamaged()) {
                                    ItemUtils.subDamageValue(item_off, 100);
                                }
                            }
                            if (living.isUnderWater()) {
                                if (living.getAirSupply() <= 10) {
                                    living.setAirSupply(300);
                                }
                            }
                        }
                    }

                    @Override
                    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation slotId) {
                        return IronsAttributesCompat.curioModifiers("genesis_emerald", slotId);
                    }

                    @Override
                    public boolean canEquip(SlotContext slotContext) {
                        return true;
                    }
                },
                ModItems.GENESIS_EMERALD.get()
        );

        event.registerItem(
                CuriosCapability.ITEM,
                (stack, context) -> new ICurio() {
                    @Override
                    public ItemStack getStack() {
                        return stack;
                    }

                    @Override
                    public void curioTick(SlotContext slotContext) {
                        if (slotContext.entity() instanceof LivingEntity living) {
                            if (living.isOnFire() || living.isInLava() || living.level().getBlockState(living.getOnPos()).is(Blocks.MAGMA_BLOCK)) {
                                living.extinguishFire();
                                infernoEmerald(living);
                                living.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 4, false, false));
                            } else if (living.getItemInHand(InteractionHand.MAIN_HAND).is(ModTags.INFERNO_EMERALD_TOOLS) || living.getItemInHand(InteractionHand.OFF_HAND).is(ModTags.INFERNO_EMERALD_TOOLS)) {
                                living.extinguishFire();
                                infernoEmerald(living);
                            } else if (ArmorUtils.InfernoArmorNumber(living) == 4) {
                                infernoEmerald(living);
                                living.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 4, false, false));
                            }
                            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20, 0, false, false));
                            if (living.tickCount % 40 == 0) {
                                var item_main = living.getMainHandItem();
                                var item_off = living.getOffhandItem();
                                if (item_main.is(ModTags.INFERNO_EMERALD_TOOLS) && item_main.isDamaged()) {
                                    ItemUtils.subDamageValue(item_main, 50);
                                }
                                if (item_off.is(ModTags.INFERNO_EMERALD_TOOLS) && item_off.isDamaged()) {
                                    ItemUtils.subDamageValue(item_off, 50);
                                }
                            }
                        }
                    }

                    @Override
                    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation slotId) {
                        return IronsAttributesCompat.curioModifiers("inferno_emerald", slotId);
                    }

                    @Override
                    public boolean canEquip(SlotContext slotContext) {
                        return true;
                    }
                },
                ModItems.INFERNO_EMERALD.get()
        );

        event.registerItem(
                CuriosCapability.ITEM,
                (stack, context) -> new ICurio() {
                    @Override
                    public ItemStack getStack() {
                        return stack;
                    }

                    @Override
                    public void curioTick(SlotContext slotContext) {
                        if (slotContext.entity() instanceof LivingEntity living) {
                            living.addEffect(new MobEffectInstance(ModMobEffects.VOID, 10, 8, false, false));
                            if (living.isInWaterRainOrBubble()) {
                                ItemUtils.subDamageValue(stack, 1);
                                checkAndDamageTool(living.getMainHandItem());
                                checkAndDamageTool(living.getOffhandItem());
                            }
                        }
                    }

                    private void checkAndDamageTool(ItemStack item) {
                        if (item.is(ModTags.OBLIVION_EMERALD_TOOLS) && item.isDamaged()) {
                            ItemUtils.subDamageValue(item, 5);
                        }
                    }

                    @Override
                    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation slotId) {
                        return IronsAttributesCompat.curioModifiers("oblivion_emerald", slotId);
                    }

                    @Override
                    public boolean canEquip(SlotContext slotContext) {
                        return true;
                    }
                },
                ModItems.OBLIVION_EMERALD.get()
        );

        event.registerItem(
                CuriosCapability.ITEM,
                (stack, context) -> new ICurio() {
                    @Override
                    public ItemStack getStack() {
                        return stack;
                    }

                    @Override
                    public void curioTick(SlotContext slotContext) {
                        if (slotContext.entity() instanceof LivingEntity living) {
                            living.addEffect(new MobEffectInstance(ModMobEffects.VOID, 10, 14, false, false));
                            int armorCount = ArmorUtils.SingularityArmorNumber(living);
                            if (armorCount >= 2) {
                                living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, false, false));
                                living.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 40, 0, false, false));
                            }
                            if (living.isInWaterRainOrBubble()) {
                                ItemUtils.subDamageValue(stack, 1);
                                int repair = armorCount >= 2 ? 10 : 5;
                                checkAndDamageTool(living.getMainHandItem(), repair);
                                checkAndDamageTool(living.getOffhandItem(), repair);
                            }
                        }
                    }

                    private void checkAndDamageTool(ItemStack item, int amount) {
                        if ((item.is(ModTags.SINGULARITY_EMERALD_TOOLS) || (ModItems.SINGULARITY_EMERALD_SPEAR != null && item.is(ModItems.SINGULARITY_EMERALD_SPEAR.get()))) && item.isDamaged()) {
                            ItemUtils.subDamageValue(item, amount);
                        }
                    }

                    @Override
                    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation slotId) {
                        return IronsAttributesCompat.curioModifiers("singularity_emerald", slotId);
                    }

                    @Override
                    public boolean canEquip(SlotContext slotContext) {
                        return true;
                    }
                },
                ModItems.SINGULARITY_EMERALD.get()
        );

        event.registerItem(
                CuriosCapability.ITEM,
                (stack, context) -> new ICurio() {
                    @Override
                    public ItemStack getStack() {
                        return stack;
                    }

                    @Override
                    public void curioTick(SlotContext slotContext) {
                        if (slotContext.entity() instanceof LivingEntity living) {
                            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 1, false, false));
                            living.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 0, false, false));
                            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
                        }
                    }

                    @Override
                    public boolean canEquip(SlotContext slotContext) {
                        return true;
                    }
                },
                ModItems.WAYFARER_EMERALD.get()
        );

        event.registerItem(
                CuriosCapability.ITEM,
                (stack, context) -> new ICurio() {
                    @Override
                    public ItemStack getStack() {
                        return stack;
                    }

                    @Override
                    public boolean canEquip(SlotContext slotContext) {
                        return true;
                    }
                },
                ModItems.MUTATION_EMERALD.get()
        );
    }

    private static void infernoEmerald(LivingEntity living) {
        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 39, false, false));
        living.addEffect(new MobEffectInstance(ModMobEffects.EMERALD_ATTACH, 200, 59, false, false));
        living.addEffect(new MobEffectInstance(ModMobEffects.EMERALD_BONUS, 200, 49, false, false));
    }
}
