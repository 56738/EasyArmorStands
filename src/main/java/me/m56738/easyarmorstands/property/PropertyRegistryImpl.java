package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyRegistry;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

@NullMarked
public class PropertyRegistryImpl implements PropertyRegistry {
    private final Element element;
    private final PropertyTypeRegistryImpl propertyTypeRegistry;
    private final Map<Key, Property<?>> properties = new TreeMap<>();

    public PropertyRegistryImpl(Element element, PropertyTypeRegistryImpl propertyTypeRegistry) {
        this.element = element;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public <T> void register(PropertyType<T> type, ValueAccessor<T> accessor) {
        propertyTypeRegistry.getDefinition(type);
        properties.put(type.key(), new AccessorProperty<>(type, accessor));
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
        return element.isValid();
    }

    @Override
    public void commit(@Nullable Component description) {
    }
}
