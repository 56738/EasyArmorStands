package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Consumer;

class PropertyMapImpl implements PropertyMap {
    private final PropertyTypeRegistry propertyTypeRegistry;
    private final Map<Key, Entry<?>> properties = new TreeMap<>();

    PropertyMapImpl(PropertyTypeRegistry propertyTypeRegistry) {
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public <T> void put(PropertyType<T> type, T value) {
        put(type, propertyTypeRegistry.getDefinition(type), value);
    }

    private <T> void put(PropertyType<T> type, PropertyTypeDefinition<T> definition, T value) {
        properties.put(type.key(), new Entry<>(type, definition, Objects.requireNonNull(value)));
    }

    @Override
    public void putAll(PropertyContainer container) {
        container.forEach(this::putProperty);
    }

    private <T> void putProperty(Property<T> property) {
        put(property.getType(), property.getDefinition(), property.getValue());
    }

    @Override
    public void remove(PropertyType<?> type) {
        properties.remove(type.key());
    }

    @Override
    public boolean isEmpty() {
        return properties.isEmpty();
    }

    @Override
    public void clear() {
        properties.clear();
    }

    @Override
    public void forEach(Consumer<Property<?>> consumer) {
        properties.values().forEach(consumer);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable Property<T> getOrNull(PropertyType<T> type) {
        return (Property<T>) properties.get(type.key());
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public void commit(@Nullable Component description) {
    }

    private static class Entry<T> implements Property<T> {
        private final PropertyType<T> type;
        private final PropertyTypeDefinition<T> definition;
        private T value;

        private Entry(PropertyType<T> type, PropertyTypeDefinition<T> definition, T value) {
            this.type = type;
            this.definition = definition;
            this.value = value;
        }

        @Override
        public PropertyType<T> getType() {
            return type;
        }

        @Override
        public PropertyTypeDefinition<T> getDefinition() {
            return definition;
        }

        @Override
        public T getValue() {
            return value;
        }

        @Override
        public void setValue(T value) {
            this.value = Objects.requireNonNull(value);
        }

        @Override
        public PendingChange prepareChange(T value) {
            return new PendingChangeImpl<>(this, value);
        }

        @Override
        public boolean canChange() {
            return true;
        }
    }
}
