package com.zhouzhi.emeraldcraft.procedures.compress;

import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.procedures.net.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;


public class SimpleUse {
    public static int getEffectLevel(Entity entity, Holder<MobEffect> effect) {
        if (entity instanceof LivingEntity livingEntity) {
            MobEffectInstance effectInstance = livingEntity.getEffect(effect);
            if (effectInstance != null) {
                return effectInstance.getAmplifier();// 0 = 等级1，1 = 等级2
            }
        }
        return -1;
    }

    public static class GameTypeGetter {
        public static @Nullable GameType getEntityGameType(Entity entity) {
            if (entity instanceof ServerPlayer serverPlayer) {
                return serverPlayer.gameMode.getGameModeForPlayer();
            } else if (entity instanceof Player player && player.getCommandSenderWorld().isClientSide()) {
                PlayerInfo playerInfo = Objects.requireNonNull(Minecraft.getInstance().getConnection()).getPlayerInfo(player.getGameProfile().getId());
                if (playerInfo != null)
                    return playerInfo.getGameMode();
            }
            return null;
        }

        public static boolean isCreativeOrSpectator(Entity entity) {
            return GameTypeGetter.getEntityGameType(entity) == GameType.CREATIVE || GameTypeGetter.getEntityGameType(entity) == GameType.SPECTATOR;
        }
    }


