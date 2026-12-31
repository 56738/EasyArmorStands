package me.m56738.easyarmorstands.neoforge.config;

import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.config.schema.ConfigNode;
import me.m56738.easyarmorstands.config.schema.ConfigSection;
import me.m56738.easyarmorstands.config.schema.EasConfigSchema;
import me.m56738.easyarmorstands.neoforge.EasyArmorStandsMod;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public final class NeoForgeConfig {
    private static final String PREFIX = "easyarmorstands.configuration.";

    public static final ModConfigSpec SPEC;
    private static final NeoForgeConfig INSTANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        INSTANCE = new NeoForgeConfig(builder);
        SPEC = builder.build();
    }

    private final List<Consumer<EasConfig>> readers = new ArrayList<>();

    private NeoForgeConfig(ModConfigSpec.Builder builder) {
        Map<String, String> english = loadEnglishTranslations();
        defineSection(builder, english, "", EasConfigSchema.ROOT, new EasConfig(), Function.identity(), true);
    }

    private <T> void defineSection(
            ModConfigSpec.Builder builder,
            Map<String, String> english,
            String prefix,
            ConfigSection<T> section,
            T defaults,
            Function<EasConfig, T> accessor,
            boolean guiVisible
    ) {
        for (ConfigNode<T> node : section.children()) {
            String path = prefix.isEmpty() ? node.key() : prefix + "." + node.key();
            String translationKey = node.resolveTranslationKey(path);
            switch (node) {
                case ConfigNode.BooleanValue<T> opt -> {
                    ModConfigSpec.BooleanValue value = translated(builder, english, translationKey, guiVisible)
                            .define(opt.key(), opt.getter().test(defaults));
                    readers.add(root -> opt.setter().accept(accessor.apply(root), value.get()));
                }
                case ConfigNode.IntValue<T> opt -> {
                    ModConfigSpec.IntValue value = translated(builder, english, translationKey, guiVisible)
                            .defineInRange(opt.key(), opt.getter().applyAsInt(defaults), opt.min(), opt.max());
                    readers.add(root -> opt.setter().accept(accessor.apply(root), value.get()));
                }
                case ConfigNode.DoubleValue<T> opt -> {
                    ModConfigSpec.DoubleValue value = translated(builder, english, translationKey, guiVisible)
                            .defineInRange(opt.key(), opt.getter().applyAsDouble(defaults), opt.min(), opt.max());
                    readers.add(root -> opt.setter().accept(accessor.apply(root), value.get()));
                }
                case ConfigNode.StringValue<T> opt -> {
                    ModConfigSpec.ConfigValue<String> value = translated(builder, english, translationKey, guiVisible)
                            .define(opt.key(), opt.getter().apply(defaults));
                    readers.add(root -> opt.setter().accept(accessor.apply(root), value.get()));
                }
                case ConfigNode.ItemKey<T> opt -> {
                    ModConfigSpec.ConfigValue<String> value = translated(builder, english, translationKey, guiVisible)
                            .define(opt.key(), opt.getter().apply(defaults).asMinimalString(), NeoForgeConfig::isValidItemKey);
                    readers.add(root -> {
                        Key parsed = parseKey(value.get());
                        opt.setter().accept(accessor.apply(root), parsed != null ? parsed : ItemTypeKeys.AIR);
                    });
                }
                case ConfigNode.OptionalKey<T> opt -> {
                    Key defaultKey = opt.getter().apply(defaults);
                    ModConfigSpec.ConfigValue<String> value = translated(builder, english, translationKey, guiVisible)
                            .define(opt.key(), defaultKey != null ? defaultKey.asMinimalString() : "", NeoForgeConfig::isEmptyOrKey);
                    readers.add(root -> opt.setter().accept(accessor.apply(root), parseKey(value.get())));
                }
                case ConfigNode.Section<T, ?> opt ->
                        defineSubsection(builder, english, path, translationKey, opt, defaults, accessor, guiVisible && opt.guiVisible());
            }
        }
    }

    private <T, S> void defineSubsection(
            ModConfigSpec.Builder builder,
            Map<String, String> english,
            String path,
            String translationKey,
            ConfigNode.Section<T, S> opt,
            T defaults,
            Function<EasConfig, T> accessor,
            boolean guiVisible
    ) {
        translated(builder, english, translationKey, guiVisible).push(opt.key());
        defineSection(builder, english, path, opt.section(), opt.getter().apply(defaults),
                root -> opt.getter().apply(accessor.apply(root)), guiVisible);
        builder.pop();
    }

    private static Map<String, String> loadEnglishTranslations() {
        Map<String, String> translations = new HashMap<>();
        try (InputStream stream = NeoForgeConfig.class.getResourceAsStream("/assets/easyarmorstands/lang/en_us.json")) {
            if (stream != null) {
                Language.loadFromJson(stream, translations::put);
            }
        } catch (IOException e) {
            EasyArmorStandsMod.LOGGER.warn("Failed to load English translations for config comments", e);
        }
        return translations;
    }

    private static ModConfigSpec.Builder translated(ModConfigSpec.Builder builder, Map<String, String> english, String key, boolean guiVisible) {
        if (!guiVisible) {
            return builder;
        }
        String fullKey = PREFIX + key;
        builder.translation(fullKey);
        String tooltip = english.get(fullKey + ".tooltip");
        if (tooltip != null) {
            builder.comment(tooltip);
        }
        return builder;
    }

    public static EasConfig toEasConfig() {
        if (!SPEC.isLoaded()) {
            return new EasConfig();
        }
        return INSTANCE.snapshot();
    }

    private EasConfig snapshot() {
        EasConfig config = new EasConfig();
        for (Consumer<EasConfig> reader : readers) {
            reader.accept(config);
        }
        return config;
    }

    private static boolean isValidItemKey(Object value) {
        if (!(value instanceof String s) || s.isBlank()) {
            return false;
        }
        Identifier id = Identifier.tryParse(s.trim());
        return id != null && BuiltInRegistries.ITEM.containsKey(id);
    }

    private static boolean isEmptyOrKey(Object value) {
        return value instanceof String s && (s.isBlank() || Key.parseable(s.trim()));
    }

    private static @Nullable Key parseKey(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Key.key(trimmed);
        } catch (InvalidKeyException e) {
            return null;
        }
    }
}
