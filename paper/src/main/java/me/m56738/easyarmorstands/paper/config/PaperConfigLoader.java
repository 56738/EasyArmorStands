package me.m56738.easyarmorstands.paper.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;
import me.m56738.easyarmorstands.config.ItemConfig;
import me.m56738.easyarmorstands.config.schema.ConfigNode;
import me.m56738.easyarmorstands.config.schema.ConfigSection;
import me.m56738.easyarmorstands.config.schema.EasConfigSchema;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.ServiceLoader;

public class PaperConfigLoader {
    public static final String INTEGRATIONS = "integration";

    private static final String FILE_NAME = "config.yml";
    private static final String MESSAGES_PATH = "assets/easyarmorstands/lang/en_us.json";

    private final Path dataFolder;
    private final ClassLoader classLoader;
    private final ComponentLogger logger;
    private final String version;

    public PaperConfigLoader(Path dataFolder, ClassLoader classLoader, ComponentLogger logger, String version) {
        this.dataFolder = dataFolder;
        this.classLoader = classLoader;
        this.logger = logger;
        this.version = version;
    }

    public PaperConfig load() {
        Path configPath = dataFolder.resolve(FILE_NAME);
        File configFile = configPath.toFile();

        YamlConfiguration yaml = new YamlConfiguration();
        boolean shouldSave = true;
        if (Files.exists(configPath)) {
            try {
                yaml.load(configFile);
                PaperConfigMigrator.migrate(yaml);
            } catch (IOException | InvalidConfigurationException e) {
                logger.error("Failed to load {}: {}", FILE_NAME, e.getMessage());
                yaml = new YamlConfiguration();
                shouldSave = false;
            }
        }

        addDefaults(yaml);
        if (shouldSave) {
            save(yaml, configFile);
        }

        return parse(yaml);
    }

    public PaperConfig parse(YamlConfiguration yaml) {
        PaperConfig paperConfig = new PaperConfig();
        paperConfig.allowNonPersistent = yaml.getBoolean("allow-non-persistent", paperConfig.allowNonPersistent);
        readSection(yaml, EasConfigSchema.ROOT, paperConfig.common);

        ConfigurationSection integrations = yaml.getConfigurationSection(INTEGRATIONS);
        if (integrations != null) {
            paperConfig.integrations = integrations;
        }

        paperConfig.updateCheckEnabled = yaml.getBoolean("update-check.enabled", paperConfig.updateCheckEnabled);
        return paperConfig;
    }

    private <T> void readSection(ConfigurationSection yaml, ConfigSection<T> section, T target) {
        for (ConfigNode<T> node : section.children()) {
            String key = node.key();
            switch (node) {
                case ConfigNode.BooleanValue<T> opt ->
                        opt.setter().accept(target, yaml.getBoolean(key, opt.getter().test(target)));
                case ConfigNode.IntValue<T> opt ->
                        opt.setter().accept(target, yaml.getInt(key, opt.getter().applyAsInt(target)));
                case ConfigNode.DoubleValue<T> opt ->
                        opt.setter().accept(target, yaml.getDouble(key, opt.getter().applyAsDouble(target)));
                case ConfigNode.StringValue<T> opt -> {
                    String value = yaml.getString(key);
                    if (value != null) {
                        opt.setter().accept(target, value);
                    }
                }
                case ConfigNode.ItemKey<T> opt -> {
                    String raw = yaml.getString(key);
                    if (raw != null) {
                        Key parsed = parseKey(raw);
                        opt.setter().accept(target, parsed != null ? parsed : ItemTypeKeys.AIR);
                    }
                }
                case ConfigNode.OptionalKey<T> opt -> {
                    String raw = yaml.getString(key);
                    if (raw != null) {
                        opt.setter().accept(target, parseKey(raw));
                    }
                }
                case ConfigNode.Section<T, ?> opt -> readSubsection(yaml, opt, target);
            }
        }
    }

    private <T, S> void readSubsection(ConfigurationSection yaml, ConfigNode.Section<T, S> opt, T target) {
        ConfigurationSection sub = yaml.getConfigurationSection(opt.key());
        if (sub != null) {
            readSection(sub, opt.section(), opt.getter().apply(target));
        }
    }

    public ItemConfig parseItem(ConfigurationSection section, ItemConfig defaults) {
        ItemConfig result = new ItemConfig();
        String typeRaw = section.getString("type");
        if (typeRaw != null) {
            Key parsed = parseKey(typeRaw);
            result.type = parsed != null ? parsed : ItemTypeKeys.AIR;
        } else {
            result.type = defaults.type;
        }
        String itemModelRaw = section.getString("item-model");
        if (itemModelRaw != null) {
            result.itemModel = parseKey(itemModelRaw);
        } else {
            result.itemModel = defaults.itemModel;
        }
        return result;
    }