    public static int destroyLog(LevelAccessor world, int x, int y, int z, int radius, boolean drop, ServerPlayer mining) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = (world.getBlockState(BlockPos.containing(blockX, blockY, blockZ))).getBlock();
                    if (isLog(block)) {
                        BlockPos pos = BlockPos.containing(blockX, blockY, blockZ);
                        if (mining == null) {
                            Block.dropResources(world.getBlockState(pos), world, BlockPos.containing(blockX, blockY, blockZ), null);
                            world.destroyBlock(pos, drop);
                        } else mining.gameMode.destroyBlock(pos);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static boolean isLog(Block block) {
        return block.builtInRegistryHolder().is(BlockTags.LOGS);
    }

    public static int destroyStone(LevelAccessor world, int x, int y, int z, int radius, boolean drop, ServerPlayer mining) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = (world.getBlockState(BlockPos.containing(blockX, blockY, blockZ))).getBlock();
                    if (isStone(block)) {
                        BlockPos pos = BlockPos.containing(blockX, blockY, blockZ);
                        if (mining == null) {
                            Block.dropResources(world.getBlockState(pos), world, BlockPos.containing(blockX, blockY, blockZ), null);
                            world.destroyBlock(pos, drop);
                        } else mining.gameMode.destroyBlock(pos);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static boolean isStone(Block block) {
        boolean overworld = block.builtInRegistryHolder().is(BlockTags.BASE_STONE_OVERWORLD);
        boolean nether = block.builtInRegistryHolder().is(BlockTags.BASE_STONE_NETHER);
        boolean end = block == Blocks.END_STONE;
        return overworld || nether || end || block == Blocks.COBBLESTONE || block == Blocks.COBBLED_DEEPSLATE;
    }

    public static int destroyDirt(LevelAccessor world, int x, int y, int z, int radius, boolean drop, ServerPlayer mining) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = (world.getBlockState(BlockPos.containing(blockX, blockY, blockZ))).getBlock();
                    if (isDirt(block)) {
                        BlockPos pos = BlockPos.containing(blockX, blockY, blockZ);
                        if (mining == null) {
                            Block.dropResources(world.getBlockState(pos), world, BlockPos.containing(blockX, blockY, blockZ), null);
                            world.destroyBlock(pos, drop);
                        } else mining.gameMode.destroyBlock(pos);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static boolean isDirt(Block block) {
        return block.builtInRegistryHolder().is(BlockTags.MINEABLE_WITH_SHOVEL);
    }

    public static int OperateBlock(LevelAccessor world, int x, int y, int z, int radius, Predicate<Block> condition, Function.Function_BlockOperation lambdaOperate) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = (world.getBlockState(BlockPos.containing(blockX, blockY, blockZ))).getBlock();
                    if (condition.test(block)) {
                        lambdaOperate.run(block, blockX, blockY, blockZ);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static int OperateBlock(LevelAccessor world, int x, int y, int z, int xz_radius, int y_radius, Function.Function_BlockOperation lambdaOperate) {
        int count = 0;
        for (int dx = -xz_radius; dx <= xz_radius; dx++) {
            for (int dy = -y_radius; dy <= y_radius; dy++) {
                for (int dz = -xz_radius; dz <= xz_radius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = (world.getBlockState(BlockPos.containing(blockX, blockY, blockZ))).getBlock();
                    lambdaOperate.run(block, blockX, blockY, blockZ);
                    count++;
                }
            }
        }
        return count;
    }


    public static int OperateBlock(LevelAccessor world, int x, int y, int z, int xRadius, int yRadius, int zRadius, Predicate<Block> condition, Function.Function_BlockOperation lambdaOperate) {
        int count = 0;
        for (int dx = -xRadius; dx <= xRadius; dx++) {
            for (int dy = -yRadius; dy <= yRadius; dy++) {
                for (int dz = -zRadius; dz <= zRadius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = (world.getBlockState(BlockPos.containing(blockX, blockY, blockZ))).getBlock();
                    if (condition.test(block)) {
                        lambdaOperate.run(block, blockX, blockY, blockZ);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static int OperateBlockPos(LevelAccessor world, int x, int y, int z, int xRadius, int yRadius, int zRadius, Predicate<BlockPos> condition, Function.Function_BlockOperation lambdaOperate) {
        int count = 0;
        for (int dx = -xRadius; dx <= xRadius; dx++) {
            for (int dy = -yRadius; dy <= yRadius; dy++) {
                for (int dz = -zRadius; dz <= zRadius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Block block = (world.getBlockState(BlockPos.containing(blockX, blockY, blockZ))).getBlock();
                    if (condition.test(BlockPos.containing(blockX, blockY, blockZ))) {
                        lambdaOperate.run(block, blockX, blockY, blockZ);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static int OperateBlock(int x, int y, int z, int radius, Function.Function_BlockPosOperation Operate) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int blockX = x + dx;
                    int blockY = y + dy;
                    int blockZ = z + dz;
                    Operate.run(BlockPos.containing(blockX, blockY, blockZ), blockX, blockY, blockZ);
                    count++;
                }
            }
        }
        return count;
    }

    public static void OperateEntity(Level world, Entity source, int XRadius, int YRadius, int ZRadius, Function.Function_EntityOperation Operate) {
        if (world instanceof ServerLevel serverLevel) {
            int minX = (int) (source.getX() - XRadius);
            int minY = (int) (source.getY() - YRadius);
            int minZ = (int) (source.getZ() - ZRadius);
            int maxX = (int) (source.getX() + XRadius);
            int maxY = (int) (source.getY() + YRadius);
            int maxZ = (int) (source.getZ() + ZRadius);

            BlockPos minPos = new BlockPos(minX, minY, minZ);
            BlockPos maxPos = new BlockPos(maxX, maxY, maxZ);

            Iterable<Entity> entities = serverLevel.getEntities().getAll();

            for (Entity entity : entities) {
                if (isEntityInRange(entity, minPos, maxPos)) {
                    Operate.run(entity);
                }
            }
        }
    }

    private static boolean isEntityInRange(Entity entity, BlockPos minPos, BlockPos maxPos) {
        double entityX = entity.getX();
        double entityY = entity.getY();
        double entityZ = entity.getZ();

        return entityX >= minPos.getX() && entityX <= maxPos.getX() &&
                entityY >= minPos.getY() && entityY <= maxPos.getY() &&
                entityZ >= minPos.getZ() && entityZ <= maxPos.getZ();
    }

    public static Vec3 getPointAtDistance(
            double x1, double y1, double z1,
            double x2, double y2, double z2,
            double distance) {

        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        double totalDistance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (totalDistance == 0) {
            return new Vec3(x1, y1, z1);
        }

        double ratio = distance / totalDistance;

        double targetX = x1 + dx * ratio;
        double targetY = y1 + dy * ratio;
        double targetZ = z1 + dz * ratio;

        return new Vec3(targetX, targetY, targetZ);
    }

    public static void sendOpen(Player player, boolean isOpen) {
        if (isOpen)
            Message.send(player, Component.translatable("message.emeraldcraft.skill").append(Component.translatable("message.emeraldcraft.true")), true);
        else
            Message.send(player, Component.translatable("message.emeraldcraft.skill").append(Component.translatable("message.emeraldcraft.false")), true);
    }

    public static class Message {
        public static void send(Player player, String message, boolean isTranslate) {
            if (isTranslate)
                player.displayClientMessage(Component.translatable(message), true);
            else
                player.displayClientMessage(Component.literal(message), true);
        }

        public static void send(Player player, String message, boolean isTranslate, boolean actionBar) {
            if (isTranslate)
                player.displayClientMessage(Component.translatable(message), actionBar);
            else
                player.displayClientMessage(Component.literal(message), actionBar);
        }

        public static void send(Player player, Component message, boolean actionBar) {
            player.displayClientMessage(message, actionBar);
        }
    }

    public static ItemStack getSmeltedResult(Level level, ItemStack input) {
        if (level.isClientSide()) {
            return ItemStack.EMPTY;
        }

        Optional<? extends AbstractCookingRecipe> recipe = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new net.minecraft.world.item.crafting.SingleRecipeInput(input), level)
                .map(net.minecraft.world.item.crafting.RecipeHolder::value);

        return recipe.map(r -> r.assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(input), level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    public static int VoidArmorNumber(LivingEntity entity) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] armorItems = {
                ModItems.VOID_EMERALD_ARMOR_HELMET.asItem(),
                ModItems.VOID_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.VOID_EMERALD_ARMOR_LEGGINGS.asItem(),
                ModItems.VOID_EMERALD_ARMOR_BOOTS.asItem()
        };
        int count = 0;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = entity.getItemBySlot(slots[i]);
            if (stack.is(armorItems[i])) {
                count++;
            }
        }
        return count;
    }

    public static int LavaArmorNumber(LivingEntity entity) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] armorItems = {
                ModItems.LAVA_EMERALD_ARMOR_HELMET.asItem(),
                ModItems.LAVA_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.LAVA_EMERALD_ARMOR_LEGGINGS.asItem(),
                ModItems.LAVA_EMERALD_ARMOR_BOOTS.asItem()
        };
        int count = 0;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = entity.getItemBySlot(slots[i]);
            if (stack.is(armorItems[i])) {
                count++;
            }
        }
        return count;
    }

    public static int LavaArmorT2Number(LivingEntity entity) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] armorItems = {
                ModItems.LAVA_EMERALD_ARMOR_T2_HELMET.asItem(),
                ModItems.LAVA_EMERALD_ARMOR_T2_CHESTPLATE.asItem(),
                ModItems.LAVA_EMERALD_ARMOR_T2_LEGGINGS.asItem(),
                ModItems.LAVA_EMERALD_ARMOR_T2_BOOTS.asItem()
        };
        int count = 0;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = entity.getItemBySlot(slots[i]);
            if (stack.is(armorItems[i])) {
                count++;
            }
        }
        return count;
    }


    public static int GenesisArmorNumber(LivingEntity entity) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] armorItems = {
                ModItems.GENESIS_EMERALD_ARMOR_HELMET.asItem(),
                ModItems.GENESIS_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.GENESIS_EMERALD_ARMOR_LEGGINGS.asItem(),
                ModItems.GENESIS_EMERALD_ARMOR_BOOTS.asItem()
        };
        int count = 0;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = entity.getItemBySlot(slots[i]);
            if (stack.is(armorItems[i])) {
                count++;
            }
        }
        return count;
    }

    public static int InfernoArmorNumber(LivingEntity entity) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] armorItems = {
                ModItems.INFERNO_EMERALD_ARMOR_HELMET.asItem(),
                ModItems.INFERNO_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.INFERNO_EMERALD_ARMOR_LEGGINGS.asItem(),
                ModItems.INFERNO_EMERALD_ARMOR_BOOTS.asItem()
        };
        int count = 0;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = entity.getItemBySlot(slots[i]);
            if (stack.is(armorItems[i])) {
                count++;
            }
        }
        return count;
    }

    public static int OblivionArmorNumber(LivingEntity entity) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] armorItems = {
                ModItems.OBLIVION_EMERALD_ARMOR_HELMET.asItem(),
                ModItems.OBLIVION_EMERALD_ARMOR_CHESTPLATE.asItem(),
                ModItems.OBLIVION_EMERALD_ARMOR_LEGGINGS.asItem(),
                ModItems.OBLIVION_EMERALD_ARMOR_BOOTS.asItem()
        };
        int count = 0;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = entity.getItemBySlot(slots[i]);
            if (stack.is(armorItems[i])) {
                count++;
            }
        }
        return count;
    }


    public static final class Random_static {
        private Random_static() {
        } // 禁止实例化，预防发神经

        public static int nextInt(int bound) {
            return ThreadLocalRandom.current().nextInt(bound);
        }

        public static boolean nextBoolean() {
            return ThreadLocalRandom.current().nextBoolean();
        }

        public static boolean nextPercent(double percent) {
            return ThreadLocalRandom.current().nextDouble() < percent / 100;
        }

        public static boolean nextPercent(int percent) {
            return ThreadLocalRandom.current().nextInt(0, 100) < percent;
        }
    }

    public static final class Effect {
        private Effect() {
        } // 同上，防蠢

        /**
         * @param level         该粒子所在level
         * @param type          粒子类型
         * @param center        中心位置
         * @param radius        半径
         * @param particleCount 粒子数量
         * @param offset        偏移位置
         * @param speed         速度
         * @param scatter       是否为相对偏移位置
         * @since 1.1.9-beta-9
         */
        public static void round_plane(ServerLevel level, ParticleOptions type, Vec3 center, double radius, int particleCount, Vec3 offset, double speed, boolean scatter) {
            double center_x = center.x;
            double center_z = center.z;
            double needed_theta = 2 * Math.PI / particleCount;
            for (int i = 0; i < particleCount; i++) {
                double dx = radius * Math.cos(needed_theta * i);
                double dz = radius * Math.sin(needed_theta * i);
                double x = center_x + dx;
                double z = center_z + dz;
                double offset_x = offset.x;
                double offset_z = offset.z;
                if (scatter) {
                    double norm = Math.sqrt(dx * dx + dz * dz);
                    if (norm > 0) {
                        double ux = dx / norm;
                        double uz = dz / norm;
                        if (offset_x < 0 || offset_z < 0) {
                            ux = -ux;
                            uz = -uz;
                        }
                        offset_x = ux * speed;
                        offset_z = uz * speed;
                    }
                }
                level.sendParticles(type, x, center.y, z, 0, offset_x, offset.y, offset_z, speed);
            }
        }

        /**
         * 在生物眼前生成矩形线框粒子特效
         *
         * @param entity 施法者实体（用于获取位置和朝向）
         * @param type   粒子类型
         * @param width  宽度
         * @param height 高度
         * @param depth  深度
         * @since 1.1.10-beta-0.3
         */
        public static void spawnRectangleBorder(Entity entity, ParticleOptions type, double width, double height, double depth) {
            Level level = entity.getCommandSenderWorld();
            if (level instanceof ServerLevel serverLevel) {
                Vec3 forward = entity.getLookAngle();
                Vec3 worldUp = new Vec3(0, 1, 0);
                Vec3 right = forward.cross(worldUp);
                if (right.lengthSqr() < 1e-8) {
                    right = new Vec3(1, 0, 0);
                } else {
                    right = right.normalize();
                }
                Vec3 up = right.cross(forward).normalize();
                Vec3 eyePos = entity.getEyePosition();
                double hw = width / 2.0;
                double hh = height / 2.0;
                Vec3[] cornersLocal = {
                        new Vec3(hw, hh, 0), new Vec3(-hw, hh, 0), new Vec3(-hw, -hh, 0), new Vec3(hw, -hh, 0),
                        new Vec3(hw, hh, depth), new Vec3(-hw, hh, depth), new Vec3(-hw, -hh, depth), new Vec3(hw, -hh, depth)
                };
                Vec3[] cornersWorld = new Vec3[8];
                for (int i = 0; i < 8; i++) {
                    Vec3 local = cornersLocal[i];
                    cornersWorld[i] = eyePos
                            .add(right.scale(local.x))
                            .add(up.scale(local.y))
                            .add(forward.scale(local.z));
                }
                int[][] edges = {
                        {0, 1}, {1, 2}, {2, 3}, {3, 0},
                        {4, 5}, {5, 6}, {6, 7}, {7, 4},
                        {0, 4}, {1, 5}, {2, 6}, {3, 7}
                };

                double stepSize = 0.4;
                for (int[] edge : edges) {
                    Vec3 start = cornersWorld[edge[0]];
                    Vec3 end = cornersWorld[edge[1]];
                    Vec3 dir = end.subtract(start);
                    double length = dir.length();
                    if (length < 0.01) continue;
                    for (double t = 0; t <= length; t += stepSize) {
                        Vec3 pos = start.add(dir.scale(t / length));
                        serverLevel.sendParticles(type, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
                    }
                }
            }
        }
    }

    public static boolean isCurrentTool(@NotNull ItemStack itemstack, @NotNull BlockState state) {
        return (itemstack.is(ItemTags.AXES) && state.is(BlockTags.MINEABLE_WITH_AXE))
                || (itemstack.is(ItemTags.PICKAXES) && state.is(BlockTags.MINEABLE_WITH_PICKAXE))
                || (itemstack.is(ItemTags.SHOVELS) && state.is(BlockTags.MINEABLE_WITH_SHOVEL))
                || (itemstack.is(ItemTags.HOES) && state.is(BlockTags.MINEABLE_WITH_HOE));
    }


    public static class CuriosAPI {
        public static void getCurios(LivingEntity livingEntity, Item CuriosItem, Function.Function_Operation<ItemStack, LivingEntity> itemStackLivingEntityFunctionOpreation) {
            CuriosApi.getCuriosInventory(livingEntity).ifPresent(inventory -> inventory.findCurios(stack ->
                    stack.is(CuriosItem)
            ).forEach(stack -> itemStackLivingEntityFunctionOpreation.run(stack.stack(), livingEntity)));
        }

        public static ItemStack getCuriosForOne(LivingEntity livingEntity, Item CuriosItem) {
            CuriosApi.getCuriosInventory(livingEntity).ifPresent(inventory -> inventory.findFirstCurio(CuriosItem)
            );

            var handler = CuriosApi.getCuriosInventory(livingEntity);
            if (handler.isPresent()) {
                var slotResult = handler.get().findFirstCurio(CuriosItem);
                if (slotResult.isPresent()) return slotResult.get().stack();
            }
            return ItemStack.EMPTY;
        }

        public static boolean hasCurios(LivingEntity livingEntity, Item CuriosItem) {
            Optional<ICuriosItemHandler> curiosItemHandler = CuriosApi.getCuriosInventory(livingEntity);
            if (curiosItemHandler.isPresent()) {
                ICuriosItemHandler handler = curiosItemHandler.get();
                return !handler.findCurios(CuriosItem).isEmpty();
            }
            return false;
        }
    }
}
