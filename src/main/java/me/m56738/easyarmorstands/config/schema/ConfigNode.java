package me.m56738.easyarmorstands.config.schema;

import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

public sealed interface ConfigNode<T> {
    String key();

    @Nullable String translationKey();

    default String resolveTranslationKey(String path) {
        String override = translationKey();
        return override != null ? override : path;
    }

    record BooleanValue<T>(
            String key,
            @Nullable String translationKey,
            Predicate<T> getter,
            BiConsumer<T, Boolean> setter
    ) implements ConfigNode<T> {
    }

    record IntValue<T>(
            String key,
            @Nullable String translationKey,
            int min,
            int max,
            ToIntFunction<T> getter,
            ObjIntConsumer<T> setter
    ) implements ConfigNode<T> {
    }

    record DoubleValue<T>(
            String key,
            @Nullable String translationKey,
            double min,
            double max,
            ToDoubleFunction<T> getter,
            ObjDoubleConsumer<T> setter
    ) implements ConfigNode<T> {
    }

    record StringValue<T>(
            String key,
            @Nullable String translationKey,
            Function<T, String> getter,
            BiConsumer<T, String> setter
    ) implements ConfigNode<T> {
    }

    record ItemKey<T>(
            String key,
            @Nullable String translationKey,
            Function<T, Key> getter,
            BiConsumer<T, Key> setter
    ) implements ConfigNode<T> {
    }

    record OptionalKey<T>(
            String key,
            @Nullable String translationKey,
            Function<T, @Nullable Key> getter,
            BiConsumer<T, @Nullable Key> setter
    ) implements ConfigNode<T> {
    }

    record Section<T, S>(
            String key,
            @Nullable String translationKey,
            boolean guiVisible,
            Function<T, S> getter,
            ConfigSection<S> section
    ) implements ConfigNode<T> {
    }
}
