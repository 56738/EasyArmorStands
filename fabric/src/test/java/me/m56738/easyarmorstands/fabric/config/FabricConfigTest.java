package me.m56738.easyarmorstands.fabric.config;

import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.message.MessageStyle;
import net.kyori.adventure.key.Key;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FabricConfigTest {
    @TempDir
    Path tempDir;

    @Test
    void writesDefaultsAndRoundTripsCustomValues() throws Exception {
        Path configPath = tempDir.resolve("easyarmorstands.json");
        FabricConfigManager manager = new FabricConfigManager(configPath);

        EasConfig defaults = manager.load();
        assertTrue(Files.exists(configPath));
        assertFalse(defaults.allowPlayers);
        assertEquals(128, defaults.selection.discoveryLimit);
        assertFalse(defaults.limits.displayEntity.enabled);
        assertEquals(-16.0, defaults.limits.displayEntity.min);
        assertEquals(16.0, defaults.limits.displayEntity.max);

        String defaultJson = Files.readString(configPath, StandardCharsets.UTF_8);
        assertTrue(defaultJson.contains("\"blaze_rod\""));

        AtomicInteger reloads = new AtomicInteger();
        manager.setReloadListener(reloads::incrementAndGet);

        defaults.allowPlayers = true;
        defaults.selection.discoveryLimit = 64;
        defaults.tool.type = Key.key("stick");
        defaults.tool.itemModel = Key.key("example", "wand");
        defaults.limits.displayEntity.enabled = true;
        defaults.limits.displayEntity.min = -4.0;
        defaults.limits.displayEntity.max = 8.0;
        defaults.message.format.put(MessageStyle.ERROR, "<dark_red><message>");
        manager.save(defaults);

        assertEquals(1, reloads.get());

        FabricConfigManager reloadedManager = new FabricConfigManager(configPath);
        EasConfig reloaded = reloadedManager.load();
        assertTrue(reloaded.allowPlayers);
        assertEquals(64, reloaded.selection.discoveryLimit);
        assertEquals(Key.key("stick"), reloaded.tool.type);
        assertEquals(Key.key("example", "wand"), reloaded.tool.itemModel);
        assertTrue(reloaded.limits.displayEntity.enabled);
        assertEquals(-4.0, reloaded.limits.displayEntity.min);
        assertEquals(8.0, reloaded.limits.displayEntity.max);
        assertEquals("<dark_red><message>", reloaded.message.format.get(MessageStyle.ERROR));
        assertEquals("<green><message>", reloaded.message.format.get(MessageStyle.SUCCESS));
    }

    @Test
    void partialJsonFallsBackToDefaults() throws Exception {
        Path configPath = tempDir.resolve("easyarmorstands.json");
        Files.writeString(configPath, "{\"allow-players\": true}\n", StandardCharsets.UTF_8);

        FabricConfigManager manager = new FabricConfigManager(configPath);
        EasConfig loaded = manager.load();
        assertTrue(loaded.allowPlayers);
        assertEquals(128, loaded.selection.discoveryLimit);
        assertFalse(loaded.limits.displayEntity.enabled);
        assertEquals(16.0, loaded.limits.displayEntity.max);
    }
}
