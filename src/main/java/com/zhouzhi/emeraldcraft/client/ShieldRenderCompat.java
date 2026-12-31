package com.zhouzhi.emeraldcraft.client;

import com.zhouzhi.emeraldcraft.EmeraldCraft;
import com.zhouzhi.emeraldcraft.init.CompatConfig;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class ShieldRenderCompat {
    private static long lastConfigRead;
    private static String punchyConfigText = "";
    private static boolean punchyConfigFound;

    private ShieldRenderCompat() {
    }

    public static boolean externalHandlesBlockingRender(Item item) {
        if (ModList.get().isLoaded("epicfight") && CompatConfig.EPICFIGHT_RESPECT_SHIELD.get()) {
            return true;
        }
        return ModList.get().isLoaded("punchy") && CompatConfig.PUNCHY_RESPECT.get() && punchyHandles(item);
    }

    private static boolean punchyHandles(Item item) {
        try {
            Class<?> config = Class.forName("punchy.config.PunchyConfig");
            java.lang.reflect.Method blacklisted = config.getMethod("isItemBlacklisted", net.minecraft.world.item.ItemStack.class);
            Object result = blacklisted.invoke(null, new net.minecraft.world.item.ItemStack(item));
            if (result instanceof Boolean flag) {
                return !flag;
            }
        } catch (Throwable ignored) {
        }
        refreshPunchyConfig();
        if (!punchyConfigFound) {
            return false;
        }
        String lower = punchyConfigText.toLowerCase(Locale.ROOT);
        boolean globallyDisabled = lower.matches("(?s).*\\b(enabled|enable|render(Shield|Shields|shield|shields)?)\\s*=\\s*false\\b.*");
        if (globallyDisabled) {
            return false;
        }
        String path = item.builtInRegistryHolder().key().location().getPath();
        if (lower.contains("emeraldcraft")) {
            return false;
        }
        if (lower.contains(path) || lower.contains("void_emerald") || lower.contains("oblivion_emerald")) {
            return false;
        }
        return true;
    }

    private static void refreshPunchyConfig() {
        long now = System.currentTimeMillis();
        if (now - lastConfigRead < 5000L) {
            return;
        }
        lastConfigRead = now;
        punchyConfigFound = false;
        punchyConfigText = "";
        try {
            Path configDir = FMLPaths.CONFIGDIR.get();
            if (!Files.isDirectory(configDir)) {
                return;
            }
            List<Path> files = new ArrayList<>();
            try (Stream<Path> stream = Files.walk(configDir, 2)) {
                stream.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).contains("punchy"))
                        .filter(path -> {
                            String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
                            return name.endsWith(".toml") || name.endsWith(".json") || name.endsWith(".cfg")
                                    || name.endsWith(".properties") || name.endsWith(".json5");
                        })
                        .forEach(files::add);
            }
            if (files.isEmpty()) {
                return;
            }
            StringBuilder builder = new StringBuilder();
            for (Path file : files) {
                builder.append(Files.readString(file, StandardCharsets.UTF_8)).append('\n');
            }
            punchyConfigText = builder.toString();
            punchyConfigFound = true;
        } catch (Exception exception) {
            EmeraldCraft.LOGGER.warn("[compat/punchy] Could not read Punchy config, keeping custom shield re-render: {}", exception.getMessage());
        }
    }
}
