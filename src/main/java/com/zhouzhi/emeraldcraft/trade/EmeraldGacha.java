package com.zhouzhi.emeraldcraft.trade;

import com.zhouzhi.emeraldcraft.init.ModItems;
import com.zhouzhi.emeraldcraft.procedures.compress.SimpleUse;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class EmeraldGacha {
    public enum Tier {
        COMMON, UNCOMMON, RARE, EPIC
    }

    public record Lot(ItemStack stack, Tier tier) {
    }

    private EmeraldGacha() {
    }

    public static Lot roll(ServerLevel level, RandomSource random) {
        return roll(level, random, Tier.COMMON);
    }

    public static Lot rollAuction(ServerLevel level, RandomSource random) {
        return roll(level, random, Tier.UNCOMMON);
    }

    public static Lot roll(ServerLevel level, RandomSource random, Tier minimum) {
        Tier tier = pickTier(random, minimum);
        ItemStack stack = switch (tier) {
            case COMMON -> switch (random.nextInt(3)) {
                case 0 -> new ItemStack(Items.EMERALD, 8 + random.nextInt(9));
                case 1 -> new ItemStack(ModItems.EMERALD_TOKEN.get(), 1 + random.nextInt(4));
                default -> new ItemStack(Items.DIAMOND, 1 + random.nextInt(3));
            };
            case UNCOMMON -> switch (random.nextInt(2)) {
                case 0 -> new ItemStack(ModItems.REFINED_EMERALD.get(), 2 + random.nextInt(5));
                default -> new ItemStack(Items.NETHERITE_SCRAP, 1 + random.nextInt(2));
            };
            case RARE -> switch (random.nextInt(3)) {
                case 0 -> new ItemStack(ModItems.REFINED_EMERALD_T_2.get(), 1 + random.nextInt(2));
                case 1 -> new ItemStack(ModItems.CONFLICT_FRAGMENT.get(), 1 + random.nextInt(2));
                default -> new ItemStack(ModItems.EMERALD_UPGRADE_CORE.get(), 1);
            };
            case EPIC -> random.nextInt(4) == 0
                    ? new ItemStack(ModItems.REFINED_EMERALD_T_3.get(), 1)
                    : new ItemStack(randomGem(random), 1);
        };
        return new Lot(stack, tier);
    }

    private static Tier pickTier(RandomSource random, Tier minimum) {
        int roll = random.nextInt(100);
        Tier tier;
        if (roll < 3) {
            tier = Tier.EPIC;
        } else if (roll < 15) {
            tier = Tier.RARE;
        } else if (roll < 40) {
            tier = Tier.UNCOMMON;
        } else {
            tier = Tier.COMMON;
        }
        if (tier.ordinal() < minimum.ordinal()) {
            tier = minimum;
        }
        return tier;
    }

    private static Item[] NEW_GEMS;

    private static Item randomGem(RandomSource random) {
        if (NEW_GEMS == null) {
            NEW_GEMS = new Item[]{
                    ModItems.LEDGER_EMERALD.get(),
                    ModItems.BROKER_EMERALD.get(),
                    ModItems.AUCTION_EMERALD.get(),
                    ModItems.VEIN_EMERALD.get(),
                    ModItems.HARVEST_EMERALD.get(),
                    ModItems.FROST_EMERALD.get(),
                    ModItems.THUNDER_EMERALD.get(),
                    ModItems.WAYFARER_EMERALD.get(),
                    ModItems.ECHO_EMERALD.get(),
                    ModItems.ARCHITECT_EMERALD.get(),
                    ModItems.PATTERN_EMERALD.get(),
                    ModItems.PASSAGE_EMERALD.get()
            };
        }
        return NEW_GEMS[random.nextInt(NEW_GEMS.length)];
    }

    public static int basePrice(Tier tier) {
        return switch (tier) {
            case COMMON -> 4;
            case UNCOMMON -> 6;
            case RARE -> 18;
            case EPIC -> 40;
        };
    }

    public static int step(int price) {
        return Math.max(1, (int) Math.ceil(price * 0.15D));
    }

    public static boolean payEmeralds(Player player, int count) {
        if (count <= 0) return true;
        if (player.getAbilities().instabuild) return true;
        Inventory inventory = player.getInventory();
        int have = countEmeralds(inventory);
        if (have < count) return false;
        int left = count;
        left = take(inventory.items, left);
        left = take(inventory.offhand, left);
        return left <= 0;
    }

    private static int countEmeralds(Inventory inventory) {
        int count = 0;
        for (ItemStack stack : inventory.items) {
            if (stack.is(Items.EMERALD)) count += stack.getCount();
        }
        for (ItemStack stack : inventory.offhand) {
            if (stack.is(Items.EMERALD)) count += stack.getCount();
        }
        return count;
    }

    private static int take(net.minecraft.core.NonNullList<ItemStack> stacks, int left) {
        for (ItemStack stack : stacks) {
            if (left <= 0) break;
            if (!stack.is(Items.EMERALD)) continue;
            int amount = Math.min(left, stack.getCount());
            stack.shrink(amount);
            left -= amount;
        }
        return left;
    }

    public static void give(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemStack rest = stack.copy();
        player.addItem(rest);
        if (!rest.isEmpty()) {
            player.drop(rest, false);
        }
    }

    public static void giveEmeralds(Player player, int count) {
        if (count <= 0) return;
        give(player, new ItemStack(Items.EMERALD, count));
    }

    public static void showResult(Player player, Lot lot) {
        ChatFormatting color = switch (lot.tier()) {
            case COMMON -> ChatFormatting.WHITE;
            case UNCOMMON -> ChatFormatting.GREEN;
            case RARE -> ChatFormatting.AQUA;
            case EPIC -> ChatFormatting.LIGHT_PURPLE;
        };
        SimpleUse.Message.send(player, Component.translatable(
                "message.emeraldcraft.gacha_result",
                lot.stack().getHoverName(),
                lot.stack().getCount()
        ).withStyle(color), true);
    }

    public static void showSummary(Player player, List<Lot> lots) {
        if (lots.isEmpty()) return;
        ChatFormatting color = lots.stream().anyMatch(lot -> lot.tier() == Tier.EPIC)
                ? ChatFormatting.LIGHT_PURPLE
                : lots.stream().anyMatch(lot -> lot.tier() == Tier.RARE)
                ? ChatFormatting.AQUA
                : ChatFormatting.WHITE;
        MutableComponent text = Component.empty();
        for (int i = 0; i < lots.size(); i++) {
            Lot lot = lots.get(i);
            if (i > 0) text.append(Component.literal("、"));
            text.append(Component.literal(lot.stack().getHoverName().getString() + "×" + lot.stack().getCount()));
        }
        SimpleUse.Message.send(player, Component.translatable("message.emeraldcraft.gacha_summary", text).withStyle(color), false);
    }

    public static void playEffect(Player player, ServerLevel level, boolean big) {
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                big ? 40 : 16, 0.6D, 0.8D, 0.6D, 0.25D);
        level.sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                big ? 24 : 8, 0.5D, 0.7D, 0.5D, 0.1D);
        if (big) {
            level.sendParticles(ParticleTypes.FIREWORK,
                    player.getX(), player.getY() + 1.4D, player.getZ(),
                    20, 0.5D, 0.5D, 0.5D, 0.15D);
        }
        level.playSound(null, player.blockPosition(),
                big ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
