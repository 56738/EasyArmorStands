package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.formatter.ValueFormatter;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@NullMarked
record PropertyTypeDefinitionImpl<T>(
        Component name,
        ValueFormatter<T> formatter,
        @Nullable String permission,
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
    public @Nullable String getPermission() {
        return permission;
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
        private @Nullable String permission;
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
        public Builder<T> permission(String permission) {
            this.permission = Objects.requireNonNull(permission);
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
                    permission,
                    copyable,
                    copyCreativeOnly);
        }
    }
}
