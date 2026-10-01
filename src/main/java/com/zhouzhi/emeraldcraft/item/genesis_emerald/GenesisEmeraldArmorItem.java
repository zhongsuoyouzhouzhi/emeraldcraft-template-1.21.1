package com.zhouzhi.emeraldcraft.item.genesis_emerald;

import com.google.common.collect.Iterables;
import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.init.ModMobEffects;
import com.zhouzhi.emeraldcraft.init.ModTags;
import com.zhouzhi.emeraldcraft.procedures.compress.PushAway;
import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import com.zhouzhi.emeraldcraft.procedures.compress.TagChange;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.EnumMap;
import java.util.List;

@EventBusSubscriber
public abstract class GenesisEmeraldArmorItem extends ArmorItem {
    private static final int DURABILITY_FACTOR = 1100;
    public static Holder<ArmorMaterial> ARMOR_MATERIAL = null;

    @SubscribeEvent
    public static void registerArmorMaterial(RegisterEvent event) {
        event.register(Registries.ARMOR_MATERIAL, registerHelper -> {
            ArmorMaterial armorMaterial = new ArmorMaterial(Util.make(new EnumMap<>(Type.class), map -> {
                map.put(Type.BOOTS, 60);
                map.put(Type.LEGGINGS, 100);
                map.put(Type.CHESTPLATE, 140);
                map.put(Type.HELMET, 70);
                map.put(Type.BODY, 140);
            }), 100, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ARMOR_EQUIP_NETHERITE.value()),
                    () -> Ingredient.of(new ItemStack(ModItems.GENESIS_EMERALD.get())),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.parse("emeraldcraft:genesis_emerald"))),
                    8f,
                    1f);
            registerHelper.register(ResourceLocation.parse("emeraldcraft:genesis_emerald"), armorMaterial);
            ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
        });
    }

    public GenesisEmeraldArmorItem(Type type, Properties properties) {
        super(ARMOR_MATERIAL, type, properties);
    }

    public static class Helmet extends GenesisEmeraldArmorItem {
        public Helmet() {
            super(Type.HELMET, new Properties().durability(Type.HELMET.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
                HelmetPerTick(world, player);
            }
        }
    }

    public static class Chestplate extends GenesisEmeraldArmorItem {
        public Chestplate() {
            super(Type.CHESTPLATE, new Properties().durability(Type.CHESTPLATE.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
            return true;
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
                ChestplatePerTick(world, player, itemstack);
            }
        }
    }

    public static class Leggings extends GenesisEmeraldArmorItem {
        public Leggings() {
            super(Type.LEGGINGS, new Properties().durability(Type.LEGGINGS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
            return true;
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
                LeggingsPerTick(world, player);
            }
        }
    }

    public static class Boots extends GenesisEmeraldArmorItem {
        public Boots() {
            super(Type.BOOTS, new Properties().durability(Type.BOOTS.getDurability(DURABILITY_FACTOR)).fireResistant().rarity(Rarity.EPIC));
        }

        @Override
        public boolean makesPiglinsNeutral(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault LivingEntity entity) {
            return true;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public boolean isFoil(@ParametersAreNonnullByDefault ItemStack itemstack) {
            return true;
        }

        @Override
        public void inventoryTick(@ParametersAreNonnullByDefault ItemStack itemstack, @ParametersAreNonnullByDefault Level world, @ParametersAreNonnullByDefault Entity entity, int slot, boolean selected) {
            super.inventoryTick(itemstack, world, entity, slot, selected);
            if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
                BootsPerTick(world, player);
            }
        }
    }

    private static void HelmetPerTick(Level level, Player player) {
        if (player.hasEffect(MobEffects.DARKNESS)) {
            player.removeEffect(MobEffects.DARKNESS);
        }
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false));
        if (player.isUnderWater()) {
            if (player.getAirSupply() <= 10) {
                player.setAirSupply(300);
            }
        }
        if (level.dimension().equals(Level.OVERWORLD)) {
            if (SimpleUse.GenesisArmorNumber(player) == 4) {
                ItemStack[] item = new ItemStack[]{
                        player.getMainHandItem(),
                        player.getOffhandItem(),
                        player.getItemBySlot(EquipmentSlot.HEAD),
                        player.getItemBySlot(EquipmentSlot.CHEST),
                        player.getItemBySlot(EquipmentSlot.LEGS),
                        player.getItemBySlot(EquipmentSlot.FEET)
                };
                for (ItemStack itemstack : item) {
                    if (itemstack.isDamaged() && (itemstack.is(ModTags.GENESIS_EMERALD_TOOLS) || itemstack.is(ModTags.GENESIS_EMERALD_ARMOR)))
                        itemstack.setDamageValue(0);
                }
            }
        }
    }

    private static void ChestplatePerTick(Level level, Player player, ItemStack itemstack) {
        player.addEffect(new MobEffectInstance(ModMobEffects.EMERALD_BONUS, 20, 19, false, false));
        if (level instanceof ServerLevel serverLevel) {
            if (player.getFoodData().getFoodLevel() < 20) {
                itemstack.hurtAndBreak(1, serverLevel, player, i -> {
                });
                player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() + 1);
            }
            if (player.getFoodData().getSaturationLevel() < 20) {
                itemstack.hurtAndBreak(1, serverLevel, player, i -> {
                });
                player.getFoodData().setSaturation(player.getFoodData().getSaturationLevel() + 1);
            }
        }
    }

    private static void LeggingsPerTick(Level level, Player player) {
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));
        if (player.isOnFire()) {
            player.clearFire();
        }
        if (SimpleUse.GenesisArmorNumber(player) == 4 && TagChange.getOrCreateComponent(player.getItemBySlot(EquipmentSlot.HEAD), "PushAway", false)) {
            if (player.isShiftKeyDown()) {
                double x = player.getX();
                double y = player.getY();
                double z = player.getZ();
                PushAway.execute(level, player, x, y, z, 4);
            }
        }
    }

    private static void BootsPerTick(Level level, Player player) {
        player.addEffect(new MobEffectInstance(ModMobEffects.EMERALD_ATTACH, 40, 14, false, false));
        if (player.isShiftKeyDown()) {
            if (!player.level().isClientSide())
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1, 20, false, false));
            double x = player.getX();
            double y = player.getY();
            double z = player.getZ();
            if (player.isInWall()) {
                BlockPos _pos = BlockPos.containing(x, y + 1, z);
                Block.dropResources(level.getBlockState(_pos), level, BlockPos.containing(x, y + 1, z), null);
                level.destroyBlock(_pos, false);
            }
        }
    }
}