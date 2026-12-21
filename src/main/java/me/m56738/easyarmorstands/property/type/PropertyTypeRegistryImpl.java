package me.m56738.easyarmorstands.property.type;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class PropertyTypeRegistryImpl implements PropertyTypeRegistry {
    private final Map<Key, PropertyType<?>> types = new HashMap<>();
    private final Map<PropertyType<?>, PropertyTypeDefinition<?>> definitions = new HashMap<>();

    @Override
    public <T> void register(PropertyType<T> type, PropertyTypeDefinition<T> definition) {
        if (types.putIfAbsent(type.key(), type) != null) {
            throw new IllegalArgumentException("Property type already registered: " + type.key().asString());
        }
        definitions.put(type, definition);
    }

    @Override
    public void unregister(PropertyType<?> type) {
        types.remove(type.key());
        definitions.remove(type);
    }

    @Override
    public @Nullable PropertyType<?> getTypeOrNull(Key key) {
        return types.get(key);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable PropertyTypeDefinition<T> getDefinitionOrNull(PropertyType<T> type) {
        return (PropertyTypeDefinition<T>) definitions.get(type);
    }

    public Collection<PropertyTypeDefinition<?>> getDefinitions() {
        return Collections.unmodifiableCollection(definitions.values());
    }

    public Component name(PropertyType<?> type) {
        return getDefinition(type).getName();
    }

    public <T> Component format(PropertyType<T> type, T value) {
        return getDefinition(type).getFormatter().format(value);
    }

    public <T> String formatAsString(PropertyType<T> type, T value) {
        return getDefinition(type).getFormatter().formatAsString(value);
    }
}
