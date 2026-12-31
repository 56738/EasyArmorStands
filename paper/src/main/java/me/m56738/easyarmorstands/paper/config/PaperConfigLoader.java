package me.m56738.easyarmorstands.paper.config;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;
import me.m56738.easyarmorstands.config.ItemConfig;
import me.m56738.easyarmorstands.config.schema.ConfigNode;
import me.m56738.easyarmorstands.config.schema.ConfigSection;
import me.m56738.easyarmorstands.config.schema.EasConfigSchema;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;

public class PaperConfigLoader {
    private static final String FILE_NAME = "config.yml";

    private final Path dataFolder;
    private final ClassLoader classLoader;
    private final ComponentLogger logger;

    public PaperConfigLoader(Path dataFolder, ClassLoader classLoader, ComponentLogger logger) {
        this.dataFolder = dataFolder;
        this.classLoader = classLoader;
        this.logger = logger;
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

        ConfigurationSection integrations = yaml.getConfigurationSection("integration");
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

    private void addDefaults(YamlConfiguration yaml) {
        yaml.options().setHeader(List.of(
                "EasyArmorStands configuration",
                "https://github.com/56738/EasyArmorStands/wiki/Configuration"
        ));

        PaperConfig defaults = new PaperConfig();

        yaml.addDefault("allow-non-persistent", defaults.allowNonPersistent);
        addSectionDefaults(yaml, "", EasConfigSchema.ROOT, defaults.common);

        List<PaperAddonFactory> factories = new ArrayList<>();
        for (PaperAddonFactory factory : ServiceLoader.load(PaperAddonFactory.class, classLoader)) {
            factories.add(factory);
        }
        factories.sort(Comparator.comparing(PaperAddonFactory::name));
        for (PaperAddonFactory factory : factories) {
            String prefix = "integration." + factory.name();
            yaml.addDefault(prefix + ".enabled", true);
            Configuration defaultsRoot = yaml.getDefaults();
            if (defaultsRoot != null) {
                ConfigurationSection section = defaultsRoot.getConfigurationSection(prefix);
                if (section != null) {
                    factory.configureDefaults(section);
                }
            }
        }

        yaml.addDefault("update-check.enabled", defaults.updateCheckEnabled);
        pruneUnknownKeys(yaml, yaml.getDefaults());
        yaml.options().copyDefaults(true);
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

    private <T> void addSectionDefaults(YamlConfiguration yaml, String prefix, ConfigSection<T> section, T value) {
        for (ConfigNode<T> node : section.children()) {
            String path = prefix.isEmpty() ? node.key() : prefix + "." + node.key();
            switch (node) {
                case ConfigNode.BooleanValue<T> opt -> yaml.addDefault(path, opt.getter().test(value));
                case ConfigNode.IntValue<T> opt -> yaml.addDefault(path, opt.getter().applyAsInt(value));
                case ConfigNode.DoubleValue<T> opt -> yaml.addDefault(path, opt.getter().applyAsDouble(value));
                case ConfigNode.StringValue<T> opt -> yaml.addDefault(path, opt.getter().apply(value));
                case ConfigNode.ItemKey<T> opt -> yaml.addDefault(path, opt.getter().apply(value).asMinimalString());
                case ConfigNode.OptionalKey<T> opt -> {
                    Key key = opt.getter().apply(value);
                    yaml.addDefault(path, key != null ? key.asMinimalString() : "");
                }
                case ConfigNode.Section<T, ?> opt -> addSubsectionDefaults(yaml, path, opt, value);
            }
        }
    }

    private <T, S> void addSubsectionDefaults(YamlConfiguration yaml, String path, ConfigNode.Section<T, S> opt, T value) {
        addSectionDefaults(yaml, path, opt.section(), opt.getter().apply(value));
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
