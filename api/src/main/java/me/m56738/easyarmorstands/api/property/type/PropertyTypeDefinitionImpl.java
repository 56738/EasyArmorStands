package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.formatter.ValueFormatter;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Predicate;

record PropertyTypeDefinitionImpl<T>(
        Component name,
        ValueFormatter<T> formatter,
        Predicate<Player> changePredicate,
        boolean copyable,
        boolean copyCreativeOnly) implements PropertyTypeDefinition<T> {
    @Override
    public Component getName() {
        return name;
    }

    @Override
    public ValueFormatter<T> getFormatter() {
        return formatter;
    }

    @Override
    public boolean canChange(Player player) {
        return changePredicate.test(player);
    }

    @Override
    public boolean isCopyable() {
        return copyable;
    }

    @Override
    public boolean isCopyCreativeOnly() {
        return copyCreativeOnly;
    }

    static class Builder<T> implements PropertyTypeDefinition.Builder<T> {
        private @Nullable Component name;
        private @Nullable ValueFormatter<T> formatter;
        private Predicate<Player> changePredicate = _ -> true;
        private boolean copyable = true;
        private boolean copyCreativeOnly;

        @Override
        public Builder<T> name(Component name) {
            this.name = Objects.requireNonNull(name);
            return this;
        }

        @Override
        public Builder<T> formatter(ValueFormatter<T> formatter) {
            this.formatter = Objects.requireNonNull(formatter);
            return this;
        }

        @Override
        public Builder<T> canChange(Predicate<Player> predicate) {
            this.changePredicate = Objects.requireNonNull(predicate);
            return this;
        }

        @Override
        public Builder<T> copyable(boolean copyable) {
            this.copyable = copyable;
            return this;
        }

        @Override
        public Builder<T> copyCreativeOnly(boolean copyCreativeOnly) {
            this.copyCreativeOnly = copyCreativeOnly;
            return this;
        }

        @Override
        public PropertyTypeDefinition<T> build() {
            return new PropertyTypeDefinitionImpl<>(
                    Objects.requireNonNull(name, "name"),
                    Objects.requireNonNull(formatter, "formatter"),
                    changePredicate,
                    copyable,
                    copyCreativeOnly);
        }
    }
}
