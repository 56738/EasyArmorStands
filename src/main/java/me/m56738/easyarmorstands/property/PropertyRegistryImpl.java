package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyRegistry;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

public class PropertyRegistryImpl implements PropertyRegistry {
    private final Element element;
    private final PropertyTypeRegistryImpl propertyTypeRegistry;
    private final Map<Key, RootProperty<?>> roots = new TreeMap<>();
    private final Map<PropertyType<?>, ElementProperty<?, ?>> properties = new HashMap<>();

    public PropertyRegistryImpl(Element element, PropertyTypeRegistryImpl propertyTypeRegistry) {
        this.element = element;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public <T> void register(PropertyType<T> type, ValueAccessor<T> accessor) {
        RootProperty<T> root = new RootProperty<>(element, propertyTypeRegistry.getTree(type), accessor);
        RootProperty<?> previous = roots.get(type.key());
        for (PropertyType<?> added : root.properties().keySet()) {
            ElementProperty<?, ?> existing = properties.get(added);
            if (existing != null && existing.root() != previous) {
                throw new IllegalArgumentException("Property " + added.key().asString()
                        + " is already provided by " + existing.root().property().getType().key().asString());
            }
        }
        if (previous != null) {
            properties.keySet().removeAll(previous.properties().keySet());
        }
        roots.put(type.key(), root);
        properties.putAll(root.properties());
    }

    @Override
    public void forEach(Consumer<Property<?>> consumer) {
        for (RootProperty<?> root : roots.values()) {
            consumer.accept(root.property());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable Property<T> getOrNull(PropertyType<T> type) {
        return (Property<T>) properties.get(type);
    }
}
