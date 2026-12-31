package me.m56738.easyarmorstands.config.schema;

import me.m56738.easyarmorstands.config.DoubleLimitConfig;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

public final class ConfigSection<T> {
    private final List<ConfigNode<T>> children;

    private ConfigSection(List<ConfigNode<T>> children) {
        this.children = List.copyOf(children);
    }

    public List<ConfigNode<T>> children() {
        return children;
    }

    public @Nullable ConfigNode<T> findChild(String key) {
        for (ConfigNode<T> child : children) {
            if (child.key().equals(key)) {
                return child;
            }
        }
        return null;
    }

    public boolean isGuiVisible(List<String> parentPath, String key) {
        ConfigSection<?> current = this;
        for (String segment : parentPath) {
            ConfigNode<?> node = current.findChild(segment);
            if (!(node instanceof ConfigNode.Section<?, ?> section)) {
                return true;
            }
            if (!section.guiVisible()) {
                return false;
            }
            current = section.section();
        }
        ConfigNode<?> target = current.findChild(key);
        if (target instanceof ConfigNode.Section<?, ?> section) {
            return section.guiVisible();
        }
        return true;
    }

    public static <T> ConfigSection<T> build(Consumer<Builder<T>> consumer) {
        Builder<T> builder = new Builder<>();
        consumer.accept(builder);
        return builder.build();
    }

    public static final class Builder<T> {
        private final List<ConfigNode<T>> children = new ArrayList<>();

        public Builder<T> addBoolean(String key, Predicate<T> getter, BiConsumer<T, Boolean> setter) {
            return addBoolean(key, null, getter, setter);
        }

        public Builder<T> addBoolean(String key, @Nullable String translationKey, Predicate<T> getter, BiConsumer<T, Boolean> setter) {
            children.add(new ConfigNode.BooleanValue<>(key, translationKey, getter, setter));
            return this;
        }

        public Builder<T> addInt(String key, int min, int max, ToIntFunction<T> getter, ObjIntConsumer<T> setter) {
            return addInt(key, null, min, max, getter, setter);
        }

        public Builder<T> addInt(String key, @Nullable String translationKey, int min, int max, ToIntFunction<T> getter, ObjIntConsumer<T> setter) {
            children.add(new ConfigNode.IntValue<>(key, translationKey, min, max, getter, setter));
            return this;
        }

        public Builder<T> addDouble(String key, double min, double max, ToDoubleFunction<T> getter, ObjDoubleConsumer<T> setter) {
            return addDouble(key, null, min, max, getter, setter);
        }

        public Builder<T> addDouble(String key, @Nullable String translationKey, double min, double max, ToDoubleFunction<T> getter, ObjDoubleConsumer<T> setter) {
            children.add(new ConfigNode.DoubleValue<>(key, translationKey, min, max, getter, setter));
            return this;
        }

        public Builder<T> addString(String key, Function<T, String> getter, BiConsumer<T, String> setter) {
            return addString(key, null, getter, setter);
        }

        public Builder<T> addString(String key, @Nullable String translationKey, Function<T, String> getter, BiConsumer<T, String> setter) {
            children.add(new ConfigNode.StringValue<>(key, translationKey, getter, setter));
            return this;
        }

        public Builder<T> addItemKey(String key, Function<T, Key> getter, BiConsumer<T, Key> setter) {
            children.add(new ConfigNode.ItemKey<>(key, null, getter, setter));
            return this;
        }

        public Builder<T> addOptionalKey(String key, Function<T, @Nullable Key> getter, BiConsumer<T, @Nullable Key> setter) {
            children.add(new ConfigNode.OptionalKey<>(key, null, getter, setter));
            return this;
        }

        public <E extends Enum<E>> Builder<T> addEnumMap(String key, Class<E> enumClass, Function<T, Map<E, String>> getter) {
            return addSection(key, getter, mapSection -> {
                List<E> constants = new ArrayList<>(List.of(enumClass.getEnumConstants()));
                constants.sort(Comparator.comparing(e -> e.name().toLowerCase(Locale.ROOT).replace('_', '-')));
                for (E constant : constants) {
                    String entryKey = constant.name().toLowerCase(Locale.ROOT).replace('_', '-');
                    mapSection.addString(entryKey,
                            map -> map.getOrDefault(constant, ""),
                            (map, value) -> map.put(constant, value));
                }
            });
        }

        public <S> Builder<T> addSection(String key, Function<T, S> getter, Consumer<Builder<S>> consumer) {
            return addSection(key, null, true, getter, consumer);
        }

        public <S> Builder<T> addHiddenSection(String key, Function<T, S> getter, Consumer<Builder<S>> consumer) {
            return addSection(key, null, false, getter, consumer);
        }

        public <S> Builder<T> addSection(String key, @Nullable String translationKey, boolean guiVisible, Function<T, S> getter, Consumer<Builder<S>> consumer) {
            children.add(new ConfigNode.Section<>(key, translationKey, guiVisible, getter, ConfigSection.build(consumer)));
            return this;
        }

        public Builder<T> addDoubleLimit(String key, Function<T, DoubleLimitConfig> getter) {
            return addSection(key, getter, limit -> limit
                    .addBoolean("enabled", "limit.enabled", l -> l.enabled, (l, v) -> l.enabled = v)
                    .addDouble("min", "limit.min", -Double.MAX_VALUE, Double.MAX_VALUE, l -> l.min, (l, v) -> l.min = v)
                    .addDouble("max", "limit.max", -Double.MAX_VALUE, Double.MAX_VALUE, l -> l.max, (l, v) -> l.max = v));
        }

        public ConfigSection<T> build() {
            return new ConfigSection<>(children);
        }
    }
}