    private @Nullable Key parseKey(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Key.key(trimmed);
        } catch (InvalidKeyException e) {
            logger.warn("Invalid key in configuration: {}", raw);
            return null;
        }
    }

    private String getGitRef() {
        // Snapshots are not tagged
        return version.endsWith("-SNAPSHOT") ? "main" : "v" + version;
    }

    private void addDefaults(YamlConfiguration yaml) {
        yaml.options().setHeader(List.of(
                "EasyArmorStands configuration",
                "https://github.com/56738/EasyArmorStands/blob/" + getGitRef() + "/docs/configuration.md"
        ));

        Configuration defaults = createDefaults();
        yaml.setDefaults(defaults);
        pruneUnknownKeys(yaml, defaults);
        yaml.options().copyDefaults(true);

        for (String path : defaults.getKeys(true)) {
            // Comments can only be set on existing values
            if (!yaml.contains(path, true)) {
                if (defaults.isConfigurationSection(path)) {
                    yaml.createSection(path);
                } else {
                    yaml.set(path, defaults.get(path));
                }
            }
            yaml.setComments(path, defaults.getComments(path));
            yaml.setInlineComments(path, List.of());
        }
    }

    /**
     * Creates the default configuration. The comments are also used to generate the documentation.
     */
    public Configuration createDefaults() {
        Configuration config = new MemoryConfiguration();
        PaperConfig defaults = new PaperConfig();

        config.set("allow-non-persistent", defaults.allowNonPersistent);
        config.setComments("allow-non-persistent", List.of("Allow selecting entities which aren't saved to disk."));

        addSectionDefaults(config, "", EasConfigSchema.ROOT, defaults.common);
        addDescriptions(config, "", EasConfigSchema.ROOT, loadMessages());
        config.setComments("limits.display-entity", List.of("Limits for the scale of display entities."));
        config.setComments("message.format", List.of("MiniMessage formats for the different types of messages."));

        List<PaperAddonFactory> factories = new ArrayList<>();
        for (PaperAddonFactory factory : ServiceLoader.load(PaperAddonFactory.class, classLoader)) {
            factories.add(factory);
        }
        factories.sort(Comparator.comparing(PaperAddonFactory::name));
        ConfigurationSection integrations = config.createSection(INTEGRATIONS);
        for (PaperAddonFactory factory : factories) {
            ConfigurationSection integration = integrations.createSection(factory.name());
            integration.set("enabled", true);
            integration.setComments("enabled", List.of("Enable the integration if the plugin is installed."));
            factory.configureDefaults(integration);
        }

        config.set("update-check.enabled", defaults.updateCheckEnabled);
        config.setComments("update-check.enabled", List.of(
                "Periodically check for updates and notify players with the `" + Permissions.UPDATE_NOTIFY + "` permission.",
                "Updates are not installed automatically."));
        return config;
    }

    private static void pruneUnknownKeys(ConfigurationSection yaml, @Nullable ConfigurationSection defaults) {
        if (defaults == null) {
            return;
        }
        for (String key : yaml.getKeys(false)) {
            if (!defaults.contains(key)) {
                yaml.set(key, null);
            } else {
                ConfigurationSection childYaml = yaml.getConfigurationSection(key);
                if (childYaml != null) {
                    pruneUnknownKeys(childYaml, defaults.getConfigurationSection(key));
                }
            }
        }
    }

    private <T> void addSectionDefaults(ConfigurationSection config, String prefix, ConfigSection<T> section, T value) {
        for (ConfigNode<T> node : section.children()) {
            String path = prefix.isEmpty() ? node.key() : prefix + "." + node.key();
            switch (node) {
                case ConfigNode.BooleanValue<T> opt -> config.set(path, opt.getter().test(value));
                case ConfigNode.IntValue<T> opt -> config.set(path, opt.getter().applyAsInt(value));
                case ConfigNode.DoubleValue<T> opt -> config.set(path, opt.getter().applyAsDouble(value));
                case ConfigNode.StringValue<T> opt -> config.set(path, opt.getter().apply(value));
                case ConfigNode.ItemKey<T> opt -> config.set(path, opt.getter().apply(value).asMinimalString());
                case ConfigNode.OptionalKey<T> opt -> {
                    Key key = opt.getter().apply(value);
                    config.set(path, key != null ? key.asMinimalString() : "");
                }
                case ConfigNode.Section<T, ?> opt -> addSubsectionDefaults(config, path, opt, value);
            }
        }
    }

    private static void addDescriptions(ConfigurationSection config, String prefix, ConfigSection<?> section, JsonObject messages) {
        for (ConfigNode<?> node : section.children()) {
            String path = prefix + node.key();
            if (node instanceof ConfigNode.Section<?, ?> subsection) {
                addDescriptions(config, path + ".", subsection.section(), messages);
                continue;
            }
            JsonElement description = messages.get("easyarmorstands.configuration." + node.resolveTranslationKey(path) + ".tooltip");
            if (description != null) {
                config.setComments(path, List.of(description.getAsString()));
            }
        }
    }

    private JsonObject loadMessages() {
        try (InputStream stream = Objects.requireNonNull(classLoader.getResourceAsStream(MESSAGES_PATH), MESSAGES_PATH);
             Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private <T, S> void addSubsectionDefaults(ConfigurationSection config, String path, ConfigNode.Section<T, S> opt, T value) {
        addSectionDefaults(config, path, opt.section(), opt.getter().apply(value));
    }

    private void save(YamlConfiguration yaml, File file) {
        try {
            Path parent = file.toPath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            yaml.save(file);
        } catch (IOException e) {
            logger.error("Failed to save {}", FILE_NAME, e);
        }
    }
}
