package me.m56738.easyarmorstands.paper.config;

import me.m56738.easyarmorstands.message.MessageStyle;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaperConfigLoaderTest {
    @TempDir
    Path tempDir;

    private PaperConfigLoader createLoader() {
        return createLoader("1.2.3");
    }

    private PaperConfigLoader createLoader(String version) {
        return new PaperConfigLoader(
                tempDir,
                PaperConfigLoader.class.getClassLoader(),
                ComponentLogger.logger("PaperConfigLoaderTest"),
                version);
    }

    @Test
    void loadsDefaultConfigAndWritesFile() {
        PaperConfig config = createLoader().load();

        assertTrue(Files.exists(tempDir.resolve("config.yml")));
        assertTrue(config.updateCheckEnabled);
        assertFalse(config.allowNonPersistent);
        assertFalse(config.common.allowPlayers);
        assertEquals(128, config.common.selection.discoveryLimit);
        assertEquals(Key.key("blaze_rod"), config.common.tool.type);
        assertFalse(config.common.limits.displayEntity.enabled);
        assertEquals(-16.0, config.common.limits.displayEntity.min);
        assertEquals(16.0, config.common.limits.displayEntity.max);
        assertEquals("<red><message>", config.common.message.format.get(MessageStyle.ERROR));
        assertTrue(config.integration("Lands").getBoolean("enabled"));
        assertEquals("Edit entities", config.integration("Lands").getString("flag.display-name"));
        assertEquals("armor_stand", config.integration("Lands").getString("flag.icon.type"));

        YamlConfiguration saved = YamlConfiguration.loadConfiguration(tempDir.resolve("config.yml").toFile());
        assertFalse(saved.contains("_version"));
    }

    @Test
    void parsesLegacyInfinity() throws Exception {
        String legacyYaml = """
                # Custom user header
                _version:
                  config: 5
                  game: 1.21.3
                editor:
                  allow-players: true
                  input-hints:
                    enabled: false
                    format: '  [<key>] <input>'
                  tool:
                    name: <gold><lang:easyarmorstands.tool-name>
                    custom-model-data: 42
                    type: stick
                limits:
                  display-entity:
                    min-scale: -Infinity
                    max-scale: Infinity
                """;
        Files.writeString(tempDir.resolve("config.yml"), legacyYaml, StandardCharsets.UTF_8);

        PaperConfig config = createLoader().load();
        assertTrue(config.common.allowPlayers);
        assertFalse(config.common.inputHints);
        assertEquals(Key.key("stick"), config.common.tool.type);
        assertFalse(config.common.limits.displayEntity.enabled);
        assertEquals(-16.0, config.common.limits.displayEntity.min);
        assertEquals(16.0, config.common.limits.displayEntity.max);

        String saved = Files.readString(tempDir.resolve("config.yml"), StandardCharsets.UTF_8);
        assertTrue(saved.contains("centered-pivot: true"));

        YamlConfiguration savedYaml = YamlConfiguration.loadConfiguration(tempDir.resolve("config.yml").toFile());
        assertFalse(savedYaml.contains("_version"));
        assertFalse(savedYaml.contains("editor"));
        assertFalse(savedYaml.contains("tool.name"));
        assertFalse(savedYaml.contains("tool.custom-model-data"));
        assertFalse(savedYaml.contains("limits.display-entity.min-scale"));
        assertFalse(savedYaml.contains("limits.display-entity.max-scale"));
        assertEquals("stick", savedYaml.getString("tool.type"));

        // Reloading the already-migrated config without _version must preserve everything cleanly
        PaperConfig reloaded = createLoader().load();
        assertTrue(reloaded.common.allowPlayers);
        assertFalse(reloaded.common.inputHints);
        assertEquals(Key.key("stick"), reloaded.common.tool.type);
    }

    @Test
    void replacesCommentsWithDescriptions() throws Exception {
        Path file = tempDir.resolve("config.yml");
        Files.writeString(file, """
                # Old header

                # Old comment
                allow-non-persistent: true # Old inline comment
                # Old section comment
                selection:
                  # Old nested comment
                  range: 12.0
                """, StandardCharsets.UTF_8);

        createLoader().load();

        String saved = Files.readString(file, StandardCharsets.UTF_8);
        assertFalse(saved.contains("Old"));
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file.toFile());
        assertTrue(yaml.getBoolean("allow-non-persistent"));
        assertEquals(12.0, yaml.getDouble("selection.range"));
        for (String path : yaml.getKeys(true)) {
            if (!yaml.isConfigurationSection(path) && !path.startsWith("message.format.")) {
                assertFalse(yaml.getComments(path).isEmpty(), path);
            }
        }

        createLoader().load();
        assertEquals(saved, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void linksToDocsOfVersion() throws Exception {
        Path file = tempDir.resolve("config.yml");

        createLoader("1.2.3-SNAPSHOT").load();
        assertTrue(Files.readString(file, StandardCharsets.UTF_8).contains("/blob/main/docs/configuration.md"));

        createLoader("1.2.3").load();
        assertTrue(Files.readString(file, StandardCharsets.UTF_8).contains("/blob/v1.2.3/docs/configuration.md"));
    }

    @Test
    void migratesCustomLegacyDisplayEntityScaleLimits() throws Exception {
        String legacyYaml = """
                _version:
                  config: 6
                  game: 1.21.3
                limits:
                  display-entity:
                    min-scale: -4.0
                    max-scale: 8.0
                """;
        Files.writeString(tempDir.resolve("config.yml"), legacyYaml, StandardCharsets.UTF_8);

        PaperConfig config = createLoader().load();
        assertTrue(config.common.limits.displayEntity.enabled);
        assertEquals(-4.0, config.common.limits.displayEntity.min);
        assertEquals(8.0, config.common.limits.displayEntity.max);

        YamlConfiguration savedYaml = YamlConfiguration.loadConfiguration(tempDir.resolve("config.yml").toFile());
        assertFalse(savedYaml.contains("_version"));
    }

    @Test
    void migratesLegacyConfigVersions() throws Exception {
        String oldYaml = """
                update-check: false
                editor-range: 32.0
                editor-selection-limit: 12
                editor-selection-distance: 48.0
                editor-button-limit: 50
                interpolation-ticks: 4
                """;
        Files.writeString(tempDir.resolve("config.yml"), oldYaml, StandardCharsets.UTF_8);

        PaperConfig config = createLoader().load();
        assertFalse(config.updateCheckEnabled);
        assertEquals(12, config.common.selection.multiple.limit);
        assertEquals(48.0, config.common.selection.multiple.range);
        assertEquals(50, config.common.selection.discoveryLimit);

        YamlConfiguration saved = YamlConfiguration.loadConfiguration(tempDir.resolve("config.yml").toFile());
        assertFalse(saved.contains("_version"));
        assertFalse(saved.contains("interpolation-ticks"));
        assertFalse(saved.contains("editor"));
        assertFalse(saved.contains("limits.entity"));
        assertEquals(12, saved.getInt("selection.multiple.limit"));
        assertEquals(48.0, saved.getDouble("selection.multiple.range"));
        assertEquals(50, saved.getInt("selection.discovery-limit"));
    }

    @Test
    void deletesUnknownKeysWhilePreservingOptionalKeys() throws Exception {
        String yaml = """
                unknown-root: true
                selection:
                  range: 12.0
                  unknown-nested: 123
                tool:
                  type: stick
                  item-model: example:wand
                  legacy-key: foo
                limits:
                  entity:
                    min-scale: 0.5
                integration:
                  Towny:
                    enabled: true
                    allow-wilderness: true
                  Lands:
                    enabled: true
                    flag:
                      icon:
                        type: armor_stand
                        item-model: example:flag
                        extra: nope
                  RemovedPlugin:
                    enabled: true
                update-check:
                  enabled: false
                  unused: 1
                """;
        Files.writeString(tempDir.resolve("config.yml"), yaml, StandardCharsets.UTF_8);

        PaperConfig config = createLoader().load();
        assertEquals(12.0, config.common.selection.range);
        assertEquals(Key.key("stick"), config.common.tool.type);
        assertEquals(Key.key("example", "wand"), config.common.tool.itemModel);
        assertFalse(config.updateCheckEnabled);

        YamlConfiguration saved = YamlConfiguration.loadConfiguration(tempDir.resolve("config.yml").toFile());
        assertFalse(saved.contains("unknown-root"));
        assertFalse(saved.contains("selection.unknown-nested"));
        assertFalse(saved.contains("tool.legacy-key"));
        assertFalse(saved.contains("limits.entity"));
        assertFalse(saved.contains("integration.Towny.allow-wilderness"));
        assertFalse(saved.contains("integration.Lands.flag.icon.extra"));
        assertFalse(saved.contains("integration.RemovedPlugin"));
        assertFalse(saved.contains("update-check.unused"));

        assertEquals("example:wand", saved.getString("tool.item-model"));
        assertEquals("example:flag", saved.getString("integration.Lands.flag.icon.item-model"));
    }
}
