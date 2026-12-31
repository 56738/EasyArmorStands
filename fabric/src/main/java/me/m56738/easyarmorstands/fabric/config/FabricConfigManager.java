package me.m56738.easyarmorstands.fabric.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.config.EasConfigStore;
import me.m56738.easyarmorstands.config.schema.ConfigNode;
import me.m56738.easyarmorstands.config.schema.ConfigSection;
import me.m56738.easyarmorstands.config.schema.EasConfigSchema;
import me.m56738.easyarmorstands.modded.EasyArmorStandsModdedImpl;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.fabricmc.loader.api.FabricLoader;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FabricConfigManager implements EasConfigStore {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private final Path path;
    private volatile EasConfig config = new EasConfig();
    private volatile @Nullable Runnable reloadListener;

    public FabricConfigManager(Path path) {
        this.path = path;
    }

    public static FabricConfigManager getInstance() {
        return InstanceHolder.INSTANCE;
    }

    private static final class InstanceHolder {
        private static final FabricConfigManager INSTANCE = new FabricConfigManager(
                FabricLoader.getInstance().getConfigDir().resolve("easyarmorstands.json"));
    }

    public Path getPath() {
        return path;
    }

    public void setReloadListener(@Nullable Runnable reloadListener) {
        this.reloadListener = reloadListener;
    }

    @Override
    public EasConfig get() {
        return config;
    }

    @Override
    public EasConfig load() {
        if (!Files.exists(path)) {
            EasConfig defaults = new EasConfig();
            config = defaults;
            write(defaults);
            return defaults;
        }

        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            JsonElement json = JsonParser.parseString(content);
            EasConfig loaded = new EasConfig();
            if (json.isJsonObject()) {
                decodeSection(json.getAsJsonObject(), EasConfigSchema.ROOT, loaded);
            }
            config = loaded;
            write(loaded);
            return loaded;
        } catch (Exception e) {
            EasyArmorStandsModdedImpl.LOGGER.error("Failed to load {}", path.getFileName(), e);
            return config;
        }
    }

    @Override
    public void save(EasConfig newConfig) {
        config = newConfig;
        write(newConfig);
        Runnable listener = this.reloadListener;
        if (listener != null) {
            listener.run();
        }
    }

    private void write(EasConfig value) {
        JsonObject json = encodeSection(EasConfigSchema.ROOT, value);
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, GSON.toJson(json) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            EasyArmorStandsModdedImpl.LOGGER.error("Failed to save {}", path.getFileName(), e);
        }
    }

    private static <T> JsonObject encodeSection(ConfigSection<T> section, T value) {
        JsonObject object = new JsonObject();
        for (ConfigNode<T> node : section.children()) {
            String key = node.key();
            switch (node) {
                case ConfigNode.BooleanValue<T> opt -> object.addProperty(key, opt.getter().test(value));
                case ConfigNode.IntValue<T> opt -> object.addProperty(key, opt.getter().applyAsInt(value));
                case ConfigNode.DoubleValue<T> opt -> object.addProperty(key, opt.getter().applyAsDouble(value));
                case ConfigNode.StringValue<T> opt -> object.addProperty(key, opt.getter().apply(value));
                case ConfigNode.ItemKey<T> opt -> object.addProperty(key, opt.getter().apply(value).asMinimalString());
                case ConfigNode.OptionalKey<T> opt -> {
                    Key k = opt.getter().apply(value);
                    if (k != null) {
                        object.addProperty(key, k.asMinimalString());
                    }
                }
                case ConfigNode.Section<T, ?> opt -> object.add(key, encodeSubsection(opt, value));
            }
        }
        return object;
    }

    private static <T, S> JsonObject encodeSubsection(ConfigNode.Section<T, S> opt, T value) {
        return encodeSection(opt.section(), opt.getter().apply(value));
    }

    private static <T> void decodeSection(JsonObject object, ConfigSection<T> section, T target) {
        for (ConfigNode<T> node : section.children()) {
            JsonElement element = object.get(node.key());
            if (element == null || element.isJsonNull()) {
                continue;
            }
            switch (node) {
                case ConfigNode.BooleanValue<T> opt -> {
                    if (element instanceof JsonPrimitive primitive && primitive.isBoolean()) {
                        opt.setter().accept(target, primitive.getAsBoolean());
                    }
                }
                case ConfigNode.IntValue<T> opt -> {
                    if (element instanceof JsonPrimitive primitive && primitive.isNumber()) {
                        opt.setter().accept(target, primitive.getAsInt());
                    }
                }
                case ConfigNode.DoubleValue<T> opt -> {
                    if (element instanceof JsonPrimitive primitive && primitive.isNumber()) {
                        opt.setter().accept(target, primitive.getAsDouble());
                    }
                }
                case ConfigNode.StringValue<T> opt -> {
                    if (element instanceof JsonPrimitive primitive && primitive.isString()) {
                        opt.setter().accept(target, primitive.getAsString());
                    }
                }
                case ConfigNode.ItemKey<T> opt -> {
                    if (element instanceof JsonPrimitive primitive && primitive.isString()) {
                        Key parsed = parseKey(primitive.getAsString());
                        opt.setter().accept(target, parsed != null ? parsed : ItemTypeKeys.AIR);
                    }
                }
                case ConfigNode.OptionalKey<T> opt -> {
                    if (element instanceof JsonPrimitive primitive && primitive.isString()) {
                        opt.setter().accept(target, parseKey(primitive.getAsString()));
                    }
                }
                case ConfigNode.Section<T, ?> opt -> {
                    if (element.isJsonObject()) {
                        decodeSubsection(element.getAsJsonObject(), opt, target);
                    }
                }
            }
        }
    }

    private static <T, S> void decodeSubsection(JsonObject object, ConfigNode.Section<T, S> opt, T target) {
        decodeSection(object, opt.section(), opt.getter().apply(target));
    }

    private static @Nullable Key parseKey(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Key.key(trimmed);
        } catch (InvalidKeyException e) {
            EasyArmorStandsModdedImpl.LOGGER.warn("Invalid key in configuration: {}", raw);
            return null;
        }
    }
}
